package dev.gaurav.dark.service;

import dev.gaurav.dark.dto.AuthResponse;
import dev.gaurav.dark.dto.LoginRequest;
import dev.gaurav.dark.dto.RegisterRequest;
import dev.gaurav.dark.entity.Role;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password())
        );

        String username = authentication.getName();
        userService.recordSuccessfulLogin(username);

        User user = userDetailsService.loadUserByUsername(username);

        String token = jwtService.generateAccessToken(user);
        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return AuthResponse.of(token, user.getUsername(), user.getEmail(), roles);
    }
}
