package com.gamehub.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository
    ) throws Exception {

        http
                .authorizeHttpRequests(authorize -> authorize

                        // Authentication endpoints accessible without login.
                        .requestMatchers(
                                "/api/auth/csrf",
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        // User account endpoints require authentication.
                        .requestMatchers(
                                "/api/auth/me",
                                "/api/auth/logout"
                        ).authenticated()

                        // Public GET endpoints.
                        .requestMatchers(HttpMethod.GET,
                                "/api/cito/**",
                                "/api/mysql/tickets",
                                "/api/mysql/currency/**",

                                "/api/mysql/players/**",
                                "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**",
                                "/api/mysql/matches/**",
                                "/api/mysql/games/**",
                                "/api/mysql/coaches/**"
                        ).permitAll()

                        // GET endpoints restricted to ADMIN.
                        .requestMatchers(HttpMethod.GET,
                                "/api/mysql/venues/**",
                                "/api/mysql/patches/**",
                                "/api/mysql/items/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/mysql/tickets/*").authenticated()
                        .requestMatchers("/api/mysql/**").hasRole("ADMIN")

                        // All other API endpoints require authentication.
                        .requestMatchers("/api/**").authenticated()

                        .anyRequest().permitAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository));

        return http.build();
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
