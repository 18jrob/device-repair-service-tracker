package com.repairdesk.api.repository;

import com.repairdesk.api.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findByIdAndActiveTrue(Long id);
}