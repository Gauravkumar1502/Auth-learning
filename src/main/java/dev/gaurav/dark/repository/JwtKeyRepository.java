package dev.gaurav.dark.repository;

import dev.gaurav.dark.entity.JwtKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JwtKeyRepository extends JpaRepository<JwtKey, UUID> {
    Optional<JwtKey> findFirstByActiveTrueOrderByCreatedAtDesc();

    List<JwtKey> findAllByRevokedFalse();

    Optional<JwtKey> findByIdAndRevokedFalse(UUID id);
    // make all keys past key as inactive true

    @Modifying
    @Query("UPDATE JwtKey k SET k.active = false")
    int deactivateAllKeys();
}
