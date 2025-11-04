package com.project.marketplace.dto.gemini;

import lombok.Data;

@Data
public class MatchedDeveloper {
    private Long id; // Developer ka ID
    private String reason; // AI ne use kyun chuna
}