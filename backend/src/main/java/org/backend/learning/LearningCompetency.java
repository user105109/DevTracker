package org.backend.learning;

import jakarta.persistence.*;
import lombok.*;
import org.backend.common.enums.Demand;
import org.backend.common.enums.Proficiency;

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

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Proficiency proficiency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Demand demand;

    private Integer certifications = 0;

    private Integer projects = 0;

    private Integer courses = 0;

    @Column(nullable = false)
    private Long categoryId;

    @Column(nullable = false)
    private Long userId;
}

//id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
//name VARCHAR(120) NOT NULL UNIQUE,
//description TEXT,
//proficiency VARCHAR(30) NOT NULL,
//demand VARCHAR(30) NOT NULL,
//certifications INTEGER DEFAULT 0,
//projects INTEGER DEFAULT 0,
//courses INTEGER DEFAULT 0,
//category_id BIGINT NOT NULL,
//user_id BIGINT NOT NULL,
//created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
//updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
//CONSTRAINT uk_categories_user_name UNIQUE (user_id, name),
//CONSTRAINT uk_categories_user_name UNIQUE (category_id, name)
