package com.example.walletapp.mapper;

import com.example.walletapp.dto.operation.response.OperationResponseDto;
import com.example.walletapp.dto.operation.response.OperationShortDto;
import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OperationMapper {
    private final WalletMapper walletMapper;

    public OperationShortDto toShortDto(Operation operation) {
        return OperationShortDto.builder()
                .operationId(operation.getId())
                .amount(operation.getAmount())
                .status(operation.getStatus())
                .type(operation.getType())
                .build();
    }

    public OperationResponseDto toResponseDto(Operation operation) {
        Wallet wallet = operation.getWallet();
        Wallet counterparty = operation.getCounterparty();
        return OperationResponseDto.builder()
                .operationId(operation.getId())
                .amount(operation.getAmount())
                .wallet(walletMapper.toWithUserResponseDto(wallet))
                .counterparty(walletMapper.toWithUserResponseDto(counterparty))
                .type(operation.getType())
                .status(operation.getStatus())
                .createdAt(operation.getCreatedAt())
                .build();
    }
}
