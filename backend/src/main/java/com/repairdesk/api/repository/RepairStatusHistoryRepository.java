package com.repairdesk.api.repository;

import com.repairdesk.api.entity.RepairStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairStatusHistoryRepository
        extends JpaRepository<RepairStatusHistory, Long> {

    List<RepairStatusHistory> findByRepairTicketIdOrderByChangedAtDesc(Long repairTicketId);
}