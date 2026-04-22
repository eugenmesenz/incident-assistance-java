package org.elmez.iaj.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class Hypothesis {
    
    @NotBlank(message = "Hypothesis title cannot be blank")
    private String title;
    
    @NotBlank(message = "Hypothesis reasoning cannot be blank")
    private String reasoning;
    
    @NotEmpty(message = "Next steps cannot be empty")
    private List<@NotBlank(message = "Next step cannot be blank") String> nextSteps;
}
