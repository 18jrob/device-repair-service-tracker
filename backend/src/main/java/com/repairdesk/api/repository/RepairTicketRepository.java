package com.repairdesk.api.repository;

import com.repairdesk.api.entity.RepairTicket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairTicketRepository extends JpaRepository<RepairTicket, Long> {

}