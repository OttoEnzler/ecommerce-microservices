package com.ecommerce.user.domain.exception;

public class LastAdminException extends RuntimeException {

    public LastAdminException() {
        super("Cannot deactivate the last admin");
    }
}
