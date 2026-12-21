package org.example.entity;

import java.time.LocalDateTime;

public class Service {

    private int serviceId;
    private int teamId;
    private String serviceName;
    private String environment;
    private LocalDateTime createdAt;

    public Service() {
    }

    public Service(int serviceId, int teamId, String serviceName,
                   String environment, LocalDateTime createdAt) {
        this.serviceId = serviceId;
        this.teamId = teamId;
        this.serviceName = serviceName;
        this.environment = environment;
        this.createdAt = createdAt;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getTeamId() {
        return teamId;
    }

    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
