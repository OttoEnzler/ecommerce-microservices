package com.ecommerce.user.presentation.controller;

import com.ecommerce.user.application.command.AddAddressCommand;
import com.ecommerce.user.application.command.ChangePasswordCommand;
import com.ecommerce.user.application.command.RemoveAddressCommand;
import com.ecommerce.user.application.command.UpdateProfileCommand;
import com.ecommerce.user.application.dto.AddressDto;
import com.ecommerce.user.application.dto.UserDto;
import com.ecommerce.user.application.usecase.AddAddressUseCase;
import com.ecommerce.user.application.usecase.ChangePasswordUseCase;
import com.ecommerce.user.application.usecase.GetProfileUseCase;
import com.ecommerce.user.application.usecase.RemoveAddressUseCase;
import com.ecommerce.user.application.usecase.UpdateProfileUseCase;
import com.ecommerce.user.presentation.request.AddressRequest;
import com.ecommerce.user.presentation.request.ChangePasswordRequest;
import com.ecommerce.user.presentation.request.UpdateProfileRequest;
import com.ecommerce.user.presentation.response.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User profile endpoints")
public class UserController {

    private final GetProfileUseCase getProfileUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;
    private final AddAddressUseCase addAddressUseCase;
    private final RemoveAddressUseCase removeAddressUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

    public UserController(GetProfileUseCase getProfileUseCase,
                          UpdateProfileUseCase updateProfileUseCase,
                          AddAddressUseCase addAddressUseCase,
                          RemoveAddressUseCase removeAddressUseCase,
                          ChangePasswordUseCase changePasswordUseCase) {
        this.getProfileUseCase = getProfileUseCase;
        this.updateProfileUseCase = updateProfileUseCase;
        this.addAddressUseCase = addAddressUseCase;
        this.removeAddressUseCase = removeAddressUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        UserDto dto = getProfileUseCase.handle(userId);
        return ResponseEntity.ok(UserResponse.from(dto));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UpdateProfileRequest request,
                                                  Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        UserDto dto = updateProfileUseCase.handle(new UpdateProfileCommand(userId, request.fullName()));
        return ResponseEntity.ok(UserResponse.from(dto));
    }

    @PostMapping("/me/addresses")
    public ResponseEntity<UserResponse> addAddress(@Valid @RequestBody AddressRequest request,
                                                    Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        AddressDto addressDto = new AddressDto(
                request.street(),
                request.city(),
                request.state(),
                request.zipCode(),
                request.country()
        );
        UserDto dto = addAddressUseCase.handle(new AddAddressCommand(userId, addressDto));
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(dto));
    }

    @DeleteMapping("/me/addresses/{index}")
    public ResponseEntity<UserResponse> removeAddress(@PathVariable int index,
                                                       Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        UserDto dto = removeAddressUseCase.handle(new RemoveAddressCommand(userId, index));
        return ResponseEntity.ok(UserResponse.from(dto));
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        changePasswordUseCase.handle(new ChangePasswordCommand(
                userId,
                request.currentPassword(),
                request.newPassword()
        ));
        return ResponseEntity.noContent().build();
    }
}
