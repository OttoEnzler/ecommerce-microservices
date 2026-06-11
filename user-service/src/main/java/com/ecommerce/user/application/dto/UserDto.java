package com.ecommerce.user.application.dto;

import com.ecommerce.user.domain.model.User;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record UserDto(
        UUID id,
        String email,
        String fullName,
        String role,
        List<AddressDto> addresses,
        boolean active
) {

    public static UserDto from(User user) {
        List<AddressDto> addressDtos = user.getAddresses().stream()
                .map(a -> new AddressDto(a.street(), a.city(), a.state(), a.zipCode(), a.country()))
                .collect(Collectors.toList());

        return new UserDto(
                user.getId().value(),
                user.getEmail().value(),
                user.getFullName(),
                user.getRole().name(),
                addressDtos,
                user.isActive()
        );
    }
}
