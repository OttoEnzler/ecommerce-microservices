package com.ecommerce.user.presentation.controller;

import com.ecommerce.user.application.command.LoginCommand;
import com.ecommerce.user.application.command.RegisterCommand;
import com.ecommerce.user.application.dto.AuthResult;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.usecase.LoginUseCase;
import com.ecommerce.user.application.usecase.RegisterUserUseCase;
import com.ecommerce.user.presentation.request.LoginRequest;
import com.ecommerce.user.presentation.request.RegisterRequest;
import com.ecommerce.user.presentation.response.AuthResponse;
import com.ecommerce.user.presentation.response.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Auth endpoints")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase, LoginUseCase loginUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUseCase = loginUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserDto dto = registerUserUseCase.handle(
                new RegisterCommand(request.email(), request.password(), request.fullName())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResult result = loginUseCase.handle(
                new LoginCommand(request.email(), request.password())
        );
        AuthResponse response = new AuthResponse(
                result.token(),
                "Bearer",
                result.expiresInMs(),
                UserResponse.from(result.user())
        );
        return ResponseEntity.ok(response);
    }
}
