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

    public RepairTicketService(RepairTicketRepository repairTicketRepository,
                               DeviceRepository deviceRepository,
                               RepairTicketMapper repairTicketMapper,
                               RepairStatusHistoryRepository repairStatusHistoryRepository,
                               RepairStatusHistoryMapper repairStatusHistoryMapper) {
        this.repairTicketRepository = repairTicketRepository;
        this.deviceRepository = deviceRepository;
        this.repairTicketMapper = repairTicketMapper;
        this.repairStatusHistoryRepository = repairStatusHistoryRepository;
        this.repairStatusHistoryMapper = repairStatusHistoryMapper;
    }

    public List<RepairTicketDTO> getAllRepairTickets() {
        return repairTicketRepository.findAll()
                .stream()
                .map(repairTicketMapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<RepairTicketDTO> getRepairTicketById(Long id) {
        return repairTicketRepository.findById(id)
                .map(repairTicketMapper::toDTO);
    }

    public RepairTicketDTO saveRepairTicket(RepairTicketDTO repairTicketDTO) {
        RepairTicket repairTicket = repairTicketMapper.toEntity(repairTicketDTO);

        Device device = deviceRepository.findByIdAndActiveTrue(repairTicketDTO.getDeviceId())
                .orElseThrow(() -> new IllegalArgumentException("Active device not found"));

        repairTicket.setDevice(device);

        RepairStatus previousStatus = null;

        if (repairTicketDTO.getId() != null) {
            RepairTicket existingTicket = repairTicketRepository.findById(repairTicketDTO.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Repair ticket not found"));

            previousStatus = existingTicket.getStatus();
        }

        RepairTicket savedTicket = repairTicketRepository.save(repairTicket);

        if (previousStatus == null || previousStatus != savedTicket.getStatus()) {
            RepairStatusHistory history = new RepairStatusHistory();
            history.setPreviousStatus(previousStatus);
            history.setNewStatus(savedTicket.getStatus());
            history.setRepairTicket(savedTicket);

            repairStatusHistoryRepository.save(history);
        }

        return repairTicketMapper.toDTO(savedTicket);
    }

    public void archiveRepairTicket(Long id) {
        RepairTicket repairTicket = repairTicketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repair ticket not found"));

        repairTicket.setActive(false);
        repairTicketRepository.save(repairTicket);
    }

    public List<RepairStatusHistoryDTO> getRepairStatusHistory(Long repairTicketId) {
        return repairStatusHistoryRepository
                .findByRepairTicketIdOrderByChangedAtDesc(repairTicketId)
                .stream()
                .map(repairStatusHistoryMapper::toDTO)
                .collect(Collectors.toList());
    }
}