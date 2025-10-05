package dev.gaurav.dark.repository;

import dev.gaurav.dark.entity.RefreshToken;
import dev.gaurav.dark.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByJti(String jti);
    Optional<RefreshToken> findByHashedToken(String hashedToken);
    List<RefreshToken> findAllByUser(User user);
    List<RefreshToken> findAllByUserId(UUID userId);
    long deleteByUserIdAndExpiresAtBefore(UUID userId, Instant before);
}
