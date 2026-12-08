package org.backend;

import org.backend.category.Category;
import org.backend.category.CategoryRepository;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Proficiency;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.learning.LearningCompetency;
import org.backend.learning.LearningRepository;
import org.backend.learning.LearningService;
import org.backend.learning.dto.LearningRequest;
import org.backend.learning.dto.LearningResponse;
import org.backend.security.helper.CurrentUser;
import org.backend.user.User;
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
class LearningServiceTest {

    @Mock
    private LearningRepository learningRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private LearningService learningService;

    private User user;
    private Category category;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("tester")
                .email("test@example.com")
                .build();

        category = Category.builder()
                .id(10L)
                .name("Backend")
                .user(user)
                .build();

        lenient().when(currentUser.getUserId()).thenReturn(1L);
        lenient().when(currentUser.getUser()).thenReturn(user);
    }


    // 1. Duplicates (including casing like "spring boot" vs "Spring Boot")
    @Test
    void create_shouldThrow_whenDuplicateNameIgnoreCaseExists() {
        LearningRequest request = new LearningRequest(
                "  spring boot ", "Desc",
                Proficiency.BEGINNER, Demand.ESSENTIAL,
                0, 0, 0, 10L
        );

        when(learningRepository.existsByNameIgnoreCaseAndUser_Id(
                request.name(), 1L
        )).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> learningService.createLearningCompetency(request)
        );

        verify(learningRepository, never()).save(any());
        verifyNoInteractions(categoryRepository);
    }

    // 2. Ownership (cannot update/delete another user's competency)
    @Test
    void update_shouldThrowNotFound_whenCompetencyBelongsToAnotherUser() {
        LearningRequest request = new LearningRequest(
                "Docker", "Desc", Proficiency.INTERMEDIATE, Demand.ESSENTIAL, 0, 1, 1, 10L
        );

        when(learningRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> learningService.updateLearning(99L, request));
        verify(learningRepository, never()).save(any());
    }

    // 3. Update keeps own name (renaming "Spring Boot" -> "SPRING BOOT" on the SAME item should succeed)
    @Test
    void update_shouldSucceed_whenKeepingOwnNameWithDifferentCasing() {
        LearningCompetency existing = LearningCompetency.builder()
                .id(5L).name("Spring Boot").proficiency(Proficiency.BEGINNER)
                .demand(Demand.ESSENTIAL).certifications(0).projects(0).courses(0)
                .category(category).user(user).build();

        LearningRequest request = new LearningRequest(
                "SPRING BOOT", "Updated desc", Proficiency.ADVANCED, Demand.ESSENTIAL, 1, 2, 3, 10L
        );

        when(learningRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(learningRepository.save(any(LearningCompetency.class))).thenAnswer(inv -> inv.getArgument(0));

        LearningResponse response = learningService.updateLearning(5L, request);

        assertEquals("SPRING BOOT", response.name());
        assertEquals(Proficiency.ADVANCED, response.proficiency());
        // Duplicate check should NOT block keeping the same item's name
        verify(learningRepository, never()).existsByNameIgnoreCaseAndUser_Id(any(), any());
    }

    // 4. Sorting order (verifies service returns items in the order provided by repository)
    @Test
    void getAll_shouldReturnCompetenciesInExpectedOrder() {
        LearningCompetency first = LearningCompetency.builder()
                .id(1L).name("Angular").category(category).user(user).build();
        LearningCompetency second = LearningCompetency.builder()
                .id(2L).name("Spring Boot").category(category).user(user).build();

        when(learningRepository.findAllByUserId(1L)).thenReturn(List.of(first, second));

        List<LearningResponse> result = learningService.getLearningCompetencies();

        assertEquals(2, result.size());
        assertEquals("Angular", result.get(0).name());
        assertEquals("Spring Boot", result.get(1).name());
    }
}
