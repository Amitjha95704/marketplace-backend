package com.project.marketplace.dto.gemini;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents the final text part of the response.
 * PUBLIC taaki GeminiAIService aur GeminiRequest ise access kar sakein.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Part {
    private String text;
}
