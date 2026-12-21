package org.example.dao;

import org.example.entity.*;
import org.example.exception.*;
import org.example.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DevOpsServiceImpl implements DevOpsService {

    private static Connection connection;

    public DevOpsServiceImpl() {
        connection = DBConnection.getConnection();
    }

    // 1. Add Team
    @Override
    public void addTeam(Team team) throws Exception {

        String sql = "INSERT INTO Team (TeamName, LeadName) VALUES (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, team.getTeamName());
            ps.setString(2, team.getLeadName());
            ps.executeUpdate();
        }
    }

    // 2. Add Service
    @Override
    public void addService(org.example.entity.Service service) throws Exception {

        String sql = """
                INSERT INTO Service (TeamID, ServiceName, Environment)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, service.getTeamId());
            ps.setString(2, service.getServiceName());
            ps.setString(3, service.getEnvironment());
            ps.executeUpdate();
        }
    }

    // 3. Add Service Dependency
    @Override
    public void addServiceDependency(ServiceDependency dependency)
            throws Exception {

        if (dependency.getServiceId()
                == dependency.getDependsOnServiceId()) {
            throw new SelfDependencyException(
                    "A service cannot depend on itself.");
        }

        String sql = """
                INSERT INTO ServiceDependency
                (ServiceID, DependsOnServiceID)
                VALUES (?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, dependency.getServiceId());
            ps.setInt(2, dependency.getDependsOnServiceId());
            ps.executeUpdate();
        }
    }

    // 4. Add Deployment
    @Override
    public void addDeployment(Deployment deployment) throws Exception {

        if ("Production".equalsIgnoreCase(deployment.getEnvironment())) {

            String checkSql = """
                SELECT AllowedDowntimeMinutes, DowntimeUsedMinutes
                FROM SLO
                WHERE ServiceID = ?
                """;

            try (PreparedStatement ps = connection.prepareStatement(checkSql)) {

                ps.setInt(1, deployment.getServiceId());

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new EntityNotFoundException(
                                "SLO record not found for this service.");
                    }

                    int allowed = rs.getInt("AllowedDowntimeMinutes");
                    int used = rs.getInt("DowntimeUsedMinutes");

                    if (used >= allowed) {
                        throw new ErrorBudgetExceededException(
                                "Production deployment blocked. Error budget exhausted.");
                    }
                }
            }
        }

        String sql = """
            INSERT INTO Deployment
            (ServiceID, Version, Environment, Outcome, DeployedAt)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, deployment.getServiceId());
            ps.setString(2, deployment.getVersion());
            ps.setString(3, deployment.getEnvironment());
            ps.setString(4, "Pending");
            ps.setTimestamp(5,
                    java.sql.Timestamp.valueOf(deployment.getDeployedAt()));

            ps.executeUpdate();
        }
    }

    // 5. Add Incident
    @Override
    public void addIncident(Incident incident) throws Exception {

        String sql = """
                INSERT INTO Incident
                (ServiceID, Severity, Description, Status, OpenedAt, ResolvedAt)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, incident.getServiceId());
            ps.setString(2, incident.getSeverity());
            ps.setString(3, incident.getDescription());
            ps.setString(4, incident.getStatus());

            if (incident.getOpenedAt() == null) {
                ps.setTimestamp(5,
                        Timestamp.valueOf(java.time.LocalDateTime.now()));
            } else {
                ps.setTimestamp(5,
                        Timestamp.valueOf(incident.getOpenedAt()));
            }

            if (incident.getResolvedAt() == null) {
                ps.setNull(6, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(6,
                        Timestamp.valueOf(incident.getResolvedAt()));
            }

            ps.executeUpdate();
        }
    }

    // 6. Add SLO
    @Override
    public void addSLO(SLO slo) throws Exception {

        String sql = """
                INSERT INTO SLO
                (ServiceID, TargetPercentage,
                 AllowedDowntimeMinutes, DowntimeUsedMinutes)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, slo.getServiceId());
            ps.setDouble(2, slo.getTargetPercentage());
            ps.setInt(3, slo.getAllowedDowntimeMinutes());
            ps.setInt(4, slo.getDowntimeUsedMinutes());
            ps.executeUpdate();
        }
    }

    // 7. Add Action Item
    @Override
    public void addActionItem(ActionItem actionItem) throws Exception {

        String checkSql = """
                SELECT Severity, OpenedAt
                FROM Incident
                WHERE IncidentID = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(checkSql)) {

            ps.setInt(1, actionItem.getIncidentId());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new EntityNotFoundException("Incident not found.");
                }

                String severity = rs.getString("Severity");
                Timestamp openedAt = rs.getTimestamp("OpenedAt");

                if ("Sev-1".equals(severity)) {

                    LocalDate deadline = openedAt.toLocalDateTime()
                            .toLocalDate().plusDays(5);

                    if (LocalDate.now().isAfter(deadline)) {
                        throw new SevOneActionItemException(
                                "Sev-1 follow-up action item must be created within five days.");
                    }
                }
            }
        }

        String sql = """
                INSERT INTO ActionItem
                (IncidentID, Description, AssignedTo, DueDate, Status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, actionItem.getIncidentId());
            ps.setString(2, actionItem.getDescription());
            ps.setString(3, actionItem.getAssignedTo());
            ps.setDate(4, java.sql.Date.valueOf(actionItem.getDueDate()));
            ps.setString(5, actionItem.getStatus());
            ps.executeUpdate();
        }
    }

    // 8. Update Incident Status
    @Override
    public void updateIncidentStatus(int incidentId, String status)
            throws Exception {

        String checkSql =
                "SELECT Status FROM Incident WHERE IncidentID = ?";

        try (PreparedStatement ps = connection.prepareStatement(checkSql)) {

            ps.setInt(1, incidentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new EntityNotFoundException("Incident not found.");
                }

                String currentStatus = rs.getString("Status");

                boolean validTransition =
                        (currentStatus.equals("Open")
                                && status.equals("Mitigated"))
                                || (currentStatus.equals("Mitigated")
                                && status.equals("Resolved"));

                if (!validTransition) {
                    throw new ValidationException(
                            "Invalid incident status transition.");
                }
            }
        }

        String sql = """
                UPDATE Incident
                SET Status = ?,
                    ResolvedAt = CASE
                        WHEN ? = 'Resolved' THEN CURRENT_TIMESTAMP
                        ELSE NULL
                    END
                WHERE IncidentID = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setInt(3, incidentId);
            ps.executeUpdate();
        }
    }

    // 9. Update Deployment Outcome
    @Override
    public void updateDeploymentOutcome(int deploymentId, String outcome)
            throws Exception {

        String checkSql =
                "SELECT Outcome FROM Deployment WHERE DeploymentID = ?";

        try (PreparedStatement ps = connection.prepareStatement(checkSql)) {

            ps.setInt(1, deploymentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new EntityNotFoundException("Deployment not found.");
                }

                String currentOutcome = rs.getString("Outcome");

                if (currentOutcome != null &&
                        !currentOutcome.equalsIgnoreCase("Pending")) {

                    throw new DeploymentAlreadyCompletedException(
                            "Completed deployment outcome cannot be changed.");
                }
            }
        }

        String sql =
                "UPDATE Deployment SET Outcome = ? WHERE DeploymentID = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, outcome);
            ps.setInt(2, deploymentId);
            ps.executeUpdate();
        }
    }

    // 10. Deployment Report
    @Override
    public List<String> getDeploymentReport() throws Exception {

        List<String> report = new ArrayList<>();

        String sql = """
                SELECT t.TeamName,
                       COUNT(d.DeploymentID) AS TotalDeployments,
                       SUM(CASE WHEN d.Outcome = 'Failed'
                           THEN 1 ELSE 0 END) AS FailedDeployments,
                       ROUND(
                           SUM(CASE WHEN d.Outcome = 'Failed'
                               THEN 1 ELSE 0 END)
                           * 100.0 / NULLIF(COUNT(d.DeploymentID), 0), 2
                       ) AS FailureRate
                FROM Team t
                JOIN Service s ON t.TeamID = s.TeamID
                LEFT JOIN Deployment d ON s.ServiceID = d.ServiceID
                GROUP BY t.TeamID, t.TeamName
                """;

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                report.add(
                        rs.getString("TeamName")
                                + " | Total: " + rs.getInt("TotalDeployments")
                                + " | Failed: " + rs.getInt("FailedDeployments")
                                + " | Failure Rate: "
                                + rs.getDouble("FailureRate") + "%"
                );
            }
        }

        return report;
    }

    // 11. Error Budget Report
    @Override
    public List<String> getErrorBudgetReport() throws Exception {

        List<String> report = new ArrayList<>();

        String sql = """
                SELECT s.ServiceName,
                       slo.AllowedDowntimeMinutes,
                       slo.DowntimeUsedMinutes,
                       (slo.AllowedDowntimeMinutes -
                        slo.DowntimeUsedMinutes) AS RemainingBudget
                FROM Service s
                JOIN SLO slo ON s.ServiceID = slo.ServiceID
                """;

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                report.add(
                        rs.getString("ServiceName")
                                + " | Allowed: "
                                + rs.getInt("AllowedDowntimeMinutes")
                                + " | Used: "
                                + rs.getInt("DowntimeUsedMinutes")
                                + " | Remaining: "
                                + rs.getInt("RemainingBudget")
                );
            }
        }

        return report;
    }

    // 12. Incident Report
    @Override
    public List<String> getIncidentReport() throws Exception {

        List<String> report = new ArrayList<>();

        String sql = """
                SELECT s.ServiceName,
                       COUNT(i.IncidentID) AS TotalIncidents
                FROM Service s
                LEFT JOIN Incident i ON s.ServiceID = i.ServiceID
                GROUP BY s.ServiceID, s.ServiceName
                """;

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                report.add(
                        rs.getString("ServiceName")
                                + " | Incidents: "
                                + rs.getInt("TotalIncidents")
                );
            }
        }

        return report;
    }

    @Override
    public List<String> getReliabilityMetricsReport() throws Exception {

        List<String> report = new ArrayList<>();

        // Change Failure Rate (CFR)
        String cfrQuery = """
            SELECT s.ServiceName,
                   COUNT(d.DeploymentID) AS TotalDeployments,
                   SUM(CASE WHEN d.Outcome = 'Failed' THEN 1 ELSE 0 END) AS FailedDeployments,
                   ROUND(
                       SUM(CASE WHEN d.Outcome = 'Failed' THEN 1 ELSE 0 END)
                       * 100.0 / COUNT(d.DeploymentID), 2
                   ) AS CFR
            FROM Service s
            INNER JOIN Deployment d
                ON s.ServiceID = d.ServiceID
            GROUP BY s.ServiceID, s.ServiceName
            """;

        report.add("CHANGE FAILURE RATE (CFR)");

        try (PreparedStatement ps = connection.prepareStatement(cfrQuery);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                report.add(
                        rs.getString("ServiceName")
                                + " | Total Deployments: " + rs.getInt("TotalDeployments")
                                + " | Failed Deployments: " + rs.getInt("FailedDeployments")
                                + " | CFR: " + rs.getDouble("CFR") + "%"
                );
            }
        }

        // Mean Time to Restore (MTTR)
        String mttrQuery = """
            SELECT s.ServiceName,
                   ROUND(AVG(TIMESTAMPDIFF(MINUTE, i.OpenedAt, i.ResolvedAt)), 2) AS MTTR
            FROM Service s
            INNER JOIN Incident i
                ON s.ServiceID = i.ServiceID
            WHERE i.ResolvedAt IS NOT NULL
            GROUP BY s.ServiceID, s.ServiceName
            """;

        report.add("");
        report.add("MEAN TIME TO RESTORE (MTTR)");

        try (PreparedStatement ps = connection.prepareStatement(mttrQuery);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                report.add(
                        rs.getString("ServiceName")
                                + " | MTTR: " + rs.getDouble("MTTR") + " minutes"
                );
            }
        }

        return report;
    }
}
