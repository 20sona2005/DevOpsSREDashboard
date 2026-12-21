package org.example;

import org.example.dao.DevOpsServiceImpl;
import org.example.entity.ActionItem;
import org.example.entity.Deployment;
import org.example.entity.Incident;
import org.example.entity.ServiceDependency;
import org.example.exception.*;
import org.example.util.DBConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DevOpsServiceImplTest {

    private DevOpsServiceImpl service;
    private Connection connection;

    @BeforeEach
    void setUp() {
        connection = DBConnection.getConnection();
        service = new DevOpsServiceImpl();
    }

    // Creates a team and returns its generated ID.
    private int createTeam() throws SQLException {
        String sql = "INSERT INTO Team (TeamName, LeadName) VALUES (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            String unique = UUID.randomUUID().toString().substring(0, 8);
            ps.setString(1, "TestTeam_" + unique);
            ps.setString(2, "TestLead");

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Creates a service and returns its generated ID.
    private int createService() throws SQLException {
        int teamId = createTeam();

        String sql = "INSERT INTO Service (TeamID, ServiceName, Environment) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            String unique = UUID.randomUUID().toString().substring(0, 8);

            ps.setInt(1, teamId);
            ps.setString(2, "TestService_" + unique);
            ps.setString(3, "Production");

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Creates an SLO for a service.
    private void createSLO(int serviceId, int allowed, int used)
            throws SQLException {
        String sql = "INSERT INTO SLO "
                + "(ServiceID, TargetPercentage, AllowedDowntimeMinutes, "
                + "DowntimeUsedMinutes) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ps.setDouble(2, 99.9);
            ps.setInt(3, allowed);
            ps.setInt(4, used);
            ps.executeUpdate();
        }
    }

    // Creates an incident and returns its generated ID.
    private int createIncident(int serviceId, String severity,
                               LocalDateTime openedAt) throws SQLException {
        String sql = "INSERT INTO Incident "
                + "(ServiceID, Severity, Description, Status, OpenedAt) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, serviceId);
            ps.setString(2, severity);
            ps.setString(3, "Test incident");
            ps.setString(4, "Open");
            ps.setTimestamp(5, Timestamp.valueOf(openedAt));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Creates a deployment and returns its generated ID.
    private int createDeployment(int serviceId) throws SQLException {
        String sql = "INSERT INTO Deployment "
                + "(ServiceID, Version, Environment, Outcome, DeployedAt) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, serviceId);
            ps.setString(2, "1.0");
            ps.setString(3, "Production");
            ps.setString(4, "Success");
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // BR1: Self-dependency must be rejected.
    @Test
    void testSelfDependencyRejected() throws Exception {
        int serviceId = createService();

        ServiceDependency dependency = new ServiceDependency();
        dependency.setServiceId(serviceId);
        dependency.setDependsOnServiceId(serviceId);

        assertThrows(SelfDependencyException.class,
                () -> service.addServiceDependency(dependency));
    }

    // BR1: Dependency between two different services is allowed.
    @Test
    void testValidDependencyAccepted() throws Exception {
        int service1 = createService();
        int service2 = createService();

        ServiceDependency dependency = new ServiceDependency();
        dependency.setServiceId(service1);
        dependency.setDependsOnServiceId(service2);

        assertDoesNotThrow(() -> service.addServiceDependency(dependency));
    }

    // BR2: Production deployment is blocked when the budget is exhausted.
    @Test
    void testProductionDeploymentBlockedWhenBudgetExhausted()
            throws Exception {
        int serviceId = createService();
        createSLO(serviceId, 60, 60);

        Deployment deployment = new Deployment();
        deployment.setServiceId(serviceId);
        deployment.setVersion("2.0");
        deployment.setEnvironment("Production");
        deployment.setOutcome("Success");
        deployment.setDeployedAt(LocalDateTime.now());

        assertThrows(ErrorBudgetExceededException.class,
                () -> service.addDeployment(deployment));
    }

    // BR2: Production deployment is allowed when budget remains.
    @Test
    void testProductionDeploymentAllowedWhenBudgetRemains()
            throws Exception {
        int serviceId = createService();
        createSLO(serviceId, 60, 30);

        Deployment deployment = new Deployment();
        deployment.setServiceId(serviceId);
        deployment.setVersion("2.0");
        deployment.setEnvironment("Production");
        deployment.setOutcome("Success");
        deployment.setDeployedAt(LocalDateTime.now());

        assertDoesNotThrow(() -> service.addDeployment(deployment));
    }

    // BR2: A non-production deployment does not require an SLO.
    @Test
    void testNonProductionDeploymentAllowedWithoutSLO()
            throws Exception {
        int serviceId = createService();

        Deployment deployment = new Deployment();
        deployment.setServiceId(serviceId);
        deployment.setVersion("1.1");
        deployment.setEnvironment("Testing");
        deployment.setOutcome("Success");
        deployment.setDeployedAt(LocalDateTime.now());

        assertDoesNotThrow(() -> service.addDeployment(deployment));
    }

    // BR3: An overdue Sev-1 action item is rejected.
    @Test
    void testOverdueSevOneActionItemRejected() throws Exception {
        int serviceId = createService();
        int incidentId = createIncident(
                serviceId, "Sev-1", LocalDateTime.now().minusDays(7));

        ActionItem item = new ActionItem();
        item.setIncidentId(incidentId);
        item.setDescription("Investigate incident");
        item.setAssignedTo("TestUser");
        item.setDueDate(LocalDate.now().plusDays(1));
        item.setStatus("Pending");

        assertThrows(SevOneActionItemException.class,
                () -> service.addActionItem(item));
    }

    // BR3: A Sev-1 action item within five days is accepted.
    @Test
    void testSevOneActionItemWithinFiveDaysAccepted() throws Exception {
        int serviceId = createService();
        int incidentId = createIncident(
                serviceId, "Sev-1", LocalDateTime.now().minusDays(1));

        ActionItem item = new ActionItem();
        item.setIncidentId(incidentId);
        item.setDescription("Investigate incident");
        item.setAssignedTo("TestUser");
        item.setDueDate(LocalDate.now().plusDays(1));
        item.setStatus("Pending");

        assertDoesNotThrow(() -> service.addActionItem(item));
    }

    // Non-Sev-1 incidents are not restricted by the Sev-1 rule.
    @Test
    void testNonSevOneActionItemAccepted() throws Exception {
        int serviceId = createService();
        int incidentId = createIncident(
                serviceId, "Sev-2", LocalDateTime.now().minusDays(7));

        ActionItem item = new ActionItem();
        item.setIncidentId(incidentId);
        item.setDescription("Review incident");
        item.setAssignedTo("TestUser");
        item.setDueDate(LocalDate.now().plusDays(1));
        item.setStatus("Pending");

        assertDoesNotThrow(() -> service.addActionItem(item));
    }

    // BR4: A completed deployment outcome cannot be changed.
    @Test
    void testCompletedDeploymentOutcomeCannotBeChanged()
            throws Exception {
        int serviceId = createService();
        int deploymentId = createDeployment(serviceId);

        assertThrows(DeploymentAlreadyCompletedException.class,
                () -> service.updateDeploymentOutcome(
                        deploymentId, "Failed"));
    }

    // Incident lifecycle: Open to Mitigated.
    @Test
    void testOpenIncidentCanBeMitigated() throws Exception {
        int serviceId = createService();
        int incidentId = createIncident(
                serviceId, "Sev-2", LocalDateTime.now());

        assertDoesNotThrow(
                () -> service.updateIncidentStatus(incidentId, "Mitigated"));
    }

    // Incident lifecycle: Mitigated to Resolved.
    @Test
    void testMitigatedIncidentCanBeResolved() throws Exception {
        int serviceId = createService();
        int incidentId = createIncident(
                serviceId, "Sev-2", LocalDateTime.now());

        service.updateIncidentStatus(incidentId, "Mitigated");

        assertDoesNotThrow(
                () -> service.updateIncidentStatus(incidentId, "Resolved"));
    }

    // Direct transition from Open to Resolved is not allowed.
    @Test
    void testOpenIncidentCannotBeResolvedDirectly() throws Exception {
        int serviceId = createService();
        int incidentId = createIncident(
                serviceId, "Sev-2", LocalDateTime.now());

        assertThrows(ValidationException.class,
                () -> service.updateIncidentStatus(incidentId, "Resolved"));
    }

    // Updating a missing incident must fail.
    @Test
    void testMissingIncidentThrowsException() {
        assertThrows(EntityNotFoundException.class,
                () -> service.updateIncidentStatus(999999, "Mitigated"));
    }

    // R1: Deployment report should contain data.
    @Test
    void testDeploymentReport() throws Exception {
        List<String> report = service.getDeploymentReport();

        assertNotNull(report);
        assertFalse(report.isEmpty());
    }

    // R2: Error budget report should contain data.
    @Test
    void testErrorBudgetReport() throws Exception {
        List<String> report = service.getErrorBudgetReport();

        assertNotNull(report);
        assertFalse(report.isEmpty());
    }

    // R3: Incident report should contain data.
    @Test
    void testIncidentReport() throws Exception {
        List<String> report = service.getIncidentReport();

        assertNotNull(report);
        assertFalse(report.isEmpty());
    }
}