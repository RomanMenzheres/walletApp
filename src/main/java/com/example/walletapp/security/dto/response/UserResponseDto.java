package com.example.walletapp.security.dto.response;

import lombok.Builder;
import java.util.UUID;

@Builder
public record UserResponseDto(
        UUID id,
        String email,
        String firstName,
        String lastName
) {}
