package com.example.walletapp.dto.operation.request;

import com.example.walletapp.model.Enum.OperationType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateOperationRequestDto(
        @NotNull
        UUID walletId,
        UUID counterpartyId,
        @Min(1)
        long amount,
        @NotNull
        OperationType type,
        @NotEmpty
        String idempotencyKey
) {}
