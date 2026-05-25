package com.company.project.repository;

import com.company.project.domain.PasswordResetToken;
import com.company.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByTokenHashAndUsedFalse(String tokenHash);

    @Modifying
    @Query("update PasswordResetToken t set t.used = true where t.user = :user and t.used = false")
    void markAllActiveTokensAsUsedByUser(@Param("user") User user);
}
