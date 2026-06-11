package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.exception.UserNotFoundException;
import com.ecommerce.user.domain.exception.LastAdminException;
import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.EncodedPassword;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeactivateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    private DeactivateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeactivateUserUseCase(userRepository);
    }

    @Test
    void handle_lastAdmin_throwsLastAdminException() {
        UUID id = UUID.randomUUID();
        EncodedPassword pw = EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu");
        User admin = User.create(new Email("admin@example.com"), pw, "Admin", Role.ADMIN);

        when(userRepository.findById(UserId.of(id.toString()))).thenReturn(Optional.of(admin));
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> useCase.handle(id))
                .isInstanceOf(LastAdminException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void handle_customerUser_deactivatesAndSaves() {
        UUID id = UUID.randomUUID();
        EncodedPassword pw = EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu");
        User customer = User.create(new Email("customer@example.com"), pw, "Customer", Role.CUSTOMER);

        when(userRepository.findById(UserId.of(id.toString()))).thenReturn(Optional.of(customer));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.handle(id);

        verify(userRepository).save(customer);
    }

    @Test
    void handle_unknownUser_throwsUserNotFoundException() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(UserId.of(id.toString()))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.handle(id))
                .isInstanceOf(UserNotFoundException.class);
    }
}
