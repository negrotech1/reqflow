package com.COFREM.reqflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "requirement_signatures")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequirementSignature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requirement_id", nullable = false)
    private Long requirementId;

    @Column(name = "signer_name", nullable = false, length = 255)
    private String signerName;

    @Column(name = "signer_role", nullable = false, length = 100)
    private String signerRole;

    @Column(name = "signed_at", nullable = false)
    private LocalDateTime signedAt;

    @Column(name = "accepted", nullable = false)
    private Boolean accepted;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @PrePersist
    public void prePersist() {
        if (this.signedAt == null) {
            this.signedAt = LocalDateTime.now();
        }
    }
}
