package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.command.RemoveAddressCommand;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.exception.UserNotFoundException;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class RemoveAddressUseCase {

    private final UserRepository userRepository;

    public RemoveAddressUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto handle(RemoveAddressCommand cmd) {
        User user = userRepository.findById(UserId.of(cmd.userId().toString()))
                .orElseThrow(() -> new UserNotFoundException(cmd.userId()));

        user.removeAddress(cmd.index());
        User saved = userRepository.save(user);

        return UserDto.from(saved);
    }
}
