package org.example.entity;

public class SLO {

    private int sloId;
    private int serviceId;
    private double targetPercentage;
    private int allowedDowntimeMinutes;
    private int downtimeUsedMinutes;

    public SLO() {
    }

    public SLO(int sloId, int serviceId, double targetPercentage,
               int allowedDowntimeMinutes, int downtimeUsedMinutes) {
        this.sloId = sloId;
        this.serviceId = serviceId;
        this.targetPercentage = targetPercentage;
        this.allowedDowntimeMinutes = allowedDowntimeMinutes;
        this.downtimeUsedMinutes = downtimeUsedMinutes;
    }

    public int getSloId() {
        return sloId;
    }

    public void setSloId(int sloId) {
        this.sloId = sloId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public double getTargetPercentage() {
        return targetPercentage;
    }

    public void setTargetPercentage(double targetPercentage) {
        this.targetPercentage = targetPercentage;
    }

    public int getAllowedDowntimeMinutes() {
        return allowedDowntimeMinutes;
    }

    public void setAllowedDowntimeMinutes(int allowedDowntimeMinutes) {
        this.allowedDowntimeMinutes = allowedDowntimeMinutes;
    }

    public int getDowntimeUsedMinutes() {
        return downtimeUsedMinutes;
    }

    public void setDowntimeUsedMinutes(int downtimeUsedMinutes) {
        this.downtimeUsedMinutes = downtimeUsedMinutes;
    }
}
