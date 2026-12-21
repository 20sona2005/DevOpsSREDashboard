package org.example.entity;

import java.time.LocalDateTime;

public class Deployment {

    private int deploymentId;
    private int serviceId;
    private String version;
    private String environment;
    private String outcome;
    private LocalDateTime deployedAt;

    public Deployment() {
    }

    public Deployment(int deploymentId, int serviceId, String version,
                      String environment, String outcome, LocalDateTime deployedAt) {
        this.deploymentId = deploymentId;
        this.serviceId = serviceId;
        this.version = version;
        this.environment = environment;
        this.outcome = outcome;
        this.deployedAt = deployedAt;
    }

    public int getDeploymentId() {
        return deploymentId;
    }

    public void setDeploymentId(int deploymentId) {
        this.deploymentId = deploymentId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public LocalDateTime getDeployedAt() {
        return deployedAt;
    }

    public void setDeployedAt(LocalDateTime deployedAt) {
        this.deployedAt = deployedAt;
    }
}
