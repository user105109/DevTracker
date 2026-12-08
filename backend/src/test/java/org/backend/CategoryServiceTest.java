package org.backend;

import org.backend.category.Category;
import org.backend.category.CategoryRepository;
import org.backend.category.CategoryService;
import org.backend.category.dto.CategoryRequest;
import org.backend.category.dto.CategoryResponse;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.learning.LearningRepository;
import org.backend.security.helper.CurrentUser;
import org.backend.user.User;
import org.backend.wanted.WantedRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private LearningRepository learningRepository;

    @Mock
    private WantedRepository wantedRepository;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private CategoryService categoryService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("test@example.com").build();
        lenient().when(currentUser.getUserId()).thenReturn(1L);
        lenient().when(currentUser.getUser()).thenReturn(user);
    }

    @Test
    void createCategory_shouldThrow_whenDuplicateNameIgnoreCaseExists() {
        CategoryRequest request = new CategoryRequest("backend");
        when(categoryRepository.existsByNameIgnoreCaseAndUser_Id("backend", 1L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> categoryService.createCategory(request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void createCategory_shouldSaveAndReturnDto_whenValid() {
        CategoryRequest request = new CategoryRequest("Backend");
        when(categoryRepository.existsByNameIgnoreCaseAndUser_Id("Backend", 1L)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
            Category saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CategoryResponse response = categoryService.createCategory(request);

        assertEquals(10L, response.id());
        assertEquals("Backend", response.name());
    }

    @Test
    void updateCategory_shouldSucceed_whenKeepingOwnNameWithDifferentCasing() {
        Category existing = Category.builder().id(10L).name("Backend").user(user).build();
        CategoryRequest request = new CategoryRequest("BACKEND");

        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse response = categoryService.updateCategory(10L, request);

        assertEquals("BACKEND", response.name());
        verify(categoryRepository, never()).existsByNameIgnoreCaseAndUser_Id(any(), any());
    }

    @Test
    void updateCategory_shouldThrowNotFound_whenOwnedByAnotherUser() {
        when(categoryRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.updateCategory(99L, new CategoryRequest("Cloud")));
    }

    @Test
    void deleteCategory_shouldThrow_whenReferencedByLearningOrWanted() {
        Category existing = Category.builder().id(10L).name("Backend").user(user).build();
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        when(learningRepository.existsByCategoryId(10L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> categoryService.deleteCategory(10L));
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void deleteCategory_shouldDelete_whenNoCompetenciesReferenceIt() {
        Category existing = Category.builder().id(10L).name("Backend").user(user).build();
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        when(learningRepository.existsByCategoryId(10L)).thenReturn(false);
        when(wantedRepository.existsByCategoryId(10L)).thenReturn(false);

        CategoryResponse response = categoryService.deleteCategory(10L);

        assertEquals(10L, response.id());
        verify(categoryRepository).delete(existing);
    }

    @Test
    void getCategories_shouldReturnUserCategories() {
        Category cat = Category.builder().id(10L).name("Backend").user(user).build();
        when(categoryRepository.findAllByUserId(1L)).thenReturn(List.of(cat));

        List<CategoryResponse> result = categoryService.getCategories();

        assertEquals(1, result.size());
        assertEquals("Backend", result.get(0).name());
    }
}
