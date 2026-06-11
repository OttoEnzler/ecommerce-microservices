package com.ecommerce.gateway;

import com.ecommerce.gateway.infrastructure.security.JwtValidator;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtValidatorTest {

    private static final String SECRET = "a-test-secret-that-is-at-least-32-bytes-long!!";

    private JwtValidator jwtValidator;

    @BeforeEach
    void setUp() {
        jwtValidator = new JwtValidator(SECRET);
    }

    @Test
    void parseAndValidate_validToken_returnsExpectedClaims() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

        String token = Jwts.builder()
                .subject("user123")
                .claim("userId", "user123")
                .claim("email", "test@example.com")
                .claim("role", "ROLE_USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(key)
                .compact();

        Claims claims = jwtValidator.parseAndValidate(token);

        assertNotNull(claims);
        assertEquals("user123", claims.get("userId"));
        assertEquals("ROLE_USER", claims.get("role"));
        assertEquals("test@example.com", claims.get("email"));
    }

    @Test
    void parseAndValidate_garbageToken_throwsJwtException() {
        assertThrows(JwtException.class, () -> jwtValidator.parseAndValidate("garbage"));
    }

    @Test
    void parseAndValidate_expiredToken_throwsJwtException() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

        String expiredToken = Jwts.builder()
                .subject("user456")
                .claim("userId", "user456")
                .claim("role", "ROLE_ADMIN")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(key)
                .compact();

        assertThrows(JwtException.class, () -> jwtValidator.parseAndValidate(expiredToken));
    }
}
