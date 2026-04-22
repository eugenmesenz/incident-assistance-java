package org.elmez.iaj.controller;

import com.google.genai.types.ListModelsResponse;
import lombok.RequiredArgsConstructor;
import org.elmez.iaj.model.IncidentRequest;
import org.elmez.iaj.service.GeminiClient;
import org.elmez.iaj.service.IncidentAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analyze")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentAnalysisService service;
    private final GeminiClient geminiClient;

    @PostMapping
    public ResponseEntity<?> analyze(@RequestBody IncidentRequest request) {
        if (request.getIncident() == null || request.getIncident().isBlank()) {
            return ResponseEntity.badRequest().body("Incident text is required");
        }

        try {
            return ResponseEntity.ok(service.analyze(request.getIncident()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @GetMapping("/models")
    public ResponseEntity<?> listModels() {
        try {
            ListModelsResponse models = geminiClient.listModels();
            return ResponseEntity.ok(models);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}

