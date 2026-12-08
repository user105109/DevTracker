package org.backend.category;

import lombok.RequiredArgsConstructor;
import org.backend.category.dto.CategoryRequest;
import org.backend.category.dto.CategoryResponse;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.learning.LearningRepository;
import org.backend.security.helper.CurrentUser;
import org.backend.wanted.WantedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final LearningRepository learningRepository;
    private final WantedRepository wantedRepository;
    private final CurrentUser currentUser;

    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCaseAndUser_Id(request.name(), currentUser.getUserId())) {
            throw new IllegalStateException("Category with this name already exists");
        }

        Category category = Category.builder()
                .name(request.name())
                .user(currentUser.getUser())
                .build();

        Category savedCategory = categoryRepository.save(category);

        return CategoryResponse.toDTO(savedCategory);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        List<Category> categories = categoryRepository.findAllByUserId(currentUser.getUserId());

        return categories.stream()
                .map(CategoryResponse::toDTO)
                .toList();
    }

    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository
                .findByIdAndUserId(id, currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getName().equalsIgnoreCase(request.name())
                && categoryRepository.existsByNameIgnoreCaseAndUser_Id(
                request.name(), currentUser.getUserId())) {
            throw new IllegalStateException("Category with this name already exists");
        }

        category.setName(request.name());

        return CategoryResponse.toDTO(categoryRepository.save(category));
    }

    public CategoryResponse deleteCategory(Long id) {
        Category category = categoryRepository.findByIdAndUserId(id, currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (learningRepository.existsByCategoryId(id)
                || wantedRepository.existsByCategoryId(id)) {
            throw new IllegalStateException(
                    "Cannot delete category because it is still referenced by competencies"
            );
        }

        categoryRepository.delete(category);

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }

}
