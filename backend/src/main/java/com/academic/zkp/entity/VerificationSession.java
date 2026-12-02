package com.academic.zkp.entity;

import com.academic.zkp.entity.enums.SessionStatus;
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
    name = "verification_sessions",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_session_nonce", columnNames = {"student_id", "session_nonce"})
    },
    indexes = {
        @Index(name = "idx_session_nonce", columnList = "session_nonce"),
        @Index(name = "idx_session_policy_version", columnList = "policy_version_id"),
        @Index(name = "idx_session_application", columnList = "application_id")
    }
)
public class VerificationSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    private Long sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private StudentApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_version_id", nullable = false)
    private EligibilityPolicy policy;

    @Column(name = "policy_id_snapshot", nullable = false)
    private Long policyIdSnapshot;

    @Column(name = "policy_version_snapshot", nullable = false)
    private Long policyVersionSnapshot;

    @Column(name = "policy_commitment", nullable = false, length = 78)
    private String policyCommitment;

    @Column(name = "session_nonce", nullable = false, length = 78)
    private String sessionNonce;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_status", nullable = false, length = 20)
    private SessionStatus sessionStatus = SessionStatus.PENDING;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber = 1;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.sessionStatus == null) {
            this.sessionStatus = SessionStatus.PENDING;
        }
        if (this.attemptNumber == null) {
            this.attemptNumber = 1;
        }
    }
}
