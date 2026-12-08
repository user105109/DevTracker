
package org.backend.wanted;

import lombok.RequiredArgsConstructor;
import org.backend.category.Category;
import org.backend.category.CategoryRepository;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.security.helper.CurrentUser;
import org.backend.user.User;
import org.backend.wanted.dto.WantedRequest;
import org.backend.wanted.dto.WantedResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class WantedService {

    private final WantedRepository wantedRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUser currentUser;

    public WantedResponse createWantedCompetency(WantedRequest request) {
        if (wantedRepository.existsByNameIgnoreCaseAndUserId(request.name(), currentUser.getUserId())) {
            throw new IllegalStateException("Competency with this name already exists");
        }

        User user = currentUser.getUser();

        Category category = categoryRepository.findByIdAndUserId(
                request.categoryId(), user.getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Category not found")
        );

        WantedCompetency competency =
                WantedRequest.toEntity(request, category, user);

        return WantedResponse.toDTO(
                wantedRepository.save(competency)
        );
    }

    @Transactional(readOnly = true)
    public List<WantedResponse> getWantedCompetencies() {

        return wantedRepository.findAllByUserId(currentUser.getUserId())
                .stream()
                .map(WantedResponse::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public WantedResponse getWantedCompetency(Long id) {

        WantedCompetency competency = wantedRepository
                .findByIdAndUserId(id, currentUser.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Competency not found")
                );

        return WantedResponse.toDTO(competency);
    }

    public WantedResponse updateWantedCompetency(Long id, WantedRequest request) {
        User user = currentUser.getUser();

        WantedCompetency competency = wantedRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Competency not found")
                );

        Category category = categoryRepository.findByIdAndUserId(
                request.categoryId(), user.getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Category not found")
        );

        if (wantedRepository.existsByNameIgnoreCaseAndUserId(request.name(), user.getId())
                && !competency.getName().equalsIgnoreCase(request.name())) {
            throw new IllegalStateException("Competency with this name already exists");
        }

        competency.setName(request.name());
        competency.setDescription(request.description());
        competency.setDifficulty(request.difficulty());
        competency.setDemand(request.demand());
        competency.setEstimatedTime(request.estimatedTime());
        competency.setTimeUnit(request.timeUnit());
        competency.setCategory(category);

        return WantedResponse.toDTO(
                wantedRepository.save(competency)
        );
    }

    public void deleteWantedCompetency(Long id) {

        WantedCompetency competency = wantedRepository
                .findByIdAndUserId(id, currentUser.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Competency not found")
                );

        wantedRepository.delete(competency);
    }
}
