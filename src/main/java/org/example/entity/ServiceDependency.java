package org.example.entity;

public class ServiceDependency {

    private int serviceId;
    private int dependsOnServiceId;

    public ServiceDependency() {
    }

    public ServiceDependency(int serviceId, int dependsOnServiceId) {
        this.serviceId = serviceId;
        this.dependsOnServiceId = dependsOnServiceId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getDependsOnServiceId() {
        return dependsOnServiceId;
    }

    public void setDependsOnServiceId(int dependsOnServiceId) {
        this.dependsOnServiceId = dependsOnServiceId;
    }
}
