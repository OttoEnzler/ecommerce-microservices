package com.ecommerce.user.domain.exception;

public class MaxAddressesException extends RuntimeException {

    public MaxAddressesException() {
        super("Cannot add more than 5 addresses per user");
    }
}
