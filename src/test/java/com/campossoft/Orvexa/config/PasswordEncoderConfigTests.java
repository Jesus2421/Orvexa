package com.campossoft.orvexa.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEncoderConfigTests {

    @Test
    void configuredHttpBasicPasswordIsEncodedAndMatches() {
        PasswordEncoderConfig config = new PasswordEncoderConfig();
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        UserDetailsService userDetailsService = config.userDetailsService(
                "api-user",
                "local-test-password",
                passwordEncoder);

        UserDetails user = userDetailsService.loadUserByUsername("api-user");

        assertNotEquals("local-test-password", user.getPassword());
        assertTrue(passwordEncoder.matches("local-test-password", user.getPassword()));
    }
}
