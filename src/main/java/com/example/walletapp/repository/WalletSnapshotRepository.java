package com.example.walletapp.repository;

import com.example.walletapp.model.WalletSnapshot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletSnapshotRepository extends JpaRepository<WalletSnapshot, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT ws
            FROM WalletSnapshot ws
            WHERE ws.id = :walletSnapshotId
            """)
    Optional<WalletSnapshot> findByIdForUpdate(UUID walletSnapshotId);
}
