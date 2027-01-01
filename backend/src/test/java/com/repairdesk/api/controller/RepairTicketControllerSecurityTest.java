package com.repairdesk.api.controller;

import static org.mockito.Mockito.never;
import java.util.Optional;
import com.repairdesk.api.service.RepairTicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.repairdesk.api.dto.RepairTicketDTO;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.repairdesk.api.entity.RepairStatus;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class RepairTicketControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RepairTicketService repairTicketService;

    @Test
    void technicianCanViewRepairTickets() throws Exception {
        mockMvc.perform(get("/api/repair-tickets")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isOk());
    }

    @Test
    void technicianCannotCreateRepairTickets() throws Exception {
        mockMvc.perform(post("/api/repair-tickets")
                        .with(user("technician").roles("TECHNICIAN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "problemDescription": "Screen replacement",
                                    "status": "RECEIVED",
                                    "estimatedCost": 149.99,
                                    "dateReceived": "2026-12-31T10:00:00",
                                    "active": true,
                                    "deviceId": 1
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanCreateRepairTickets() throws Exception {
        mockMvc.perform(post("/api/repair-tickets")
                        .with(user("manager").roles("MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "problemDescription": "Screen replacement",
                                    "status": "RECEIVED",
                                    "estimatedCost": 149.99,
                                    "dateReceived": "2026-12-31T10:00:00",
                                    "active": true,
                                    "deviceId": 1
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void technicianCannotArchiveRepairTickets() throws Exception {
        mockMvc.perform(put("/api/repair-tickets/1/archive")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanArchiveRepairTickets() throws Exception {

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(
                        new RepairTicketDTO(
                                1L, null, null, null, null, null, null, true
                        )
                ));

        mockMvc.perform(put("/api/repair-tickets/1/archive")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isNoContent());

        verify(repairTicketService).archiveRepairTicket(1L);
    }

    @Test
    void technicianCannotRestoreRepairTickets() throws Exception {
        mockMvc.perform(put("/api/repair-tickets/1/restore")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanRestoreRepairTickets() throws Exception {

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(
                        new RepairTicketDTO(
                                1L, null, null, null, null, null, null, true
                        )
                ));

        mockMvc.perform(put("/api/repair-tickets/1/restore")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isNoContent());

        verify(repairTicketService).restoreRepairTicket(1L);
    }

    @Test
    void technicianCanUpdateRepairTicketStatus() throws Exception {

        RepairTicketDTO ticket = new RepairTicketDTO();
        ticket.setId(1L);

        RepairTicketDTO updatedTicket = new RepairTicketDTO();
        updatedTicket.setId(1L);
        updatedTicket.setStatus(RepairStatus.READY_FOR_PICKUP);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(ticket));

        when(repairTicketService.updateRepairTicketStatus(
                1L, RepairStatus.READY_FOR_PICKUP))
                .thenReturn(updatedTicket);

        mockMvc.perform(put("/api/repair-tickets/1/status")
                        .with(user("technician").roles("TECHNICIAN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "status": "READY_FOR_PICKUP"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY_FOR_PICKUP"));

        verify(repairTicketService)
                .updateRepairTicketStatus(1L, RepairStatus.READY_FOR_PICKUP);
    }

    @Test
    void receptionistCannotUpdateRepairTicketStatus() throws Exception {

        mockMvc.perform(put("/api/repair-tickets/1/status")
                        .with(user("receptionist").roles("RECEPTIONIST"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "status": "READY_FOR_PICKUP"
                            }
                            """))
                .andExpect(status().isForbidden());

        verify(repairTicketService, never())
                .updateRepairTicketStatus(anyLong(), any());
    }

    @Test
    void managerCanUpdateRepairTicketStatus() throws Exception {

        RepairTicketDTO ticket = new RepairTicketDTO();
        ticket.setId(1L);

        RepairTicketDTO updatedTicket = new RepairTicketDTO();
        updatedTicket.setId(1L);
        updatedTicket.setStatus(RepairStatus.READY_FOR_PICKUP);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(ticket));

        when(repairTicketService.updateRepairTicketStatus(
                1L, RepairStatus.READY_FOR_PICKUP))
                .thenReturn(updatedTicket);

        mockMvc.perform(put("/api/repair-tickets/1/status")
                        .with(user("manager").roles("MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "status": "READY_FOR_PICKUP"
                            }
                            """))
                .andExpect(status().isOk());

        verify(repairTicketService)
                .updateRepairTicketStatus(1L, RepairStatus.READY_FOR_PICKUP);
    }

    @Test
    void adminCanUpdateRepairTicketStatus() throws Exception {

        RepairTicketDTO ticket = new RepairTicketDTO();
        ticket.setId(1L);

        RepairTicketDTO updatedTicket = new RepairTicketDTO();
        updatedTicket.setId(1L);
        updatedTicket.setStatus(RepairStatus.READY_FOR_PICKUP);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(ticket));

        when(repairTicketService.updateRepairTicketStatus(
                1L, RepairStatus.READY_FOR_PICKUP))
                .thenReturn(updatedTicket);

        mockMvc.perform(put("/api/repair-tickets/1/status")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "status": "READY_FOR_PICKUP"
                            }
                            """))
                .andExpect(status().isOk());

        verify(repairTicketService)
                .updateRepairTicketStatus(1L, RepairStatus.READY_FOR_PICKUP);
    }
}