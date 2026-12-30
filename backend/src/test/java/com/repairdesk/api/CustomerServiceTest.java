package com.repairdesk.api;

import com.repairdesk.api.dto.CustomerDTO;
import com.repairdesk.api.entity.Customer;
import com.repairdesk.api.mapper.CustomerMapper;
import com.repairdesk.api.repository.CustomerRepository;
import com.repairdesk.api.service.CustomerService;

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
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void getAllCustomers_shouldReturnAllCustomers() {

        // Arrange
        Customer customer1 = new Customer();
        Customer customer2 = new Customer();

        CustomerDTO dto1 = new CustomerDTO();
        dto1.setId(1L);

        CustomerDTO dto2 = new CustomerDTO();
        dto2.setId(2L);

        when(customerRepository.findAll())
                .thenReturn(List.of(customer1, customer2));

        when(customerMapper.toDTO(customer1)).thenReturn(dto1);
        when(customerMapper.toDTO(customer2)).thenReturn(dto2);

        // Act
        List<CustomerDTO> result = customerService.getAllCustomers();

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());

        verify(customerRepository).findAll();
    }

    @Test
    void getCustomerById_shouldReturnCustomerWhenFound() {

        // Arrange
        Customer customer = new Customer();

        CustomerDTO expectedDTO = new CustomerDTO();
        expectedDTO.setId(1L);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerMapper.toDTO(customer))
                .thenReturn(expectedDTO);

        // Act
        Optional<CustomerDTO> result =
                customerService.getCustomerById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());

        verify(customerRepository).findById(1L);
        verify(customerMapper).toDTO(customer);
    }

    @Test
    void getCustomerById_shouldReturnEmptyWhenNotFound() {

        // Arrange
        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act
        Optional<CustomerDTO> result =
                customerService.getCustomerById(999L);

        // Assert
        assertFalse(result.isPresent());

        verify(customerRepository).findById(999L);
        verify(customerMapper, never()).toDTO(any(Customer.class));
    }

    @Test
    void saveCustomer_shouldSaveAndReturnCustomerDTO() {

        // Arrange
        CustomerDTO inputDTO = new CustomerDTO();
        inputDTO.setFirstName("John");
        inputDTO.setLastName("Smith");
        inputDTO.setEmail("john@example.com");
        inputDTO.setPhone("555-123-4567");
        inputDTO.setActive(true);

        Customer customer = new Customer();

        Customer savedCustomer = new Customer();

        CustomerDTO expectedDTO = new CustomerDTO();
        expectedDTO.setId(1L);
        expectedDTO.setFirstName("John");
        expectedDTO.setLastName("Smith");
        expectedDTO.setEmail("john@example.com");
        expectedDTO.setPhone("555-123-4567");
        expectedDTO.setActive(true);

        when(customerMapper.toEntity(inputDTO))
                .thenReturn(customer);

        when(customerRepository.save(customer))
                .thenReturn(savedCustomer);

        when(customerMapper.toDTO(savedCustomer))
                .thenReturn(expectedDTO);

        // Act
        CustomerDTO result = customerService.saveCustomer(inputDTO);

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("john@example.com", result.getEmail());

        verify(customerMapper).toEntity(inputDTO);
        verify(customerRepository).save(customer);
        verify(customerMapper).toDTO(savedCustomer);
    }

    @Test
    void archiveCustomer_shouldMarkCustomerInactive() {

        // Arrange
        Customer existingCustomer = new Customer();
        existingCustomer.setActive(true);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        customerService.archiveCustomer(1L);

        // Assert
        assertFalse(existingCustomer.isActive());

        verify(customerRepository).save(existingCustomer);
    }

    @Test
    void restoreCustomer_shouldMarkCustomerActive() {

        // Arrange
        Customer existingCustomer = new Customer();
        existingCustomer.setActive(false);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        customerService.restoreCustomer(1L);

        // Assert
        assertTrue(existingCustomer.isActive());

        verify(customerRepository).save(existingCustomer);
    }

    @Test
    void archiveCustomer_shouldThrowExceptionWhenNotFound() {

        // Arrange
        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.archiveCustomer(999L)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void restoreCustomer_shouldThrowExceptionWhenNotFound() {

        // Arrange
        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.restoreCustomer(999L)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

}