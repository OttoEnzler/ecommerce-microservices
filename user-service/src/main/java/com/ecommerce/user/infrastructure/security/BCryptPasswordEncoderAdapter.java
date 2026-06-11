package com.ecommerce.user.infrastructure.security;

import com.ecommerce.user.application.port.PasswordEncoderPort;
import com.ecommerce.user.domain.model.EncodedPassword;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoderPort {

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public EncodedPassword encode(String rawPassword) {
        return EncodedPassword.fromHash(bcrypt.encode(rawPassword));
    }

    @Override
    public boolean matches(String rawPassword, EncodedPassword encoded) {
        return bcrypt.matches(rawPassword, encoded.value());
    }
}
