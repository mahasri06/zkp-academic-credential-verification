package com.academic.zkp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
    name = "eligibility_policies",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_policy_id_version", columnNames = {"policy_id", "policy_version"})
    },
    indexes = {
        @Index(name = "idx_policy_commitment", columnList = "policy_commitment"),
        @Index(name = "idx_policy_job_opening", columnList = "job_opening_id")
    }
)
public class EligibilityPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_version_id")
    private Long policyVersionId;

    @Column(name = "policy_id", nullable = false)
    private Long policyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_opening_id", nullable = false)
    private JobOpening jobOpening;

    @Column(name = "policy_version", nullable = false)
    private Long policyVersion = 1L;

    @Column(name = "requirements", columnDefinition = "JSON")
    private String requirements;

    @Column(name = "policy_commitment", nullable = false, length = 78)
    private String policyCommitment;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.active == null) {
            this.active = true;
        }
        if (this.policyVersion == null) {
            this.policyVersion = 1L;
        }
    }
}
