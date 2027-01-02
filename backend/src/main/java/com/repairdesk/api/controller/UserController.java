package com.repairdesk.api.controller;

import com.repairdesk.api.dto.TechnicianDTO;
import com.repairdesk.api.entity.User;
import com.repairdesk.api.entity.UserRole;
import com.repairdesk.api.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/technicians")
    public List<TechnicianDTO> getTechnicians() {
        return userRepository.findByRoleAndActiveTrue(UserRole.TECHNICIAN)
                .stream()
                .map(user -> new TechnicianDTO(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail()
                ))
                .toList();
    }
}