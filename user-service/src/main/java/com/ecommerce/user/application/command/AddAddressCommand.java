package com.ecommerce.user.application.command;

import com.ecommerce.user.application.dto.AddressDto;

import java.util.UUID;

public record AddAddressCommand(UUID userId, AddressDto address) {
}
