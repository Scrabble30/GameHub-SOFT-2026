package com.gamehub.jacoco.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamehub.controller.AuthController;
import com.gamehub.dto.LoginRequest;
import com.gamehub.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private RegistrationService registrationService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private SecurityContextRepository securityContextRepository;
    @Mock private SessionAuthenticationStrategy sessionAuthenticationStrategy;
    @Mock private Authentication authentication;
    @Mock private HttpServletRequest servletRequest;
    @Mock private HttpServletResponse servletResponse;

    @Captor private ArgumentCaptor<Authentication> authenticationCaptor;

    @InjectMocks private AuthController authController;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    /* Check that login sends the email in lowercase to the authentication manager. */
    @Test
    void sendsLowercaseEmailToAuthenticationManager() {
        // Arrange
        LoginRequest request = new LoginRequest("User@Example.com", "safe-password");
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);

        // Act
        authController.login(request, servletRequest, servletResponse);

        // Assert
        verify(authenticationManager).authenticate(authenticationCaptor.capture());
        assertEquals("user@example.com", authenticationCaptor.getValue().getName());
    }
}
