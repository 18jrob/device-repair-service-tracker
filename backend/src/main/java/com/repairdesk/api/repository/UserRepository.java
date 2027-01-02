package com.repairdesk.api.repository;

import java.util.List;
import com.repairdesk.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.repairdesk.api.entity.UserRole;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByRoleAndActiveTrue(UserRole role);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}