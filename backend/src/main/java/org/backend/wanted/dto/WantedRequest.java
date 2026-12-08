
package org.backend.wanted.dto;

import jakarta.validation.constraints.*;
import org.backend.category.Category;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Difficulty;
import org.backend.common.enums.TimeUnit;
import org.backend.user.User;
import org.backend.wanted.WantedCompetency;

public record WantedRequest(

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 120, message = "Name must be between 2 and 120 characters")
        String name,

        String description,

        @NotNull(message = "Difficulty is required")
        Difficulty difficulty,

        @NotNull(message = "Demand is required")
        Demand demand,

        @Positive(message = "Estimated time must be positive")
        Integer estimatedTime,

        TimeUnit timeUnit,

        @NotNull(message = "Category is required")
        Long categoryId

) {
    public WantedRequest {
        if (name != null) {
            name = name.trim();
        }
    }
    public static WantedCompetency toEntity(
            WantedRequest request, Category category, User user
    ) {
        return WantedCompetency.builder()
                .name(request.name())
                .description(request.description())
                .difficulty(request.difficulty())
                .demand(request.demand())
                .estimatedTime(request.estimatedTime())
                .timeUnit(request.timeUnit())
                .category(category)
                .user(user)
                .build();
    }
}
