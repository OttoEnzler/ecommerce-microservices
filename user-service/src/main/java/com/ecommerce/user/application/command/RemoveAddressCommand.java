package com.ecommerce.user.application.command;

import java.util.UUID;

public record RemoveAddressCommand(UUID userId, int index) {
}
