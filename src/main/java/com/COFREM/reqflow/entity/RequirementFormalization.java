package com.COFREM.reqflow.entity;

import com.COFREM.reqflow.enums.RequestType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "requirement_formalizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequirementFormalization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "requirement_id", nullable = false, unique = true)
    private Requirement requirement;

    @Column(name = "module_name", length = 255)
    private String moduleName;

    @Column(name = "system_name", length = 255)
    private String systemName;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", length = 50)
    private RequestType requestType;

    @Column(name = "request_type_other", length = 255)
    private String requestTypeOther;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "current_process", columnDefinition = "TEXT")
    private String currentProcess;

    @Column(name = "formal_description", columnDefinition = "TEXT")
    private String formalDescription;

    @Column(name = "justification", columnDefinition = "TEXT")
    private String justification;

    @Column(name = "coordinator_notes", columnDefinition = "TEXT")
    private String coordinatorNotes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
