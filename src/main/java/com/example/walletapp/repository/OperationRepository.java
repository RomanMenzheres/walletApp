package com.example.walletapp.repository;

import com.example.walletapp.dto.operation.response.CalculatedAmountSinceSnapshotResponseDto;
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
                LEFT JOIN FETCH op.counterparty cp
                WHERE op.id = :operationId
            """)
    Optional<Operation> findByIdWithWallet(UUID operationId);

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
                  AND op.operationNumber > :lastOperationNumber
            """)
    Long sumAmountByWalletIdAfterSnapshot(UUID walletId, Long lastOperationNumber);

    @Query("""
                SELECT op
                FROM Operation op
                JOIN FETCH op.wallet w
                WHERE op.id = :operationId
                AND w.user = :user
            """)
    Operation findByIdAndUserWithWallet(UUID operationId, User user);

    @Query("""
                SELECT new com.example.walletapp.dto.operation.response.CalculatedAmountSinceSnapshotResponseDto(
                    COUNT(o.id),
                    COALESCE(SUM(
                        CASE
                            WHEN o.wallet.id = :walletId THEN o.amount
                            WHEN o.counterparty.id = :walletId THEN -o.amount
                            ELSE 0
                        END
                    ), 0),
                    COALESCE(MAX(o.operationNumber), :lastOperationNumber)
                )
                FROM Operation o
                WHERE (o.wallet.id = :walletId OR o.counterparty.id = :walletId)
                  AND o.status = 'COMPLETED'
                  AND o.operationNumber > :lastOperationNumber
            """)
    CalculatedAmountSinceSnapshotResponseDto calculateAmountSinceSnapshot(UUID walletId, Long lastOperationNumber);

    @Query("""
                SELECT o.operationNumber
                FROM Operation o
                WHERE o.wallet.id = :walletId
                AND o.createdAt >= :from
                ORDER BY o.createdAt ASC
            """)
    Long findFirstOperationNumberAfter(UUID walletId, OffsetDateTime from);

    @Query("""
                SELECT o.operationNumber
                FROM Operation o
                WHERE o.wallet.id = :walletId
                AND o.createdAt <= :to
                ORDER BY o.createdAt DESC
            """)
    Long findLastOperationNumberBefore(UUID walletId, OffsetDateTime to);

    @Query("""
                SELECT o.operationNumber
                FROM Operation o
                WHERE o.wallet.id = :walletId
                AND o.processedAt <= :to
                AND o.status = 'COMPLETED'
                ORDER BY o.createdAt DESC
            """)
    Long findLastCompletedOperationNumberBefore(UUID walletId, OffsetDateTime to);

    @Query("""
                SELECT o
                FROM Operation o
                WHERE o.wallet.id = :walletId
                AND o.operationNumber BETWEEN :fromNumber AND :toNumber
                ORDER BY o.operationNumber ASC
            """)
    List<Operation> findAllOperationsByWalletBetweenNumbers(Wallet wallet, Long fromNumber, Long toNumber);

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
                  AND op.operationNumber > :startingFromOperation
                  AND op.operationNumber <= :endingOnOperation
            """)
    Long sumAmountByWalletIdBetweenNumbers(UUID walletId, long startingFromOperation, long endingOnOperation);

    @Query(value = "SELECT NEXT VALUE FOR operation_number_seq", nativeQuery = true)
    Long getNextOperationNumber();

    @Query("""
                SELECT SUM(o.amount)
                FROM Operation o
                WHERE o.wallet.id = :walletId
                AND o.operationNumber <= :lastOperationNumber
                AND o.status = 'COMPLETED'
            """)
    Long sumAmountByWalletIdUpToOperationNumber(UUID walletId, Long lastOperationNumber);
}
