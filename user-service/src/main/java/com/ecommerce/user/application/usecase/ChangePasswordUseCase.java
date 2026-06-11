package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.command.ChangePasswordCommand;
import com.ecommerce.user.application.exception.UserNotFoundException;
import com.ecommerce.user.application.port.PasswordEncoderPort;
import com.ecommerce.user.domain.exception.InvalidCredentialsException;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ChangePasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public ChangePasswordUseCase(UserRepository userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void handle(ChangePasswordCommand cmd) {
        User user = userRepository.findById(UserId.of(cmd.userId().toString()))
                .orElseThrow(() -> new UserNotFoundException(cmd.userId()));

        if (!passwordEncoder.matches(cmd.currentRawPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        user.changePassword(passwordEncoder.encode(cmd.newRawPassword()));
        userRepository.save(user);
    }
}
