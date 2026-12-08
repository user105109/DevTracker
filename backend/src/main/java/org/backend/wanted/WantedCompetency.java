package org.backend.wanted;

import jakarta.persistence.*;
import lombok.*;
import org.backend.category.Category;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Difficulty;
import org.backend.common.enums.TimeUnit;
import org.backend.user.User;

@Entity
@Table(name = "wanted_competencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WantedCompetency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Demand demand;

    private Integer estimatedTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TimeUnit timeUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}