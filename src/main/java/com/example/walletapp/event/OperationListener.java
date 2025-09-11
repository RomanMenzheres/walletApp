package com.example.walletapp.event;

import com.example.walletapp.config.RabbitConfig;
import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.service.OperationService;
import com.example.walletapp.service.WalletService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@RabbitListener(queues = RabbitConfig.QUEUE)
public class OperationListener {
    private final OperationService operationService;
    private final WalletService walletService;

    @Transactional
    @RabbitHandler
    public void handleOperation(UUID operationId) {
        Operation operation = operationService.findByIdWithWallet(operationId);

        if (operation.getStatus() != OperationStatus.PENDING) return;

        Wallet sourceWallet = operation.getWallet();
        long sourceBalance = walletService.getBalance(sourceWallet);

        Wallet targetWallet = null;
        long targetBalance = 0;

        if (OperationType.TRANSFER.equals(operation.getType()) && operation.getCounterparty() != null) {
            targetWallet = operation.getCounterparty();
            targetBalance = walletService.getBalance(targetWallet);
        }

        boolean canProcess = sourceBalance + operation.getAmount() >= 0 &&
                (targetWallet == null || targetBalance - operation.getAmount() >= 0);

        operation.setStatus(canProcess ? OperationStatus.COMPLETED : OperationStatus.FAILED);
        operation.setProcessedAt(OffsetDateTime.now());
        operationService.save(operation);

        walletService.maybeCreateSnapshot(sourceWallet);
        if (targetWallet != null && canProcess) {
            walletService.maybeCreateSnapshot(targetWallet);
        }
    }
}
