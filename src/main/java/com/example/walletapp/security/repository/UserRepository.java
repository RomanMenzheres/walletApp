package com.example.walletapp.security.repository;

import com.example.walletapp.security.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    @Query("""
            SELECT u
            FROM User u
            LEFT JOIN FETCH u.role
            WHERE u.deletedAt IS NULL
            AND LOWER(u.email) = LOWER(:email)
    """)
    Optional<User> findByEmailIgnoreCase(String email);
}
