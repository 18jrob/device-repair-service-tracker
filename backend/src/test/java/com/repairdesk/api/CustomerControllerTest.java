package com.repairdesk.api;

import com.repairdesk.api.controller.CustomerController;
import com.repairdesk.api.dto.CustomerDTO;
import com.repairdesk.api.service.CustomerService;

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
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(customerController)
                .build();
    }

    @Test
    void getAllCustomers_shouldReturnCustomerList() throws Exception {
        CustomerDTO customer1 = new CustomerDTO();
        customer1.setId(1L);
        customer1.setFirstName("John");
        customer1.setLastName("Smith");

        CustomerDTO customer2 = new CustomerDTO();
        customer2.setId(2L);
        customer2.setFirstName("Jane");
        customer2.setLastName("Doe");

        when(customerService.getAllCustomers())
                .thenReturn(List.of(customer1, customer2));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[1].firstName").value("Jane"));

        verify(customerService).getAllCustomers();
    }

    @Test
    void getCustomerById_shouldReturnCustomerWhenFound() throws Exception {
        CustomerDTO customer = new CustomerDTO();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Smith");

        when(customerService.getCustomerById(1L))
                .thenReturn(Optional.of(customer));

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Smith"));

        verify(customerService).getCustomerById(1L);
    }

    @Test
    void getCustomerById_shouldReturnNotFoundWhenMissing() throws Exception {
        when(customerService.getCustomerById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound());

        verify(customerService).getCustomerById(999L);
    }

    @Test
    void createCustomer_shouldReturnCreatedCustomer() throws Exception {
        CustomerDTO savedCustomer = new CustomerDTO();
        savedCustomer.setId(1L);
        savedCustomer.setFirstName("John");
        savedCustomer.setLastName("Smith");
        savedCustomer.setEmail("john@example.com");

        when(customerService.saveCustomer(any(CustomerDTO.class)))
                .thenReturn(savedCustomer);

        mockMvc.perform(post("/api/customers")
                        .contentType("application/json")
                        .content("""
        {
            "firstName": "John",
            "lastName": "Smith",
            "email": "john@example.com",
            "active": true
        }
        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(customerService).saveCustomer(any(CustomerDTO.class));
    }

    @Test
    void updateCustomer_shouldReturnUpdatedCustomerWhenFound() throws Exception {
        CustomerDTO existingCustomer = new CustomerDTO();

        CustomerDTO updatedCustomer = new CustomerDTO();
        updatedCustomer.setId(1L);
        updatedCustomer.setFirstName("John");
        updatedCustomer.setLastName("Updated");
        updatedCustomer.setEmail("john.updated@example.com");

        when(customerService.getCustomerById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerService.saveCustomer(any(CustomerDTO.class)))
                .thenReturn(updatedCustomer);

        mockMvc.perform(put("/api/customers/1")
                        .contentType("application/json")
                        .content("""
                            {
                                "firstName": "John",
                                "lastName": "Updated",
                                "email": "john.updated@example.com",
                                "active": true
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"));

        verify(customerService).getCustomerById(1L);
        verify(customerService).saveCustomer(any(CustomerDTO.class));
    }

    @Test
    void updateCustomer_shouldReturnNotFoundWhenMissing() throws Exception {
        when(customerService.getCustomerById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/customers/999")
                        .contentType("application/json")
                        .content("""
                            {
                                "firstName": "John",
                                "lastName": "Smith",
                                "email": "john@example.com",
                                "active": true
                            }
                            """))
                .andExpect(status().isNotFound());

        verify(customerService).getCustomerById(999L);
        verify(customerService, never()).saveCustomer(any(CustomerDTO.class));
    }

    @Test
    void archiveCustomer_shouldReturnOk() throws Exception {
        doNothing().when(customerService).archiveCustomer(1L);

        mockMvc.perform(put("/api/customers/1/archive"))
                .andExpect(status().isOk());

        verify(customerService).archiveCustomer(1L);
    }

    @Test
    void restoreCustomer_shouldReturnOk() throws Exception {
        doNothing().when(customerService).restoreCustomer(1L);

        mockMvc.perform(put("/api/customers/1/restore"))
                .andExpect(status().isOk());

        verify(customerService).restoreCustomer(1L);
    }
}