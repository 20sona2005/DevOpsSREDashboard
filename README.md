# DevOps Release and Reliability (SRE) Dashboard

## 1. Project Overview

The DevOps Release and Reliability Dashboard is a console-based Java application used to manage software deployments, incidents, service dependencies, and Service Level Objectives (SLOs).

It helps teams monitor deployment failures, track incidents, and calculate the remaining error budget for services.

## 2. Technologies Used

- Java 26
- MySQL
- JDBC
- Maven
- JUnit 5
- IntelliJ IDEA

## 3. Project Structure

```text
DevOpsSREDashboard
│
├── src/main/java/org/example
│   ├── entity
│   ├── dao
│   ├── exception
│   ├── util
│   └── main
│
├── src/main/resources
│   └── db.properties
│
├── src/test/java
│   └── org.example
│       └── DevOpsServiceImplTest.java
│
├── pom.xml
└── README.md
```

## 4. Database Details

Database Name: DevOpsSRE

The project contains seven tables:

1. Team
2. Service
3. ServiceDependency
4. Deployment
5. Incident
6. SLO
7. ActionItem

The database uses primary keys and foreign keys to maintain relationships between tables.

## 5. Main Features

- Add teams and services.
- Manage service dependencies.
- Record software deployments.
- Create and manage incidents.
- Manage Service Level Objectives.
- Create incident action items.
- Update incident status.
- Generate deployment reports.
- Calculate remaining error budgets.
- Generate incident reports.

## 6. Business Rules

- A service cannot depend on itself.
- Production deployments are blocked when the error budget is exhausted.
- Sev-1 incidents require a follow-up action item within five days.
- A completed deployment outcome cannot be changed.
- Incidents follow the Open → Mitigated → Resolved lifecycle.

## 7. Reports

**R1 – Deployment Report:** Displays deployment count and failure rate for each team.

**R2 – Error Budget Report:** Displays allowed, used, and remaining error budget for each service.

**R3 – Incident Report:** Displays the number of incidents for each service.

## 8. Testing

JUnit 5 is used to test business rules, incident lifecycle, error budget calculations, exception handling, and reports.

Current test result: 16 tests passed successfully.

## 9. How to Run the Project

1. Install Java and IntelliJ IDEA.
2. Install MySQL and start the MySQL server.
3. Create the `DevOpsSRE` database.
4. Execute the database creation and sample data SQL scripts.
5. Update the database username and password in `db.properties`.
6. Open the project in IntelliJ IDEA.
7. Allow Maven to download the required dependencies.
8. Run `MainModule.java`.
9. Use the console menu to access the application features.

## 10. Conclusion

The project demonstrates Java programming, object-oriented concepts, JDBC connectivity, MySQL database operations, exception handling, business rule validation, and JUnit testing.

It provides a simple dashboard for managing software releases and monitoring service reliability.