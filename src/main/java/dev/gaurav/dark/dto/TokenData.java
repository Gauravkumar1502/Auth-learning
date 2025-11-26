package dev.gaurav.dark.dto;

import dev.gaurav.dark.enums.TokenType;

import java.time.Duration;

public record TokenData(TokenType tokenType, String token, String jti, Duration expiresIn) {
}
