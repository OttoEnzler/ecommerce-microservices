package com.ecommerce.user.presentation.controller;

import com.ecommerce.user.application.dto.AddressDto;
import com.ecommerce.user.application.dto.AuthResult;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.usecase.LoginUseCase;
import com.ecommerce.user.application.usecase.RegisterUserUseCase;
import com.ecommerce.user.domain.exception.InvalidCredentialsException;
import com.ecommerce.user.infrastructure.security.JwtAuthenticationFilter;
import com.ecommerce.user.infrastructure.security.JwtService;
import com.ecommerce.user.infrastructure.security.SecurityConfig;
import com.ecommerce.user.presentation.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RegisterUserUseCase registerUserUseCase;

    @MockBean
    private LoginUseCase loginUseCase;

    @MockBean
    private JwtService jwtService;

    @Test
    void register_validBody_returns201() throws Exception {
        UserDto userDto = new UserDto(
                UUID.randomUUID(),
                "test@example.com",
                "Test User",
                "CUSTOMER",
                List.of(),
                true
        );
        when(registerUserUseCase.handle(any())).thenReturn(userDto);

        String body = """
                {
                  "email": "test@example.com",
                  "password": "Password1",
                  "fullName": "Test User"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        when(loginUseCase.handle(any())).thenThrow(new InvalidCredentialsException());

        String body = """
                {
                  "email": "bad@example.com",
                  "password": "wrongpass"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void login_validCredentials_returns200WithToken() throws Exception {
        UUID userId = UUID.randomUUID();
        UserDto userDto = new UserDto(userId, "user@example.com", "User", "CUSTOMER", List.of(), true);
        AuthResult authResult = new AuthResult("jwt-token-value", 86400000L, userDto);
        when(loginUseCase.handle(any())).thenReturn(authResult);

        String body = """
                {
                  "email": "user@example.com",
                  "password": "Password1"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-value"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("user@example.com"));
    }
}
