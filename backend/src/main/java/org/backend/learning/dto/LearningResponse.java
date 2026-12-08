package org.backend.learning.dto;

import lombok.Builder;
import org.backend.category.dto.CategoryResponse;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Proficiency;
import org.backend.learning.LearningCompetency;

@Builder
public record LearningResponse(
        Long id,
        String name,
        String description,
        Proficiency proficiency,
        Demand demand,
        Integer certifications,
        Integer projects,
        Integer courses,
        CategoryResponse category
) {
    public static LearningResponse toDTO(LearningCompetency learningCompetency) {
        return LearningResponse
                .builder()
                .id(learningCompetency.getId())
                .name(learningCompetency.getName())
                .description(learningCompetency.getDescription())
                .proficiency(learningCompetency.getProficiency())
                .demand(learningCompetency.getDemand())
                .certifications(learningCompetency.getCertifications())
                .projects(learningCompetency.getProjects())
                .courses(learningCompetency.getCourses())
                .category(CategoryResponse.toDTO(learningCompetency.getCategory()))
                .build();
    }
}
