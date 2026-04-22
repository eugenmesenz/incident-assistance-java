package org.elmez.iaj.controller;

import com.google.genai.types.ListModelsResponse;
import lombok.RequiredArgsConstructor;
import org.elmez.iaj.model.IncidentRequest;
import org.elmez.iaj.service.GeminiClient;
import org.elmez.iaj.service.IncidentAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentAnalysisService service;
    private final GeminiClient geminiClient;

    @PostMapping("analyze")
    public ResponseEntity<?> analyze(@RequestBody final IncidentRequest request) {
        if (request.getIncident() == null || request.getIncident().isBlank()) {
            return ResponseEntity.badRequest().body("Incident text is required");
        }

        return ResponseEntity.ok(service.analyze(request.getIncident()));
    }

    @GetMapping("/models")
    public ResponseEntity<?> listModels() {
        ListModelsResponse models = geminiClient.listModels();
        return ResponseEntity.ok(models);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.internalServerError().body(e.getMessage());
    }
}

