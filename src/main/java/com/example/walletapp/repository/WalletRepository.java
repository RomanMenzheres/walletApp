package com.example.walletapp.repository;

import com.example.walletapp.model.Wallet;
import com.example.walletapp.security.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    List<Wallet> findByUserAndDeletedAtNull(User user);

    @Modifying
    @Query("""
                UPDATE Wallet w
                SET w.deletedAt = :time
                WHERE w.id = :walletId
            """)
    void deleteByIdAndUser(UUID walletId, OffsetDateTime time);

    @Query("""
            SELECT w
            FROM Wallet w
            WHERE w.id = :walletId
            """)
    Optional<Wallet> findById(UUID walletId);

    @Query("""
                SELECT COUNT(w) > 0
                FROM Wallet w
                WHERE w.id = :walletId
                AND w.user = :user
            """)
    boolean existsByIdAndUser(UUID walletId, User user);

    @Query("""
            SELECT w
            FROM Wallet w
            JOIN FETCH w.snapshot s
            WHERE w.id = :walletId
            """)
    Optional<Wallet> findByIdWithSnapshot(UUID walletId);
}
