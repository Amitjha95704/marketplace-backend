package com.project.marketplace.dto.gemini;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenerationConfig {
    // Humein JSON response chahiye
    private String responseMimeType;
}