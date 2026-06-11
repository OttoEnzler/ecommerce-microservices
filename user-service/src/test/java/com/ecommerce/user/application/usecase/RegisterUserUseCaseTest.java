package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.command.RegisterCommand;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.port.PasswordEncoderPort;
import com.ecommerce.user.domain.exception.UserAlreadyExistsException;
import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.EncodedPassword;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    private RegisterUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterUserUseCase(userRepository, passwordEncoder);
    }

    @Test
    void handle_duplicateEmail_throwsUserAlreadyExistsException() {
        RegisterCommand cmd = new RegisterCommand("alice@example.com", "secret", "Alice");
        when(userRepository.existsByEmail(new Email("alice@example.com"))).thenReturn(true);

        assertThatThrownBy(() -> useCase.handle(cmd))
                .isInstanceOf(UserAlreadyExistsException.class);

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void handle_newUser_encodesPasswordAndSavesAndReturnsCustomerDto() {
        RegisterCommand cmd = new RegisterCommand("alice@example.com", "secret", "Alice");
        EncodedPassword encoded = EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu");

        when(userRepository.existsByEmail(new Email("alice@example.com"))).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn(encoded);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = useCase.handle(cmd);

        verify(passwordEncoder).encode("secret");
        verify(userRepository).save(any(User.class));
        assertThat(result.email()).isEqualTo("alice@example.com");
        assertThat(result.fullName()).isEqualTo("Alice");
        assertThat(result.role()).isEqualTo("CUSTOMER");
        assertThat(result.active()).isTrue();
    }
}
