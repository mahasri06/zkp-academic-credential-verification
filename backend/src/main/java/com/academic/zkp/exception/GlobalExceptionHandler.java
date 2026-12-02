package com.academic.zkp.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(DuplicateResourceException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Duplicate Resource",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        String rootMsg = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();
        String userFriendlyMsg = translateConstraintViolation(rootMsg);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Conflict / Unique Constraint Violation",
                userFriendlyMsg
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    private String translateConstraintViolation(String msg) {
        if (msg == null) {
            return "A record with matching unique values already exists.";
        }
        String lower = msg.toLowerCase();
        if (lower.contains("uk_company_name")) {
            return "A company with this name already exists.";
        } else if (lower.contains("uk_branch_company_name_loc")) {
            return "A branch with this name and location already exists for this company.";
        } else if (lower.contains("uk_student_email")) {
            return "A student with this email address is already registered.";
        } else if (lower.contains("uk_student_college_id")) {
            return "A student with this college ID is already registered.";
        } else if (lower.contains("uk_student_job_opening")) {
            return "An application for this student and job opening already exists.";
        } else if (lower.contains("uk_policy_id_version")) {
            return "This policy version already exists for the specified policy ID.";
        } else if (lower.contains("uk_student_session_nonce")) {
            return "A verification session with this nonce has already been issued for this student.";
        } else if (lower.contains("uk_result_session_id")) {
            return "A verification result has already been recorded for this session.";
        } else if (lower.contains("duplicate entry")) {
            return "Duplicate entry detected: a record with identical unique attributes already exists.";
        }
        return "Database constraint violation: duplicate record detected.";
    }
}
