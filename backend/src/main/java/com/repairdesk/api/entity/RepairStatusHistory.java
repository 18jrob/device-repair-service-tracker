
package com.repairdesk.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "repair_status_history")
@Getter
@Setter
public class RepairStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private RepairStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepairStatus newStatus;

    @Column(nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repair_ticket_id", nullable = false)
    private RepairTicket repairTicket;
}
