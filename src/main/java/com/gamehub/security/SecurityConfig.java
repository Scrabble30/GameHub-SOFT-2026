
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
                                "/api/auth/login",
                                "/api/neo4j/auth/login",
                                "/api/neo4j/auth/register"
                        ).permitAll()

                        // User account endpoints require authentication.
                        .requestMatchers(
                                "/api/auth/me",
                                "/api/auth/logout"
                        ).authenticated()

                        // Public GET endpoints.
                        .requestMatchers(HttpMethod.GET,
                                "/api/cito/**",

                                "/api/mysql/players/**",
                                "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**",
                                "/api/mysql/matches/**",
                                "/api/mysql/games/**",
                                "/api/mysql/coaches/**",

                                "/api/mongodb/players/**",
                                "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**",
                                "/api/mongodb/matches/**",
                                "/api/mongodb/coaches/**",

                                "/api/neo4j/ai/**",
                                "/api/neo4j/players/**",
                                "/api/neo4j/coaches/**",
                                "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**",
                                "/api/neo4j/matches/**",
                                "/api/neo4j/games/**"
                        ).permitAll()

                        // GET endpoints restricted to ADMIN.
                        .requestMatchers(HttpMethod.GET,
                                "/api/mysql/venues/**",
                                "/api/mysql/patches/**",
                                "/api/mysql/items/**",

                                "/api/mongodb/venues/**",
                                "/api/mongodb/items/**",
                                "/api/mongodb/patches/**",

                                "/api/neo4j/venues/**",
                                "/api/neo4j/items/**",
                                "/api/neo4j/patches/**"
                        ).hasRole("ADMIN")

                        // POST endpoints restricted to ADMIN.
                        .requestMatchers(HttpMethod.POST,
                                "/api/mysql/players/**",
                                "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**",
                                "/api/mysql/matches/**",
                                "/api/mysql/games/**",
                                "/api/mysql/coaches/**",
                                "/api/mysql/venues/**",
                                "/api/mysql/patches/**",
                                "/api/mysql/items/**",

                                "/api/mongodb/players/**",
                                "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**",
                                "/api/mongodb/matches/**",
                                "/api/mongodb/coaches/**",
                                "/api/mongodb/venues/**",
                                "/api/mongodb/items/**",
                                "/api/mongodb/patches/**",

                                "/api/neo4j/players/**",
                                "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**",
                                "/api/neo4j/matches/**",
                                "/api/neo4j/coaches/**",
                                "/api/neo4j/venues/**",
                                "/api/neo4j/items/**",
                                "/api/neo4j/patches/**"
                        ).hasRole("ADMIN")

                        // PUT endpoints restricted to ADMIN.
                        .requestMatchers(HttpMethod.PUT,
                                "/api/mysql/players/**",
                                "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**",
                                "/api/mysql/matches/**",
                                "/api/mysql/coaches/**",
                                "/api/mysql/venues/**",
                                "/api/mysql/patches/**",
                                "/api/mysql/items/**",

                                "/api/mongodb/players/**",
                                "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**",
                                "/api/mongodb/matches/**",
                                "/api/mongodb/coaches/**",
                                "/api/mongodb/venues/**",
                                "/api/mongodb/items/**",
                                "/api/mongodb/patches/**",

                                "/api/neo4j/players/**",
                                "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**",
                                "/api/neo4j/matches/**",
                                "/api/neo4j/coaches/**",
                                "/api/neo4j/venues/**",
                                "/api/neo4j/items/**",
                                "/api/neo4j/patches/**"
                        ).hasRole("ADMIN")

                        // DELETE endpoints restricted to ADMIN.
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/mysql/players/**",
                                "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**",
                                "/api/mysql/matches/**",
                                "/api/mysql/coaches/**",
                                "/api/mysql/venues/**",
                                "/api/mysql/patches/**",
                                "/api/mysql/items/**",

                                "/api/mongodb/players/**",
                                "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**",
                                "/api/mongodb/matches/**",
                                "/api/mongodb/coaches/**",
                                "/api/mongodb/venues/**",
                                "/api/mongodb/items/**",
                                "/api/mongodb/patches/**",

                                "/api/neo4j/players/**",
                                "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**",
                                "/api/neo4j/matches/**",
                                "/api/neo4j/coaches/**",
                                "/api/neo4j/venues/**",
                                "/api/neo4j/items/**",
                                "/api/neo4j/patches/**"
                        ).hasRole("ADMIN")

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
