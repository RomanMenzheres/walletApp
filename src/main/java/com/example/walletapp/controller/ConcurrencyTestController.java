package com.example.walletapp.controller;

import com.example.walletapp.dto.operation.request.CreateOperationRequestDto;
import com.example.walletapp.dto.operation.response.OperationResponseDto;
import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.service.OperationService;
import com.example.walletapp.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class ConcurrencyTestController {

    private final WalletService walletService;
    private final OperationService operationService;

    @PostMapping("/concurrent-mixed-batch")
    public ResponseEntity<String> runConcurrentTest(
            @RequestParam UUID walletId,
            @RequestParam UUID targetWalletId,
            @RequestParam(defaultValue = "200") int operationCount
    ) throws InterruptedException {
        Wallet wallet = walletService.getById(walletId);
        Wallet targetWallet = walletService.getById(targetWalletId);
        long initialBalance = walletService.getBalance(wallet);

        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(operationCount);

        List<UUID> operationIds = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < operationCount; i++) {
            executor.submit(() -> {
                try {
                    OperationType type;
                    UUID counterpartyId = null;
                    int rand = ThreadLocalRandom.current().nextInt(3);
                    long amount = ThreadLocalRandom.current().nextLong(1, 100);

                    switch (rand) {
                        case 0 -> type = OperationType.DEPOSIT;
                        case 1 -> type = OperationType.WITHDRAW;
                        case 2 -> {
                            type = OperationType.TRANSFER;
                            counterpartyId = targetWalletId;
                        }
                        default -> type = OperationType.DEPOSIT;
                    }

                    CreateOperationRequestDto dto = new CreateOperationRequestDto(
                            walletId,
                            counterpartyId,
                            amount,
                            type,
                            UUID.randomUUID().toString()
                    );

                    OperationResponseDto response = operationService.createOperation(dto);
                    operationIds.add(response.getOperationId());

                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        Thread.sleep(operationCount * 30L);

        List<Operation> processedOps = operationService.findAllByIds(operationIds);

        long expectedBalance = initialBalance +
                processedOps.stream()
                        .filter(op -> op.getStatus() == OperationStatus.COMPLETED)
                        .mapToLong(Operation::getAmount)
                        .sum();

        long completedCount = processedOps.stream()
                .filter(op -> OperationStatus.COMPLETED.equals(op.getStatus()))
                .count();
        long failedCount = processedOps.stream()
                .filter(op -> OperationStatus.FAILED.equals(op.getStatus()))
                .count();
        long pendingCount = processedOps.size() - completedCount - failedCount;
        long deposits = processedOps.stream()
                .filter(op -> OperationType.DEPOSIT.equals(op.getType()))
                .count();
        long withdraws = processedOps.stream()
                .filter(op -> OperationType.WITHDRAW.equals(op.getType()))
                .count();
        long transfers = processedOps.size() - deposits - withdraws;

        long finalBalance = walletService.getBalance(wallet);

        String report = """
            Initial Balance: %d
            Expected Balance: %d
            Final Balance: %d
            Total Operations Created: %d
            Completed Operations: %d
            Failed Operations: %d
            Pending Operations: %d
            Deposit Operations: %d
            Withdraw Operations: %d
            Transfer Operations: %d
            Consistency Check: %s
            """.formatted(
                initialBalance,
                expectedBalance,
                finalBalance,
                operationCount,
                completedCount,
                failedCount,
                pendingCount,
                deposits,
                withdraws,
                transfers,
                (finalBalance == expectedBalance) ? "OK" : "FAIL"
        );

        return ResponseEntity.ok(report);
    }
}
