package com.repairdesk.api.dto;

public class DeviceDTO {

    private Long id;
    private String manufacturer;
    private String model;
    private String deviceType;
    private String serialNumber;
    private Long customerId;
    private boolean active;

    public DeviceDTO() {
    }

    public DeviceDTO(Long id, String manufacturer, String model,
                     String deviceType, String serialNumber, Long customerId,
                     boolean active) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.model = model;
        this.deviceType = deviceType;
        this.serialNumber = serialNumber;
        this.customerId = customerId;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}