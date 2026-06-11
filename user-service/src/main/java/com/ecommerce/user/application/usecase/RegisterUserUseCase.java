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
import org.springframework.stereotype.Service;

@Service
public class RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public RegisterUserUseCase(UserRepository userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto handle(RegisterCommand cmd) {
        Email email = new Email(cmd.email());

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(cmd.email());
        }

        EncodedPassword enc = passwordEncoder.encode(cmd.rawPassword());
        User user = User.create(email, enc, cmd.fullName(), Role.CUSTOMER);
        User saved = userRepository.save(user);

        return UserDto.from(saved);
    }
}
