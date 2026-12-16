package com.repairdesk.api.dto;

import com.repairdesk.api.entity.RepairStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RepairStatusHistoryDTO {

    private Long id;
    private RepairStatus previousStatus;
    private RepairStatus newStatus;
    private LocalDateTime changedAt;
    private Long repairTicketId;
}