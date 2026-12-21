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