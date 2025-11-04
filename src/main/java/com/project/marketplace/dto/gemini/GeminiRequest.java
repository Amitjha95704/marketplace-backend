package com.project.marketplace.dto.gemini;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents the JSON request body to be sent to the Gemini API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiRequest {
    private List<Content> contents; // Yeh ab kaam karega kyunki Content class public ho chuki hai
}

