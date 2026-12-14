package com.repairdesk.api.service;

import com.repairdesk.api.dto.RepairTicketDTO;
import com.repairdesk.api.entity.Device;
import com.repairdesk.api.entity.RepairTicket;
import com.repairdesk.api.mapper.RepairTicketMapper;
import com.repairdesk.api.repository.DeviceRepository;
import com.repairdesk.api.repository.RepairTicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RepairTicketService {

    private final RepairTicketRepository repairTicketRepository;
    private final DeviceRepository deviceRepository;
    private final RepairTicketMapper repairTicketMapper;

    public RepairTicketService(RepairTicketRepository repairTicketRepository,
                               DeviceRepository deviceRepository,
                               RepairTicketMapper repairTicketMapper) {
        this.repairTicketRepository = repairTicketRepository;
        this.deviceRepository = deviceRepository;
        this.repairTicketMapper = repairTicketMapper;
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

        RepairTicket savedTicket = repairTicketRepository.save(repairTicket);

        return repairTicketMapper.toDTO(savedTicket);
    }

    public void archiveRepairTicket(Long id) {
        RepairTicket repairTicket = repairTicketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repair ticket not found"));

        repairTicket.setActive(false);
        repairTicketRepository.save(repairTicket);
    }
}