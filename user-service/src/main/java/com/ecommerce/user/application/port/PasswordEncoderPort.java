package com.ecommerce.user.application.port;

import com.ecommerce.user.domain.model.EncodedPassword;

public interface PasswordEncoderPort {

    EncodedPassword encode(String rawPassword);

    boolean matches(String rawPassword, EncodedPassword encoded);
}
