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