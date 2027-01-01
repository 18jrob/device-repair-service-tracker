package com.repairdesk.api;


import com.repairdesk.api.dto.RepairStatusHistoryDTO;
import com.repairdesk.api.dto.RepairTicketDTO;
import com.repairdesk.api.entity.Device;
import com.repairdesk.api.entity.RepairStatus;
import com.repairdesk.api.entity.RepairStatusHistory;
import com.repairdesk.api.entity.RepairTicket;
import com.repairdesk.api.mapper.RepairStatusHistoryMapper;
import com.repairdesk.api.mapper.RepairTicketMapper;
import com.repairdesk.api.repository.DeviceRepository;
import com.repairdesk.api.repository.RepairStatusHistoryRepository;
import com.repairdesk.api.repository.RepairTicketRepository;
import com.repairdesk.api.service.RepairTicketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.repairdesk.api.repository.UserRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.repairdesk.api.entity.User;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepairTicketServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RepairTicketRepository repairTicketRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private RepairTicketMapper repairTicketMapper;

    @Mock
    private RepairStatusHistoryRepository repairStatusHistoryRepository;

    @Mock
    private RepairStatusHistoryMapper repairStatusHistoryMapper;

    @InjectMocks
    private RepairTicketService repairTicketService;

    private void authenticateAs(String email, String role) {
        var authentication = new UsernamePasswordAuthenticationToken(
                email,
                "password",
                List.of(() -> "ROLE_" + role)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @org.junit.jupiter.api.AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void saveRepairTicket_shouldRejectInvalidStatusTransition() {

        // Arrange: Create an existing ticket currently in RECEIVED status
        RepairTicket existingTicket = new RepairTicket();
        existingTicket.setStatus(RepairStatus.RECEIVED);

        Device device = mock(Device.class);

        when(deviceRepository.findByIdAndActiveTrue(10L))
                .thenReturn(Optional.of(device));

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        // Request an invalid transition: RECEIVED -> COMPLETED
        RepairTicketDTO ticketDTO = new RepairTicketDTO();
        ticketDTO.setId(1L);
        ticketDTO.setDeviceId(10L);
        ticketDTO.setStatus(RepairStatus.COMPLETED);

        // Act & Assert: The service should reject this transition
        assertThrows(
                IllegalArgumentException.class,
                () -> repairTicketService.saveRepairTicket(ticketDTO)
        );

        // Verify nothing was saved
        verify(repairTicketRepository, never()).save(any(RepairTicket.class));
        verify(repairStatusHistoryRepository, never())
                .save(any(RepairStatusHistory.class));
    }

    @Test
    void saveRepairTicket_shouldAllowValidStatusTransition() {

        // Arrange: Existing ticket starts in RECEIVED status
        RepairTicket existingTicket = new RepairTicket();
        existingTicket.setStatus(RepairStatus.RECEIVED);

        Device device = mock(Device.class);

        when(deviceRepository.findByIdAndActiveTrue(10L))
                .thenReturn(Optional.of(device));

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        RepairTicketDTO ticketDTO = new RepairTicketDTO();
        ticketDTO.setId(1L);
        ticketDTO.setDeviceId(10L);
        ticketDTO.setStatus(RepairStatus.DIAGNOSING);

        when(repairTicketRepository.save(any(RepairTicket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(repairTicketMapper.toDTO(any(RepairTicket.class)))
                .thenReturn(ticketDTO);

        // Act
        RepairTicketDTO result = repairTicketService.saveRepairTicket(ticketDTO);
        assertEquals(RepairStatus.DIAGNOSING, result.getStatus());

        // Assert
        verify(repairTicketRepository).save(existingTicket);

        verify(repairStatusHistoryRepository).save(
                argThat(history ->
                        history.getPreviousStatus() == RepairStatus.RECEIVED
                                && history.getNewStatus() == RepairStatus.DIAGNOSING
                )
        );
    }

    @Test
    void archiveRepairTicket_shouldMarkTicketInactive() {

        // Arrange: Create an active repair ticket
        RepairTicket existingTicket = new RepairTicket();
        existingTicket.setActive(true);

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        when(repairTicketRepository.save(any(RepairTicket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        repairTicketService.archiveRepairTicket(1L);

        // Assert
        assertFalse(existingTicket.isActive());

        verify(repairTicketRepository).save(existingTicket);
    }

    @Test
    void restoreRepairTicket_shouldMarkTicketActive() {

        // Arrange: Create an archived repair ticket
        RepairTicket existingTicket = new RepairTicket();
        existingTicket.setActive(false);

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        when(repairTicketRepository.save(any(RepairTicket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        repairTicketService.restoreRepairTicket(1L);

        // Assert
        assertTrue(existingTicket.isActive());

        verify(repairTicketRepository).save(existingTicket);
    }

    @Test
    void getRepairTicketById_shouldReturnTicketWhenFound() {

        authenticateAs("manager@repairdesk.com", "MANAGER");

        // Arrange
        RepairTicket existingTicket = new RepairTicket();
        existingTicket.setStatus(RepairStatus.RECEIVED);

        RepairTicketDTO expectedDTO = new RepairTicketDTO();
        expectedDTO.setId(1L);
        expectedDTO.setStatus(RepairStatus.RECEIVED);

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(existingTicket));

        when(repairTicketMapper.toDTO(existingTicket))
                .thenReturn(expectedDTO);

        // Act
        Optional<RepairTicketDTO> result =
                repairTicketService.getRepairTicketById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());

        verify(repairTicketRepository).findById(1L);
        verify(repairTicketMapper).toDTO(existingTicket);
    }

    @Test
    void getRepairTicketById_shouldReturnEmptyWhenNotFound() {

        authenticateAs("manager@repairdesk.com", "MANAGER");

        // Arrange
        when(repairTicketRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act
        Optional<RepairTicketDTO> result =
                repairTicketService.getRepairTicketById(999L);

        // Assert
        assertFalse(result.isPresent());

        verify(repairTicketRepository).findById(999L);
        verify(repairTicketMapper, never()).toDTO(any(RepairTicket.class));
    }

    @Test
    void getAllRepairTickets_shouldReturnAllTickets() {

        authenticateAs("manager@repairdesk.com", "MANAGER");

        // Arrange
        RepairTicket ticket1 = new RepairTicket();
        ticket1.setStatus(RepairStatus.RECEIVED);

        RepairTicket ticket2 = new RepairTicket();
        ticket2.setStatus(RepairStatus.DIAGNOSING);

        RepairTicketDTO dto1 = new RepairTicketDTO();
        dto1.setId(1L);
        dto1.setStatus(RepairStatus.RECEIVED);

        RepairTicketDTO dto2 = new RepairTicketDTO();
        dto2.setId(2L);
        dto2.setStatus(RepairStatus.DIAGNOSING);

        when(repairTicketRepository.findAll())
                .thenReturn(List.of(ticket1, ticket2));

        when(repairTicketMapper.toDTO(ticket1)).thenReturn(dto1);
        when(repairTicketMapper.toDTO(ticket2)).thenReturn(dto2);

        // Act
        List<RepairTicketDTO> result =
                repairTicketService.getAllRepairTickets();

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());

        verify(repairTicketRepository).findAll();
    }

    @Test
    void archiveRepairTicket_shouldThrowExceptionWhenNotFound() {

        // Arrange
        when(repairTicketRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> repairTicketService.archiveRepairTicket(999L)
        );

        verify(repairTicketRepository, never()).save(any(RepairTicket.class));
    }

    @Test
    void restoreRepairTicket_shouldThrowExceptionWhenNotFound() {

        // Arrange
        when(repairTicketRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> repairTicketService.restoreRepairTicket(999L)
        );

        verify(repairTicketRepository, never()).save(any(RepairTicket.class));
    }

    @Test
    void getRepairStatusHistory_shouldReturnHistoryRecords() {

        // Arrange
        RepairStatusHistory history1 = new RepairStatusHistory();
        history1.setPreviousStatus(RepairStatus.RECEIVED);
        history1.setNewStatus(RepairStatus.DIAGNOSING);

        RepairStatusHistory history2 = new RepairStatusHistory();
        history2.setPreviousStatus(RepairStatus.DIAGNOSING);
        history2.setNewStatus(RepairStatus.IN_REPAIR);

        RepairStatusHistoryDTO dto1 = new RepairStatusHistoryDTO();
        dto1.setPreviousStatus(RepairStatus.RECEIVED);
        dto1.setNewStatus(RepairStatus.DIAGNOSING);

        RepairStatusHistoryDTO dto2 = new RepairStatusHistoryDTO();
        dto2.setPreviousStatus(RepairStatus.DIAGNOSING);
        dto2.setNewStatus(RepairStatus.IN_REPAIR);

        when(repairStatusHistoryRepository
                .findByRepairTicketIdOrderByChangedAtDesc(1L))
                .thenReturn(List.of(history2, history1));

        when(repairStatusHistoryMapper.toDTO(history2)).thenReturn(dto2);
        when(repairStatusHistoryMapper.toDTO(history1)).thenReturn(dto1);

        // Act
        List<RepairStatusHistoryDTO> result =
                repairTicketService.getRepairStatusHistory(1L);

        // Assert
        assertEquals(2, result.size());
        assertEquals(RepairStatus.IN_REPAIR, result.get(0).getNewStatus());
        assertEquals(RepairStatus.DIAGNOSING, result.get(1).getNewStatus());

        verify(repairStatusHistoryRepository)
                .findByRepairTicketIdOrderByChangedAtDesc(1L);
    }

    @Test
    void saveRepairTicket_shouldRejectInactiveOrMissingDevice() {

        // Arrange
        RepairTicketDTO ticketDTO = new RepairTicketDTO();
        ticketDTO.setDeviceId(999L);
        ticketDTO.setStatus(RepairStatus.RECEIVED);

        when(deviceRepository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> repairTicketService.saveRepairTicket(ticketDTO)
        );

        verify(repairTicketRepository, never()).save(any(RepairTicket.class));

        verify(repairStatusHistoryRepository, never())
                .save(any(RepairStatusHistory.class));
    }

    @Test
    void getAllRepairTickets_shouldOnlyReturnTicketsAssignedToTechnician() {

        authenticateAs("tech@repairdesk.com", "TECHNICIAN");

        User technician = new User();
        technician.setId(5L);
        technician.setEmail("tech@repairdesk.com");

        RepairTicket assignedTicket = new RepairTicket();
        assignedTicket.setId(1L);
        assignedTicket.setAssignedTechnician(technician);

        RepairTicketDTO assignedDTO = new RepairTicketDTO();
        assignedDTO.setId(1L);

        when(userRepository.findByEmail("tech@repairdesk.com"))
                .thenReturn(Optional.of(technician));

        when(repairTicketRepository.findByAssignedTechnicianId(5L))
                .thenReturn(List.of(assignedTicket));

        when(repairTicketMapper.toDTO(assignedTicket))
                .thenReturn(assignedDTO);

        List<RepairTicketDTO> result =
                repairTicketService.getAllRepairTickets();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());

        verify(repairTicketRepository)
                .findByAssignedTechnicianId(5L);

        verify(repairTicketRepository, never()).findAll();
    }

    @Test
    void getRepairTicketById_shouldReturnTicketWhenAssignedToTechnician() {

        authenticateAs("tech@repairdesk.com", "TECHNICIAN");

        User technician = new User();
        technician.setId(5L);
        technician.setEmail("tech@repairdesk.com");

        RepairTicket ticket = new RepairTicket();
        ticket.setId(1L);
        ticket.setAssignedTechnician(technician);

        RepairTicketDTO ticketDTO = new RepairTicketDTO();
        ticketDTO.setId(1L);

        when(userRepository.findByEmail("tech@repairdesk.com"))
                .thenReturn(Optional.of(technician));

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(ticket));

        when(repairTicketMapper.toDTO(ticket))
                .thenReturn(ticketDTO);

        Optional<RepairTicketDTO> result =
                repairTicketService.getRepairTicketById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());

        verify(repairTicketMapper).toDTO(ticket);
    }

    @Test
    void getRepairTicketById_shouldReturnEmptyWhenNotAssignedToTechnician() {

        authenticateAs("tech@repairdesk.com", "TECHNICIAN");

        User technician = new User();
        technician.setId(5L);
        technician.setEmail("tech@repairdesk.com");

        User anotherTechnician = new User();
        anotherTechnician.setId(8L);
        anotherTechnician.setEmail("anothertech@repairdesk.com");

        RepairTicket ticket = new RepairTicket();
        ticket.setId(2L);
        ticket.setAssignedTechnician(anotherTechnician);

        when(userRepository.findByEmail("tech@repairdesk.com"))
                .thenReturn(Optional.of(technician));

        when(repairTicketRepository.findById(2L))
                .thenReturn(Optional.of(ticket));

        Optional<RepairTicketDTO> result =
                repairTicketService.getRepairTicketById(2L);

        assertTrue(result.isEmpty());

        verify(repairTicketMapper, never()).toDTO(any(RepairTicket.class));
    }

    @Test
    void updateRepairTicketStatus_shouldRejectUnassignedTechnician() {

        authenticateAs("tech@repairdesk.com", "TECHNICIAN");

        User technician = new User();
        technician.setId(5L);
        technician.setEmail("tech@repairdesk.com");

        User anotherTechnician = new User();
        anotherTechnician.setId(8L);

        RepairTicket ticket = new RepairTicket();
        ticket.setId(2L);
        ticket.setStatus(RepairStatus.IN_REPAIR);
        ticket.setAssignedTechnician(anotherTechnician);

        when(repairTicketRepository.findById(2L))
                .thenReturn(Optional.of(ticket));

        when(userRepository.findByEmail("tech@repairdesk.com"))
                .thenReturn(Optional.of(technician));

        assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> repairTicketService.updateRepairTicketStatus(
                        2L,
                        RepairStatus.READY_FOR_PICKUP
                )
        );

        verify(repairTicketRepository, never()).save(any(RepairTicket.class));
        verify(repairStatusHistoryRepository, never())
                .save(any(RepairStatusHistory.class));
    }

    @Test
    void updateRepairTicketStatus_shouldAllowAssignedTechnician() {

        authenticateAs("tech@repairdesk.com", "TECHNICIAN");

        User technician = new User();
        technician.setId(5L);
        technician.setEmail("tech@repairdesk.com");

        RepairTicket ticket = new RepairTicket();
        ticket.setId(1L);
        ticket.setStatus(RepairStatus.IN_REPAIR);
        ticket.setAssignedTechnician(technician);

        when(repairTicketRepository.findById(1L))
                .thenReturn(Optional.of(ticket));

        when(userRepository.findByEmail("tech@repairdesk.com"))
                .thenReturn(Optional.of(technician));

        when(repairTicketMapper.toDTO(ticket))
                .thenAnswer(invocation -> {
                    RepairTicketDTO dto = new RepairTicketDTO();
                    dto.setId(ticket.getId());
                    dto.setStatus(ticket.getStatus());
                    return dto;
                });

        RepairTicketDTO result =
                repairTicketService.updateRepairTicketStatus(
                        1L,
                        RepairStatus.READY_FOR_PICKUP
                );

        assertEquals(RepairStatus.READY_FOR_PICKUP, result.getStatus());

        verify(repairTicketRepository).save(ticket);

        verify(repairStatusHistoryRepository).save(
                argThat(history ->
                        history.getPreviousStatus() == RepairStatus.IN_REPAIR
                                && history.getNewStatus() == RepairStatus.READY_FOR_PICKUP
                )
        );
    }

}