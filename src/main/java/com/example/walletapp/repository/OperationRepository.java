package com.example.walletapp.repository;

import com.example.walletapp.model.Operation;
import com.example.walletapp.model.Wallet;
import com.example.walletapp.security.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OperationRepository extends JpaRepository<Operation, UUID> {
    Optional<Operation> findByIdempotencyKey(String idempotencyKey);

    @Query("""
                SELECT op
                FROM Operation op
                LEFT JOIN FETCH op.wallet w
                LEFT JOIN FETCH w.snapshot ws
                LEFT JOIN FETCH op.counterparty cp
                LEFT JOIN FETCH cp.snapshot cps
                WHERE op.id = :operationId
            """)
    Optional<Operation> findByIdWithWalletAndSnapshot(UUID operationId);

    @Query("""
                SELECT COALESCE(SUM(
                    CASE
                        WHEN op.wallet.id = :walletId THEN op.amount
                        WHEN op.counterparty.id = :walletId THEN -op.amount
                        ELSE 0
                    END
                ), 0)
                FROM Operation op
                WHERE (op.wallet.id = :walletId OR op.counterparty.id = :walletId)
                  AND op.status = 'COMPLETED'
                  AND op.createdAt > :lastOperationTimestamp
            """)
    Long sumAmountByWalletIdAfterSnapshot(UUID walletId, OffsetDateTime lastOperationTimestamp);

    @Query("""
                SELECT COUNT(op)
                FROM Operation op
                WHERE op.status = 'COMPLETED'
                AND (op.wallet.id = :walletId OR op.counterparty.id = :walletId)
                AND op.createdAt > :lastOperationTimestamp
            """)
    byte countCompletedOperationsByWalletIdAfterSnapshot(UUID walletId, OffsetDateTime lastOperationTimestamp);

    @Query("""
                SELECT op
                FROM Operation op
                WHERE op.status = 'COMPLETED'
                AND (op.wallet.id = :walletId OR op.counterparty.id = :walletId)
                AND op.createdAt > :lastOperationTimestamp
            """)
    List<Operation> findAllCompletedOperationsByWalletIdAfterSnapshot(UUID walletId, OffsetDateTime lastOperationTimestamp);

    @Query("""
                SELECT op
                FROM Operation op
                WHERE op.wallet = :wallet
                AND op.createdAt BETWEEN :from AND :to
            """)
    List<Operation> findAllOperationsByWalletStartingFromAndEndingTo(Wallet wallet, OffsetDateTime from, OffsetDateTime to);

    @Query("""
                SELECT op
                FROM Operation op
                JOIN FETCH op.wallet w
                WHERE op.id = :operationId
                AND w.user = :user
            """)
    Operation findByIdAndUserWithWallet(UUID operationId, User user);
}
