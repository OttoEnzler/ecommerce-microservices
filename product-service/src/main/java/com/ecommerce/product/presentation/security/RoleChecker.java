package com.ecommerce.product.presentation.security;

import com.ecommerce.product.presentation.exception.ForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class RoleChecker {

    public void requireAdmin(String roleHeader) {
        if (roleHeader == null || !roleHeader.equals("ADMIN")) {
            throw new ForbiddenException("Access denied: ADMIN role required");
        }
    }
}
