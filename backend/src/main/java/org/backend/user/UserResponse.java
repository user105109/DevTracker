package org.backend.user;

import lombok.Builder;

@Builder
public record UserResponse(
        Long id,
        String username,
        String email
) {
    public static UserResponse toDTO(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }
}
