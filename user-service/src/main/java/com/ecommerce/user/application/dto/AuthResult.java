package com.ecommerce.user.application.dto;

public record AuthResult(String token, long expiresInMs, UserDto user) {
}
