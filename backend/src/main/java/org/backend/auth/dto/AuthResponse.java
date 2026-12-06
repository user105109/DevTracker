package org.backend.auth.dto;

import lombok.Builder;
import org.backend.user.UserResponse;

@Builder
public record AuthResponse(
        UserResponse user,
        String token
) {
}
