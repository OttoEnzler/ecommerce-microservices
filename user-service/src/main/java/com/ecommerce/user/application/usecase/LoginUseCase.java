package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.command.LoginCommand;
import com.ecommerce.user.application.dto.AuthResult;
import com.ecommerce.user.application.dto.GeneratedToken;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.port.PasswordEncoderPort;
import com.ecommerce.user.application.port.TokenProviderPort;
import com.ecommerce.user.domain.exception.InvalidCredentialsException;
import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    public LoginUseCase(UserRepository userRepository,
                        PasswordEncoderPort passwordEncoder,
                        TokenProviderPort tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public AuthResult handle(LoginCommand cmd) {
        User u = userRepository.findByEmail(new Email(cmd.email()))
                .orElseThrow(InvalidCredentialsException::new);

        if (!u.isActive()) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(cmd.rawPassword(), u.getPassword())) {
            throw new InvalidCredentialsException();
        }

        GeneratedToken t = tokenProvider.generate(u.getId(), u.getEmail(), u.getRole());
        return new AuthResult(t.token(), t.expiresInMs(), UserDto.from(u));
    }
}
