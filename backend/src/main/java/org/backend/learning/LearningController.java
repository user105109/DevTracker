package org.backend.learning;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.backend.learning.dto.LearningRequest;
import org.backend.learning.dto.LearningResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/my-competencies")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @PostMapping
    public ResponseEntity<LearningResponse> createLearningCompetency(
            @Valid @RequestBody LearningRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(learningService.createLearningCompetency(request));
    }

    @GetMapping
    public ResponseEntity<List<LearningResponse>> getLearningCompetencies() {
        return ResponseEntity.ok(
                learningService.getLearningCompetencies()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningResponse> getLearningCompetency(@PathVariable Long id) {
        return ResponseEntity.ok(
                learningService.getLearningCompetency(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<LearningResponse> updateLearning(
            @PathVariable Long id,
            @Valid @RequestBody LearningRequest request
    ) {
        return ResponseEntity.ok(
                learningService.updateLearning(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLearning(@PathVariable Long id) {
        learningService.deleteLearning(id);

        return ResponseEntity.noContent().build();
    }
}