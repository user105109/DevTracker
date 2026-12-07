package org.backend.category.dto;

import lombok.Builder;
import org.backend.category.Category;
import org.backend.user.UserResponse;

@Builder
public record CategoryResponse(
        Long id,
        String name
) {

    public static CategoryResponse toDTO(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }
}
