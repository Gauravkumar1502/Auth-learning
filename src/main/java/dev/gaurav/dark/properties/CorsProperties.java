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
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties (
        @NotEmpty(message = "At least one allowed origin must be configured")
        List<String> allowedOrigins,

        @DefaultValue({"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"})
        List<String> allowedMethods,

        @DefaultValue("*")
        List<String> allowedHeaders,

        @DefaultValue
        List<String> exposedHeaders,

        @NotNull
        @DefaultValue("true")
        Boolean allowCredentials,

        @Min(0)
        @Max(86400)
        @DefaultValue("3600") // 1 hour by default
        Long maxAge
) {}
