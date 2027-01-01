package com.repairdesk.api.repository;

import java.util.List;
import com.repairdesk.api.entity.RepairTicket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairTicketRepository extends JpaRepository<RepairTicket, Long> {

    List<RepairTicket> findByAssignedTechnicianId(Long technicianId);

}