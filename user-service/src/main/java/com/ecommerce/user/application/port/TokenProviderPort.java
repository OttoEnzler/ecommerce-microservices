package com.ecommerce.user.application.port;

import com.ecommerce.user.application.dto.GeneratedToken;
import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.UserId;

public interface TokenProviderPort {

    GeneratedToken generate(UserId userId, Email email, Role role);
}
