package org.backend.learning.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import org.backend.category.Category;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Proficiency;
import org.backend.learning.LearningCompetency;
import org.backend.user.User;

@Builder
public record LearningRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 120, message = "Name must be 2 characters at least")
        String name,
        String description,
        @NotNull(message = "Proficiency is required")
        Proficiency proficiency,
        @NotNull(message = "Demand is required")
        Demand demand,
        @PositiveOrZero(message = "Certification must be a positive number")
        Integer certifications,
        @PositiveOrZero(message = "Projects must be a positive number")
        Integer projects,
        @PositiveOrZero(message = "Courses must be a positive number")
        Integer courses,
        @NotNull
        Long categoryId
) {
    public LearningRequest {
        if (name != null) {
            name = name.trim();
        }

        certifications = certifications == null ? 0 : certifications;
        projects = projects == null ? 0 : projects;
        courses = courses == null ? 0 : courses;
    }

    public static LearningCompetency toEntity(LearningRequest request, Category category, User user) {
        return LearningCompetency
                .builder()
                .name(request.name)
                .description(request.description)
                .proficiency(request.proficiency)
                .demand(request.demand)
                .certifications(request.certifications)
                .projects(request.projects)
                .courses(request.courses)
                .category(category)
                .user(user)
                .build();
    }
}