package devtom.url_shortener.security;

import devtom.url_shortener.config.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(new byte[32]);
        jwtService = new JwtService(secret, Duration.ofHours(1));
    }

    @Test
    void generatesAndValidatesToken() {
        UserDetails userDetails = User.withUsername("alice@example.com")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();

        String token = jwtService.generateToken(userDetails);

        assertEquals("alice@example.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void rejectsTokenForDifferentUser() {
        UserDetails alice = User.withUsername("alice@example.com")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        UserDetails bob = User.withUsername("bob@example.com")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();

        String token = jwtService.generateToken(alice);

        assertFalse(jwtService.isTokenValid(token, bob));
    }
}
