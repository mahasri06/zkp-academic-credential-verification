package com.academic.zkp.repository;

import com.academic.zkp.entity.StudentApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentApplicationRepository extends JpaRepository<StudentApplication, Long> {

    Optional<StudentApplication> findByStudent_StudentIdAndJobOpening_JobOpeningId(Long studentId, Long jobOpeningId);

    Optional<StudentApplication> findByApplicationIdAndStudent_StudentId(Long applicationId, Long studentId);

    boolean existsByStudent_StudentIdAndJobOpening_JobOpeningId(Long studentId, Long jobOpeningId);

    List<StudentApplication> findByStudent_StudentId(Long studentId);

    List<StudentApplication> findByJobOpening_JobOpeningId(Long jobOpeningId);
}
