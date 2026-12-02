package com.academic.zkp.repository;

import com.academic.zkp.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByCompany_CompanyId(Long companyId);
    boolean existsByCompany_CompanyIdAndBranchNameIgnoreCaseAndLocationIgnoreCase(Long companyId, String branchName, String location);
    Optional<Branch> findByCompany_CompanyIdAndBranchNameIgnoreCaseAndLocationIgnoreCase(Long companyId, String branchName, String location);
}
