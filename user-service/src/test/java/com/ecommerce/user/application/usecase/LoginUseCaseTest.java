package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.command.LoginCommand;
import com.ecommerce.user.application.dto.AuthResult;
import com.ecommerce.user.application.dto.GeneratedToken;
import com.ecommerce.user.application.port.PasswordEncoderPort;
import com.ecommerce.user.application.port.TokenProviderPort;
import com.ecommerce.user.domain.exception.InvalidCredentialsException;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @Mock
    private TokenProviderPort tokenProvider;

    private LoginUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new LoginUseCase(userRepository, passwordEncoder, tokenProvider);
    }

    @Test
    void handle_unknownEmail_throwsInvalidCredentialsException() {
        when(userRepository.findByEmail(new Email("unknown@example.com"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.handle(new LoginCommand("unknown@example.com", "pass")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void handle_wrongPassword_throwsInvalidCredentialsException() {
        EncodedPassword hashed = EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu");
        User user = User.create(new Email("alice@example.com"), hashed, "Alice", Role.CUSTOMER);
        when(userRepository.findByEmail(new Email("alice@example.com"))).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", hashed)).thenReturn(false);

        assertThatThrownBy(() -> useCase.handle(new LoginCommand("alice@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void handle_validCredentials_returnsAuthResultWithToken() {
        EncodedPassword hashed = EncodedPassword.fromHash("$2a$10$abcdefghijklmnopqrstuuuuu");
        User user = User.create(new Email("alice@example.com"), hashed, "Alice", Role.CUSTOMER);
        when(userRepository.findByEmail(new Email("alice@example.com"))).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(eq("secret"), eq(hashed))).thenReturn(true);
        when(tokenProvider.generate(any(), any(), any()))
                .thenReturn(new GeneratedToken("tok", 86400000L));

        AuthResult result = useCase.handle(new LoginCommand("alice@example.com", "secret"));

        assertThat(result.token()).isEqualTo("tok");
        assertThat(result.expiresInMs()).isEqualTo(86400000L);
        assertThat(result.user().email()).isEqualTo("alice@example.com");
    }
}
