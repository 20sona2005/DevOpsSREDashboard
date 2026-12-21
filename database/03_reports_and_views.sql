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