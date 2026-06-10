package com.ecommerce.user.domain.model;

public record EncodedPassword(String value) {

    public EncodedPassword {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("EncodedPassword must not be null or blank");
        }
        if (!value.startsWith("$2a$") && !value.startsWith("$2b$") && !value.startsWith("$2y$")) {
            throw new IllegalArgumentException(
                    "EncodedPassword must be a BCrypt hash (starts with $2a$, $2b$, or $2y$)");
        }
    }

    public static EncodedPassword fromHash(String hash) {
        return new EncodedPassword(hash);
    }
}
