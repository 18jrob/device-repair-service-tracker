package com.repairdesk.api.controller;

import com.repairdesk.api.dto.RepairStatusHistoryDTO;
import com.repairdesk.api.service.RepairTicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repair-tickets")
public class RepairStatusHistoryController {

    private final RepairTicketService repairTicketService;

    public RepairStatusHistoryController(RepairTicketService repairTicketService) {
        this.repairTicketService = repairTicketService;
    }

    @GetMapping("/{ticketId}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'TECHNICIAN', 'RECEPTIONIST', 'DEMO')")
    public ResponseEntity<List<RepairStatusHistoryDTO>> getRepairStatusHistory(
            @PathVariable Long ticketId) {

        if (repairTicketService.getRepairTicketById(ticketId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                repairTicketService.getRepairStatusHistory(ticketId)
        );
    }
}