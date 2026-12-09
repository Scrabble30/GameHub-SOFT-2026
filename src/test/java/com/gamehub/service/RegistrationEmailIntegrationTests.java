package com.gamehub.controller;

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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.gamehub.entity.AppUser;
import com.gamehub.repository.AppUserRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;

/**
 * Integration tests for POST /api/auth/register.
 *
 * The whole stack (controller, service, repository) runs against a real MySQL
 * container, because the database is a managed dependency and is not mocked.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(MySqlTestConfiguration.class)
class RegistrationEmailIntegrationTests {

    private static final String REGISTER_URL = "/api/auth/register";
    private static final String PASSWORD = "integration-test-password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    // A unique email per test keeps tests independent of each other and of execution order.
    private final String email = "register-test-" + UUID.randomUUID() + "@example.com";

    @AfterEach
    void deleteCreatedAccount() {
        appUserRepository.findByEmail(email).ifPresent(appUserRepository::delete);
    }

    @Test
    @DisplayName("A valid email that is not in the database creates an account")
    void validNewEmailCreatesAccount() throws Exception {
        // Given: no account exists for this email
        assertThat(appUserRepository.existsByEmail(email)).isFalse();

        // When
        ResultActions response = register(email);

        // Then: the API reports the new account...
        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        // ...and it has been stored in the database
        assertThat(appUserRepository.findByEmail(email))
                .get()
                .extracting(AppUser::getEmail)
                .isEqualTo(email);
    }

    @Test
    @DisplayName("An email that is already in the database is rejected as a duplicate")
    void duplicateEmailIsRejectedWithDuplicateMessage() throws Exception {
        // Given: an account with this email already exists
        register(email).andExpect(status().isCreated());

        // When
        ResultActions response = register(email);

        // Then: the user is told the email is a duplicate...
        response.andExpect(status().isConflict())
                .andExpect(status().reason("Email is already registered"));

        // ...and no second account was created
        assertThat(appUserRepository.findAll())
                .filteredOn(user -> email.equals(user.getEmail()))
                .hasSize(1);
    }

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
