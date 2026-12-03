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

/**
 * Configures access rules, sessions, and password hashing for the application.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository securityContextRepository)
            throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/csrf", "/api/auth/register", "/api/auth/login",
                                "/api/neo4j/auth/login", "/api/neo4j/auth/register")
                        .permitAll()
                        .requestMatchers("/api/auth/me", "/api/auth/logout")
                        .authenticated()

                        .requestMatchers(HttpMethod.GET, "/api/cito/**",
                                "/api/mysql/players/**", "/api/mysql/teams/**", "/api/mysql/tournaments/**",
                                "/api/mysql/matches/**", "/api/mysql/games/**", "/api/mysql/coaches/**",
                                "/api/mongodb/players/**", "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**", "/api/mongodb/matches/**",
                                "/api/neo4j/ai/**", "/api/neo4j/players/**", "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**", "/api/neo4j/matches/**", "/api/neo4j/games/**","/api/mongodb/coaches/**","/api/mongodb/venues/**","/api/mongodb/items/**","/api/mongodb/patches/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/mysql/venues/**", "/api/mysql/patches/**",
                                "/api/mysql/items/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST,
                                "/api/mysql/players/**", "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**","/api/mongodb/matches/**", "/api/mysql/matches/**",
                                "/api/mysql/venues/**", "/api/mysql/patches/**", "/api/mysql/coaches/**",
                                "/api/mysql/items/**",
                                "/api/mongodb/players/**", "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**",
                                "/api/neo4j/players/**", "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**", "/api/neo4j/matches/**","/api/mongodb/matches/**","/api/mongodb/coaches/**","/api/mongodb/venues/**","/api/mongodb/items/**","/api/mongodb/patches/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/mysql/players/**", "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**", "/api/mysql/matches/**",
                                "/api/mysql/venues/**", "/api/mysql/patches/**", "/api/mysql/coaches/**",
                                "/api/mysql/items/**",
                                "/api/mongodb/players/**", "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**","/api/mongodb/matches/**",
                                "/api/neo4j/players/**", "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**", "/api/neo4j/matches/**","/api/mongodb/coaches/**","/api/mongodb/venues/**","/api/mongodb/items/**","/api/mongodb/patches/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/mysql/players/**", "/api/mysql/teams/**",
                                "/api/mysql/tournaments/**", "/api/mysql/matches/**",
                                "/api/mysql/venues/**", "/api/mysql/patches/**", "/api/mysql/coaches/**",
                                "/api/mysql/items/**",
                                "/api/mongodb/players/**", "/api/mongodb/teams/**",
                                "/api/mongodb/tournaments/**","/api/mongodb/matches/**",
                                "/api/neo4j/players/**", "/api/neo4j/teams/**",
                                "/api/neo4j/tournaments/**", "/api/neo4j/matches/**","/api/mongodb/coaches/**","/api/mongodb/venues/**","/api/mongodb/items/**","/api/mongodb/patches/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .securityContext(context -> context.securityContextRepository(securityContextRepository));

        return http.build();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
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
