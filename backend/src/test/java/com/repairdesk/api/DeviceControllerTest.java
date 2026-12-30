package com.repairdesk.api;

import com.repairdesk.api.controller.DeviceController;
import com.repairdesk.api.dto.DeviceDTO;
import com.repairdesk.api.service.DeviceService;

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
class DeviceControllerTest {

    @Mock
    private DeviceService deviceService;

    @InjectMocks
    private DeviceController deviceController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(deviceController)
                .build();
    }

    @Test
    void getAllDevices_shouldReturnDeviceList() throws Exception {
        DeviceDTO device1 = new DeviceDTO();
        device1.setId(1L);

        DeviceDTO device2 = new DeviceDTO();
        device2.setId(2L);

        when(deviceService.getAllDevices())
                .thenReturn(List.of(device1, device2));

        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(deviceService).getAllDevices();
    }

    @Test
    void getDeviceById_shouldReturnDeviceWhenFound() throws Exception {
        DeviceDTO device = new DeviceDTO();
        device.setId(1L);
        device.setManufacturer("Apple");
        device.setModel("iPhone 16");

        when(deviceService.getDeviceById(1L))
                .thenReturn(Optional.of(device));

        mockMvc.perform(get("/api/devices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Apple"))
                .andExpect(jsonPath("$.model").value("iPhone 16"));

        verify(deviceService).getDeviceById(1L);
    }

    @Test
    void getDeviceById_shouldReturnNotFoundWhenMissing() throws Exception {
        when(deviceService.getDeviceById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/devices/999"))
                .andExpect(status().isNotFound());

        verify(deviceService).getDeviceById(999L);
    }

    @Test
    void createDevice_shouldReturnCreatedDevice() throws Exception {
        DeviceDTO savedDevice = new DeviceDTO();
        savedDevice.setId(1L);
        savedDevice.setManufacturer("Apple");
        savedDevice.setModel("iPhone 16");
        savedDevice.setDeviceType("Smartphone");
        savedDevice.setSerialNumber("ABC123");
        savedDevice.setCustomerId(1L);
        savedDevice.setActive(true);

        when(deviceService.saveDevice(any(DeviceDTO.class)))
                .thenReturn(savedDevice);

        mockMvc.perform(post("/api/devices")
                        .contentType("application/json")
                        .content("""
                            {
                                "manufacturer": "Apple",
                                "model": "iPhone 16",
                                "deviceType": "Smartphone",
                                "serialNumber": "ABC123",
                                "customerId": 1,
                                "active": true
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Apple"))
                .andExpect(jsonPath("$.model").value("iPhone 16"))
                .andExpect(jsonPath("$.customerId").value(1));

        verify(deviceService).saveDevice(any(DeviceDTO.class));
    }

    @Test
    void updateDevice_shouldReturnUpdatedDeviceWhenFound() throws Exception {
        DeviceDTO existingDevice = new DeviceDTO();

        DeviceDTO updatedDevice = new DeviceDTO();
        updatedDevice.setId(1L);
        updatedDevice.setManufacturer("Samsung");
        updatedDevice.setModel("Galaxy S26");
        updatedDevice.setDeviceType("Smartphone");
        updatedDevice.setSerialNumber("XYZ789");
        updatedDevice.setCustomerId(1L);
        updatedDevice.setActive(true);

        when(deviceService.getDeviceById(1L))
                .thenReturn(Optional.of(existingDevice));

        when(deviceService.saveDevice(any(DeviceDTO.class)))
                .thenReturn(updatedDevice);

        mockMvc.perform(put("/api/devices/1")
                        .contentType("application/json")
                        .content("""
                            {
                                "manufacturer": "Samsung",
                                "model": "Galaxy S26",
                                "deviceType": "Smartphone",
                                "serialNumber": "XYZ789",
                                "customerId": 1,
                                "active": true
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Samsung"))
                .andExpect(jsonPath("$.model").value("Galaxy S26"));

        verify(deviceService).getDeviceById(1L);
        verify(deviceService).saveDevice(any(DeviceDTO.class));
    }

    @Test
    void updateDevice_shouldReturnNotFoundWhenMissing() throws Exception {
        when(deviceService.getDeviceById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/devices/999")
                        .contentType("application/json")
                        .content("""
                            {
                                "manufacturer": "Apple",
                                "model": "iPhone 16",
                                "deviceType": "Smartphone",
                                "serialNumber": "ABC123",
                                "customerId": 1,
                                "active": true
                            }
                            """))
                .andExpect(status().isNotFound());

        verify(deviceService).getDeviceById(999L);
        verify(deviceService, never()).saveDevice(any(DeviceDTO.class));
    }

    @Test
    void archiveDevice_shouldReturnOk() throws Exception {
        doNothing().when(deviceService).archiveDevice(1L);

        mockMvc.perform(put("/api/devices/1/archive"))
                .andExpect(status().isOk());

        verify(deviceService).archiveDevice(1L);
    }

    @Test
    void restoreDevice_shouldReturnOk() throws Exception {
        doNothing().when(deviceService).restoreDevice(1L);

        mockMvc.perform(put("/api/devices/1/restore"))
                .andExpect(status().isOk());

        verify(deviceService).restoreDevice(1L);
    }
}