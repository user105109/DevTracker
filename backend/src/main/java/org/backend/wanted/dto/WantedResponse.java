
package org.backend.wanted.dto;

import lombok.Builder;
import org.backend.category.dto.CategoryResponse;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Difficulty;
import org.backend.common.enums.TimeUnit;
import org.backend.wanted.WantedCompetency;

@Builder
public record WantedResponse(
        Long id,
        String name,
        String description,
        Difficulty difficulty,
        Demand demand,
        Integer estimatedTime,
        TimeUnit timeUnit,
        CategoryResponse category

) {
    public static WantedResponse toDTO(WantedCompetency competency) {
        return WantedResponse.builder()
                .id(competency.getId())
                .name(competency.getName())
                .description(competency.getDescription())
                .difficulty(competency.getDifficulty())
                .demand(competency.getDemand())
                .estimatedTime(competency.getEstimatedTime())
                .timeUnit(competency.getTimeUnit())
                .category(CategoryResponse.toDTO(competency.getCategory()))
                .build();
    }
}
