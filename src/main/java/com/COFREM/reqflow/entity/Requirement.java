package com.COFREM.reqflow.entity;

import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.enums.RequirementPhase;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Requirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "glpi_id", nullable = false, unique = true)
    private Long glpiId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "glpi_status", length = 100)
    private String glpiStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "phase", nullable = false, length = 50)
    private RequirementPhase phase;

    @Enumerated(EnumType.STRING)
    @Column(name = "internal_status", nullable = false, length = 50)
    private InternalStatus internalStatus;

    @Column(name = "requester_name", length = 255)
    private String requesterName;

    @Column(name = "requester_email", length = 255)
    private String requesterEmail;

    @Column(name = "coordinator_user", length = 255)
    private String coordinatorUser;

    @Column(name = "lead_programmer_user", length = 255)
    private String leadProgrammerUser;

    @Column(name = "analyst_user", length = 255)
    private String analystUser;

    @Column(name = "tech_manager_user", length = 255)
    private String techManagerUser;

    @Column(name = "developer_user", length = 255)
    private String developerUser;

    @Column(name = "priority", length = 50)
    private String priority;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        if (this.phase == null) {
            this.phase = RequirementPhase.PRE_ANALYSIS;
        }

        if (this.internalStatus == null) {
            this.internalStatus = InternalStatus.GLPI_IMPORTED;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}