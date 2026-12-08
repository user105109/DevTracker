
package org.backend.wanted;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.backend.learning.dto.LearningResponse;
import org.backend.wanted.dto.WantedRequest;
import org.backend.wanted.dto.WantedResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/want-to-learn")
@RequiredArgsConstructor
public class WantedController {

    private final WantedService wantedService;

    @PostMapping("/{id}/start-learning")
    public ResponseEntity<LearningResponse> startLearning(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wantedService.startLearning(id));
    }


    @PostMapping
    public ResponseEntity<WantedResponse> createWantedCompetency(
            @Valid @RequestBody WantedRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(wantedService.createWantedCompetency(request));
    }

    @GetMapping
    public ResponseEntity<List<WantedResponse>> getWantedCompetencies() {

        return ResponseEntity.ok(
                wantedService.getWantedCompetencies()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<WantedResponse> getWantedCompetency(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                wantedService.getWantedCompetency(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<WantedResponse> updateWantedCompetency(
            @PathVariable Long id,
            @Valid @RequestBody WantedRequest request
    ) {
        return ResponseEntity.ok(
                wantedService.updateWantedCompetency(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWantedCompetency(
            @PathVariable Long id
    ) {
        wantedService.deleteWantedCompetency(id);

        return ResponseEntity.noContent().build();
    }
}
