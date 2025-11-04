package com.project.marketplace.service;

import com.project.marketplace.dto.gemini.Content;
import com.project.marketplace.dto.gemini.GeminiRequest;
import com.project.marketplace.dto.gemini.GeminiResponse;
import com.project.marketplace.dto.gemini.Part;
import com.project.marketplace.dto.response.RecommendedProjectDto; // <-- Naya import
import com.project.marketplace.entity.Developer;
import com.project.marketplace.entity.Project;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference; // <-- Naya import
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GeminiAIService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Autowired
    private ObjectMapper objectMapper; // JSON ko manually parse karne ke liye

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Feature 1: (Organization) Proje post karte waqt matches dhoondhta hai.
     */
    public List<Developer> getMatches(Project project, List<Developer> allDevelopers) {
        
        String prompt = buildPromptForOrg(project, allDevelopers);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Content content = new Content(Collections.singletonList(new Part(prompt)));
        GeminiRequest request = new GeminiRequest(Collections.singletonList(content));

        HttpEntity<GeminiRequest> entity = new HttpEntity<>(request, headers);

        try {
            String rawJsonResponse = restTemplate.postForObject(apiUrl + "?key=" + apiKey, entity, String.class);

            if (rawJsonResponse == null || rawJsonResponse.contains("blockReason") || !rawJsonResponse.contains("candidates")) {
                System.err.println("Gemini API returned an error or safety block (getMatches): " + rawJsonResponse);
                return Collections.emptyList();
            }

            GeminiResponse response = objectMapper.readValue(rawJsonResponse, GeminiResponse.class);

            if (response != null && response.getCandidates() != null && !response.getCandidates().isEmpty()) {
                String jsonResponseText = response.getCandidates().get(0).getContent().getParts().get(0).getText()
                    .replace("```json", "").replace("```", "").trim();
                
                List<Map<String, Object>> matches = objectMapper.readValue(jsonResponseText, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));

                List<Long> matchedIds = matches.stream()
                    .map(match -> Long.parseLong(match.get("id").toString()))
                    .collect(Collectors.toList());

                return allDevelopers.stream()
                    .filter(dev -> matchedIds.contains(dev.getId()))
                    .collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Error calling Gemini API or parsing response (getMatches): " + e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * Feature 2: (Developer) Dashboard ke liye recommended projects dhoondhta hai.
     * Yeh file (RecommendedProjectDto) ka istemaal karta hai jo abhi Canvas mein hai.
     */
    public List<RecommendedProjectDto> getRecommendedProjects(Developer developer, List<Project> allProjects) {
        String prompt = buildPromptForDev(developer, allProjects);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Content content = new Content(Collections.singletonList(new Part(prompt)));
        GeminiRequest request = new GeminiRequest(Collections.singletonList(content));

        HttpEntity<GeminiRequest> entity = new HttpEntity<>(request, headers);

        try {
            String rawJsonResponse = restTemplate.postForObject(apiUrl + "?key=" + apiKey, entity, String.class);

            if (rawJsonResponse == null || rawJsonResponse.contains("blockReason") || !rawJsonResponse.contains("candidates")) {
                System.err.println("Gemini API returned an error or safety block (getRecommendedProjects): " + rawJsonResponse);
                return Collections.emptyList();
            }

            GeminiResponse response = objectMapper.readValue(rawJsonResponse, GeminiResponse.class);

            if (response != null && response.getCandidates() != null && !response.getCandidates().isEmpty()) {
                String jsonResponseText = response.getCandidates().get(0).getContent().getParts().get(0).getText()
                    .replace("```json", "").replace("```", "").trim();

                // JSON response ko 'id' aur 'reason' ki list mein convert karein
                TypeReference<List<Map<String, Object>>> typeRef = new TypeReference<>() {};
                List<Map<String, Object>> matches = objectMapper.readValue(jsonResponseText, typeRef);

                // Projects ki poori list ko ek Map mein convert karein taaki unhein ID se aasani se dhoondha ja sake
                Map<Long, Project> projectMap = allProjects.stream()
                    .collect(Collectors.toMap(Project::getId, p -> p));

                // Final list (RecommendedProjectDto) banayein
                return matches.stream()
                    .map(match -> {
                        Long projectId = Long.parseLong(match.get("id").toString());
                        String reason = match.get("reason").toString();
                        Project project = projectMap.get(projectId);
                        if (project != null) {
                            return new RecommendedProjectDto(project, reason);
                        }
                        return null;
                    })
                    .filter(dto -> dto != null)
                    .collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Error calling Gemini API or parsing response (getRecommendedProjects): " + e.getMessage());
        }
        return Collections.emptyList();
    }


    /**
     * Helper: Organization ke liye prompt banata hai.
     */
    private String buildPromptForOrg(Project project, List<Developer> developers) {
        String developerListString = developers.stream()
            .map(dev -> String.format("{\"id\": %d, \"skills\": \"%s\"}", dev.getId(), dev.getSkills()))
            .collect(Collectors.joining(",\n"));

        return String.format(
            "Here is a project with description: \"%s\" and required tools: \"%s\". " +
            "Here is a list of available developers: [%s]. " +
            "Based *only* on the project description and required tools, " +
            "find the top 3 best-matched developers from the list. " +
            "Return *only* a JSON array of objects, where each object contains *only* the 'id' of the matched developer. " +
            "Example format: [{\"id\": 1}, {\"id\": 5}, {\"id\": 12}]",
            project.getDescription(),
            project.getRequiredTools(),
            developerListString
        );
    }

    /**
     * Helper: Developer ke liye prompt banata hai.
     */
    private String buildPromptForDev(Developer developer, List<Project> projects) {
        String projectListString = projects.stream()
            .map(proj -> String.format("{\"id\": %d, \"title\": \"%s\", \"description\": \"%s\", \"requiredTools\": \"%s\"}", 
                proj.getId(), proj.getTitle(), proj.getDescription(), proj.getRequiredTools()))
            .collect(Collectors.joining(",\n"));

        return String.format(
            "Here is a developer with skills: \"%s\". " +
            "Here is a list of available projects: [%s]. " +
            "Based *only* on the developer's skills and the projects' required tools and description, " +
            "find the top 3 best-matched projects for this developer. " +
            "Return *only* a JSON array of objects. Each object must contain the project 'id' (as a number) and a short 'reason' (as a string) explaining *why* it's a good match. " +
            "Example format: [{\"id\": 2, \"reason\": \"Matches your 'React' and 'Node.js' skills.\"}, {\"id\": 7, \"reason\": \"Good match for 'Java' and 'MySQL'.\"}]",
            developer.getSkills(),
            projectListString
        );
    }
}