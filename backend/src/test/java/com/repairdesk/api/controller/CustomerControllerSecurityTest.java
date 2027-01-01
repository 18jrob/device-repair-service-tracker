package com.repairdesk.api.controller;

import com.repairdesk.api.service.CustomerService;
import com.repairdesk.api.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void technicianCanViewCustomers() throws Exception {
        mockMvc.perform(get("/api/customers")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isOk());
    }

    @Test
    void technicianCannotCreateCustomers() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .with(user("technician").roles("TECHNICIAN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "Test",
                                "lastName": "Customer",
                                "email": "test@example.com",
                                "phone": "5551234567",
                                "active": true
                            }
                            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanCreateCustomers() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .with(user("manager").roles("MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "Test",
                                "lastName": "Customer",
                                "email": "manager-test@example.com",
                                "phone": "5551234567",
                                "active": true
                            }
                            """))
                .andExpect(status().isOk());
    }

    @Test
    void technicianCannotArchiveCustomers() throws Exception {
        mockMvc.perform(put("/api/customers/1/archive")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanArchiveCustomers() throws Exception {
        mockMvc.perform(put("/api/customers/1/archive")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());

        verify(customerService).archiveCustomer(1L);
    }

    @Test
    void technicianCannotRestoreCustomers() throws Exception {
        mockMvc.perform(put("/api/customers/1/restore")
                        .with(user("technician").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanRestoreCustomers() throws Exception {
        mockMvc.perform(put("/api/customers/1/restore")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());

        verify(customerService).restoreCustomer(1L);
    }
}