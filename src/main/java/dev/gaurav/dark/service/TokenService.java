package dev.gaurav.dark.service;

import dev.gaurav.dark.common.RequestContext;
import dev.gaurav.dark.dto.TokenData;
import dev.gaurav.dark.entity.Token;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.enums.PlatformType;
import dev.gaurav.dark.enums.TokenType;
import dev.gaurav.dark.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TokenService {
    private final TokenRepository repository;
    private final RequestContext requestContext;
    private final SecureRandom RANDOM = new SecureRandom();
    private final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public void save(User user, TokenData tokenData) {
        repository.save(Token.builder()
                .user(user)
                .tokenTypeEnum(tokenData.tokenType())
                .hashedToken(hashToken(tokenData.token()))
                .userAgent(requestContext.getUserAgent())
                .ip(requestContext.getClientIp())
                .expiresAt(Instant.now().plus(tokenData.expiresIn()))
                .jti(tokenData.jti())
                .build());
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder(hashedBytes.length * 2);
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public String generateShortCode() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sb.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }
}
