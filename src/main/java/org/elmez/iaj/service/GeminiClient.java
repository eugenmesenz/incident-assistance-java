package org.elmez.iaj.service;

import com.google.genai.Client;
import com.google.genai.Pager;
import com.google.genai.types.*;
import org.springframework.stereotype.Service;

@Service
public class GeminiClient {

    private final Client client;

    public GeminiClient() {
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is not set");
        }

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String call(String prompt) {
        try {
            GenerateContentResponse response = client.models.generateContent(
                    "models/gemini-2.5-flash",
                    prompt,
                    GenerateContentConfig.builder()
                            .temperature(0.2f)
                            .build()
            );


            if (response == null || response.text() == null) {
                throw new RuntimeException("Empty response from Gemini");
            }

            return clean(response.text());

        } catch (Exception e) {
            throw new RuntimeException("Gemini API call failed", e);
        }
    }

    public ListModelsResponse listModels() {
        try {
            Pager<Model> pager = client.models.list(ListModelsConfig.builder().build());
            java.util.List<Model> models = new java.util.ArrayList<>();
            
            for (Model model : pager) {
                models.add(model);
            }
            
            return ListModelsResponse.builder()
                    .models(models)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to list models", e);
        }
    }

    private String clean(String raw) {
        return raw
                .replace("```json", "")
                .replace("```", "")
                .trim();
    }

}
