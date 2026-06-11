package com.ecommerce.user.infrastructure.persistence;

import com.ecommerce.user.domain.model.*;
import com.ecommerce.user.infrastructure.persistence.mapper.UserPersistenceMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({UserRepositoryAdapter.class, UserPersistenceMapper.class})
class UserRepositoryAdapterTest {

    @Autowired
    private UserRepositoryAdapter adapter;

    @Test
    void saveAndFindByEmail_roundTrips() {
        User user = User.create(
                new Email("a@b.com"),
                EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu"),
                "Alice",
                Role.CUSTOMER
        );

        adapter.save(user);

        Optional<User> found = adapter.findByEmail(new Email("a@b.com"));
        assertThat(found).isPresent();
        assertThat(found.get().getEmail().value()).isEqualTo("a@b.com");
        assertThat(found.get().getFullName()).isEqualTo("Alice");
        assertThat(found.get().getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(found.get().isActive()).isTrue();
    }

    @Test
    void existsByEmail_trueAfterSave() {
        User user = User.create(
                new Email("b@b.com"),
                EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu"),
                "Bob",
                Role.CUSTOMER
        );
        adapter.save(user);

        assertThat(adapter.existsByEmail(new Email("b@b.com"))).isTrue();
        assertThat(adapter.existsByEmail(new Email("nobody@b.com"))).isFalse();
    }

    @Test
    void countByRole_returnsCorrectCount() {
        User customer = User.create(
                new Email("c@b.com"),
                EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu"),
                "Carol",
                Role.CUSTOMER
        );
        adapter.save(customer);

        assertThat(adapter.countByRole(Role.CUSTOMER)).isEqualTo(1L);
        assertThat(adapter.countByRole(Role.ADMIN)).isEqualTo(0L);
    }

    @Test
    void addAddressAndSave_roundTrips() {
        User user = User.create(
                new Email("d@b.com"),
                EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu"),
                "Dana",
                Role.CUSTOMER
        );
        User saved = adapter.save(user);

        // Reconstitute from DB then add address
        Optional<User> loaded = adapter.findByEmail(new Email("d@b.com"));
        assertThat(loaded).isPresent();
        User fromDb = loaded.get();
        fromDb.addAddress(new Address("123 Main St", "Springfield", "IL", "62701", "US"));
        adapter.save(fromDb);

        Optional<User> reloaded = adapter.findByEmail(new Email("d@b.com"));
        assertThat(reloaded).isPresent();
        assertThat(reloaded.get().getAddresses()).hasSize(1);
        Address addr = reloaded.get().getAddresses().get(0);
        assertThat(addr.street()).isEqualTo("123 Main St");
        assertThat(addr.city()).isEqualTo("Springfield");
        assertThat(addr.state()).isEqualTo("IL");
        assertThat(addr.zipCode()).isEqualTo("62701");
        assertThat(addr.country()).isEqualTo("US");
    }
}
