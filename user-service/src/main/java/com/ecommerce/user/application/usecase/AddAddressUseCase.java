package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.command.AddAddressCommand;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.exception.UserNotFoundException;
import com.ecommerce.user.domain.model.Address;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AddAddressUseCase {

    private final UserRepository userRepository;

    public AddAddressUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto handle(AddAddressCommand cmd) {
        User user = userRepository.findById(UserId.of(cmd.userId().toString()))
                .orElseThrow(() -> new UserNotFoundException(cmd.userId()));

        user.addAddress(new Address(
                cmd.address().street(),
                cmd.address().city(),
                cmd.address().state(),
                cmd.address().zipCode(),
                cmd.address().country()
        ));

        User saved = userRepository.save(user);
        return UserDto.from(saved);
    }
}
