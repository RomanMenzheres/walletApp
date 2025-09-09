package com.example.walletapp.dto.operation.response;

import com.example.walletapp.dto.wallet.response.WalletWithUserResponseDto;
import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
@Getter
@AllArgsConstructor
public class OperationResponseDto {
    private UUID operationId;
    private WalletWithUserResponseDto wallet;
    private WalletWithUserResponseDto counterparty;
    private long amount;
    private OperationType type;
    private OperationStatus status;
    private OffsetDateTime createdAt;
}
