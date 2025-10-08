package dev.gaurav.dark.service;

import dev.gaurav.dark.common.RequestContext;
import dev.gaurav.dark.dto.TokenData;
import dev.gaurav.dark.entity.Token;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.enums.TokenTypeEnum;
import dev.gaurav.dark.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TokenService {
    private final TokenRepository repository;
    private final RequestContext requestContext;

    public void save(User user, TokenData refreshTokenData) {
        repository.save(Token.builder()
                .user(user)
                .tokenTypeEnum(TokenTypeEnum.REFRESH)
                .hashedToken(hashToken(refreshTokenData.token()))
                .userAgent(requestContext.getUserAgent())
                .ip(requestContext.getClientIp())
                .expiresAt(refreshTokenData.expiresAt())
                .jti(refreshTokenData.jti())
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
}
