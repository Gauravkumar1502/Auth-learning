package dev.gaurav.dark.properties;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotEmpty(message = "Issuer must not be empty")
        String issuer,

        @NotEmpty(message = "Audience must not be empty")
        String audience,

        @NotNull(message = "Access TTL minutes must not be null")
        @Min(value = 5, message = "Access TTL minutes must be at least 5 minute")
        @Max(value = 120, message = "Access TTL minutes must not exceed 120 minutes")
        Integer accessTtlMinutes,

        @NotNull(message = "Refresh TTL minutes must not be null")
        @Min(value = 1, message = "Refresh TTL days must be at least 1 day")
        @Max(value = 30, message = "Refresh TTL days must not exceed 30 days")
        Integer refreshTtlDays,

        @DefaultValue("0 0 0 1 * *")
        String keyRotationCron
) {}
