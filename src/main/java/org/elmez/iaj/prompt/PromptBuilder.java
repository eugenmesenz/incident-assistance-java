package org.elmez.iaj.prompt;

import org.elmez.iaj.context.SystemContext;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String build(String incident) {
        return """
You are an AI incident assistant.

Analyze the incident and return STRICT JSON.

Context:
%s

Incident:
%s

Return JSON:
{
  "category": "...",
  "summary": "...",
  "severity": "low|medium|high",
  "hypotheses": [
    {
      "title": "...",
      "reasoning": "...",
      "nextSteps": ["...", "..."]
    }
  ]
}
""".formatted(SystemContext.DATA, incident);
    }
}

