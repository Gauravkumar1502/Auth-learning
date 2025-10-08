package dev.gaurav.dark.service;

import dev.gaurav.dark.dto.AuthResponse;
import dev.gaurav.dark.dto.LoginRequest;
import dev.gaurav.dark.dto.TokenData;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtService jwtService;
    private final TokenService tokenService;

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password())
        );

        userService.recordSuccessfulLogin(authentication.getName());

        User user = (User) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);
        TokenData refreshTokenData = jwtService.generateRefreshToken(user);

        tokenService.save(user, refreshTokenData);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .expiresIn(jwtService.getTokenExpiryDuration().toSeconds())
                .refreshToken(refreshTokenData.token())
                .refreshExpiresIn(jwtService.getRefreshTokenExpiryDuration().toSeconds())
                .tokenType("Bearer")
                .build();
    }
}
