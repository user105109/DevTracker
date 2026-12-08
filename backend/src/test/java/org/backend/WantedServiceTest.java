package org.backend;

import org.backend.category.Category;
import org.backend.category.CategoryRepository;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Difficulty;
import org.backend.common.enums.Proficiency;
import org.backend.common.enums.TimeUnit;
import org.backend.exceptions.ResourceNotFoundException;
import org.backend.learning.LearningCompetency;
import org.backend.learning.LearningRepository;
import org.backend.learning.dto.LearningResponse;
import org.backend.security.helper.CurrentUser;
import org.backend.user.User;
import org.backend.wanted.WantedCompetency;
import org.backend.wanted.WantedRepository;
import org.backend.wanted.WantedService;
import org.backend.wanted.dto.WantedRequest;
import org.backend.wanted.dto.WantedResponse;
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
class WantedServiceTest {

    @Mock
    private WantedRepository wantedRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CurrentUser currentUser;

    @Mock
    private LearningRepository learningRepository;

    @InjectMocks
    private WantedService wantedService;

    private User user;
    private Category category;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("test@example.com").build();
        category = Category.builder().id(10L).name("Cloud").user(user).build();

        lenient().when(currentUser.getUserId()).thenReturn(1L);
        lenient().when(currentUser.getUser()).thenReturn(user);
    }

    // 1. Create: Duplicate name (including casing)
    @Test
    void createWantedCompetency_shouldThrow_whenDuplicateNameIgnoreCaseExists() {
        WantedRequest request = new WantedRequest(
                "kubernetes", "Container orchestration", Difficulty.HARD, Demand.ESSENTIAL, 3, TimeUnit.MONTHS, 10L
        );

        when(wantedRepository.existsByNameIgnoreCaseAndUserId("kubernetes", 1L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> wantedService.createWantedCompetency(request));
        verify(wantedRepository, never()).save(any());
    }

    // 2. Create: Valid flow
    @Test
    void createWantedCompetency_shouldSaveAndReturnDto_whenValid() {
        WantedRequest request = new WantedRequest(
                "Kubernetes", "Container orchestration", Difficulty.HARD, Demand.ESSENTIAL, 3, TimeUnit.MONTHS, 10L
        );

        when(wantedRepository.existsByNameIgnoreCaseAndUserId("Kubernetes", 1L)).thenReturn(false);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(wantedRepository.save(any(WantedCompetency.class))).thenAnswer(inv -> {
            WantedCompetency saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        WantedResponse response = wantedService.createWantedCompetency(request);

        assertEquals(100L, response.id());
        assertEquals("Kubernetes", response.name());
        assertEquals(Difficulty.HARD, response.difficulty());
        verify(wantedRepository).save(any(WantedCompetency.class));
    }

    // 3. Ownership: Cannot access or update another user's wanted competency
    @Test
    void updateWantedCompetency_shouldThrowNotFound_whenNotOwnedByUser() {
        WantedRequest request = new WantedRequest(
                "Docker", "Containers", Difficulty.MODERATE, Demand.ESSENTIAL, 2, TimeUnit.WEEKS, 10L
        );

        when(wantedRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> wantedService.updateWantedCompetency(99L, request));
        verify(wantedRepository, never()).save(any());
    }

    // 4. Update keeps own name (even with different casing)
    @Test
    void updateWantedCompetency_shouldSucceed_whenKeepingOwnNameWithDifferentCasing() {
        WantedCompetency existing = WantedCompetency.builder()
                .id(5L).name("Kubernetes").description("Old")
                .difficulty(Difficulty.HARD).demand(Demand.ESSENTIAL)
                .estimatedTime(3).timeUnit(TimeUnit.MONTHS)
                .category(category).user(user).build();

        WantedRequest request = new WantedRequest(
                "KUBERNETES", "Updated", Difficulty.MODERATE, Demand.ESSENTIAL, 2, TimeUnit.MONTHS, 10L
        );

        when(wantedRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(wantedRepository.existsByNameIgnoreCaseAndUserId("KUBERNETES", 1L)).thenReturn(true);
        when(wantedRepository.save(any(WantedCompetency.class))).thenAnswer(inv -> inv.getArgument(0));

        WantedResponse response = wantedService.updateWantedCompetency(5L, request);

        assertEquals("KUBERNETES", response.name());
        assertEquals("Updated", response.description());
        verify(wantedRepository).save(existing);
    }

    // 5. Start Learning (Move Wanted -> Learning and delete Wanted)
    @Test
    void startLearning_shouldCreateLearningCompetencyAndDeleteWanted() {
        WantedCompetency wanted = WantedCompetency.builder()
                .id(7L).name("GraphQL").description("API query language")
                .difficulty(Difficulty.MODERATE).demand(Demand.ESSENTIAL)
                .estimatedTime(1).timeUnit(TimeUnit.MONTHS)
                .category(category).user(user).build();

        when(wantedRepository.findByIdAndUserId(7L, 1L)).thenReturn(Optional.of(wanted));
        when(learningRepository.save(any(LearningCompetency.class))).thenAnswer(inv -> {
            LearningCompetency saved = inv.getArgument(0);
            saved.setId(50L);
            return saved;
        });

        LearningResponse result = wantedService.startLearning(7L);

        assertEquals("GraphQL", result.name());
        assertEquals(Proficiency.BEGINNER, result.proficiency());
        assertEquals(0, result.certifications());
        assertEquals(0, result.projects());
        assertEquals(0, result.courses());
        verify(learningRepository).save(any(LearningCompetency.class));
        verify(wantedRepository).delete(wanted);
    }

    // 6. Delete: Removes owned wanted competency
    @Test
    void deleteWantedCompetency_shouldDelete_whenOwnedByUser() {
        WantedCompetency wanted = WantedCompetency.builder()
                .id(7L).name("GraphQL").category(category).user(user).build();

        when(wantedRepository.findByIdAndUserId(7L, 1L)).thenReturn(Optional.of(wanted));

        wantedService.deleteWantedCompetency(7L);

        verify(wantedRepository).delete(wanted);
    }

    // 7. Get All: Returns mapped DTO list
    @Test
    void getWantedCompetencies_shouldReturnList() {
        WantedCompetency item = WantedCompetency.builder()
                .id(1L).name("Rust").difficulty(Difficulty.HARD).demand(Demand.GOOD_TO_KNOW)
                .estimatedTime(6).timeUnit(TimeUnit.MONTHS).category(category).user(user).build();

        when(wantedRepository.findAllByUserId(1L)).thenReturn(List.of(item));

        List<WantedResponse> list = wantedService.getWantedCompetencies();

        assertEquals(1, list.size());
        assertEquals("Rust", list.get(0).name());
    }
}
