package com.repairdesk.api.dto;

import com.repairdesk.api.entity.RepairStatus;
import jakarta.validation.constraints.NotNull;

public class RepairStatusUpdateRequest {

    @NotNull
    private RepairStatus status;

    public RepairStatusUpdateRequest() {
    }

    public RepairStatus getStatus() {
        return status;
    }

    public void setStatus(RepairStatus status) {
        this.status = status;
    }
}