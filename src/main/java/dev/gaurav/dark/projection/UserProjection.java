package dev.gaurav.dark.projection;

import java.util.UUID;

public interface UserProjection {
    UUID getId();
    String getUsername();
    String getEmail();
}
