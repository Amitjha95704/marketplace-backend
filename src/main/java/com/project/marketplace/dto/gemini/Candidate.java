package com.project.marketplace.dto.gemini;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Represents a single candidate (choice) from the API.
 * PUBLIC taaki GeminiAIService ise access kar sake.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Candidate {
    private Content content;
}
