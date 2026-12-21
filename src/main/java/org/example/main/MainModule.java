package org.example.main;

import org.example.dao.DevOpsService;
import org.example.dao.DevOpsServiceImpl;
import org.example.entity.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

public class MainModule {

    private static final Scanner sc = new Scanner(System.in);
    private static final DevOpsService service = new DevOpsServiceImpl();

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== DEVOPS RELEASE AND RELIABILITY DASHBOARD =====");
            System.out.println("1. Add Team");
            System.out.println("2. Add Service");
            System.out.println("3. Add Service Dependency");
            System.out.println("4. Add Deployment");
            System.out.println("5. Add Incident");
            System.out.println("6. Add SLO");
            System.out.println("7. Add Action Item");
            System.out.println("8. Update Incident Status");
            System.out.println("9. Update Deployment Outcome");
            System.out.println("10. Deployment Report");
            System.out.println("11. Error Budget Report");
            System.out.println("12. Incident Report");
            System.out.println("13. Reliability Metrics Report (CFR and MTTR)");
            System.out.println("0. Exit");

            choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> addTeam();
                    case 2 -> addService();
                    case 3 -> addDependency();
                    case 4 -> addDeployment();
                    case 5 -> addIncident();
                    case 6 -> addSLO();
                    case 7 -> addActionItem();
                    case 8 -> updateIncident();
                    case 9 -> updateDeployment();
                    case 10 -> showReport(1);
                    case 11 -> showReport(2);
                    case 12 -> showReport(3);
                    case 13 -> showReport(4);
                    case 0 -> System.out.println("Exiting application...");
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }

        } while (choice != 0);

        sc.close();
    }

    // Add Team
    private static void addTeam() throws Exception {

        Team team = new Team();

        team.setTeamName(readText("Enter Team Name: "));
        team.setLeadName(readText("Enter Lead Name: "));
        team.setCreatedAt(LocalDateTime.now());

        service.addTeam(team);

        System.out.println("Team added successfully.");
    }

    // Add Service
    private static void addService() throws Exception {

        org.example.entity.Service serviceObject =
                new org.example.entity.Service();

        serviceObject.setTeamId(readInt("Enter existing Team ID: "));
        serviceObject.setServiceName(readText("Enter Service Name: "));
        serviceObject.setEnvironment(
                readText("Enter Environment (Development/Testing/Production): "));
        serviceObject.setCreatedAt(LocalDateTime.now());

        service.addService(serviceObject);

        System.out.println("Service added successfully.");
    }

    // Add Service Dependency
    private static void addDependency() throws Exception {

        ServiceDependency dependency = new ServiceDependency();

        dependency.setServiceId(readInt("Enter Service ID: "));
        dependency.setDependsOnServiceId(
                readInt("Enter Service ID it depends on: "));

        service.addServiceDependency(dependency);

        System.out.println("Service dependency added successfully.");
    }

    // Add Deployment
    private static void addDeployment() throws Exception {

        Deployment deployment = new Deployment();

        deployment.setServiceId(readInt("Enter existing Service ID: "));
        deployment.setVersion(readText("Enter Version: "));
        deployment.setEnvironment(
                readText("Enter Environment (Development/Testing/Production): "));
        deployment.setDeployedAt(LocalDateTime.now());

        service.addDeployment(deployment);

        System.out.println("Deployment added successfully.");
    }

    // Add Incident
    private static void addIncident() throws Exception {

        Incident incident = new Incident();

        incident.setServiceId(readInt("Enter existing Service ID: "));
        incident.setSeverity(
                readText("Enter Severity (Sev-1/Sev-2/Sev-3): "));
        incident.setDescription(readText("Enter Description: "));
        incident.setStatus("Open");
        incident.setOpenedAt(LocalDateTime.now());
        incident.setResolvedAt(null);

        service.addIncident(incident);

        System.out.println("Incident added successfully.");
    }

    // Add SLO
    private static void addSLO() throws Exception {

        SLO slo = new SLO();

        slo.setServiceId(readInt("Enter existing Service ID: "));
        slo.setTargetPercentage(
                readDouble("Enter Target Percentage: "));
        slo.setAllowedDowntimeMinutes(
                readInt("Enter Allowed Downtime Minutes: "));
        slo.setDowntimeUsedMinutes(
                readInt("Enter Downtime Used Minutes: "));

        service.addSLO(slo);

        System.out.println("SLO added successfully.");
    }

    // Add Action Item
    private static void addActionItem() throws Exception {

        ActionItem item = new ActionItem();

        item.setIncidentId(readInt("Enter existing Incident ID: "));
        item.setDescription(readText("Enter Description: "));
        item.setAssignedTo(readText("Enter Assigned To: "));
        item.setDueDate(readDate("Enter Due Date (yyyy-MM-dd): "));
        item.setStatus("Pending");

        service.addActionItem(item);

        System.out.println("Action item added successfully.");
    }

    // Update Incident Status
    private static void updateIncident() throws Exception {

        int incidentId = readInt("Enter existing Incident ID: ");
        String status = readText("Enter New Status (Mitigated/Resolved): ");

        service.updateIncidentStatus(incidentId, status);

        System.out.println("Incident status updated successfully.");
    }

    // Update Deployment Outcome
    private static void updateDeployment() throws Exception {

        int deploymentId = readInt("Enter existing Deployment ID: ");
        String outcome = readText("Enter New Outcome: ");

        service.updateDeploymentOutcome(deploymentId, outcome);

        System.out.println("Deployment outcome updated successfully.");
    }

    // Display Reports
    private static void showReport(int reportType) throws Exception {

        if (reportType == 1) {

            System.out.println("\n===== DEPLOYMENT REPORT =====");

            for (String row : service.getDeploymentReport()) {
                System.out.println(row);
            }

        } else if (reportType == 2) {

            System.out.println("\n===== ERROR BUDGET REPORT =====");

            for (String row : service.getErrorBudgetReport()) {
                System.out.println(row);
            }

        } else if (reportType == 3) {

            System.out.println("\n===== INCIDENT REPORT =====");

            for (String row : service.getIncidentReport()) {
                System.out.println(row);
            }

        } else if (reportType == 4) {

            System.out.println("\n===== RELIABILITY METRICS REPORT =====");

            for (String row : service.getReliabilityMetricsReport()) {
                System.out.println(row);
            }
        }
    }

    // Read Integer
    private static int readInt(String message) {

        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    // Read Double
    private static double readDouble(String message) {

        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(sc.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Read Text
    private static String readText(String message) {

        while (true) {
            System.out.print(message);

            String value = sc.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Input cannot be empty.");
        }
    }

    // Read Date
    private static LocalDate readDate(String message) {

        while (true) {
            try {
                System.out.print(message);
                return LocalDate.parse(sc.nextLine().trim());

            } catch (Exception e) {
                System.out.println("Enter date in yyyy-MM-dd format.");
            }
        }
    }
}

