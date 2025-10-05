package dev.gaurav.dark.constants;

public class SecurityConstants {
    public static final String[] PUBLIC_PATHS = {
            "/.well-known/jwks.json",
            "/public/**",
            "/auth/**",
            "/actuator/**",
            "/error",
            "/webjars/**",
            "/assets/**"
    };
}
