package com.example.walletapp.dto.operation.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CalculatedAmountSinceSnapshotResponseDto {
    private Long count;
    private Long amount;
    private Long lastOperationNumber;
}
