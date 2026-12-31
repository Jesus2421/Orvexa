package com.campossoft.orvexa.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEncoderConfigTests {

    @Test
    void passwordsAreStoredAsVerifiableHashes() {
        PasswordEncoderConfig config = new PasswordEncoderConfig();
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        String password = "local-test-password";
        String hash = passwordEncoder.encode(password);

        assertNotEquals(password, hash);
        assertTrue(passwordEncoder.matches(password, hash));
    }
}
