package com.ecommerce.user.application.command;

import java.util.UUID;

public record UpdateProfileCommand(UUID userId, String fullName) {
}
