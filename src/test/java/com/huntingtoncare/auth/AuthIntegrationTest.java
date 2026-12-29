package com.huntingtoncare.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huntingtoncare.security.RevokedTokenRepository;
import com.huntingtoncare.appointment.AppointmentRepository;
import com.huntingtoncare.chat.ChatConversationRepository;
import com.huntingtoncare.chat.ChatMessageRepository;
import com.huntingtoncare.consultation.ConsultationRepository;
import com.huntingtoncare.reports.MedicalDocumentRepository;
import com.huntingtoncare.caregiver.CaregiverConsentRepository;
import com.huntingtoncare.doctor.DoctorVerificationDecisionRepository;
import com.huntingtoncare.doctor.DemoDoctorSeeder;
import com.huntingtoncare.doctor.DoctorAvailabilityRepository;
import com.huntingtoncare.doctor.DoctorAvailability;
import com.huntingtoncare.doctor.DoctorProfile;
import com.huntingtoncare.doctor.DoctorProfileRepository;
import com.huntingtoncare.doctor.DoctorVerificationStatus;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import com.huntingtoncare.user.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AuthIntegrationTest.ResetNotifierTestConfiguration.class)
class AuthIntegrationTest {
    private static final String PASSWORD = "StrongPassword123!";
    private static final String DEMO_DOCTOR_EMAIL = "dr.isha@demo.huntingtoncare.local";
    private static final AtomicReference<String> RESET_URL = new AtomicReference<>();

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AppUserRepository users;
    @Autowired
    private DoctorProfileRepository doctorProfiles;
    @Autowired
    private DoctorAvailabilityRepository availability;
    @Autowired
    private DemoDoctorSeeder doctorSeeder;
    @Autowired
    private AppointmentRepository appointments;
    @Autowired
    private ChatConversationRepository chatConversations;
    @Autowired
    private ChatMessageRepository chatMessages;
    @Autowired
    private ConsultationRepository consultationRequests;
    @Autowired
    private MedicalDocumentRepository medicalDocuments;
    @Autowired
    private DoctorVerificationDecisionRepository verificationDecisions;
    @Autowired
    private CaregiverConsentRepository caregiverConsents;
    @Autowired
    private PasswordResetTokenRepository resetTokens;
    @Autowired
    private RevokedTokenRepository revokedTokens;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearDatabase() {
        chatMessages.deleteAll();
        chatConversations.deleteAll();
        consultationRequests.deleteAll();
        medicalDocuments.deleteAll();
        caregiverConsents.deleteAll();
        verificationDecisions.deleteAll();
        appointments.deleteAll();
        availability.deleteAll();
        doctorProfiles.deleteAll();
        resetTokens.deleteAll();
        revokedTokens.deleteAll();
        users.deleteAll();
        doctorSeeder.seed();
        RESET_URL.set(null);
    }

    @Test
    void demoDoctorSeederCanRunRepeatedlyWithoutCreatingDuplicateRecords() {
        long userCount = users.count();
        long doctorCount = doctorProfiles.count();
        long availabilityCount = availability.count();

        doctorSeeder.seed();
        doctorSeeder.seed();

        assertEquals(userCount, users.count());
        assertEquals(doctorCount, doctorProfiles.count());
        assertEquals(availabilityCount, availability.count());
        assertEquals(1, users.countByEmailIgnoreCase(DEMO_DOCTOR_EMAIL));
    }

    @Test
    void demoDoctorSeederCreatesMissingProfileForExistingUserWithoutChangingUser() {
        AppUser existingUser = users.findByEmailIgnoreCase(DEMO_DOCTOR_EMAIL).orElseThrow();
        String fullName = existingUser.getFullName();
        String passwordHash = existingUser.getPasswordHash();
        AppRole role = existingUser.getRole();

        availability.deleteAll();
        doctorProfiles.delete(doctorProfiles.findByUserId(existingUser.getId()).orElseThrow());

        doctorSeeder.seed();

        AppUser reusedUser = users.findByEmailIgnoreCase(DEMO_DOCTOR_EMAIL).orElseThrow();
        assertEquals(existingUser.getId(), reusedUser.getId());
        assertEquals(fullName, reusedUser.getFullName());
        assertEquals(passwordHash, reusedUser.getPasswordHash());
        assertEquals(role, reusedUser.getRole());
        assertEquals(1, users.countByEmailIgnoreCase(DEMO_DOCTOR_EMAIL));
        assertEquals(existingUser.getId(), doctorProfiles.findByUserId(reusedUser.getId()).orElseThrow()
                .getUser().getId());
    }

