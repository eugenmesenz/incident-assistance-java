package org.elmez.iaj.validation;

import org.elmez.iaj.model.IncidentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ResponseValidatorTest {

    private ResponseValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ResponseValidator();
    }

    @Test
    void validate_ValidResponse_ReturnsSuccess() {
        String validJson = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status", "Monitor response times"]
                    }
                ]
            }
            """;

        Optional<IncidentResponse> result = validator.validate(validJson);

        assertTrue(result.isPresent());
        IncidentResponse response = result.get();
        assertEquals("Payment", response.getCategory());
        assertEquals("Payment processing delays", response.getSummary());
        assertEquals(IncidentResponse.Severity.HIGH, response.getSeverity());
        assertEquals(1, response.getHypotheses().size());
    }

    @Test
    void validateAndParse_ValidResponseWithMultipleHypotheses_ReturnsSuccess() {
        String validJson = """
            {
                "category": "Database",
                "summary": "Database connection pool exhaustion",
                "severity": "medium",
                "hypotheses": [
                    {
                        "title": "Connection leak in reporting service",
                        "reasoning": "Reporting queries not properly closing connections",
                        "nextSteps": ["Check connection pool metrics", "Review query code"]
                    },
                    {
                        "title": "Insufficient pool size",
                        "reasoning": "Current pool size cannot handle peak load",
                        "nextSteps": ["Increase pool size", "Add monitoring alerts"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(validJson);

        assertTrue(result.isValid());
        assertEquals(2, result.getResponse().getHypotheses().size());
    }

    @Test
    void validateAndParse_InvalidJson_ReturnsError() {
        String invalidJson = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status", "Monitor response times"]
                    }
                ]
            """; // Missing closing brace

        ResponseValidator.ValidationResult result = validator.validateAndParse(invalidJson);

        assertFalse(result.isValid());
        assertTrue(result.getError().contains("Failed to parse JSON"));
    }

    @Test
    void validateAndParse_MissingCategory_ReturnsError() {
        String jsonWithoutCategory = """
            {
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithoutCategory);

        assertFalse(result.isValid());
        assertEquals("Missing or empty 'category' field", result.getError());
    }

    @Test
    void validateAndParse_EmptyCategory_ReturnsError() {
        String jsonWithEmptyCategory = """
            {
                "category": "",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithEmptyCategory);

        assertFalse(result.isValid());
        assertEquals("Missing or empty 'category' field", result.getError());
    }

    @Test
    void validateAndParse_MissingSummary_ReturnsError() {
        String jsonWithoutSummary = """
            {
                "category": "Payment",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithoutSummary);

        assertFalse(result.isValid());
        assertEquals("Missing or empty 'summary' field", result.getError());
    }

    @Test
    void validateAndParse_MissingSeverity_ReturnsError() {
        String jsonWithoutSeverity = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithoutSeverity);

        assertFalse(result.isValid());
        assertEquals("Missing 'severity' field", result.getError());
    }

    @Test
    void validateAndParse_InvalidSeverity_ReturnsError() {
        String jsonWithInvalidSeverity = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "critical",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithInvalidSeverity);

        assertFalse(result.isValid());
        assertTrue(result.getError().contains("Invalid severity value"));
        assertTrue(result.getError().contains("critical"));
    }

    @Test
    void validateAndParse_MissingHypotheses_ReturnsError() {
        String jsonWithoutHypotheses = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high"
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithoutHypotheses);

        assertFalse(result.isValid());
        assertEquals("Missing 'hypotheses' field", result.getError());
    }

    @Test
    void validateAndParse_EmptyHypothesesArray_ReturnsError() {
        String jsonWithEmptyHypotheses = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": []
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithEmptyHypotheses);

        assertFalse(result.isValid());
        assertEquals("'hypotheses' must be a non-empty array", result.getError());
    }

    @Test
    void validateAndParse_HypothesesNotArray_ReturnsError() {
        String jsonWithHypothesesNotArray = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": "not an array"
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithHypothesesNotArray);

        assertFalse(result.isValid());
        assertEquals("'hypotheses' must be a non-empty array", result.getError());
    }

    @Test
    void validateAndParse_HypothesisMissingTitle_ReturnsError() {
        String jsonWithHypothesisMissingTitle = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithHypothesisMissingTitle);

        assertFalse(result.isValid());
        assertEquals("Hypothesis missing or empty 'title' field", result.getError());
    }

    @Test
    void validateAndParse_HypothesisEmptyTitle_ReturnsError() {
        String jsonWithHypothesisEmptyTitle = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithHypothesisEmptyTitle);

        assertFalse(result.isValid());
        assertEquals("Hypothesis missing or empty 'title' field", result.getError());
    }

    @Test
    void validateAndParse_HypothesisMissingReasoning_ReturnsError() {
        String jsonWithHypothesisMissingReasoning = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithHypothesisMissingReasoning);

        assertFalse(result.isValid());
        assertEquals("Hypothesis missing or empty 'reasoning' field", result.getError());
    }

    @Test
    void validateAndParse_HypothesisMissingNextSteps_ReturnsError() {
        String jsonWithHypothesisMissingNextSteps = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency"
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithHypothesisMissingNextSteps);

        assertFalse(result.isValid());
        assertEquals("Hypothesis missing 'nextSteps' field", result.getError());
    }

    @Test
    void validateAndParse_HypothesisEmptyNextSteps_ReturnsError() {
        String jsonWithHypothesisEmptyNextSteps = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": []
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithHypothesisEmptyNextSteps);

        assertFalse(result.isValid());
        assertEquals("Hypothesis 'nextSteps' must be a non-empty array", result.getError());
    }

    @Test
    void validateAndParse_NextStepsNotArray_ReturnsError() {
        String jsonWithNextStepsNotArray = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": "not an array"
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithNextStepsNotArray);

        assertFalse(result.isValid());
        assertEquals("Hypothesis 'nextSteps' must be a non-empty array", result.getError());
    }

    @Test
    void validateAndParse_EmptyNextStep_ReturnsError() {
        String jsonWithEmptyNextStep = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status", ""]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithEmptyNextStep);

        assertFalse(result.isValid());
        assertEquals("All next steps must be non-empty strings", result.getError());
    }

    @Test
    void validateAndParse_NextStepNotString_ReturnsError() {
        String jsonWithNextStepNotString = """
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status", 123]
                    }
                ]
            }
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithNextStepNotString);

        assertFalse(result.isValid());
        assertEquals("All next steps must be non-empty strings", result.getError());
    }

    @Test
    void validateAndParse_ResponseNotObject_ReturnsError() {
        String jsonArrayResponse = """
            [
                {
                    "category": "Payment",
                    "summary": "Payment processing delays",
                    "severity": "high",
                    "hypotheses": [
                        {
                            "title": "Payment provider timeout",
                            "reasoning": "External provider experiencing high latency",
                            "nextSteps": ["Check provider status"]
                        }
                    ]
                }
            ]
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonArrayResponse);

        assertFalse(result.isValid());
        assertEquals("Response is not a valid JSON object", result.getError());
    }

    @Test
    void validateAndParse_ValidSeverityValues_AllReturnSuccess() {
        String[] severities = {"low", "medium", "high", "LOW", "MEDIUM", "HIGH"};
        
        for (String severity : severities) {
            String json = String.format("""
                {
                    "category": "Payment",
                    "summary": "Payment processing delays",
                    "severity": "%s",
                    "hypotheses": [
                        {
                            "title": "Payment provider timeout",
                            "reasoning": "External provider experiencing high latency",
                            "nextSteps": ["Check provider status"]
                        }
                    ]
                }
                """, severity);

            ResponseValidator.ValidationResult result = validator.validateAndParse(json);

            assertTrue(result.isValid(), "Severity '" + severity + "' should be valid");
        }
    }

    @Test
    void validateAndParse_WithJsonWrapper_ReturnsError() {
        String jsonWithWrapper = """
            ```json
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            ```
            """;

        ResponseValidator.ValidationResult result = validator.validateAndParse(jsonWithWrapper);

        assertFalse(result.isValid());
        assertTrue(result.getError().contains("Failed to parse JSON"));
    }

    @Test
    void validate_CleanedJsonWrapper_ReturnsSuccess() {
        String jsonWithWrapper = """
            ```json
            {
                "category": "Payment",
                "summary": "Payment processing delays",
                "severity": "high",
                "hypotheses": [
                    {
                        "title": "Payment provider timeout",
                        "reasoning": "External provider experiencing high latency",
                        "nextSteps": ["Check provider status"]
                    }
                ]
            }
            ```
            """;

        // Simulate cleaning like in GeminiClient
        String cleanedJson = jsonWithWrapper
                .replace("```json", "")
                .replace("```", "")
                .trim();

        Optional<IncidentResponse> result = validator.validate(cleanedJson);

        assertTrue(result.isPresent());
        IncidentResponse response = result.get();
        assertEquals("Payment", response.getCategory());
        assertEquals("Payment processing delays", response.getSummary());
        assertEquals(IncidentResponse.Severity.HIGH, response.getSeverity());
        assertEquals(1, response.getHypotheses().size());
    }
}
