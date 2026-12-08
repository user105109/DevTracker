
package org.backend.wanted;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WantedRepository extends JpaRepository<WantedCompetency, Long> {
    List<WantedCompetency> findAllByUserId(Long userId);
    Optional<WantedCompetency> findByIdAndUserId(Long id, Long userId);
    boolean existsByNameIgnoreCaseAndUserId(String name, Long userId);
    boolean existsByCategoryId(Long categoryId);
}
