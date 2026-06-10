package com.ecommerce.user.domain.model;

import com.ecommerce.user.domain.exception.MaxAddressesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class UserTest {

    private static final String VALID_HASH =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOa9A8mTpcv3gVBvJpPbHIRRFG2TJxvWm";

    private Email email;
    private EncodedPassword password;
    private Address address;

    @BeforeEach
    void setUp() {
        email = new Email("john@example.com");
        password = EncodedPassword.fromHash(VALID_HASH);
        address = new Address("123 Main St", "Springfield", "IL", "62701", "US");
    }

    @Test
    void create_user_with_valid_data() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        assertThat(user.getEmail()).isEqualTo(email);
        assertThat(user.getFullName()).isEqualTo("John Doe");
        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(user.isActive()).isTrue();
        assertThat(user.getId()).isNotNull();
        assertThat(user.getAddresses()).isEmpty();
    }

    @Test
    void create_with_blank_full_name_throws() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> User.create(email, password, "  ", Role.CUSTOMER));
    }

    @Test
    void create_with_null_full_name_throws() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> User.create(email, password, null, Role.CUSTOMER));
    }

    @Test
    void add_up_to_five_addresses_works() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        for (int i = 0; i < 5; i++) {
            user.addAddress(new Address(i + " Main St", "City", "ST", "1000" + i, "US"));
        }
        assertThat(user.getAddresses()).hasSize(5);
    }

    @Test
    void add_sixth_address_throws_max_addresses_exception() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        for (int i = 0; i < 5; i++) {
            user.addAddress(new Address(i + " Main St", "City", "ST", "1000" + i, "US"));
        }
        assertThatThrownBy(() -> user.addAddress(address))
                .isInstanceOf(MaxAddressesException.class);
    }

    @Test
    void remove_address_by_valid_index_works() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        user.addAddress(address);
        user.removeAddress(0);
        assertThat(user.getAddresses()).isEmpty();
    }

    @Test
    void remove_address_with_out_of_range_index_throws() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        user.addAddress(address);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> user.removeAddress(5));
    }

    @Test
    void remove_address_with_negative_index_throws() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        user.addAddress(address);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> user.removeAddress(-1));
    }

    @Test
    void change_password_replaces_encoded_password() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        String newHash = "$2b$10$7EqJtq98hPqEX7fNZaFWoOa9A8mTpcv3gVBvJpPbHIRRFG2TJxvWm";
        EncodedPassword newPassword = EncodedPassword.fromHash(newHash);
        user.changePassword(newPassword);
        assertThat(user.getPassword()).isEqualTo(newPassword);
    }

    @Test
    void deactivate_sets_active_false() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        user.deactivate();
        assertThat(user.isActive()).isFalse();
    }

    @Test
    void update_profile_changes_full_name() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        user.updateProfile("Jane Doe");
        assertThat(user.getFullName()).isEqualTo("Jane Doe");
    }

    @Test
    void update_profile_blank_name_throws() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> user.updateProfile("   "));
    }

    @Test
    void get_addresses_returns_unmodifiable_copy() {
        User user = User.create(email, password, "John Doe", Role.CUSTOMER);
        user.addAddress(address);
        assertThatThrownBy(() -> user.getAddresses().add(address))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
