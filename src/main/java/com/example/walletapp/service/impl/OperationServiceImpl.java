package com.example.walletapp.service.impl;

import com.example.walletapp.dto.OperationCreatedEvent;
import com.example.walletapp.dto.operation.request.CreateOperationRequestDto;
import com.example.walletapp.dto.operation.response.OperationResponseDto;
import com.example.walletapp.dto.operation.response.OperationShortDto;
import com.example.walletapp.exception.TransferException;
import com.example.walletapp.mapper.OperationMapper;
import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.repository.OperationRepository;
import com.example.walletapp.security.service.AuthenticationService;
import com.example.walletapp.service.OperationService;
import com.example.walletapp.service.WalletService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OperationServiceImpl implements OperationService {
    private final ApplicationEventPublisher applicationEventPublisher;
    private final OperationRepository operationRepository;
    private final WalletService walletService;
    private final OperationMapper operationMapper;
    private final AuthenticationService authenticationService;

    @Override
    @Transactional
    public OperationResponseDto createOperation(CreateOperationRequestDto requestDto) {
        UUID walletId = requestDto.walletId();
        UUID counterpartyId = requestDto.counterpartyId();
        if (walletId == null || walletId.equals(counterpartyId)) {
            throw new TransferException("Can not transfer money to the same wallet");
        }

        String idempotencyKey = requestDto.idempotencyKey();
        Optional<Operation> byIdempotencyKey = operationRepository.findByIdempotencyKey(idempotencyKey);

        if (byIdempotencyKey.isPresent()) {
            return operationMapper.toResponseDto(byIdempotencyKey.get());
        }

        Wallet wallet = walletService.getById(walletId);

        Wallet counterparty = walletService.findById(counterpartyId)
                .orElse(null);

        if (OperationType.TRANSFER.equals(requestDto.type()) && counterparty == null) {
            throw new TransferException("Counterparty not found!");
        }

        OperationType type = counterparty != null ? OperationType.TRANSFER : requestDto.type();
        Operation operation = Operation.builder()
                .wallet(wallet)
                .counterparty(counterparty)
                .amount(!OperationType.DEPOSIT.equals(type) ? -requestDto.amount() : requestDto.amount())
                .type(type)
                .operationNumber(operationRepository.getNextOperationNumber())
                .status(OperationStatus.PENDING)
                .idempotencyKey(idempotencyKey)
                .createdAt(OffsetDateTime.now())
                .build();

        Operation savedOperation = operationRepository.save(operation);

        applicationEventPublisher.publishEvent(new OperationCreatedEvent(savedOperation.getId()));

        return operationMapper.toResponseDto(savedOperation);
    }

    @Override
    public OperationResponseDto getByIdWithWalletAndUser(UUID operationId) {
        return operationMapper.toResponseDto(
                operationRepository.findByIdAndUserWithWallet(
                        operationId, authenticationService.getCurrentAuthenticatedUser()));
    }

    @Override
    public Operation findByIdWithWallet(UUID operationId) {
        return operationRepository.findByIdWithWallet(operationId)
                .orElseThrow(() -> new EntityNotFoundException("Operation not found!"));
    }

    @Override
    public Operation save(Operation operation) {
        return operationRepository.save(operation);
    }

    @Override
    public List<OperationShortDto> findAllOperationsByWalletIdStartingFromAndEndingTo(
            UUID walletId,
            OffsetDateTime from,
            OffsetDateTime to
    ) {
        Wallet wallet = walletService.getById(walletId);

        if (from == null) {
            from = wallet.getCreatedAt();
        }

        if (to == null) {
            to = OffsetDateTime.now();
        }

        if (from.isAfter(to)) {
            OffsetDateTime temp = from;
            from = to;
            to = temp;
        }

        Long fromNumber = operationRepository.findFirstOperationNumberAfter(walletId, from);
        Long toNumber = operationRepository.findLastOperationNumberBefore(walletId, to);

        return operationRepository.findAllOperationsByWalletBetweenNumbers(wallet, fromNumber, toNumber)
                .stream()
                .map(operationMapper::toShortDto)
                .toList();
    }

    @Override
    public List<Operation> findAllByIds(List<UUID> operationIds) {
        return operationRepository.findAllById(operationIds);
    }
}
