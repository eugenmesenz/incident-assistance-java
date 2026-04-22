package org.elmez.iaj.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "llm")
public class LLMProperties {
    
    private float temperature = 0.2f;
    private int maxRetries = 2;
    private String model = "models/gemini-2.5-flash";
}
