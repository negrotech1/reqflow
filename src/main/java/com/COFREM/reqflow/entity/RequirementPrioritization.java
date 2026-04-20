package com.COFREM.reqflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "requirement_prioritizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequirementPrioritization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requirement_id", nullable = false, unique = true)
    private Long requirementId;

    @Column(name = "final_priority", nullable = false, length = 50)
    private String finalPriority;

    @Column(name = "estimated_effort", nullable = false, length = 100)
    private String estimatedEffort;

    @Column(name = "planning_comments", columnDefinition = "TEXT")
    private String planningComments;

    @Column(name = "prioritized_by", nullable = false, length = 255)
    private String prioritizedBy;

    @Column(name = "prioritized_at", nullable = false)
    private LocalDateTime prioritizedAt;

    @PrePersist
    public void prePersist() {
        if (this.prioritizedAt == null) {
            this.prioritizedAt = LocalDateTime.now();
        }
    }
}
