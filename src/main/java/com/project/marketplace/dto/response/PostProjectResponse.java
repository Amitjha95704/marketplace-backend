package com.project.marketplace.dto.response;

import com.project.marketplace.entity.Developer;
import com.project.marketplace.entity.Project;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This DTO (Data Transfer Object) is used to send a combined response
 * back to the frontend after an organization posts a new project.
 * It includes the newly created project details AND
 * a list of suggested developers matched by the AI.
 */
@Data
@NoArgsConstructor
public class PostProjectResponse {

    private Project project;
    private List<Developer> suggestedMatches;

    public PostProjectResponse(Project project, List<Developer> suggestedMatches) {
        this.project = project;
        this.suggestedMatches = suggestedMatches;
    }
}

