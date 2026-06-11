package com.ecommerce.user.application.command;

public record RegisterCommand(String email, String rawPassword, String fullName) {
}
