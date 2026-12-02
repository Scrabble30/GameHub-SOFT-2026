package com.gamehub.neo4j;

import java.util.Locale;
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

    public GraphAuthService(GraphUserRepository users, PasswordEncoder passwordEncoder) {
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

    public Authentication authenticate(String email, String password) {
        return provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
            email.trim().toLowerCase(Locale.ROOT), password));
    }
}
