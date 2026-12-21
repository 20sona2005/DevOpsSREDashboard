package org.example.entity;

import java.time.LocalDate;

public class ActionItem {

    private int actionItemId;
    private int incidentId;
    private String description;
    private String assignedTo;
    private LocalDate dueDate;
    private String status;

    public ActionItem() {
    }

    public ActionItem(int actionItemId, int incidentId, String description,
                      String assignedTo, LocalDate dueDate, String status) {
        this.actionItemId = actionItemId;
        this.incidentId = incidentId;
        this.description = description;
        this.assignedTo = assignedTo;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getActionItemId() {
        return actionItemId;
    }

    public void setActionItemId(int actionItemId) {
        this.actionItemId = actionItemId;
    }

    public int getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(int incidentId) {
        this.incidentId = incidentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

