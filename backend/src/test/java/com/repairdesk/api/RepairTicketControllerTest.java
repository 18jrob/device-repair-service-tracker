package com.repairdesk.api;

import com.repairdesk.api.controller.RepairTicketController;
import com.repairdesk.api.dto.RepairTicketDTO;
import com.repairdesk.api.service.RepairTicketService;
import com.repairdesk.api.entity.RepairStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RepairTicketControllerTest {

    @Mock
    private RepairTicketService repairTicketService;

    @InjectMocks
    private RepairTicketController repairTicketController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(repairTicketController)
                .build();
    }

    @Test
    void getAllRepairTickets_shouldReturnRepairTicketList() throws Exception {
        RepairTicketDTO ticket1 = new RepairTicketDTO();
        ticket1.setId(1L);
        ticket1.setProblemDescription("Cracked screen");
        ticket1.setStatus(RepairStatus.RECEIVED);

        RepairTicketDTO ticket2 = new RepairTicketDTO();
        ticket2.setId(2L);
        ticket2.setProblemDescription("Battery replacement");
        ticket2.setStatus(RepairStatus.DIAGNOSING);

        when(repairTicketService.getAllRepairTickets())
                .thenReturn(List.of(ticket1, ticket2));

        mockMvc.perform(get("/api/repair-tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].problemDescription").value("Cracked screen"))
                .andExpect(jsonPath("$[0].status").value("RECEIVED"))
                .andExpect(jsonPath("$[1].problemDescription").value("Battery replacement"))
                .andExpect(jsonPath("$[1].status").value("DIAGNOSING"));

        verify(repairTicketService).getAllRepairTickets();
    }

    @Test
    void getRepairTicketById_shouldReturnTicketWhenFound() throws Exception {
        RepairTicketDTO ticket = new RepairTicketDTO();
        ticket.setId(1L);
        ticket.setProblemDescription("Cracked screen");
        ticket.setStatus(RepairStatus.RECEIVED);
        ticket.setDeviceId(1L);
        ticket.setActive(true);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(ticket));

        mockMvc.perform(get("/api/repair-tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.problemDescription").value("Cracked screen"))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.deviceId").value(1));

        verify(repairTicketService).getRepairTicketById(1L);
    }

    @Test
    void getRepairTicketById_shouldReturnNotFoundWhenMissing() throws Exception {
        when(repairTicketService.getRepairTicketById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/repair-tickets/999"))
                .andExpect(status().isNotFound());

        verify(repairTicketService).getRepairTicketById(999L);
    }

    @Test
    void createRepairTicket_shouldReturnCreatedTicket() throws Exception {
        RepairTicketDTO savedTicket = new RepairTicketDTO();
        savedTicket.setId(1L);
        savedTicket.setProblemDescription("Cracked screen");
        savedTicket.setStatus(RepairStatus.RECEIVED);
        savedTicket.setEstimatedCost(new java.math.BigDecimal("149.99"));
        savedTicket.setDeviceId(1L);
        savedTicket.setActive(true);

        when(repairTicketService.saveRepairTicket(any(RepairTicketDTO.class)))
                .thenReturn(savedTicket);

        mockMvc.perform(post("/api/repair-tickets")
                        .contentType("application/json")
                        .content("""
                            {
                                "problemDescription": "Cracked screen",
                                "status": "RECEIVED",
                                "estimatedCost": 149.99,
                                "deviceId": 1,
                                "active": true
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.problemDescription").value("Cracked screen"))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.estimatedCost").value(149.99))
                .andExpect(jsonPath("$.deviceId").value(1));

        verify(repairTicketService).saveRepairTicket(any(RepairTicketDTO.class));
    }

    @Test
    void updateRepairTicket_shouldReturnUpdatedTicketWhenFound() throws Exception {
        RepairTicketDTO existingTicket = new RepairTicketDTO();

        RepairTicketDTO updatedTicket = new RepairTicketDTO();
        updatedTicket.setId(1L);
        updatedTicket.setProblemDescription("Screen replacement");
        updatedTicket.setStatus(RepairStatus.DIAGNOSING);
        updatedTicket.setEstimatedCost(new java.math.BigDecimal("199.99"));
        updatedTicket.setDeviceId(1L);
        updatedTicket.setActive(true);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(existingTicket));

        when(repairTicketService.saveRepairTicket(any(RepairTicketDTO.class)))
                .thenReturn(updatedTicket);

        mockMvc.perform(put("/api/repair-tickets/1")
                        .contentType("application/json")
                        .content("""
                            {
                                "problemDescription": "Screen replacement",
                                "status": "DIAGNOSING",
                                "estimatedCost": 199.99,
                                "deviceId": 1,
                                "active": true
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.problemDescription").value("Screen replacement"))
                .andExpect(jsonPath("$.status").value("DIAGNOSING"))
                .andExpect(jsonPath("$.estimatedCost").value(199.99));

        verify(repairTicketService).getRepairTicketById(1L);
        verify(repairTicketService).saveRepairTicket(any(RepairTicketDTO.class));
    }

    @Test
    void updateRepairTicket_shouldReturnNotFoundWhenMissing() throws Exception {
        when(repairTicketService.getRepairTicketById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/repair-tickets/999")
                        .contentType("application/json")
                        .content("""
                            {
                                "problemDescription": "Screen replacement",
                                "status": "DIAGNOSING",
                                "estimatedCost": 199.99,
                                "deviceId": 1,
                                "active": true
                            }
                            """))
                .andExpect(status().isNotFound());

        verify(repairTicketService).getRepairTicketById(999L);
        verify(repairTicketService, never())
                .saveRepairTicket(any(RepairTicketDTO.class));
    }

    @Test
    void archiveRepairTicket_shouldReturnNoContent() throws Exception {
        RepairTicketDTO ticket = new RepairTicketDTO();
        ticket.setId(1L);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(ticket));

        mockMvc.perform(put("/api/repair-tickets/1/archive"))
                .andExpect(status().isNoContent());

        verify(repairTicketService).getRepairTicketById(1L);
        verify(repairTicketService).archiveRepairTicket(1L);
    }

    @Test
    void archiveRepairTicket_shouldReturnNotFoundWhenMissing() throws Exception {
        when(repairTicketService.getRepairTicketById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/repair-tickets/999/archive"))
                .andExpect(status().isNotFound());

        verify(repairTicketService).getRepairTicketById(999L);
        verify(repairTicketService, never()).archiveRepairTicket(999L);
    }

    @Test
    void restoreRepairTicket_shouldReturnNoContent() throws Exception {
        RepairTicketDTO ticket = new RepairTicketDTO();
        ticket.setId(1L);

        when(repairTicketService.getRepairTicketById(1L))
                .thenReturn(Optional.of(ticket));

        mockMvc.perform(put("/api/repair-tickets/1/restore"))
                .andExpect(status().isNoContent());

        verify(repairTicketService).getRepairTicketById(1L);
        verify(repairTicketService).restoreRepairTicket(1L);
    }

    @Test
    void restoreRepairTicket_shouldReturnNotFoundWhenMissing() throws Exception {
        when(repairTicketService.getRepairTicketById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/repair-tickets/999/restore"))
                .andExpect(status().isNotFound());

        verify(repairTicketService).getRepairTicketById(999L);
        verify(repairTicketService, never()).restoreRepairTicket(999L);
    }
}