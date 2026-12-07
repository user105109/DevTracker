package org.backend.category;

import lombok.RequiredArgsConstructor;
import org.backend.category.dto.CategoryRequest;
import org.backend.category.dto.CategoryResponse;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.learning.LearningRepository;
import org.backend.security.helper.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final LearningRepository learningRepository;
    private final CurrentUser currentUser;

    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = Category.builder()
                .name(request.name())
                .user(currentUser.getUser())
                .build();

        Category savedCategory = categoryRepository.save(category);

        return CategoryResponse.builder()
                .id(savedCategory.getId())
                .name(savedCategory.getName())
                .build();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        List<Category> categories = categoryRepository.findAllByUser_Id(currentUser.getUserId());

        return categories.stream()
                .map(CategoryResponse::toDTO)
                .toList();
    }

    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndUser_Id(currentUser.getUserId(), id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.setName(request.name());

        Category updatedCategory = categoryRepository.save(category);

        return CategoryResponse.builder()
                .id(updatedCategory.getId())
                .name(updatedCategory.getName())
                .build();
    }

    public CategoryResponse deleteCategory(Long id) {
        Category category = categoryRepository.findByIdAndUser_Id(id, currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (learningRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("Cannot delete category because it is still referenced by competencies");
        }

        categoryRepository.delete(category);

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }

}
