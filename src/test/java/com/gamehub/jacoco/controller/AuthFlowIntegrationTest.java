package com.gamehub.jacoco.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.UUID;

import com.gamehub.repository.AppUserRepository;
import com.gamehub.service.RegistrationService;
import com.gamehub.testconfig.MySqlTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MySqlTestConfiguration.class)
class AuthFlowIntegrationTest {

    private static final String PASSWORD = "integration-test-password";

    @Autowired private MockMvc mockMvc;
    @Autowired private RegistrationService registrationService;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private ObjectMapper objectMapper;

    private final String uniqueId = UUID.randomUUID().toString();
    private final String email = "user-" + uniqueId + "@example.com";

    @BeforeEach
    void createTemporaryAccount() {
        registrationService.register(email, PASSWORD);
    }

    @AfterEach
    void removeTemporaryAccount() {
        appUserRepository.findByEmail(email).ifPresent(appUserRepository::delete);
    }

    /* Check that a user registered with a lowercase email can log in
       using the same email with uppercase letters. */
    @Test
    void loginAcceptsEmailWithUppercaseLetters() throws Exception {
        // Arrange
        String loginEmail = "User-" + uniqueId + "@Example.com";
        String body = """
                {"email":"%s","password":"%s"}
                """.formatted(loginEmail, PASSWORD);

        // Act
        MvcResult result = mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();

        // Assert
        assertEquals(200, result.getResponse().getStatus());
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(email, response.get("email").asText());
    }
}
