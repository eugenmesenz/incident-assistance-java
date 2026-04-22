package org.elmez.iaj.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class IncidentResponse {
    
    @NotBlank(message = "Category cannot be blank")
    private String category;
    
    @NotBlank(message = "Summary cannot be blank")
    private String summary;
    
    @NotNull(message = "Severity cannot be null")
    private Severity severity;
    
    @NotEmpty(message = "Hypotheses cannot be empty")
    private List<Hypothesis> hypotheses;
    
    public enum Severity {
        LOW, MEDIUM, HIGH;
        
        @JsonCreator
        public static Severity fromString(String value) {
            if (value == null) {
                return null;
            }
            for (Severity severity : Severity.values()) {
                if (severity.name().equalsIgnoreCase(value)) {
                    return severity;
                }
            }
            throw new IllegalArgumentException("Unknown severity: " + value);
        }
        
        @JsonValue
        public String toLower() {
            return this.name().toLowerCase();
        }
    }
}
