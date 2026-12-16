package com.repairdesk.api.controller;

import com.repairdesk.api.dto.RepairStatusHistoryDTO;
import com.repairdesk.api.service.RepairTicketService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repair-tickets")
@CrossOrigin(origins = "http://localhost:4200")
public class RepairStatusHistoryController {

    private final RepairTicketService repairTicketService;

    public RepairStatusHistoryController(RepairTicketService repairTicketService) {
        this.repairTicketService = repairTicketService;
    }

    @GetMapping("/{ticketId}/history")
    public List<RepairStatusHistoryDTO> getRepairStatusHistory(
            @PathVariable Long ticketId) {
        return repairTicketService.getRepairStatusHistory(ticketId);
    }
}