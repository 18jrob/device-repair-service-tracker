package com.repairdesk.api.mapper;

import com.repairdesk.api.dto.RepairTicketDTO;
import com.repairdesk.api.entity.RepairTicket;
import org.springframework.stereotype.Component;

@Component
public class RepairTicketMapper {

    public RepairTicketDTO toDTO(RepairTicket repairTicket) {
        RepairTicketDTO dto = new RepairTicketDTO(
                repairTicket.getId(),
                repairTicket.getProblemDescription(),
                repairTicket.getStatus(),
                repairTicket.getEstimatedCost(),
                repairTicket.getDateReceived(),
                repairTicket.getDateCompleted(),
                repairTicket.getDevice().getId(),
                repairTicket.isActive()
        );

        if (repairTicket.getAssignedTechnician() != null) {
            dto.setAssignedTechnicianId(
                    repairTicket.getAssignedTechnician().getId()
            );
        }

        return dto;
    }

    public RepairTicket toEntity(RepairTicketDTO repairTicketDTO) {
        RepairTicket repairTicket = new RepairTicket();

        repairTicket.setId(repairTicketDTO.getId());
        repairTicket.setProblemDescription(repairTicketDTO.getProblemDescription());
        repairTicket.setStatus(repairTicketDTO.getStatus());
        repairTicket.setEstimatedCost(repairTicketDTO.getEstimatedCost());
        repairTicket.setDateReceived(repairTicketDTO.getDateReceived());
        repairTicket.setDateCompleted(repairTicketDTO.getDateCompleted());
        repairTicket.setActive(repairTicketDTO.isActive());

        return repairTicket;
    }
}