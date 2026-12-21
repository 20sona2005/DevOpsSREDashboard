-- ==========================================
-- DEVOPS RELEASE AND RELIABILITY DASHBOARD
-- DATABASE AND TABLE CREATION
-- ==========================================

CREATE DATABASE  DevOpsSRE;

USE DevOpsSRE;

-- 1. TEAM TABLE

CREATE TABLE Team (
    TeamID INT AUTO_INCREMENT PRIMARY KEY,
    TeamName VARCHAR(100) NOT NULL UNIQUE,
    LeadName VARCHAR(100) NOT NULL,
    CreatedAt DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. SERVICE TABLE

CREATE TABLE Service (
    ServiceID INT AUTO_INCREMENT PRIMARY KEY,
    TeamID INT NOT NULL,
    ServiceName VARCHAR(100) NOT NULL UNIQUE,
    Environment VARCHAR(30) NOT NULL,
    CreatedAt DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_service_team
    FOREIGN KEY (TeamID) REFERENCES Team(TeamID),

    CONSTRAINT chk_service_environment
    CHECK (Environment IN ('Development', 'Testing', 'Production'))
);

-- 3. SERVICE DEPENDENCY TABLE

CREATE TABLE ServiceDependency (
    ServiceID INT NOT NULL,
    DependsOnServiceID INT NOT NULL,

    PRIMARY KEY (ServiceID, DependsOnServiceID),

    CONSTRAINT fk_dependency_service
    FOREIGN KEY (ServiceID) REFERENCES Service(ServiceID),

    CONSTRAINT fk_dependency_target
    FOREIGN KEY (DependsOnServiceID) REFERENCES Service(ServiceID),

    CONSTRAINT chk_no_self_dependency
    CHECK (ServiceID <> DependsOnServiceID)
);

-- 4. DEPLOYMENT TABLE

CREATE TABLE Deployment (
    DeploymentID INT AUTO_INCREMENT PRIMARY KEY,
    ServiceID INT NOT NULL,
    Version VARCHAR(50) NOT NULL,
    Environment VARCHAR(30) NOT NULL,
    Outcome VARCHAR(30) NOT NULL,
    DeployedAt DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_deployment_service
    FOREIGN KEY (ServiceID) REFERENCES Service(ServiceID),

    CONSTRAINT chk_deployment_environment
    CHECK (Environment IN ('Development', 'Testing', 'Production')),

    CONSTRAINT chk_deployment_outcome
	CHECK (Outcome IN ('Pending', 'Success', 'Failed', 'Rolled Back'))
);

-- 5. INCIDENT TABLE

CREATE TABLE Incident (
    IncidentID INT AUTO_INCREMENT PRIMARY KEY,
    ServiceID INT NOT NULL,
    Severity VARCHAR(20) NOT NULL,
    Description VARCHAR(500) NOT NULL,
    Status VARCHAR(30) NOT NULL DEFAULT 'Open',
    OpenedAt DATETIME DEFAULT CURRENT_TIMESTAMP,
    ResolvedAt DATETIME NULL,

    CONSTRAINT fk_incident_service
    FOREIGN KEY (ServiceID) REFERENCES Service(ServiceID),

    CONSTRAINT chk_incident_severity
    CHECK (Severity IN ('Sev-1', 'Sev-2', 'Sev-3')),

    CONSTRAINT chk_incident_status
    CHECK (Status IN ('Open', 'Mitigated', 'Resolved'))
);

-- 6. SLO TABLE

CREATE TABLE SLO (
    SLOID INT AUTO_INCREMENT PRIMARY KEY,
    ServiceID INT NOT NULL UNIQUE,
    TargetPercentage DECIMAL(5,2) NOT NULL,
    AllowedDowntimeMinutes INT NOT NULL,
    DowntimeUsedMinutes INT NOT NULL DEFAULT 0,

    CONSTRAINT fk_slo_service
    FOREIGN KEY (ServiceID) REFERENCES Service(ServiceID),

    CONSTRAINT chk_slo_target
    CHECK (TargetPercentage > 0 AND TargetPercentage <= 100),

    CONSTRAINT chk_allowed_downtime
    CHECK (AllowedDowntimeMinutes >= 0),

    CONSTRAINT chk_used_downtime
    CHECK (DowntimeUsedMinutes >= 0)
);

-- 7. ACTION ITEM TABLE

CREATE TABLE ActionItem (
    ActionItemID INT AUTO_INCREMENT PRIMARY KEY,
    IncidentID INT NOT NULL,
    Description VARCHAR(500) NOT NULL,
    AssignedTo VARCHAR(100) NOT NULL,
    DueDate DATE NOT NULL,
    Status VARCHAR(30) NOT NULL DEFAULT 'Pending',

    CONSTRAINT fk_action_incident
    FOREIGN KEY (IncidentID) REFERENCES Incident(IncidentID),

    CONSTRAINT chk_action_status
    CHECK (Status IN ('Pending', 'In Progress', 'Completed'))
);

SHOW TABLES;

INSERT INTO Team (TeamName, LeadName)
VALUES
('Backend Team', 'Arun'),
('Frontend Team', 'Priya'),
('DevOps Team', 'Rahul'),
('Database Team', 'Sneha'),
('Testing Team', 'Kiran');

INSERT INTO Service (TeamID, ServiceName, Environment)
VALUES
(1, 'User Service', 'Production'),
(2, 'Frontend Service', 'Production'),
(3, 'Payment Service', 'Production'),
(4, 'Database Service', 'Production'),
(5, 'Testing Service', 'Testing');

INSERT INTO ServiceDependency (ServiceID, DependsOnServiceID)
VALUES
(1, 4),
(2, 1),
(3, 4),
(3, 1),
(5, 1);

INSERT INTO Deployment (ServiceID, Version, Environment, Outcome, DeployedAt)
VALUES
(1, 'v1.0', 'Production', 'Success', '2026-12-01 09:00:00'),
(1, 'v1.1', 'Production', 'Failed', '2026-12-05 10:00:00'),
(1, 'v1.2', 'Production', 'Success', '2026-12-10 11:00:00'),

(2, 'v1.0', 'Production', 'Success', '2026-12-02 09:00:00'),
(2, 'v1.1', 'Production', 'Success', '2026-12-06 10:00:00'),
(2, 'v1.2', 'Production', 'Rolled Back', '2026-12-11 11:00:00'),

(3, 'v1.0', 'Production', 'Failed', '2026-12-03 09:00:00'),
(3, 'v1.1', 'Production', 'Success', '2026-12-07 10:00:00'),
(3, 'v1.2', 'Production', 'Success', '2026-12-12 11:00:00'),

(4, 'v1.0', 'Production', 'Success', '2026-12-04 09:00:00'),
(4, 'v1.1', 'Production', 'Success', '2026-12-08 10:00:00'),
(4, 'v1.2', 'Production', 'Failed', '2026-12-13 11:00:00'),

(5, 'v1.0', 'Testing', 'Success', '2026-12-05 09:00:00'),
(5, 'v1.1', 'Testing', 'Success', '2026-12-09 10:00:00'),
(5, 'v1.2', 'Testing', 'Success', '2026-12-14 11:00:00');

INSERT INTO Incident
(ServiceID, Severity, Description, Status, OpenedAt, ResolvedAt)
VALUES
(1, 'Sev-1', 'User login service unavailable', 'Open', '2026-12-15 09:00:00', NULL),
(2, 'Sev-2', 'Frontend page loading slowly', 'Mitigated', '2026-12-12 10:00:00', NULL),
(3, 'Sev-1', 'Payment processing failure', 'Resolved', '2026-12-10 11:00:00', '2026-12-11 12:00:00'),
(4, 'Sev-3', 'Database query delay', 'Resolved', '2026-12-08 09:00:00', '2026-12-08 15:00:00'),
(5, 'Sev-2', 'Testing service error', 'Open', '2026-12-16 10:00:00', NULL);

INSERT INTO SLO
(ServiceID, TargetPercentage, AllowedDowntimeMinutes, DowntimeUsedMinutes)
VALUES
(1, 99.90, 100, 30),
(2, 99.95, 80, 20),
(3, 99.90, 60, 60),
(4, 99.99, 50, 15),
(5, 99.50, 120, 40);

INSERT INTO ActionItem
(IncidentID, Description, AssignedTo, DueDate, Status)
VALUES
(1, 'Investigate login failure', 'Arun', '2026-12-20', 'Pending'),
(2, 'Optimize frontend loading', 'Priya', '2026-12-22', 'In Progress'),
(3, 'Fix payment processing issue', 'Rahul', '2026-12-15', 'Completed'),
(4, 'Optimize database query', 'Sneha', '2026-12-12', 'Completed'),
(5, 'Investigate testing service error', 'Kiran', '2026-12-21', 'Pending');

SELECT * FROM Team;
SELECT * FROM Service;
SELECT * FROM ServiceDependency;
SELECT * FROM Deployment;
SELECT * FROM Incident;
SELECT * FROM SLO;
SELECT * FROM ActionItem;

SELECT
    t.TeamName,
    COUNT(d.DeploymentID) AS TotalDeployments,
    SUM(CASE WHEN d.Outcome = 'Failed' THEN 1 ELSE 0 END) AS FailedDeployments,
    ROUND(
        SUM(CASE WHEN d.Outcome = 'Failed' THEN 1 ELSE 0 END)
        * 100.0 / COUNT(d.DeploymentID), 2
    ) AS FailureRatePercentage
FROM Team t
JOIN Service s ON t.TeamID = s.TeamID
LEFT JOIN Deployment d ON s.ServiceID = d.ServiceID
GROUP BY t.TeamID, t.TeamName;

SELECT
    s.ServiceName,
    slo.AllowedDowntimeMinutes,
    slo.DowntimeUsedMinutes,
    (slo.AllowedDowntimeMinutes - slo.DowntimeUsedMinutes)
        AS RemainingErrorBudget
FROM Service s
JOIN SLO slo ON s.ServiceID = slo.ServiceID;

SELECT
    s.ServiceName,
    COUNT(i.IncidentID) AS TotalIncidents
FROM Service s
LEFT JOIN Incident i ON s.ServiceID = i.ServiceID
GROUP BY s.ServiceID, s.ServiceName;

CREATE VIEW ServiceErrorBudgetView AS
SELECT
    s.ServiceID,
    s.ServiceName,
    slo.AllowedDowntimeMinutes,
    slo.DowntimeUsedMinutes,
    (slo.AllowedDowntimeMinutes - slo.DowntimeUsedMinutes)
        AS RemainingErrorBudget
FROM Service s
JOIN SLO slo ON s.ServiceID = slo.ServiceID;

SELECT * FROM ServiceErrorBudgetView;


START TRANSACTION;

INSERT INTO Incident
(ServiceID, Severity, Description, Status)
VALUES
(1, 'Sev-2', 'New login performance issue', 'Open');

SET @newIncidentID = LAST_INSERT_ID();

INSERT INTO ActionItem
(IncidentID, Description, AssignedTo, DueDate, Status)
VALUES
(@newIncidentID, 'Investigate login performance', 'Arun', '2026-12-25', 'Pending');

COMMIT;

SELECT * FROM Incident
WHERE Description = 'New login performance issue';

SELECT * FROM ActionItem
WHERE Description = 'Investigate login performance';

START TRANSACTION;

INSERT INTO Incident
(ServiceID, Severity, Description, Status)
VALUES
(2, 'Sev-3', 'Rollback test incident', 'Open');

SET @rollbackIncidentID = LAST_INSERT_ID();

INSERT INTO ActionItem
(IncidentID, Description, AssignedTo, DueDate, Status)
VALUES
(@rollbackIncidentID, 'Rollback test action', 'Priya', '2026-12-25', 'Pending');

ROLLBACK;

SELECT * FROM Incident
WHERE Description = 'Rollback test incident';

SELECT * FROM ActionItem
WHERE Description = 'Rollback test action';


SELECT DeploymentID, ServiceID, Version, Outcome
FROM Deployment
ORDER BY DeploymentID DESC
LIMIT 5;