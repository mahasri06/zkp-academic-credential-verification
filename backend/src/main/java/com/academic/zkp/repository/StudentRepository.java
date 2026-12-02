package com.academic.zkp.repository;

import com.academic.zkp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    Optional<Student> findByCollegeStudentId(String collegeStudentId);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCollegeStudentId(String collegeStudentId);
}
