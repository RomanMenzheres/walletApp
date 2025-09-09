package com.example.walletapp.controller;

import com.example.walletapp.dto.operation.request.CreateOperationRequestDto;
import com.example.walletapp.dto.operation.response.OperationResponseDto;
import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.service.OperationService;
import com.example.walletapp.service.WalletService;
import com.example.walletapp.service.WalletSnapshotService;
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
import java.util.stream.IntStream;
import java.util.stream.LongStream;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class ConcurrencyTestController {

    private final WalletService walletService;
    private final OperationService operationService;
    private final WalletSnapshotService walletSnapshotService;

    @PostMapping("/concurrent-mixed-batch")
    public ResponseEntity<String> runConcurrentTest(
            @RequestParam UUID walletId,
            @RequestParam UUID targetWalletId,
            @RequestParam(defaultValue = "200") int operationCount
    ) throws InterruptedException {

        Wallet wallet = walletService.getById(walletId);
        Wallet targetWallet = walletService.getById(targetWalletId);
        long initialBalance = walletSnapshotService.getBalance(walletId);

        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(operationCount);

        // Collect operation IDs created concurrently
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

        // Wait a bit to let async processing complete (handleOperation)
        Thread.sleep(2000);

        // Fetch all operations created in this batch
        List<Operation> processedOps = operationService.findAllByIds(operationIds);

        // Compute expected balance based on COMPLETED operations only
        long expectedBalance = initialBalance +
                processedOps.stream()
                        .filter(op -> op.getStatus() == OperationStatus.COMPLETED)
                        .mapToLong(Operation::getAmount)
                        .sum();

        // Count completed vs failed
        long completedCount = processedOps.stream()
                .filter(op -> op.getStatus() == OperationStatus.COMPLETED)
                .count();
        long failedCount = processedOps.stream()
                .filter(op -> op.getStatus() == OperationStatus.FAILED)
                .count();

        long finalBalance = walletSnapshotService.getBalance(walletId);

        String report = """
            Initial Balance: %d
            Expected Balance: %d
            Final Balance: %d
            Total Operations Created: %d
            Completed Operations: %d
            Failed Operations: %d
            Consistency Check: %s
            """.formatted(
                initialBalance,
                expectedBalance,
                finalBalance,
                operationCount,
                completedCount,
                failedCount,
                (finalBalance == expectedBalance) ? "OK" : "FAIL"
        );

        return ResponseEntity.ok(report);
    }
}
