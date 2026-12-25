package dev.eusebiu.nettools.repository;

import dev.eusebiu.nettools.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);


    @Modifying
    @Query(value = """
           update refresh_token
           set revoked_at = :revokedAt
           where session_id = :sessionId
             and revoked_at is null
          """, nativeQuery = true)
    void revokeSession(
            @Param("sessionId") UUID sessionId,
            @Param("revokedAt") Instant revokedAt
    );

    @Modifying
    @Query(value = """
           update refresh_token
           set revoked_at = :revokedAt
           where user_id_fk = :userId
             and revoked_at is null
           """, nativeQuery = true)
    void revokeAllSessions(
            @Param("userId") Long userId,
            @Param("revokedAt") Instant revokedAt
    );
}
