package com.COFREM.reqflow.entity;

import com.COFREM.reqflow.enums.CommitteeDecision;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "requirement_committee_decisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequirementCommitteeDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requirement_id", nullable = false)
    private Long requirementId;

    @Column(name = "coordinator_user", length = 255)
    private String coordinatorUser;

    @Column(name = "manager_user", length = 255)
    private String managerUser;

    @Column(name = "analyst_user", length = 255)
    private String analystUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 50)
    private CommitteeDecision decision;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "decided_at", nullable = false)
    private LocalDateTime decidedAt;

    @PrePersist
    public void prePersist() {
        if (this.decidedAt == null) {
            this.decidedAt = LocalDateTime.now();
        }
    }
}
