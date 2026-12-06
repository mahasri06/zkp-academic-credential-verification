package com.academic.zkp;

import com.academic.zkp.entity.*;
import com.academic.zkp.entity.enums.*;
import com.academic.zkp.repository.*;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class JpaMySqlIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private JobOpeningRepository jobOpeningRepository;

    @Autowired
    private EligibilityPolicyRepository eligibilityPolicyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentApplicationRepository studentApplicationRepository;

    @Autowired
    private VerificationSessionRepository verificationSessionRepository;

    @Autowired
    private VerificationResultRepository verificationResultRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void contextLoadsAndEntityManagerInitializesAgainstMySql() throws Exception {
        assertThat(applicationContext).isNotNull();
        assertThat(entityManagerFactory).isNotNull();
        assertThat(entityManagerFactory.isOpen()).isTrue();

        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(2)).isTrue();
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualToIgnoringCase("MySQL");
            assertThat(connection.getCatalog()).isEqualTo("academic_zkp");
        }
    }

    @Test
    @Transactional
    void shouldPersistAndRetrieveFullEntityGraph() {
        Company company = new Company();
        company.setCompanyName("Synthetic Tech Corp");
        company.setEmail("hr@synthetic-tech.invalid");
        company.setStatus(CompanyStatus.ACTIVE);
        company = companyRepository.saveAndFlush(company);

        Branch branch = new Branch();
        branch.setCompany(company);
        branch.setBranchName("Engineering Hub");
        branch.setLocation("Bengaluru");
        branch = branchRepository.saveAndFlush(branch);

        JobOpening opening = new JobOpening();
        opening.setBranch(branch);
        opening.setJobTitle("Backend Engineer");
        opening.setEmploymentType(EmploymentType.FULL_TIME);
        opening.setWorkMode(WorkMode.HYBRID);
        opening.setVacancies(5);
        opening.setStatus(JobOpeningStatus.OPEN);
        opening = jobOpeningRepository.saveAndFlush(opening);

        EligibilityPolicy policy = new EligibilityPolicy();
        policy.setPolicyId(1001L);
        policy.setJobOpening(opening);
        policy.setPolicyVersion(1L);
        policy.setRequirements("{\"min_cgpa\":750,\"expected_branch\":101,\"expected_degree\":1}");
        policy.setPolicyCommitment("5897197218632289732648466379617052947848503139456971851739139381929576877198");
        policy.setActive(true);
        policy = eligibilityPolicyRepository.saveAndFlush(policy);

        Student student = new Student();
        student.setFullName("Synthetic Candidate");
        student.setEmail("candidate1@synthetic.invalid");
        student.setCollegeStudentId("SYNTH-2026-001");
        student.setStatus(StudentStatus.ACTIVE);
        student = studentRepository.saveAndFlush(student);

        StudentApplication application = new StudentApplication();
        application.setStudent(student);
        application.setJobOpening(opening);
        application.setApplicationStatus(ApplicationStatus.APPLIED);
        application = studentApplicationRepository.saveAndFlush(application);

        VerificationSession session = new VerificationSession();
        session.setApplication(application);
        session.setStudent(student);
        session.setPolicy(policy);
        session.setPolicyIdSnapshot(policy.getPolicyId());
        session.setPolicyVersionSnapshot(policy.getPolicyVersion());
        session.setPolicyCommitment(policy.getPolicyCommitment());
        session.setSessionNonce("123456789012345678901234567890");
        session.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        session.setSessionStatus(SessionStatus.PENDING);
        session.setAttemptNumber(1);
        session = verificationSessionRepository.saveAndFlush(session);

        VerificationResult result = new VerificationResult();
        result.setSession(session);
        result.setVerificationStatus(VerificationStatus.SUCCESS);
        result.setVerificationDuration(42L);
        result = verificationResultRepository.saveAndFlush(result);

        Notification notification = new Notification();
        notification.setStudent(student);
        notification.setApplication(application);
        notification.setNotificationType(NotificationType.PROOF_VERIFIED);
        notification.setMessage("Proof verified successfully.");
        notification.setNotificationStatus(NotificationStatus.PENDING);
        notification = notificationRepository.saveAndFlush(notification);

        Optional<EligibilityPolicy> loadedPolicy = eligibilityPolicyRepository.findByPolicyIdAndPolicyVersion(1001L, 1L);
        assertThat(loadedPolicy).isPresent();
        assertThat(loadedPolicy.get().getPolicyCommitment()).isEqualTo(policy.getPolicyCommitment());
        assertThat(eligibilityPolicyRepository.findByJobOpening_JobOpeningIdAndActiveTrue(opening.getJobOpeningId())).isPresent();

        Optional<StudentApplication> loadedApp = studentApplicationRepository.findByApplicationIdAndStudent_StudentId(
                application.getApplicationId(), student.getStudentId());
        assertThat(loadedApp).isPresent();

        Optional<VerificationResult> loadedResult = verificationResultRepository.findBySession_SessionId(session.getSessionId());
        assertThat(loadedResult).isPresent();
        assertThat(loadedResult.get().getVerificationStatus()).isEqualTo(VerificationStatus.SUCCESS);

        List<Notification> pendingNotifications = notificationRepository.findByNotificationStatus(NotificationStatus.PENDING);
        assertThat(pendingNotifications).extracting(Notification::getNotificationId).contains(notification.getNotificationId());
    }

    @Test
    @Transactional
    void shouldNormalizeAndEnforceCaseInsensitiveCompanyUniqueness() {
        Company first = new Company();
        first.setCompanyName("  Synthetic Alpha Corp  ");
        first.setStatus(CompanyStatus.ACTIVE);
        first = companyRepository.saveAndFlush(first);

        assertThat(first.getCompanyName()).isEqualTo("Synthetic Alpha Corp");
        assertThat(companyRepository.existsByCompanyNameIgnoreCase("synthetic alpha corp")).isTrue();

        Company duplicate = new Company();
        duplicate.setCompanyName("synthetic alpha corp");
        duplicate.setStatus(CompanyStatus.ACTIVE);

        assertThrows(DataIntegrityViolationException.class, () -> companyRepository.saveAndFlush(duplicate));
    }

    @Test
    @Transactional
    void shouldNormalizeAndEnforceCaseInsensitiveStudentEmailUniqueness() {
        Student first = new Student();
        first.setFullName("  Synthetic Student  ");
        first.setEmail("  SYNTH.STUDENT@EXAMPLE.INVALID  ");
        first.setCollegeStudentId("  SYNTH-ID-100  ");
        first.setStatus(StudentStatus.ACTIVE);
        first = studentRepository.saveAndFlush(first);

        assertThat(first.getEmail()).isEqualTo("synth.student@example.invalid");
        assertThat(first.getCollegeStudentId()).isEqualTo("SYNTH-ID-100");
        assertThat(studentRepository.existsByEmailIgnoreCase("SYNTH.STUDENT@example.invalid")).isTrue();

        Student duplicateEmail = new Student();
        duplicateEmail.setFullName("Other Student");
        duplicateEmail.setEmail("Synth.Student@Example.Invalid");
        duplicateEmail.setCollegeStudentId("SYNTH-ID-101");
        duplicateEmail.setStatus(StudentStatus.ACTIVE);

        assertThrows(DataIntegrityViolationException.class, () -> studentRepository.saveAndFlush(duplicateEmail));
    }

    @Test
    @Transactional
    void shouldEnforceCompositeBranchUniquenessWithinSameCompany() {
        Company company = new Company();
        company.setCompanyName("Synthetic Branch Corp");
        company = companyRepository.saveAndFlush(company);

        Branch first = new Branch();
        first.setCompany(company);
        first.setBranchName("  Main Campus  ");
        first.setLocation("  Hyderabad  ");
        first = branchRepository.saveAndFlush(first);

        assertThat(first.getBranchName()).isEqualTo("Main Campus");
        assertThat(branchRepository.existsByCompany_CompanyIdAndBranchNameIgnoreCaseAndLocationIgnoreCase(
                company.getCompanyId(), "main campus", "HYDERABAD")).isTrue();

        Branch duplicate = new Branch();
        duplicate.setCompany(company);
        duplicate.setBranchName("main campus");
        duplicate.setLocation("hyderabad");

        assertThrows(DataIntegrityViolationException.class, () -> branchRepository.saveAndFlush(duplicate));
    }

    @Test
    @Transactional
    void shouldEnforceCompositeForeignKeyOwnershipOnVerificationSession() {
        Company company = new Company();
        company.setCompanyName("Synthetic Composite FK Corp");
        company = companyRepository.saveAndFlush(company);

        Branch branch = new Branch();
        branch.setCompany(company);
        branch.setBranchName("Core Branch");
        branch.setLocation("Pune");
        branch = branchRepository.saveAndFlush(branch);

        JobOpening opening = new JobOpening();
        opening.setBranch(branch);
        opening.setJobTitle("Security Engineer");
        opening = jobOpeningRepository.saveAndFlush(opening);

        EligibilityPolicy policy = new EligibilityPolicy();
        policy.setPolicyId(2001L);
        policy.setJobOpening(opening);
        policy.setPolicyVersion(1L);
        policy.setPolicyCommitment("111111111111111111111111111111");
        policy = eligibilityPolicyRepository.saveAndFlush(policy);

        Student ownerStudent = new Student();
        ownerStudent.setFullName("Owner Student");
        ownerStudent.setEmail("owner.student@example.invalid");
        ownerStudent.setCollegeStudentId("SYNTH-OWN-1");
        ownerStudent = studentRepository.saveAndFlush(ownerStudent);

        Student otherStudent = new Student();
        otherStudent.setFullName("Other Student");
        otherStudent.setEmail("other.student@example.invalid");
        otherStudent.setCollegeStudentId("SYNTH-OTH-2");
        otherStudent = studentRepository.saveAndFlush(otherStudent);

        StudentApplication application = new StudentApplication();
        application.setStudent(ownerStudent);
        application.setJobOpening(opening);
        application = studentApplicationRepository.saveAndFlush(application);

        VerificationSession mismatchedSession = new VerificationSession();
        mismatchedSession.setApplication(application);
        mismatchedSession.setStudent(otherStudent);
        mismatchedSession.setPolicy(policy);
        mismatchedSession.setPolicyIdSnapshot(policy.getPolicyId());
        mismatchedSession.setPolicyVersionSnapshot(policy.getPolicyVersion());
        mismatchedSession.setPolicyCommitment(policy.getPolicyCommitment());
        mismatchedSession.setSessionNonce("987654321098765432109876543210");
        mismatchedSession.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        assertThrows(DataIntegrityViolationException.class,
                () -> verificationSessionRepository.saveAndFlush(mismatchedSession));
    }

    @Test
    @Transactional
    void shouldEnforceUniqueVerificationResultPerSession() {
        Company company = new Company();
        company.setCompanyName("Synthetic Result Corp");
        company = companyRepository.saveAndFlush(company);

        Branch branch = new Branch();
        branch.setCompany(company);
        branch.setBranchName("Result Branch");
        branch.setLocation("Chennai");
        branch = branchRepository.saveAndFlush(branch);

        JobOpening opening = new JobOpening();
        opening.setBranch(branch);
        opening.setJobTitle("ZKP Researcher");
        opening = jobOpeningRepository.saveAndFlush(opening);

        EligibilityPolicy policy = new EligibilityPolicy();
        policy.setPolicyId(3001L);
        policy.setJobOpening(opening);
        policy.setPolicyVersion(1L);
        policy.setPolicyCommitment("222222222222222222222222222222");
        policy = eligibilityPolicyRepository.saveAndFlush(policy);

        Student student = new Student();
        student.setFullName("Result Candidate");
        student.setEmail("result.candidate@example.invalid");
        student.setCollegeStudentId("SYNTH-RES-1");
        student = studentRepository.saveAndFlush(student);

        StudentApplication application = new StudentApplication();
        application.setStudent(student);
        application.setJobOpening(opening);
        application = studentApplicationRepository.saveAndFlush(application);

        VerificationSession session = new VerificationSession();
        session.setApplication(application);
        session.setStudent(student);
        session.setPolicy(policy);
        session.setPolicyIdSnapshot(policy.getPolicyId());
        session.setPolicyVersionSnapshot(policy.getPolicyVersion());
        session.setPolicyCommitment(policy.getPolicyCommitment());
        session.setSessionNonce("555555555555555555555555555555");
        session.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        session = verificationSessionRepository.saveAndFlush(session);

        VerificationResult firstResult = new VerificationResult();
        firstResult.setSession(session);
        firstResult.setVerificationStatus(VerificationStatus.SUCCESS);
        verificationResultRepository.saveAndFlush(firstResult);

        VerificationResult duplicateResult = new VerificationResult();
        duplicateResult.setSession(session);
        duplicateResult.setVerificationStatus(VerificationStatus.FAILED);

        assertThrows(DataIntegrityViolationException.class,
                () -> verificationResultRepository.saveAndFlush(duplicateResult));
    }
}
