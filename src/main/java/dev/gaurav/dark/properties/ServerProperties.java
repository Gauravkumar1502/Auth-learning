package dev.gaurav.dark.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "server")
public record ServerProperties(
        @NotEmpty(message = "Server address must not be empty")
        String address,

        @NotNull(message = "Server port must not be null")
        Integer port
) {
    public String getFullUrl() {
        return "http://" + address + ":" + port;
    }
}
