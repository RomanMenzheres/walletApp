package com.example.walletapp.service.impl;

import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.model.WalletSnapshot;
import com.example.walletapp.repository.OperationRepository;
import com.example.walletapp.repository.WalletSnapshotRepository;
import com.example.walletapp.service.WalletSnapshotService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletSnapshotServiceImpl implements WalletSnapshotService {
    private static final byte SNAPSHOT_THRESHOLD = 100;

    private final WalletSnapshotRepository walletSnapshotRepository;
    private final OperationRepository operationRepository;

    @Override
    @Transactional
    public void maybeUpdateSnapshot(UUID walletSnapshotId) {
        WalletSnapshot walletSnapshot = walletSnapshotRepository.findByIdForUpdate(walletSnapshotId)
                .orElseThrow(() -> new EntityNotFoundException("WalletSnapshot not found"));

        Wallet wallet = walletSnapshot.getWallet();

        byte operationsSince = operationRepository.countCompletedOperationsByWalletIdAfterSnapshot(
                wallet.getId(), walletSnapshot.getLastOperationTimestamp());

        if (operationsSince >= SNAPSHOT_THRESHOLD) {
            List<Operation> recentOps = operationRepository.findAllCompletedOperationsByWalletIdAfterSnapshot(
                    wallet.getId(), walletSnapshot.getLastOperationTimestamp());

            long delta = recentOps.stream().mapToLong(Operation::getAmount).sum();

            walletSnapshot.setBalance(walletSnapshot.getBalance() + delta);
            walletSnapshot.setLastOperationTimestamp(recentOps.get(recentOps.size() - 1).getCreatedAt());

            walletSnapshotRepository.save(walletSnapshot);
        }
    }

    @Override
    @Transactional
    public long getBalance(UUID walletSnapshotId) {
        WalletSnapshot walletSnapshot = getById(walletSnapshotId);
        Long delta = operationRepository.sumAmountByWalletIdAfterSnapshot(
                walletSnapshot.getWallet().getId(), walletSnapshot.getLastOperationTimestamp());
        return walletSnapshot.getBalance() + delta;
    }

    @Override
    public WalletSnapshot getById(UUID walletSnapshotId) {
        return walletSnapshotRepository.findById(walletSnapshotId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet Snapshot not found!"));
    }
}
