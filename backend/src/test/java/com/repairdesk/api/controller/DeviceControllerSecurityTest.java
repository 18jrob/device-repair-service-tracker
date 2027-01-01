package com.repairdesk.api.controller;

import com.repairdesk.api.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DeviceControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService deviceService;

    @Test
    void technicianCanViewDevices() throws Exception {
        mockMvc.perform(get("/api/devices")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isOk());
    }

    @Test
    void technicianCannotCreateDevices() throws Exception {
        mockMvc.perform(post("/api/devices")
                        .with(user("technician").roles("TECHNICIAN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "manufacturer": "Apple",
                                    "model": "iPhone 17",
                                    "deviceType": "Smartphone",
                                    "serialNumber": "TEST-12345",
                                    "customerId": 1,
                                    "active": true
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void technicianCannotArchiveDevices() throws Exception {
        mockMvc.perform(put("/api/devices/1/archive")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanArchiveDevices() throws Exception {
        mockMvc.perform(put("/api/devices/1/archive")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());

        verify(deviceService).archiveDevice(1L);
    }

    @Test
    void technicianCannotRestoreDevices() throws Exception {
        mockMvc.perform(put("/api/devices/1/restore")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanRestoreDevices() throws Exception {
        mockMvc.perform(put("/api/devices/1/restore")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());

        verify(deviceService).restoreDevice(1L);
    }
}