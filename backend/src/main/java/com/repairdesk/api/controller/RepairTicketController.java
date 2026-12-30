package com.repairdesk.api.controller;

import com.repairdesk.api.dto.RepairTicketDTO;
import com.repairdesk.api.service.RepairTicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repair-tickets")
@CrossOrigin(origins = "http://localhost:4200")
public class RepairTicketController {

    private final RepairTicketService repairTicketService;

    public RepairTicketController(RepairTicketService repairTicketService) {
        this.repairTicketService = repairTicketService;
    }

    @GetMapping
    public List<RepairTicketDTO> getAllRepairTickets() {
        return repairTicketService.getAllRepairTickets();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepairTicketDTO> getRepairTicketById(@PathVariable Long id) {
        return repairTicketService.getRepairTicketById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public RepairTicketDTO createRepairTicket(@RequestBody RepairTicketDTO repairTicketDTO) {
        return repairTicketService.saveRepairTicket(repairTicketDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepairTicketDTO> updateRepairTicket(
            @PathVariable Long id,
            @RequestBody RepairTicketDTO repairTicketDTO) {

        return repairTicketService.getRepairTicketById(id)
                .map(existingTicket -> {
                    repairTicketDTO.setId(id);
                    return ResponseEntity.ok(
                            repairTicketService.saveRepairTicket(repairTicketDTO)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/archive")
    public ResponseEntity<Void> archiveRepairTicket(@PathVariable Long id) {
        if (repairTicketService.getRepairTicketById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        repairTicketService.archiveRepairTicket(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<Void> restoreRepairTicket(@PathVariable Long id) {
        if (repairTicketService.getRepairTicketById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        repairTicketService.restoreRepairTicket(id);
        return ResponseEntity.noContent().build();
    }
}