package org.backend.category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByUser_Id(Long userId);
    Optional<Category> findByIdAndUser_Id(Long userId, Long categoryId);
    boolean existsByNameAndUser_Id(String name, Long userId);
}
