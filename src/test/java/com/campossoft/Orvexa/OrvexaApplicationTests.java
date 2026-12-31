package com.campossoft.orvexa;

import com.campossoft.orvexa.users.entity.OrganizationMembership;
import com.campossoft.orvexa.users.entity.User;
import com.campossoft.orvexa.users.enums.OrganizationRole;
import com.campossoft.orvexa.users.repository.OrganizationMembershipRepository;
import com.campossoft.orvexa.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class OrvexaApplicationTests {

    private static final String TEST_PASSWORD = "integration-test-password";

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("DB_URL", POSTGRES::getJdbcUrl);
        registry.add("DB_USERNAME", POSTGRES::getUsername);
        registry.add("DB_PASSWORD", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Environment environment;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganizationMembershipRepository membershipRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registrationPersistsHashedPasswordAndAuthenticatesFromDatabase() throws Exception {
        String email = uniqueEmail();
        User user = register(email);

        assertNotEquals(TEST_PASSWORD, user.getPasswordHash());
        assertTrue(passwordEncoder.matches(TEST_PASSWORD, user.getPasswordHash()));

        mockMvc.perform(get("/api/users/me").with(httpBasic(email, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void registrationIsPublicOverHttp() throws Exception {
        String email = uniqueEmail();
        int port = environment.getRequiredProperty("local.server.port", Integer.class);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:%d/api/users".formatted(port)))
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .POST(HttpRequest.BodyPublishers.ofString(userJson(email)))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(201, response.statusCode());
    }

    @Test
    void organizationCreatorOwnsOrganizationAndMemberAccessIsScoped() throws Exception {
        String ownerEmail = uniqueEmail();
        String memberEmail = uniqueEmail();
        String outsiderEmail = uniqueEmail();
        User owner = register(ownerEmail);
        User member = register(memberEmail);
        register(outsiderEmail);
        UUID organizationId = createOrganization(ownerEmail);

        OrganizationMembership ownerMembership = membershipRepository
                .findByUser_IdAndOrganization_IdAndActiveTrue(owner.getId(), organizationId)
                .orElseThrow();
        assertEquals(OrganizationRole.OWNER, ownerMembership.getRole());

        mockMvc.perform(post("/api/organizations/{organizationId}/users", organizationId)
                        .with(httpBasic(ownerEmail, TEST_PASSWORD))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","role":"TECHNICIAN"}
                                """.formatted(memberEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("TECHNICIAN"));

        mockMvc.perform(get("/api/organizations/{organizationId}/users", organizationId)
                        .with(httpBasic(memberEmail, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/organizations/{organizationId}/users", organizationId)
                        .with(httpBasic(outsiderEmail, TEST_PASSWORD)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/organizations/{organizationId}/users", organizationId)
                        .with(httpBasic(memberEmail, TEST_PASSWORD))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","role":"VIEWER"}
                                """.formatted(outsiderEmail)))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/organizations/{organizationId}/users/{userId}",
                        organizationId, member.getId())
                        .with(httpBasic(ownerEmail, TEST_PASSWORD))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Updated","lastName":"Member"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"));

        mockMvc.perform(delete("/api/organizations/{organizationId}/users/{userId}",
                        organizationId, member.getId())
                        .with(httpBasic(ownerEmail, TEST_PASSWORD))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        assertTrue(membershipRepository
                .findByUser_IdAndOrganization_IdAndActiveTrue(member.getId(), organizationId)
                .isEmpty());
        assertFalse(userRepository.findById(member.getId()).orElseThrow().isEnabled());
        mockMvc.perform(get("/api/users/me").with(httpBasic(memberEmail, TEST_PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void organizationChangesAreRestrictedToMembersAndManagers() throws Exception {
        String ownerEmail = uniqueEmail();
        String outsiderEmail = uniqueEmail();
        register(ownerEmail);
        register(outsiderEmail);
        UUID organizationId = createOrganization(ownerEmail);

        mockMvc.perform(get("/api/organizations/{id}", organizationId)
                        .with(httpBasic(outsiderEmail, TEST_PASSWORD)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/organizations")
                        .with(httpBasic(ownerEmail, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(organizationId.toString()));

        mockMvc.perform(get("/api/organizations")
                        .with(httpBasic(outsiderEmail, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void duplicateEmailAndUnauthenticatedOrganizationRequestsAreRejected() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson(email)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/organizations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"No auth","taxId":null}
                                """))
                .andExpect(status().isUnauthorized());
    }

    private User register(String email) throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson(email)))
                .andExpect(status().isCreated());
        return userRepository.findByEmailIgnoreCase(email).orElseThrow();
    }

    private UUID createOrganization(String email) throws Exception {
        String taxId = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        MvcResult result = mockMvc.perform(post("/api/organizations")
                        .with(httpBasic(email, TEST_PASSWORD))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test Organization","taxId":"%s"}
                                """.formatted(taxId)))
                .andExpect(status().isCreated())
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        return UUID.fromString(location.substring(location.lastIndexOf('/') + 1));
    }

    private String userJson(String email) {
        return """
                {"email":"%s","password":"%s","firstName":"Test","lastName":"User"}
                """.formatted(email, TEST_PASSWORD);
    }

    private String uniqueEmail() {
        return UUID.randomUUID() + "@example.test";
    }
}
