package com.ecommerce.user.presentation.response;

import com.ecommerce.user.application.dto.AddressDto;
import com.ecommerce.user.application.dto.UserDto;

import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        String role,
        List<AddressDto> addresses,
        boolean active
) {

    public static UserResponse from(UserDto dto) {
        return new UserResponse(
                dto.id(),
                dto.email(),
                dto.fullName(),
                dto.role(),
                dto.addresses(),
                dto.active()
        );
    }
}
