package com.ecommerce.user.application.command;

public record LoginCommand(String email, String rawPassword) {
}
