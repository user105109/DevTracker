package org.backend.learning;

import lombok.RequiredArgsConstructor;
import org.backend.category.Category;
import org.backend.category.CategoryRepository;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.learning.dto.LearningRequest;
import org.backend.learning.dto.LearningResponse;
import org.backend.security.helper.CurrentUser;
import org.backend.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class LearningService {

    private final LearningRepository learningRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUser currentUser;

    public LearningResponse createLearningCompetency(LearningRequest request) {
        if (learningRepository.existsByNameIgnoreCaseAndUser_Id(request.name(), currentUser.getUserId())) {
            throw new IllegalArgumentException("Competency with this name already exists");
        }

        User user = currentUser.getUser();

        Category category = categoryRepository
                .findByIdAndUserId(request.categoryId(), user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found")
                );

        LearningCompetency competency =
                LearningRequest.toEntity(request, category, user);

        LearningCompetency saved = learningRepository.save(competency);

        return LearningResponse.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public LearningResponse getLearningCompetency(Long id) {

        LearningCompetency competency =
                learningRepository.findByIdAndUserId(id, currentUser.getUserId()).orElseThrow(
                        () -> new ResourceNotFoundException("Competency not found")
                );

        return LearningResponse.toDTO(competency);
    }

    @Transactional(readOnly = true)
    public List<LearningResponse> getLearningCompetencies() {

        List<LearningCompetency> competencies =
                learningRepository.findAllByUserId(currentUser.getUserId());

        return competencies.stream()
                .map(LearningResponse::toDTO)
                .toList();
    }

    public LearningResponse updateLearning(Long id, LearningRequest request) {
        User user = currentUser.getUser();

        LearningCompetency competency = learningRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Competency not found")
                );

        Category category = categoryRepository
                .findByIdAndUserId(request.categoryId(), user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found")
                );

        if (!competency.getName().equalsIgnoreCase(request.name())
                && learningRepository.existsByNameIgnoreCaseAndUser_Id(
                request.name(), user.getId())) {
            throw new IllegalStateException("Competency with this name already exists");
        }

        competency.setName(request.name());
        competency.setDescription(request.description());
        competency.setProficiency(request.proficiency());
        competency.setDemand(request.demand());
        competency.setCertifications(request.certifications());
        competency.setProjects(request.projects());
        competency.setCourses(request.courses());
        competency.setCategory(category);

        return LearningResponse.toDTO(
                learningRepository.save(competency)
        );
    }

    public void deleteLearning(Long id) {

        LearningCompetency competency = learningRepository
                .findByIdAndUserId(id, currentUser.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Competency not found")
                );

        learningRepository.delete(competency);
    }
}