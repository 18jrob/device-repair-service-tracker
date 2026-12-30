package com.repairdesk.api;
import com.repairdesk.api.dto.DeviceDTO;
import com.repairdesk.api.entity.Customer;
import com.repairdesk.api.entity.Device;
import com.repairdesk.api.mapper.DeviceMapper;
import com.repairdesk.api.repository.CustomerRepository;
import com.repairdesk.api.repository.DeviceRepository;
import com.repairdesk.api.service.DeviceService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private DeviceMapper deviceMapper;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    void getAllDevices_shouldReturnAllDevices() {
        Device device1 = new Device();
        Device device2 = new Device();

        DeviceDTO dto1 = new DeviceDTO();
        DeviceDTO dto2 = new DeviceDTO();

        when(deviceRepository.findAll()).thenReturn(List.of(device1, device2));
        when(deviceMapper.toDTO(device1)).thenReturn(dto1);
        when(deviceMapper.toDTO(device2)).thenReturn(dto2);

        List<DeviceDTO> result = deviceService.getAllDevices();

        assertEquals(2, result.size());
        assertSame(dto1, result.get(0));
        assertSame(dto2, result.get(1));

        verify(deviceRepository).findAll();
        verify(deviceMapper).toDTO(device1);
        verify(deviceMapper).toDTO(device2);
    }

    @Test
    void getDeviceById_shouldReturnDeviceWhenFound() {
        Long deviceId = 1L;

        Device device = new Device();
        DeviceDTO deviceDTO = new DeviceDTO();

        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceMapper.toDTO(device)).thenReturn(deviceDTO);

        Optional<DeviceDTO> result = deviceService.getDeviceById(deviceId);

        assertTrue(result.isPresent());
        assertSame(deviceDTO, result.get());

        verify(deviceRepository).findById(deviceId);
        verify(deviceMapper).toDTO(device);
    }

    @Test
    void getDeviceById_shouldReturnEmptyWhenNotFound() {
        Long deviceId = 999L;

        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        Optional<DeviceDTO> result = deviceService.getDeviceById(deviceId);

        assertTrue(result.isEmpty());

        verify(deviceRepository).findById(deviceId);
        verifyNoInteractions(deviceMapper);
    }

    @Test
    void saveDevice_shouldSaveAndReturnDeviceDTO() {
        DeviceDTO inputDTO = new DeviceDTO();
        inputDTO.setCustomerId(1L);

        Device device = new Device();
        Customer customer = new Customer();
        Device savedDevice = new Device();
        DeviceDTO expectedDTO = new DeviceDTO();

        when(deviceMapper.toEntity(inputDTO)).thenReturn(device);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(deviceRepository.save(device)).thenReturn(savedDevice);
        when(deviceMapper.toDTO(savedDevice)).thenReturn(expectedDTO);

        DeviceDTO result = deviceService.saveDevice(inputDTO);

        assertSame(customer, device.getCustomer());
        assertSame(expectedDTO, result);

        verify(deviceMapper).toEntity(inputDTO);
        verify(customerRepository).findById(1L);
        verify(deviceRepository).save(device);
        verify(deviceMapper).toDTO(savedDevice);
    }

    @Test
    void saveDevice_shouldThrowExceptionWhenCustomerNotFound() {
        DeviceDTO deviceDTO = new DeviceDTO();
        deviceDTO.setCustomerId(999L);

        Device device = new Device();

        when(deviceMapper.toEntity(deviceDTO)).thenReturn(device);
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deviceService.saveDevice(deviceDTO)
        );

        assertEquals("Customer not found", exception.getMessage());

        verify(deviceRepository, never()).save(any(Device.class));
    }

    @Test
    void archiveDevice_shouldMarkDeviceInactive() {
        Long deviceId = 1L;

        Device device = new Device();

        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));

        deviceService.archiveDevice(deviceId);

        assertFalse(device.isActive());

        verify(deviceRepository).findById(deviceId);
        verify(deviceRepository).save(device);
    }

    @Test
    void restoreDevice_shouldMarkDeviceActive() {
        Long deviceId = 1L;

        Device device = new Device();
        device.setActive(false);

        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));

        deviceService.restoreDevice(deviceId);

        assertTrue(device.isActive());

        verify(deviceRepository).findById(deviceId);
        verify(deviceRepository).save(device);
    }

    @Test
    void archiveDevice_shouldThrowExceptionWhenNotFound() {
        Long deviceId = 999L;

        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deviceService.archiveDevice(deviceId)
        );

        assertEquals("Device not found", exception.getMessage());

        verify(deviceRepository, never()).save(any(Device.class));
    }

    @Test
    void restoreDevice_shouldThrowExceptionWhenNotFound() {
        Long deviceId = 999L;

        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deviceService.restoreDevice(deviceId)
        );

        assertEquals("Device not found", exception.getMessage());

        verify(deviceRepository, never()).save(any(Device.class));
    }

}