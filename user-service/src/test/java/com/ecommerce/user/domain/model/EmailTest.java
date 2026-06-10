package com.ecommerce.user.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class EmailTest {

    @Test
    void accepts_valid_email() {
        assertThatNoException().isThrownBy(() -> new Email("user@example.com"));
    }

    @Test
    void accepts_valid_email_with_dots_and_plus() {
        assertThatNoException().isThrownBy(() -> new Email("first.last+tag@sub.domain.org"));
    }

    @Test
    void rejects_null() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Email(null));
    }

    @Test
    void rejects_blank() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Email("   "));
    }

    @Test
    void rejects_missing_at() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Email("userexample.com"));
    }

    @Test
    void rejects_missing_domain() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Email("user@"));
    }

    @Test
    void rejects_no_tld() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Email("user@domain"));
    }

    @Test
    void value_is_preserved() {
        Email email = new Email("User@Example.COM");
        assertThat(email.value()).isEqualTo("User@Example.COM");
    }
}
