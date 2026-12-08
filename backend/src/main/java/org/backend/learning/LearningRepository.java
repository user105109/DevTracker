package org.backend.learning;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LearningRepository extends JpaRepository<LearningCompetency, Long> {
    List<LearningCompetency> findAllByUserIdAndCategoryId(Long userId, Long categoryId);
    Optional<LearningCompetency> findByIdAndUserId(Long id, Long userId);
    List<LearningCompetency> findAllByUserId(Long userId);
    boolean existsByCategoryId(Long categoryId);
    boolean existsByNameAndUserId(String name, Long userId);
    boolean existsByNameIgnoreCaseAndUser_Id(String name, Long userId);
}
