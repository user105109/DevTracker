package org.backend.learning;

import jakarta.persistence.*;
import lombok.*;
import org.backend.category.Category;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Proficiency;
import org.backend.user.User;

@Entity
@Table(name = "learning_competencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningCompetency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Proficiency proficiency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Demand demand;

    private Integer certifications = 0;

    private Integer projects = 0;

    private Integer courses = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}