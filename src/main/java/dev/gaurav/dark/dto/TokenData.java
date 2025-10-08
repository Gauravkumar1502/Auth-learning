package dev.gaurav.dark.dto;

import java.time.Instant;

public record TokenData(String token, String jti, Instant expiresAt) {
}
