package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.exception.UserNotFoundException;
import com.ecommerce.user.domain.exception.LastAdminException;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeactivateUserUseCase {

    private final UserRepository userRepository;

    public DeactivateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void handle(UUID userId) {
        User user = userRepository.findById(UserId.of(userId.toString()))
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.getRole() == Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new LastAdminException();
        }

        user.deactivate();
        userRepository.save(user);
    }
}
