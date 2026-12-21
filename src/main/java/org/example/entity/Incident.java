package org.example.entity;

import java.time.LocalDateTime;

public class Incident {

    private int incidentId;
    private int serviceId;
    private String severity;
    private String description;
    private String status;
    private LocalDateTime openedAt;
    private LocalDateTime resolvedAt;

    public Incident() {
    }

    public Incident(int incidentId, int serviceId, String severity,
                    String description, String status,
                    LocalDateTime openedAt, LocalDateTime resolvedAt) {
        this.incidentId = incidentId;
        this.serviceId = serviceId;
        this.severity = severity;
        this.description = description;
        this.status = status;
        this.openedAt = openedAt;
        this.resolvedAt = resolvedAt;
    }

    public int getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(int incidentId) {
        this.incidentId = incidentId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(LocalDateTime openedAt) {
        this.openedAt = openedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
