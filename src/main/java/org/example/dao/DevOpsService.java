package org.example.dao;

import org.example.entity.*;

import java.util.List;

public interface DevOpsService {

    void addTeam(Team team) throws Exception;

    void addService(Service service) throws Exception;

    void addServiceDependency(ServiceDependency dependency) throws Exception;

    void addDeployment(Deployment deployment) throws Exception;

    void addIncident(Incident incident) throws Exception;

    void addSLO(SLO slo) throws Exception;

    void addActionItem(ActionItem actionItem) throws Exception;

    void updateIncidentStatus(int incidentId, String status) throws Exception;

    void updateDeploymentOutcome(int deploymentId, String outcome) throws Exception;

    List<String> getDeploymentReport() throws Exception;

    List<String> getErrorBudgetReport() throws Exception;

    List<String> getIncidentReport() throws Exception;

    List<String> getReliabilityMetricsReport() throws Exception;
}

