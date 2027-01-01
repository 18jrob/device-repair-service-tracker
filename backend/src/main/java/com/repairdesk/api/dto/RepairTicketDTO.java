package com.repairdesk.api.dto;

import com.repairdesk.api.entity.RepairStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RepairTicketDTO {

    private Long id;
    private String problemDescription;
    private RepairStatus status;
    private BigDecimal estimatedCost;
    private LocalDateTime dateReceived;
    private LocalDateTime dateCompleted;
    private boolean active;
    private Long deviceId;
    private Long assignedTechnicianId;

    public RepairTicketDTO() {
    }

    public RepairTicketDTO(Long id, String problemDescription,
                           RepairStatus status, BigDecimal estimatedCost,
                           LocalDateTime dateReceived, LocalDateTime dateCompleted,
                           Long deviceId,  boolean active) {
        this.id = id;
        this.problemDescription = problemDescription;
        this.status = status;
        this.estimatedCost = estimatedCost;
        this.dateReceived = dateReceived;
        this.dateCompleted = dateCompleted;
        this.deviceId = deviceId;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public RepairStatus getStatus() {
        return status;
    }

    public void setStatus(RepairStatus status) {
        this.status = status;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public LocalDateTime getDateReceived() {
        return dateReceived;
    }

    public void setDateReceived(LocalDateTime dateReceived) {
        this.dateReceived = dateReceived;
    }

    public LocalDateTime getDateCompleted() {
        return dateCompleted;
    }

    public void setDateCompleted(LocalDateTime dateCompleted) {
        this.dateCompleted = dateCompleted;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getAssignedTechnicianId() {
        return assignedTechnicianId;
    }

    public void setAssignedTechnicianId(Long assignedTechnicianId) {
        this.assignedTechnicianId = assignedTechnicianId;
    }
}