package com.example.walletapp.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequestDto(
    @Email
    @NotBlank(message = "Email can't be empty")
    String email,
    @NotBlank(message = "Password can't be empty")
    @Size(min = 8, message = "Password must be at least 8 symbols long")
    String password,
    @NotBlank(message = "The first name couldn't be empty")
    String firstName,
    @NotBlank(message = "The last name couldn't be empty")
    String lastName
) {}
