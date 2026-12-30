package com.repairdesk.api.controller;

import com.repairdesk.api.dto.CustomerDTO;
import com.repairdesk.api.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:4200")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerDTO> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CustomerDTO createCustomer(@RequestBody CustomerDTO customerDTO) {
        return customerService.saveCustomer(customerDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerDTO customerDTO) {

        return customerService.getCustomerById(id)
                .map(existingCustomer -> {
                    customerDTO.setId(id);
                    return ResponseEntity.ok(customerService.saveCustomer(customerDTO));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/archive")
    public void archiveCustomer(@PathVariable Long id) {
        customerService.archiveCustomer(id);
    }

    @PutMapping("/{id}/restore")
    public void restoreCustomer(@PathVariable Long id) {
        customerService.restoreCustomer(id);
    }
}