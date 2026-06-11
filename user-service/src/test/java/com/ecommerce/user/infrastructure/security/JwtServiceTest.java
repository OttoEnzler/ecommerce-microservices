package com.ecommerce.user.infrastructure.security;

import com.ecommerce.user.application.dto.GeneratedToken;
import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.UserId;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("a-test-secret-that-is-at-least-32-bytes-long!!", 3600000L);
    }

    @Test
    void generate_andParse_claimsMatchInput() {
        UserId userId = UserId.newId();
        Email email = new Email("user@example.com");
        Role role = Role.CUSTOMER;

        GeneratedToken token = jwtService.generate(userId, email, role);

        assertThat(token.token()).isNotBlank();
        assertThat(token.expiresInMs()).isEqualTo(3600000L);

        Claims claims = jwtService.parse(token.token());
        assertThat(claims.get("userId", String.class)).isEqualTo(userId.value().toString());
        assertThat(claims.get("email", String.class)).isEqualTo("user@example.com");
        assertThat(claims.get("role", String.class)).isEqualTo("CUSTOMER");
    }

    @Test
    void isValid_validToken_returnsTrue() {
        UserId userId = UserId.newId();
        GeneratedToken token = jwtService.generate(userId, new Email("a@b.com"), Role.ADMIN);

        assertThat(jwtService.isValid(token.token())).isTrue();
    }

    @Test
    void isValid_garbage_returnsFalse() {
        assertThat(jwtService.isValid("garbage")).isFalse();
    }
}
