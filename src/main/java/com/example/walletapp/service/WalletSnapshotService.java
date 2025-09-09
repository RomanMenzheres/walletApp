package com.example.walletapp.service;

import com.example.walletapp.model.WalletSnapshot;
import java.util.UUID;

public interface WalletSnapshotService {

    void maybeUpdateSnapshot(UUID walletSnapshotId);

    long getBalance(UUID walletSnapshotId);

    WalletSnapshot getById(UUID walletSnapshotId);
}
