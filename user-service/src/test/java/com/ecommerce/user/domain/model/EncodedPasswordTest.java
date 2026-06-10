package com.ecommerce.user.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class EncodedPasswordTest {

    private static final String VALID_BCRYPT =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOa9A8mTpcv3gVBvJpPbHIRRFG2TJxvWm";

    @Test
    void accepts_2a_bcrypt_hash() {
        assertThatNoException().isThrownBy(() -> EncodedPassword.fromHash(VALID_BCRYPT));
    }

    @Test
    void accepts_2b_bcrypt_hash() {
        String hash2b = "$2b$10$7EqJtq98hPqEX7fNZaFWoOa9A8mTpcv3gVBvJpPbHIRRFG2TJxvWm";
        assertThatNoException().isThrownBy(() -> EncodedPassword.fromHash(hash2b));
    }

    @Test
    void accepts_2y_bcrypt_hash() {
        String hash2y = "$2y$10$7EqJtq98hPqEX7fNZaFWoOa9A8mTpcv3gVBvJpPbHIRRFG2TJxvWm";
        assertThatNoException().isThrownBy(() -> EncodedPassword.fromHash(hash2y));
    }

    @Test
    void rejects_plain_text_password() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> EncodedPassword.fromHash("plainTextPassword123"));
    }

    @Test
    void rejects_blank() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> EncodedPassword.fromHash("   "));
    }

    @Test
    void rejects_null() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> EncodedPassword.fromHash(null));
    }

    @Test
    void value_is_preserved() {
        EncodedPassword pwd = EncodedPassword.fromHash(VALID_BCRYPT);
        assertThat(pwd.value()).isEqualTo(VALID_BCRYPT);
    }
}
