package org.backend.auth.dto;

import jakarta.validation.constraints.*;
import org.backend.user.User;

public record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 5, max = 50, message = "Username must be between 5 and 50 characters")
        String username,
        @Email(message = "Email must be a valid email address")
        @NotBlank(message = "Email is required")
        String email,
        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password
) {
        public static User toEntity(RegisterRequest request) {
                return User.builder()
                        .username(request.username())
                        .email(request.email())
                        .password(request.password())
                        .build();
        }
}
