package com.gamehub.neo4j.service;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import com.gamehub.dto.RegistrationRequest;
import com.gamehub.dto.RegistrationResponse;
import com.gamehub.exception.BusinessValidationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class GraphAuthService {
    private final DaoAuthenticationProvider provider;
    private final GraphUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public GraphAuthService(GraphUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        // This provider is specific to Neo4j; the existing MySQL provider remains unchanged.
        this.provider = new DaoAuthenticationProvider(email -> {
            var account = users.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Account not found"));
            if (!account.role().equals("USER") && !account.role().equals("ADMIN")) {
                throw new UsernameNotFoundException("Account not found");
            }
            return User.withUsername(account.email()).password(account.passwordHash())
                .roles(account.role()).disabled(!account.enabled()).build();
        });
        this.provider.setPasswordEncoder(passwordEncoder);
    }

    public RegistrationResponse register(RegistrationRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessValidationException("Password is too long");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        return users.create(email, passwordEncoder.encode(request.password()));
    }

    public Authentication authenticate(String email, String password) {
        return provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
            email.trim().toLowerCase(Locale.ROOT), password));
    }
}
