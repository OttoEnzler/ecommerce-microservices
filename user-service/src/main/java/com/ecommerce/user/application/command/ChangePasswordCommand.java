package com.ecommerce.user.application.command;

import java.util.UUID;

public record ChangePasswordCommand(UUID userId, String currentRawPassword, String newRawPassword) {
}
