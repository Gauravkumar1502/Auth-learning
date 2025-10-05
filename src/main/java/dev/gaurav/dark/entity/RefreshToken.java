package dev.gaurav.dark.entity;

import dev.gaurav.dark.enums.TokenTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "REFRESH_TOKENS",
        indexes = {
                @Index(name = "idx_refresh_user", columnList = "user_id"),
                @Index(name = "idx_refresh_jti", columnList = "jti", unique = true),
                @Index(name = "idx_refresh_device", columnList = "device_id"),
                @Index(name = "idx_refresh_fingerprint", columnList = "device_fingerprint"),
                @Index(name = "idx_refresh_expires", columnList = "expires_at")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RefreshToken extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "user_id", nullable = true)
    private User user; // nullable to support tokens created before user exists (e.g., registration)

    @Enumerated(EnumType.STRING)
    @Column(name = "token_type", nullable = false, length = 30)
    private TokenTypeEnum tokenTypeEnum; // supports REFRESH, PASSWORD_RESET, REGISTRATION

    @Column(name = "hashed_token", nullable = false, length = 255)
    private String hashedToken; // store hashed (bcrypt/argon2) token value

    @Column(name = "device_id", length = 100)
    private String deviceId; // mobile device id or browser session id

    @Column(name = "device_fingerprint", length = 255)
    private String deviceFingerprint; // browser/device fingerprint

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "ip", length = 45)
    private String ip; // IPv4/IPv6

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private RefreshToken parentToken; // for rotation/reuse detection

    @Column(name = "session_family_id")
    private UUID sessionFamilyId; // group tokens in a family for full session revocation

    @Column(name = "jti", nullable = false, unique = true, length = 50)
    private String jti; // JWT ID or opaque token id

    @Column(name = "subject_email", length = 255)
    private String subjectEmail; // for non-user-bound tokens (e.g., registration link)

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(Instant.now());
    }
}