    @Test
    void demoDoctorSeederLeavesExistingUserAndDoctorProfileUnchanged() {
        AppUser existingUser = users.findByEmailIgnoreCase(DEMO_DOCTOR_EMAIL).orElseThrow();
        existingUser.setPasswordHash("existing-password-hash");
        users.save(existingUser);
        DoctorProfile existingProfile = doctorProfiles.findByUserId(existingUser.getId()).orElseThrow();
        existingProfile.setVerificationStatus(DoctorVerificationStatus.APPROVED);
        doctorProfiles.save(existingProfile);
        String fullName = existingUser.getFullName();
        String passwordHash = existingUser.getPasswordHash();
        String qualification = existingProfile.getQualification();
        String specialization = existingProfile.getSpecialization();
        int experienceYears = existingProfile.getExperienceYears();
        String profilePhotoUrl = existingProfile.getProfilePhotoUrl();
        String clinicName = existingProfile.getClinicName();
        String city = existingProfile.getCity();
        String bio = existingProfile.getBio();

        doctorSeeder.seed();

        AppUser reusedUser = users.findByEmailIgnoreCase(DEMO_DOCTOR_EMAIL).orElseThrow();
        DoctorProfile reusedProfile = doctorProfiles.findByUserId(reusedUser.getId()).orElseThrow();
        assertEquals(existingUser.getId(), reusedUser.getId());
        assertEquals(fullName, reusedUser.getFullName());
        assertEquals(passwordHash, reusedUser.getPasswordHash());
        assertEquals(existingProfile.getId(), reusedProfile.getId());
        assertEquals(DoctorVerificationStatus.APPROVED, reusedProfile.getVerificationStatus());
        assertEquals(qualification, reusedProfile.getQualification());
        assertEquals(specialization, reusedProfile.getSpecialization());
        assertEquals(experienceYears, reusedProfile.getExperienceYears());
        assertEquals(profilePhotoUrl, reusedProfile.getProfilePhotoUrl());
        assertEquals(clinicName, reusedProfile.getClinicName());
        assertEquals(city, reusedProfile.getCity());
        assertEquals(bio, reusedProfile.getBio());
        assertEquals(1, users.countByEmailIgnoreCase(DEMO_DOCTOR_EMAIL));
    }

