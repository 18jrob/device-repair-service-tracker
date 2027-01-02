package com.repairdesk.api.service;

import com.repairdesk.api.dto.RepairTicketDTO;
import com.repairdesk.api.entity.Device;
import com.repairdesk.api.entity.RepairTicket;
import com.repairdesk.api.mapper.RepairTicketMapper;
import com.repairdesk.api.repository.DeviceRepository;
import com.repairdesk.api.repository.RepairTicketRepository;
import org.springframework.stereotype.Service;
import com.repairdesk.api.entity.RepairStatus;
import com.repairdesk.api.entity.RepairStatusHistory;
import com.repairdesk.api.repository.RepairStatusHistoryRepository;
import com.repairdesk.api.dto.RepairStatusHistoryDTO;
import com.repairdesk.api.mapper.RepairStatusHistoryMapper;
import org.springframework.transaction.annotation.Transactional;
import com.repairdesk.api.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.repairdesk.api.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RepairTicketService {

    private final RepairTicketRepository repairTicketRepository;
    private final DeviceRepository deviceRepository;
    private final RepairTicketMapper repairTicketMapper;
    private final RepairStatusHistoryRepository repairStatusHistoryRepository;
    private final RepairStatusHistoryMapper repairStatusHistoryMapper;
    private final UserRepository userRepository;

    public RepairTicketService(RepairTicketRepository repairTicketRepository,
                               DeviceRepository deviceRepository,
                               RepairTicketMapper repairTicketMapper,
                               RepairStatusHistoryRepository repairStatusHistoryRepository,
                               RepairStatusHistoryMapper repairStatusHistoryMapper,
                               UserRepository userRepository) {
        this.repairTicketRepository = repairTicketRepository;
        this.deviceRepository = deviceRepository;
        this.repairTicketMapper = repairTicketMapper;
        this.repairStatusHistoryRepository = repairStatusHistoryRepository;
        this.repairStatusHistoryMapper = repairStatusHistoryMapper;
        this.userRepository = userRepository;
    }

    public List<RepairTicketDTO> getAllRepairTickets() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isTechnician = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_TECHNICIAN"));

        if (isTechnician) {
            String email = authentication.getName();

            Long technicianId = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Technician account not found"))
                    .getId();

            return repairTicketRepository
                    .findByAssignedTechnicianId(technicianId)
                    .stream()
                    .map(repairTicketMapper::toDTO)
                    .collect(Collectors.toList());
        }

        return repairTicketRepository.findAll()
                .stream()
                .map(repairTicketMapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<RepairTicketDTO> getRepairTicketById(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isTechnician = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_TECHNICIAN"));

        Optional<RepairTicket> ticket = repairTicketRepository.findById(id);

        if (ticket.isEmpty()) {
            return Optional.empty();
        }

        if (isTechnician) {
            String email = authentication.getName();

            Long technicianId = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Technician account not found"))
                    .getId();

            boolean isAssigned = ticket.get().getAssignedTechnician() != null
                    && ticket.get().getAssignedTechnician().getId().equals(technicianId);

            if (!isAssigned) {
                return Optional.empty();
            }
        }

        return ticket.map(repairTicketMapper::toDTO);
    }

    @Transactional
    public RepairTicketDTO saveRepairTicket(RepairTicketDTO repairTicketDTO) {

        Device device = deviceRepository.findByIdAndActiveTrue(repairTicketDTO.getDeviceId())
                .orElseThrow(() -> new IllegalArgumentException("Active device not found"));

        RepairTicket repairTicket;
        RepairStatus previousStatus = null;

        if (repairTicketDTO.getId() != null) {

            // Retrieve the existing managed entity
            repairTicket = repairTicketRepository.findById(repairTicketDTO.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Repair ticket not found"));

            previousStatus = repairTicket.getStatus();

            // Validate the requested status transition
            if (previousStatus != repairTicketDTO.getStatus()
                    && !isValidStatusTransition(previousStatus, repairTicketDTO.getStatus())) {

                throw new IllegalArgumentException(
                        "Invalid repair status transition from "
                                + previousStatus + " to " + repairTicketDTO.getStatus()
                );
            }

            // Update existing fields without replacing the entity
            repairTicket.setProblemDescription(repairTicketDTO.getProblemDescription());
            repairTicket.setStatus(repairTicketDTO.getStatus());
            repairTicket.setEstimatedCost(repairTicketDTO.getEstimatedCost());
            repairTicket.setDateReceived(repairTicketDTO.getDateReceived());
            repairTicket.setDateCompleted(repairTicketDTO.getDateCompleted());
            repairTicket.setActive(repairTicketDTO.isActive());

        } else {

            // Create a new repair ticket
            repairTicket = repairTicketMapper.toEntity(repairTicketDTO);
        }

        if (repairTicketDTO.getAssignedTechnicianId() != null) {
            User technician = userRepository.findById(
                    repairTicketDTO.getAssignedTechnicianId()
            ).orElseThrow(() ->
                    new IllegalArgumentException("Technician not found"));

            if (technician.getRole() != com.repairdesk.api.entity.UserRole.TECHNICIAN) {
                throw new IllegalArgumentException("Assigned user must have the TECHNICIAN role");
            }

            repairTicket.setAssignedTechnician(technician);
        } else {
            repairTicket.setAssignedTechnician(null);
        }

        repairTicket.setDevice(device);

        RepairTicket savedTicket = repairTicketRepository.save(repairTicket);

        // Record the initial status or any subsequent status change
        if (previousStatus == null || previousStatus != savedTicket.getStatus()) {

            RepairStatusHistory history = new RepairStatusHistory();
            history.setPreviousStatus(previousStatus);
            history.setNewStatus(savedTicket.getStatus());
            history.setRepairTicket(savedTicket);

            repairStatusHistoryRepository.save(history);
        }

        return repairTicketMapper.toDTO(savedTicket);
    }

    @Transactional
    public RepairTicketDTO updateRepairTicketStatus(Long id, RepairStatus newStatus) {

        RepairTicket repairTicket = repairTicketRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Repair ticket not found"));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isTechnician = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_TECHNICIAN"));

        if (isTechnician) {
            User technician = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Technician account not found"));

            if (repairTicket.getAssignedTechnician() == null
                    || !repairTicket.getAssignedTechnician().getId()
                    .equals(technician.getId())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You can only update tickets assigned to you");
            }
        }

        RepairStatus previousStatus = repairTicket.getStatus();

        if (previousStatus != newStatus
                && !isValidStatusTransition(previousStatus, newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid repair status transition from "
                            + previousStatus + " to " + newStatus
            );
        }

        if (previousStatus != newStatus) {
            repairTicket.setStatus(newStatus);

            if (newStatus == RepairStatus.COMPLETED) {
                repairTicket.setDateCompleted(java.time.LocalDateTime.now());
            }

            repairTicketRepository.save(repairTicket);

            RepairStatusHistory history = new RepairStatusHistory();
            history.setPreviousStatus(previousStatus);
            history.setNewStatus(newStatus);
            history.setRepairTicket(repairTicket);

            repairStatusHistoryRepository.save(history);
        }

        return repairTicketMapper.toDTO(repairTicket);
    }

    public void archiveRepairTicket(Long id) {
        RepairTicket repairTicket = repairTicketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repair ticket not found"));

        repairTicket.setActive(false);
        repairTicketRepository.save(repairTicket);
    }

    public void restoreRepairTicket(Long id) {
        RepairTicket repairTicket = repairTicketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repair ticket not found"));

        repairTicket.setActive(true);
        repairTicketRepository.save(repairTicket);
    }

    public List<RepairStatusHistoryDTO> getRepairStatusHistory(Long repairTicketId) {
        return repairStatusHistoryRepository
                .findByRepairTicketIdOrderByChangedAtDesc(repairTicketId)
                .stream()
                .map(repairStatusHistoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    private boolean isValidStatusTransition(
            RepairStatus currentStatus,
            RepairStatus newStatus) {

        return switch (currentStatus) {
            case RECEIVED ->
                    newStatus == RepairStatus.DIAGNOSING ||
                            newStatus == RepairStatus.CANCELLED;

            case DIAGNOSING ->
                    newStatus == RepairStatus.WAITING_FOR_PARTS ||
                            newStatus == RepairStatus.IN_REPAIR ||
                            newStatus == RepairStatus.CANCELLED;

            case WAITING_FOR_PARTS ->
                    newStatus == RepairStatus.DIAGNOSING ||
                            newStatus == RepairStatus.IN_REPAIR ||
                            newStatus == RepairStatus.CANCELLED;

            case IN_REPAIR ->
                    newStatus == RepairStatus.WAITING_FOR_PARTS ||
                            newStatus == RepairStatus.READY_FOR_PICKUP ||
                            newStatus == RepairStatus.CANCELLED;

            case READY_FOR_PICKUP ->
                    newStatus == RepairStatus.COMPLETED ||
                            newStatus == RepairStatus.IN_REPAIR;

            case COMPLETED, CANCELLED -> false;
        };
    }
}