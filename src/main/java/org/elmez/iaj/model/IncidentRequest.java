package org.elmez.iaj.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class IncidentRequest {
    
    @NotBlank(message = "Incident description cannot be blank")
    private String incident;
}
