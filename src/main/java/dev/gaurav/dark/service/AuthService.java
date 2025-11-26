package dev.gaurav.dark.service;

import dev.gaurav.dark.dto.AuthResponse;
import dev.gaurav.dark.dto.LoginRequest;
import dev.gaurav.dark.dto.RegisterRequest;
import dev.gaurav.dark.dto.TokenData;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.enums.PlatformType;
import dev.gaurav.dark.enums.TokenType;
import dev.gaurav.dark.event.LoginSuccessEvent;
import dev.gaurav.dark.properties.ServerProperties;
import dev.gaurav.dark.security.JwtService;
import dev.gaurav.dark.util.MailUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtService jwtService;
    private final TokenService tokenService;
    private final ApplicationEventPublisher eventPublisher;
    private final MailUtil mailUtil;

    public AuthResponse login(LoginRequest request, PlatformType platform) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password())
        );

        userService.recordSuccessfulLogin(authentication.getName());

        User user = (User) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user, Map.of(
                "client", platform.name()));
        TokenData refreshTokenData = jwtService.generateRefreshToken(user, Map.of(
                "client", platform.name()));

        tokenService.save(user, refreshTokenData);
        eventPublisher.publishEvent(new LoginSuccessEvent(user.getEmail(), user.getUsername()));
        return AuthResponse.builder()
                .accessToken(accessToken)
                .expiresIn(jwtService.getTokenExpiryDuration().toSeconds())
                .refreshToken(refreshTokenData.token())
                .refreshExpiresIn(jwtService.getRefreshTokenExpiryDuration().toSeconds())
                .tokenType("Bearer")
                .build();
    }

    public String register(RegisterRequest request, PlatformType platform) {
        User user = userService.register(request.email());
        TokenData tokenData = switch (platform) {
            case WEB -> {
                yield new TokenData(
                        TokenType.REGISTRATION,
                        UUID.randomUUID().toString(),
                        null,
                        Duration.ofHours(24)
                );
            }
            case MOBILE -> {
                yield new TokenData(
                        TokenType.REGISTRATION,
                        tokenService.generateShortCode(),
                        null,
                        Duration.ofMinutes(15)
                );
            }
        };
        tokenService.save(user, tokenData);
        log.info("Registration thread name: {}", Thread.currentThread().getName());
        mailUtil.sendRegistrationMail(user.getEmail(), platform, tokenData.token(), tokenData.expiresIn());
        return """
               Registration successful!
               We've sent a verification link to your email address.
               Please use that link to verify your email address and set your password to activate your account.""";
    }

}
