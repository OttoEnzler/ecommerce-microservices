package com.ecommerce.order.presentation.security;

import com.ecommerce.order.presentation.exception.ForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class RoleChecker {

    public void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new ForbiddenException("Access denied: ADMIN role required");
        }
    }
}
