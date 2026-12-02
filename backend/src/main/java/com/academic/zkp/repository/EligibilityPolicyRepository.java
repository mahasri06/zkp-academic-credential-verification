package com.academic.zkp.repository;

import com.academic.zkp.entity.EligibilityPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EligibilityPolicyRepository extends JpaRepository<EligibilityPolicy, Long> {

    Optional<EligibilityPolicy> findByPolicyIdAndPolicyVersion(Long policyId, Long policyVersion);

    Optional<EligibilityPolicy> findByJobOpening_JobOpeningIdAndActiveTrue(Long jobOpeningId);

    List<EligibilityPolicy> findByPolicyId(Long policyId);

    List<EligibilityPolicy> findByJobOpening_JobOpeningId(Long jobOpeningId);

    List<EligibilityPolicy> findByPolicyCommitment(String policyCommitment);

    List<EligibilityPolicy> findByActiveTrue();
}
