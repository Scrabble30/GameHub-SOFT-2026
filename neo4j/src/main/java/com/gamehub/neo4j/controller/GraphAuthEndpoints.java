package com.gamehub.neo4j.controller;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.AuthenticatedUserResponse;
import com.gamehub.dto.LoginRequest;
import com.gamehub.dto.RegistrationRequest;
import com.gamehub.dto.RegistrationResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/neo4j/auth")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphAuthEndpoints {
    private final GraphAuthService auth;
    private final SecurityContextRepository contexts;
    private final SessionAuthenticationStrategy sessions;

    public GraphAuthEndpoints(GraphAuthService auth, SecurityContextRepository contexts,
                              SessionAuthenticationStrategy sessions) {
        this.auth = auth;
        this.contexts = contexts;
        this.sessions = sessions;
    }

    @PostMapping("/login")
    public AuthenticatedUserResponse login(@Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        Authentication authentication;
        try {
            authentication = auth.authenticate(request.email(), request.password());
        } catch (AuthenticationServiceException exception) {
            throw exception;
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        sessions.onAuthentication(authentication, servletRequest, servletResponse);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, servletRequest, servletResponse);
        var roles = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
            .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role).toList();
        return new AuthenticatedUserResponse(authentication.getName(), roles);
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(request));
    }
}
