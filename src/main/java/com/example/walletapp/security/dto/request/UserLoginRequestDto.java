package com.example.walletapp.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserLoginRequestDto(
        @NotBlank(message = "Email can't be empty")
        @Email (message = "Invalid email")
        String email,
        @NotBlank(message = "Password can't be empty")
        @Size(min = 8, message = "Password must be at least 8 symbols long")
        String password
) {}
