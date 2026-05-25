package com.company.project.repository;

import com.company.project.domain.RefreshToken;
import com.company.project.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update RefreshToken rt
            set rt.revoked = true
            where rt.user = :user and rt.revoked = false
            """)
    int revokeAllActiveTokensByUser(@Param("user") User user);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            delete from RefreshToken rt
            where rt.expiresAt < :now or rt.revoked = true
            """)
    int deleteExpiredOrRevokedTokens(@Param("now") Instant now);
}