    @Test
    void patientCanRegisterAndAccessProtectedProfile() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Sample Patient","email":"patient@example.org","password":"StrongPassword123!"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role", is("PATIENT")))
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(response).path("accessToken").asText();

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("patient@example.org")));
    }

    @Test
    void rejectsDuplicateRegistrationAndInvalidCredentials() throws Exception {
        register("patient@example.org");
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Another Patient","email":"PATIENT@example.org","password":"StrongPassword123!"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"patient@example.org","password":"WrongPassword123!"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error", is("Invalid email or password")));
    }

    @Test
    void doctorAndAdminCanAuthenticateWithTheirAssignedRoles() throws Exception {
        users.save(new AppUser("Doctor Demo", "doctor@example.org", passwordEncoder.encode(PASSWORD), AppRole.DOCTOR));
        users.save(new AppUser("Admin Demo", "admin@example.org", passwordEncoder.encode(PASSWORD), AppRole.ADMIN));

        login("doctor@example.org", "DOCTOR");
        login("admin@example.org", "ADMIN");
    }

    @Test
    void logoutRevokesTokenAndProtectedRouteRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        String token = register("logout@example.org");

        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationValidatesStrongPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Sample Patient","email":"patient@example.org","password":"weak"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void passwordResetChangesPasswordAndResetTokenCanOnlyBeUsedOnce() throws Exception {
        register("reset@example.org");

        mockMvc.perform(post("/api/v1/auth/password-reset/request").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"reset@example.org"}
                                """))
                .andExpect(status().isAccepted());
        String resetToken = UriComponentsBuilder.fromUriString(RESET_URL.get()).build()
                .getQueryParams().getFirst("token");
        String confirmRequest = objectMapper.createObjectNode().put("token", resetToken)
                .put("newPassword", "AnotherStrongPassword456!").toString();

        mockMvc.perform(post("/api/v1/auth/password-reset/confirm").contentType(MediaType.APPLICATION_JSON)
                        .content(confirmRequest))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"reset@example.org","password":"AnotherStrongPassword456!"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/auth/password-reset/confirm").contentType(MediaType.APPLICATION_JSON)
                        .content(confirmRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publicDoctorDirectoryReturnsVerifiedProfilesAndAvailability() throws Exception {
        String response = mockMvc.perform(get("/api/v1/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(5)))
                .andExpect(jsonPath("$[0].verificationStatus", is("VERIFIED_DEMO")))
                .andReturn().getResponse().getContentAsString();
        String doctorId = objectMapper.readTree(response).get(0).path("id").asText();

        mockMvc.perform(get("/api/v1/doctors/{doctorId}", doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").isNotEmpty())
                .andExpect(jsonPath("$.bio").isNotEmpty());
        mockMvc.perform(get("/api/v1/doctors/{doctorId}/availability", doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].available", is(true)));
        mockMvc.perform(get("/api/v1/doctors").param("q", "movement"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(4)));
    }

    @Test
    void appointmentSlotSupportsBookingDoctorDecisionCancellationAndRebooking() throws Exception {
        String firstPatientToken = register("first-patient@example.org");
        String secondPatientToken = register("second-patient@example.org");
        AppUser demoDoctor = users.findByEmailIgnoreCase("dr.anaya@demo.huntingtoncare.local").orElseThrow();
        DoctorProfile doctor = doctorProfiles.findByUserId(demoDoctor.getId()).orElseThrow();
        DoctorAvailability slot = availability.findAllByDoctorIdAndAvailableTrueAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAt(
                        doctor.getId(), java.time.Instant.now(), java.time.Instant.now().plusSeconds(30 * 24 * 60 * 60L))
                .get(0);
        String bookRequest = objectMapper.createObjectNode().put("doctorId", doctor.getId().toString())
                .put("availabilityId", slot.getId().toString()).toString();

        String firstAppointment = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + firstPatientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(bookRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("REQUESTED")))
                .andReturn().getResponse().getContentAsString();
        String firstAppointmentId = objectMapper.readTree(firstAppointment).path("id").asText();
        mockMvc.perform(post("/api/v1/appointments").header("Authorization", "Bearer " + secondPatientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(bookRequest))
                .andExpect(status().isConflict());

        String doctorLogin = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.createObjectNode().put("email", demoDoctor.getEmail())
                                .put("password", "TGUrciSAN562Eov7KXMS-Or_704ZTCrh!aA9").toString()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String doctorToken = objectMapper.readTree(doctorLogin).path("accessToken").asText();
        mockMvc.perform(post("/api/v1/appointments/{id}/decision", firstAppointmentId)
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"REJECTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("REJECTED")));

        String secondAppointment = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + secondPatientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(bookRequest))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String secondAppointmentId = objectMapper.readTree(secondAppointment).path("id").asText();
        mockMvc.perform(post("/api/v1/appointments/{id}/decision", secondAppointmentId)
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"ACCEPTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACCEPTED")));
        mockMvc.perform(post("/api/v1/appointments/{id}/cancel", secondAppointmentId)
                        .header("Authorization", "Bearer " + secondPatientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));
        mockMvc.perform(post("/api/v1/appointments").header("Authorization", "Bearer " + firstPatientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(bookRequest))
                .andExpect(status().isCreated());
    }

    @Test
    void acceptedAppointmentChatIsAvailableOnlyToItsParticipants() throws Exception {
        String patientToken = register("chat-patient@example.org");
        String outsiderToken = register("chat-outsider@example.org");
        AppUser doctorUser = users.findByEmailIgnoreCase("dr.anaya@demo.huntingtoncare.local").orElseThrow();
        DoctorProfile doctor = doctorProfiles.findByUserId(doctorUser.getId()).orElseThrow();
        DoctorAvailability slot = availability.findAllByDoctorIdAndAvailableTrueAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAt(
                        doctor.getId(), java.time.Instant.now(), java.time.Instant.now().plusSeconds(30 * 24 * 60 * 60L))
                .get(0);
        String booking = objectMapper.createObjectNode().put("doctorId", doctor.getId().toString())
                .put("availabilityId", slot.getId().toString()).toString();
        String appointmentJson = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(booking))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String appointmentId = objectMapper.readTree(appointmentJson).path("id").asText();
        String openRequest = objectMapper.createObjectNode().put("appointmentId", appointmentId).toString();

        mockMvc.perform(post("/api/v1/chat/conversations").header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(openRequest))
                .andExpect(status().isConflict());
        String doctorLogin = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.createObjectNode().put("email", doctorUser.getEmail())
                                .put("password", "TGUrciSAN562Eov7KXMS-Or_704ZTCrh!aA9").toString()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String doctorToken = objectMapper.readTree(doctorLogin).path("accessToken").asText();
        mockMvc.perform(post("/api/v1/appointments/{id}/decision", appointmentId)
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"ACCEPTED\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/chat/conversations").header("Authorization", "Bearer " + outsiderToken)
                        .contentType(MediaType.APPLICATION_JSON).content(openRequest))
                .andExpect(status().isForbidden());

        String conversationJson = mockMvc.perform(post("/api/v1/chat/conversations")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content(openRequest))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String conversationId = objectMapper.readTree(conversationJson).path("id").asText();
        mockMvc.perform(post("/api/v1/chat/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Hello, doctor.\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/chat/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content", is("Hello, doctor.")));
        mockMvc.perform(get("/api/v1/chat/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void doctorApplicationRemainsPendingUntilAdminApproval() throws Exception {
        users.save(new AppUser("Admin Demo", "reviewer@example.org", passwordEncoder.encode(PASSWORD), AppRole.ADMIN));
        String adminLogin = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.createObjectNode().put("email", "reviewer@example.org")
                                .put("password", PASSWORD).toString()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String adminToken = objectMapper.readTree(adminLogin).path("accessToken").asText();

        String application = mockMvc.perform(post("/api/v1/doctor-verification/applications")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"fullName":"Doctor Applicant","email":"applicant@example.org","password":"DoctorStrong123!",
                                "qualification":"MBBS and MD Neurology","specialization":"Movement Disorders",
                                "experienceYears":7,"clinicName":"Demo Clinic","city":"Pune",
                                "bio":"Fictional applicant profile for verification workflow testing."}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.verificationStatus", is("PENDING")))
                .andReturn().getResponse().getContentAsString();
        String doctorId = objectMapper.readTree(application).path("doctorProfileId").asText();

        mockMvc.perform(get("/api/v1/doctor-verification/admin/applications")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(1)));
        mockMvc.perform(post("/api/v1/doctor-verification/admin/applications/{id}/decision", doctorId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"APPROVED\",\"reason\":\"Reviewed for demo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));

        String doctorLogin = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"applicant@example.org","password":"DoctorStrong123!"}
                                """))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        mockMvc.perform(get("/api/v1/doctor-verification/me")
                        .header("Authorization", "Bearer " + objectMapper.readTree(doctorLogin).path("accessToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));
    }

    @Test
    void caregiverCanOnlyViewPatientDataAfterExplicitConsentAndRevocationRemovesAccess() throws Exception {
        String patientToken = register("consenting-patient@example.org");
        String patientProfile = mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String patientId = objectMapper.readTree(patientProfile).path("id").asText();
        String caregiverJson = mockMvc.perform(post("/api/v1/caregivers/register")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"fullName":"Care Partner","email":"caregiver@example.org","password":"CaregiverStrong123!"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role", is("CAREGIVER")))
                .andReturn().getResponse().getContentAsString();
        String caregiverToken = objectMapper.readTree(caregiverJson).path("accessToken").asText();

        String consentJson = mockMvc.perform(post("/api/v1/caregivers/links")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"caregiverEmail":"caregiver@example.org","canViewReports":true,"canViewAppointments":false}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.canViewReports", is(true)))
                .andReturn().getResponse().getContentAsString();
        String consentId = objectMapper.readTree(consentJson).path("id").asText();
        mockMvc.perform(get("/api/v1/reports").param("patientId", patientId)
                        .header("Authorization", "Bearer " + caregiverToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/caregivers/links/{id}/revoke", consentId)
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/reports").param("patientId", patientId)
                        .header("Authorization", "Bearer " + caregiverToken))
                .andExpect(status().isForbidden());
    }

    private String register(String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.createObjectNode().put("fullName", "Sample Patient")
                                .put("email", email).put("password", PASSWORD).toString()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("accessToken").asText();
    }

    private void login(String email, String role) throws Exception {
        JsonNode response = objectMapper.readTree(mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.createObjectNode().put("email", email).put("password", PASSWORD).toString()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertEquals(role, response.path("user").path("role").asText());
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ResetNotifierTestConfiguration {
        @Bean
        @Primary
        PasswordResetNotifier testPasswordResetNotifier() {
            return (email, resetUrl) -> RESET_URL.set(resetUrl);
        }
    }
}