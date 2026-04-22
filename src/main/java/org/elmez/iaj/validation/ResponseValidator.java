package org.elmez.iaj.validation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.elmez.iaj.model.IncidentResponse;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class ResponseValidator {

    private final ObjectMapper mapper = new ObjectMapper();

    public Optional<IncidentResponse> validate(String raw) {
        final ValidationResult result = validateAndParse(raw);
        if (!result.isValid()) {
            return Optional.empty();
        } else {
            return Optional.of(result.getResponse());
        }
    }

    public ValidationResult validateAndParse(String response) {
        try {
            final JsonNode jsonNode = mapper.readTree(response);
            
            if (!jsonNode.isObject()) {
                return ValidationResult.error("Response is not a valid JSON object");
            }
            
            if (!jsonNode.has("category") || jsonNode.get("category").asText().trim().isEmpty()) {
                return ValidationResult.error("Missing or empty 'category' field");
            }
            
            if (!jsonNode.has("summary") || jsonNode.get("summary").asText().trim().isEmpty()) {
                return ValidationResult.error("Missing or empty 'summary' field");
            }
            
            if (!jsonNode.has("severity")) {
                return ValidationResult.error("Missing 'severity' field");
            }
            
            final String severity = jsonNode.get("severity").asText();
            if (!isValidSeverity(severity)) {
                return ValidationResult.error(String.format("Invalid severity value: %s. Must be 'low', 'medium', or 'high'", severity));
            }
            
            if (!jsonNode.has("hypotheses")) {
                return ValidationResult.error("Missing 'hypotheses' field");
            }
            
            JsonNode hypotheses = jsonNode.get("hypotheses");
            if (!hypotheses.isArray() || hypotheses.isEmpty()) {
                return ValidationResult.error("'hypotheses' must be a non-empty array");
            }
            
            for (JsonNode hypothesis : hypotheses) {
                final ValidationResult hypothesisValidation = validateHypothesis(hypothesis);
                if (!hypothesisValidation.isValid()) {
                    return hypothesisValidation;
                }
            }
            
            final IncidentResponse incidentResponse = mapper.treeToValue(jsonNode, IncidentResponse.class);
            return ValidationResult.success(incidentResponse);
            
        } catch (Exception e) {
            return ValidationResult.error(String.format("Failed to parse JSON: %s", e.getMessage()));
        }
    }
    
    private ValidationResult validateHypothesis(final JsonNode hypothesis) {
        if (!hypothesis.isObject()) {
            return ValidationResult.error("Each hypothesis must be an object");
        }
        
        if (!hypothesis.has("title") || hypothesis.get("title").asText().trim().isEmpty()) {
            return ValidationResult.error("Hypothesis missing or empty 'title' field");
        }
        
        if (!hypothesis.has("reasoning") || hypothesis.get("reasoning").asText().trim().isEmpty()) {
            return ValidationResult.error("Hypothesis missing or empty 'reasoning' field");
        }
        
        if (!hypothesis.has("nextSteps")) {
            return ValidationResult.error("Hypothesis missing 'nextSteps' field");
        }
        
        final JsonNode nextSteps = hypothesis.get("nextSteps");
        if (!nextSteps.isArray() || nextSteps.isEmpty()) {
            return ValidationResult.error("Hypothesis 'nextSteps' must be a non-empty array");
        }
        
        for (JsonNode step : nextSteps) {
            if (!step.isTextual() || step.asText().trim().isEmpty()) {
                return ValidationResult.error("All next steps must be non-empty strings");
            }
        }
        
        return ValidationResult.success();
    }
    
    private boolean isValidSeverity(final String severity) {
        return "low".equalsIgnoreCase(severity) || 
               "medium".equalsIgnoreCase(severity) || 
               "high".equalsIgnoreCase(severity);
    }

    @Getter
    public static class ValidationResult {
        private final boolean valid;
        private final String error;
        private final IncidentResponse response;
        
        private ValidationResult(
                final boolean valid,
                final String error,
                final IncidentResponse response
        ) {
            this.valid = valid;
            this.error = error;
            this.response = response;
        }
        
        public static ValidationResult success(final IncidentResponse response) {
            return new ValidationResult(true, null, response);
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, null, null);
        }
        
        public static ValidationResult error(final String error) {
            return new ValidationResult(false, error, null);
        }
    }
}
