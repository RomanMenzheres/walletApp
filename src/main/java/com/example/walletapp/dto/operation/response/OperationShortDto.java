package com.example.walletapp.dto.operation.response;

import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import lombok.Builder;
import lombok.Getter;
import java.util.UUID;

@Builder
@Getter
public class OperationShortDto {
    private UUID operationId;
    private long amount;
    private OperationType type;
    private OperationStatus status;
}
