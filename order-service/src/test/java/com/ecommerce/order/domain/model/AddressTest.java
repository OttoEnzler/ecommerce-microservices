package com.ecommerce.order.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class AddressTest {

    private Address validAddress() {
        return new Address("123 Main St", "Springfield", "IL", "62701", "US");
    }

    @Test
    void valid_address_is_created() {
        Address a = validAddress();
        assertThat(a.street()).isEqualTo("123 Main St");
        assertThat(a.city()).isEqualTo("Springfield");
        assertThat(a.state()).isEqualTo("IL");
        assertThat(a.zipCode()).isEqualTo("62701");
        assertThat(a.country()).isEqualTo("US");
    }

    @Test
    void blank_street_is_rejected() {
        assertThatThrownBy(() -> new Address("  ", "Springfield", "IL", "62701", "US"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void null_street_is_rejected() {
        assertThatThrownBy(() -> new Address(null, "Springfield", "IL", "62701", "US"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blank_city_is_rejected() {
        assertThatThrownBy(() -> new Address("123 Main St", "  ", "IL", "62701", "US"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blank_zipCode_is_rejected() {
        assertThatThrownBy(() -> new Address("123 Main St", "Springfield", "IL", "  ", "US"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blank_country_is_rejected() {
        assertThatThrownBy(() -> new Address("123 Main St", "Springfield", "IL", "62701", "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void state_is_optional_and_can_be_null() {
        Address a = new Address("123 Main St", "Springfield", null, "62701", "US");
        assertThat(a.state()).isNull();
    }

    @Test
    void state_is_optional_and_can_be_blank() {
        Address a = new Address("123 Main St", "Springfield", "", "62701", "US");
        assertThat(a.state()).isEmpty();
    }
}
