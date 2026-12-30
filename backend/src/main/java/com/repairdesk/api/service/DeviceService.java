package com.repairdesk.api.service;

import com.repairdesk.api.dto.DeviceDTO;
import com.repairdesk.api.entity.Customer;
import com.repairdesk.api.entity.Device;
import com.repairdesk.api.mapper.DeviceMapper;
import com.repairdesk.api.repository.CustomerRepository;
import com.repairdesk.api.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final CustomerRepository customerRepository;
    private final DeviceMapper deviceMapper;

    public DeviceService(DeviceRepository deviceRepository,
                         CustomerRepository customerRepository,
                         DeviceMapper deviceMapper) {
        this.deviceRepository = deviceRepository;
        this.customerRepository = customerRepository;
        this.deviceMapper = deviceMapper;
    }

    public List<DeviceDTO> getAllDevices() {
        return deviceRepository.findAll()
                .stream()
                .map(deviceMapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<DeviceDTO> getDeviceById(Long id) {
        return deviceRepository.findById(id)
                .map(deviceMapper::toDTO);
    }

    public DeviceDTO saveDevice(DeviceDTO deviceDTO) {
        Device device = deviceMapper.toEntity(deviceDTO);

        Customer customer = customerRepository.findById(deviceDTO.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        device.setCustomer(customer);

        Device savedDevice = deviceRepository.save(device);

        return deviceMapper.toDTO(savedDevice);
    }

    public void archiveDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Device not found"));

        device.setActive(false);
        deviceRepository.save(device);
    }

    public void restoreDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Device not found"));

        device.setActive(true);
        deviceRepository.save(device);
    }
}