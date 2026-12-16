package com.repairdesk.api.mapper;

import com.repairdesk.api.dto.RepairStatusHistoryDTO;
import com.repairdesk.api.entity.RepairStatusHistory;
import org.springframework.stereotype.Component;

@Component
public class RepairStatusHistoryMapper {

    public RepairStatusHistoryDTO toDTO(RepairStatusHistory history) {
        RepairStatusHistoryDTO dto = new RepairStatusHistoryDTO();

        dto.setId(history.getId());
        dto.setPreviousStatus(history.getPreviousStatus());
        dto.setNewStatus(history.getNewStatus());
        dto.setChangedAt(history.getChangedAt());
        dto.setRepairTicketId(history.getRepairTicket().getId());

        return dto;
    }
}