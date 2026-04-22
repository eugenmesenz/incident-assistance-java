package org.elmez.iaj.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elmez.iaj.config.LLMProperties;
import org.elmez.iaj.model.IncidentResponse;
import org.elmez.iaj.prompt.PromptBuilder;
import org.elmez.iaj.validation.ResponseValidator;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentAnalysisService {

    private final GeminiClient geminiClient;
    private final PromptBuilder promptBuilder;
    private final ResponseValidator validator;
    private final LLMProperties llmProperties;

    @Cacheable(value = "validIncidentResponses", key = "#incident")
    public IncidentResponse analyze(final String incident) {

        String prompt = promptBuilder.build(incident);

        for (int attempt = 0; attempt < llmProperties.getMaxRetries(); attempt++) {
            log.info("Prompt: {}", prompt);
            final String raw = geminiClient.call(prompt);

            final Optional<IncidentResponse> parsed = validator.validate(raw);

            if (parsed.isPresent()) {
                log.info("Response: {}", parsed.get());
                return parsed.get();
            } else {
                log.error("Failed to get valid response from LLM, raw response: {}", raw);
            }

            prompt += "\nReturn ONLY valid JSON. No extra text.";
        }
        throw new RuntimeException("Failed to get valid response from LLM");
    }
}
