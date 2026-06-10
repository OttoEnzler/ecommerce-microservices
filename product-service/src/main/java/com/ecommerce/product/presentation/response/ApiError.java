package com.ecommerce.product.presentation.response;

public record ApiError(
        String timestamp,
        int status,
        String error,
        String message,
        String path,
        String traceId
) {
}
