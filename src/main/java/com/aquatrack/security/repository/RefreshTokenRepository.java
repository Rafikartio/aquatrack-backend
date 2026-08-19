package com.aquatrack.security.repository;

import com.aquatrack.security.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Query("""
        SELECT r FROM RefreshToken r JOIN FETCH r.user u 
        WHERE r.token = :token
        """)
    Optional<RefreshToken> findByToken(@Param("token") String token);
    long deleteAllByRevokedTrueAndExpiredAtBefore(LocalDateTime time);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.user.id = :userId")
    long revokeOldTokensByUserId(@Param("userId") Long userId);
}
