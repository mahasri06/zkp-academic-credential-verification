-- ============================================================================
-- Policy-Driven Zero-Knowledge Academic Credential Verification Schema
-- Target Database Engine: MySQL 8.0+ (InnoDB, utf8mb4_unicode_ci)
-- ============================================================================

-- 1. Companies Table
-- Enforces globally unique company_name (case-insensitive in utf8mb4_unicode_ci)
CREATE TABLE IF NOT EXISTS companies (
    company_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    website VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_company_name UNIQUE (company_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Branches Table (1 Company : N Branches)
-- Composite uniqueness on (company_id, branch_name, location)
CREATE TABLE IF NOT EXISTS branches (
    branch_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    branch_name VARCHAR(100) NOT NULL,
    location VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    email VARCHAR(100),
    phone VARCHAR(20),
    CONSTRAINT uk_branch_company_name_loc UNIQUE (company_id, branch_name, location),
    CONSTRAINT fk_branch_company FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE RESTRICT,
    INDEX idx_branch_company (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Job Openings Table (1 Branch : N Job Openings)
CREATE TABLE IF NOT EXISTS job_openings (
    job_opening_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    job_title VARCHAR(100) NOT NULL,
    job_description TEXT,
    employment_type VARCHAR(30),
    work_mode VARCHAR(30),
    vacancies INT,
    application_deadline TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    CONSTRAINT fk_job_branch FOREIGN KEY (branch_id) REFERENCES branches(branch_id) ON DELETE RESTRICT,
    INDEX idx_job_branch (branch_id),
    INDEX idx_job_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Eligibility Policies Table (1 Job Opening : N Eligibility Policies)
-- Composite uniqueness on (policy_id, policy_version)
CREATE TABLE IF NOT EXISTS eligibility_policies (
    policy_version_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_id BIGINT NOT NULL,
    job_opening_id BIGINT NOT NULL,
    policy_version BIGINT NOT NULL DEFAULT 1,
    requirements JSON,
    policy_commitment VARCHAR(78) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_policy_version CHECK (policy_version BETWEEN 1 AND 4294967295),
    CONSTRAINT uk_policy_id_version UNIQUE (policy_id, policy_version),
    CONSTRAINT fk_policy_job FOREIGN KEY (job_opening_id) REFERENCES job_openings(job_opening_id) ON DELETE RESTRICT,
    INDEX idx_policy_commitment (policy_commitment),
    INDEX idx_policy_job (job_opening_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Students Table
-- Unique on email and college_student_id
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    college_student_id VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_student_email UNIQUE (email),
    CONSTRAINT uk_student_college_id UNIQUE (college_student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Student Applications Table (Student applying to Job Opening)
-- Unique on (student_id, job_opening_id) to prevent duplicate applications
CREATE TABLE IF NOT EXISTS student_applications (
    application_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    job_opening_id BIGINT NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    application_status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_job_opening UNIQUE (student_id, job_opening_id),
    CONSTRAINT uk_application_student UNIQUE (application_id, student_id),
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE RESTRICT,
    CONSTRAINT fk_app_job FOREIGN KEY (job_opening_id) REFERENCES job_openings(job_opening_id) ON DELETE RESTRICT,
    INDEX idx_app_student (student_id),
    INDEX idx_app_job (job_opening_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Verification Sessions Table (Interactive ZKP Challenge Session)
-- Unique on (student_id, session_nonce) to ensure nonces are single-use per student
CREATE TABLE IF NOT EXISTS verification_sessions (
    session_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    policy_version_id BIGINT NOT NULL,
    policy_id_snapshot BIGINT NOT NULL,
    policy_version_snapshot BIGINT NOT NULL,
    policy_commitment VARCHAR(78) NOT NULL,
    session_nonce VARCHAR(78) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    session_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    attempt_number INT NOT NULL DEFAULT 1,
    CONSTRAINT uk_student_session_nonce UNIQUE (student_id, session_nonce),
    CONSTRAINT chk_attempt_number CHECK (attempt_number >= 1),
    CONSTRAINT fk_session_app_student FOREIGN KEY (application_id, student_id) 
        REFERENCES student_applications(application_id, student_id) ON DELETE RESTRICT,
    CONSTRAINT fk_session_policy FOREIGN KEY (policy_version_id) 
        REFERENCES eligibility_policies(policy_version_id) ON DELETE RESTRICT,
    INDEX idx_session_nonce (session_nonce),
    INDEX idx_session_policy_version (policy_version_id),
    INDEX idx_session_application (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Verification Results Table (1 Session : 1 Result)
-- Unique on session_id to guarantee exactly one final result per session
CREATE TABLE IF NOT EXISTS verification_results (
    result_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    verification_status VARCHAR(20) NOT NULL,
    failure_reason VARCHAR(500),
    verified_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verification_duration BIGINT,
    CONSTRAINT uk_result_session_id UNIQUE (session_id),
    CONSTRAINT fk_result_session FOREIGN KEY (session_id) REFERENCES verification_sessions(session_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    application_id BIGINT NOT NULL,
    notification_type VARCHAR(30) NOT NULL,
    message TEXT NOT NULL,
    notification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at TIMESTAMP NULL,
    last_error VARCHAR(500),
    CONSTRAINT chk_retry_count CHECK (retry_count >= 0),
    CONSTRAINT fk_notif_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE RESTRICT,
    CONSTRAINT fk_notif_app FOREIGN KEY (application_id) REFERENCES student_applications(application_id) ON DELETE RESTRICT,
    INDEX idx_notif_student (student_id),
    INDEX idx_notif_app (application_id),
    INDEX idx_notif_status (notification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
