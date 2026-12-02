package com.academic.zkp.repository;

import com.academic.zkp.entity.VerificationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationSessionRepository extends JpaRepository<VerificationSession, Long> {

    Optional<VerificationSession> findBySessionNonce(String sessionNonce);

    Optional<VerificationSession> findByStudent_StudentIdAndSessionNonce(Long studentId, String sessionNonce);

    List<VerificationSession> findByApplication_ApplicationId(Long applicationId);

    List<VerificationSession> findByApplication_ApplicationIdOrderByAttemptNumberDesc(Long applicationId);

    long countByApplication_ApplicationId(Long applicationId);
}
