package com.gamehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.gamehub.entity.AppUser;
import com.gamehub.enums.UserRole;
import com.gamehub.repository.AppUserRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;

import lombok.experimental.Helper;

/**
 * Integration tests for POST /api/auth/register.
 *
 * The whole stack (controller, service, repository) runs against a real MySQL
 * container, because the database is a managed dependency and is not mocked.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(MySqlTestConfiguration.class)
class RegistrationIntegrationTests {

    private static final String REGISTER_URL = "/api/auth/register";
    private static final String PASSWORD = "integration-test-password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Arrange: A unique email per test keeps tests independent of each other and of execution order.
    private final String email = "register-test-" + UUID.randomUUID() + "@example.com";

    @AfterEach
    void deleteCreatedAccount() {
        appUserRepository.findByEmail(email).ifPresent(appUserRepository::delete);
    }

    // Checks that a new account is created and stored with a hashed password.
    // Register helper method below 
    @Test
    @DisplayName("TC-REG-EMAIL-01: A valid email that is not in the database creates an account")
    void validNewEmailCreatesAccount() throws Exception {
        
        // Act
        ResultActions response = register(email);

        // Assert: the API reports the new account
        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value(UserRole.USER.name()));

        // Assert: the account is stored with the expected role and an encoded password
        AppUser savedUser = appUserRepository.findByEmail(email).orElseThrow();
        assertThat(savedUser.getEmail()).isEqualTo(email);
        assertThat(savedUser.getRole()).isEqualTo(UserRole.USER);
        assertThat(savedUser.getPasswordHash()).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, savedUser.getPasswordHash())).isTrue();
    }

    // Checks that registering an existing email is rejected without creating another account.
    // This could have been an api test
    @Test
    @DisplayName(" TC-REG-EMAIL-03:An email that is already in the database is rejected as a duplicate")
    void duplicateEmailIsRejectedWithDuplicateMessage() throws Exception {
        // Arrange: create an account with this email
        registrationService.register(email, PASSWORD);

        // Act
        //Helper method
        ResultActions response = register(email);

        // Assert: the user is told the email is a duplicate
        response.andExpect(status().isConflict())
                .andExpect(status().reason("Email is already registered"));

        // Assert: no second account was created
        assertThat(appUserRepository.findAll())
                .filteredOn(user -> email.equals(user.getEmail()))
                .hasSize(1);
    }

    // Helper method to register with an HTTP request through MockMvc
    private ResultActions register(String emailToRegister) throws Exception {
        String body = """
                {"email": "%s", "password": "%s"}
                """.formatted(emailToRegister, PASSWORD);

        return mockMvc.perform(post(REGISTER_URL)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
