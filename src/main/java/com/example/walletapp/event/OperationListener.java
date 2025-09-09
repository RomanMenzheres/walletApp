package com.example.walletapp.event;

import com.example.walletapp.config.RabbitConfig;
import com.example.walletapp.model.Enum.OperationStatus;
import com.example.walletapp.model.Enum.OperationType;
import com.example.walletapp.model.Operation;
import com.example.walletapp.model.WalletSnapshot;
import com.example.walletapp.service.OperationService;
import com.example.walletapp.service.WalletSnapshotService;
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
    private final WalletSnapshotService walletSnapshotService;

    @Transactional
    @RabbitHandler
    public void handleOperation(UUID operationId) {
        Operation operation = operationService.findByIdWithWalletAndSnapshot(operationId);

        if (operation.getStatus() != OperationStatus.PENDING) return;

        WalletSnapshot sourceSnapshot = operation.getWallet().getSnapshot();
        long sourceBalance = walletSnapshotService.getBalance(sourceSnapshot.getId());

        WalletSnapshot targetSnapshot = null;
        long targetBalance = 0;

        if (OperationType.TRANSFER.equals(operation.getType()) && operation.getCounterparty() != null) {
            targetSnapshot = operation.getCounterparty().getSnapshot();
            targetBalance = walletSnapshotService.getBalance(targetSnapshot.getId());
        }

        boolean canProcess = sourceBalance + operation.getAmount() >= 0 &&
                (targetSnapshot == null || targetBalance - operation.getAmount() >= 0);

        operation.setStatus(canProcess ? OperationStatus.COMPLETED : OperationStatus.FAILED);
        operation.setProcessedAt(OffsetDateTime.now());
        operationService.save(operation);

        walletSnapshotService.maybeUpdateSnapshot(sourceSnapshot.getId());
        if (targetSnapshot != null) {
            walletSnapshotService.maybeUpdateSnapshot(targetSnapshot.getId());
        }
    }
}
