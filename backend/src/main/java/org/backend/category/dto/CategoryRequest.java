package org.backend.category.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        @Size(min = 2, message = "Category name must be at least 2 characters long")
        String name
) {
    public CategoryRequest {
        if (name != null) {
            name = name.trim();
        }
    }
}
