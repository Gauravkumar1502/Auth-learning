package dev.gaurav.dark.dto;

import java.util.Set;

public record AuthResponse(
        String accessToken,
        String tokenType,
        String username,
        String email,
        Set<String> roles
) {
    public static AuthResponse of(String token, String username, String email, Set<String> roles) {
        return new AuthResponse(token, "Bearer", username, email, roles);
    }
}
