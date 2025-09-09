package com.example.walletapp.service;

import com.example.walletapp.dto.operation.request.CreateOperationRequestDto;
import com.example.walletapp.dto.operation.response.OperationResponseDto;
import com.example.walletapp.dto.operation.response.OperationShortDto;
import com.example.walletapp.model.Operation;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface OperationService {
    OperationResponseDto createOperation(CreateOperationRequestDto requestDto);

    OperationResponseDto getByIdWithWalletAndUser(UUID operationId);

    Operation findByIdWithWalletAndSnapshot(UUID fromString);

    Operation save(Operation operation);


    List<OperationShortDto> findAllOperationsByWalletIdStartingFromAndEndingTo(UUID walletId, OffsetDateTime from, OffsetDateTime to);

    List<Operation> findAllByIds(List<UUID> operationIds);
}
