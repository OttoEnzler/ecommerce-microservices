package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.exception.UserNotFoundException;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetProfileUseCase {

    private final UserRepository userRepository;

    public GetProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto handle(UUID userId) {
        return userRepository.findById(UserId.of(userId.toString()))
                .map(UserDto::from)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
