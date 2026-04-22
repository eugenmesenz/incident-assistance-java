package org.elmez.iaj.service;

import lombok.RequiredArgsConstructor;
import org.elmez.iaj.model.IncidentResponse;
import org.elmez.iaj.prompt.PromptBuilder;
import org.elmez.iaj.validation.ResponseValidator;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncidentAnalysisService {

    private final GeminiClient geminiClient;
    private final PromptBuilder promptBuilder;
    private final ResponseValidator validator;

    public IncidentResponse analyze(String incident) {

        String prompt = promptBuilder.build(incident);

        for (int attempt = 0; attempt < 2; attempt++) {
            String raw = geminiClient.call(prompt);

            Optional<IncidentResponse> parsed = validator.validate(raw);

            if (parsed.isPresent()) {
                return parsed.get();
            }

            prompt += "\nReturn ONLY valid JSON. No extra text.";
        }
        throw new RuntimeException("Failed to get valid response from LLM");
    }
}
