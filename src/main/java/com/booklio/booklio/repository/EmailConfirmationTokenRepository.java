package com.booklio.booklio.repository;

import com.booklio.booklio.domain.EmailConfirmationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailConfirmationTokenRepository extends JpaRepository<EmailConfirmationToken, UUID> {

    Optional<EmailConfirmationToken> findByToken(String token);

    Optional<EmailConfirmationToken> findByUserId(UUID userId);

    @Modifying
    @Query("UPDATE EmailConfirmationToken t SET t.confirmedAt = CURRENT_TIMESTAMP WHERE t.token = ?1")
    void updateConfirmedAt(String token);

    @Query("SELECT t FROM EmailConfirmationToken t WHERE t.user.id = ?1 AND t.confirmedAt IS NULL AND t.expiresAt > CURRENT_TIMESTAMP")
    Optional<EmailConfirmationToken> findValidTokenByUser(UUID userId);
}