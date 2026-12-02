package com.academic.zkp.repository;

import com.academic.zkp.entity.JobOpening;
import com.academic.zkp.entity.enums.JobOpeningStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobOpeningRepository extends JpaRepository<JobOpening, Long> {
    List<JobOpening> findByBranch_BranchId(Long branchId);
    List<JobOpening> findByStatus(JobOpeningStatus status);
}
