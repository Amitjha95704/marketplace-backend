//package com.project.marketplace.service;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.project.marketplace.entity.MockInterview;
//import com.project.marketplace.repository.MockInterviewRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.*;
//
//@Service
//public class AIInterviewService {
//
//    @Value("${gemini.api.key}")
//    private String apiKey;
//
//    @Value("${gemini.api.url}")
//    private String apiUrl;
//
//    @Autowired
//    private MockInterviewRepository interviewRepository;
//
//    private final RestTemplate restTemplate = new RestTemplate();
//    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final Random random = new Random();
//
//    // Topics to force variety in questions so every interview feels unique
//    private final String[] focusAreas = {
//        "security vulnerabilities", "performance optimization", "system scalability", 
//        "handling edge cases", "clean code principles", "architectural trade-offs", 
//        "debugging complex issues", "database consistency", "concurrency control"
//    };
//
//    public String getAIResponse(MockInterview interview, String userResponse) {
//        // 1. Update History with User's input
//        interview.getChatHistory().add("Candidate: " + userResponse);
//        
//        // Increment question count (counts exchanges)
//        // Start(1) + 9 Answers = 10 exchanges total for a complete session
//        interview.setQuestionCount(interview.getQuestionCount() + 1);
//
//        // 2. Check if Interview is finishing
//        // If we have asked 9 questions and received the 9th answer (count reached 10), generate feedback.
//        if (interview.getQuestionCount() >= 10) {
//            interview.setCompleted(true);
//            String feedback = generateFeedback(interview);
//            interview.getChatHistory().add("System: " + feedback);
//            interviewRepository.save(interview);
//            return feedback;
//        }
//
//        // 3. Handle Round Transitions
//        // Round 1: Q1-Q3, Round 2: Q4-Q6, Round 3: Q7-Q9
//        int qCount = interview.getQuestionCount();
//        boolean roundChanged = false;
//        
//        // Adjust logic: qCount 1 is start (Q1). 
//        // After Ans3 (count 4), move to R2. After Ans6 (count 7), move to R3.
//        if (qCount == 4) {
//            interview.setCurrentRound(2);
//            roundChanged = true;
//        } else if (qCount == 7) {
//            interview.setCurrentRound(3);
//            roundChanged = true;
//        }
//
//        // 4. Build Prompt for Next Question
//        String context = buildQuestionPrompt(interview, userResponse);
//        
//        // 5. Call Gemini
//        String aiReply = callGemini(context);
//        
//        // Add System note for round change if needed
//        if (roundChanged) {
//            String roundName = (interview.getCurrentRound() == 2) ? "Deep Technical" : "Behavioral & Logical";
//            aiReply = "**[SYSTEM: Advancing to Round " + interview.getCurrentRound() + " - " + roundName + "]**\n\n" + aiReply;
//        }
//
//        // 6. Update History & Save
//        interview.getChatHistory().add("Interviewer: " + aiReply);
//        interviewRepository.save(interview);
//        
//        return aiReply;
//    }
//
//    private String generateFeedback(MockInterview interview) {
//        // We use the full history for feedback to ensure accuracy
//        String history = String.join("\n", interview.getChatHistory());
//        
//        String prompt = "You are a senior hiring manager at a top tech company. The interview for the '" + interview.getDomain() + "' role is complete.\n" +
//                "Here is the complete transcript of the interview:\n" + history + "\n\n" +
//                "Your Task: Generate a professional, constructive Feedback Report for the candidate.\n" +
//                "The report MUST use the following structure:\n" +
//                "### 📊 Interview Scorecard\n" +
//                "- **Technical Knowledge:** (Rating / 10)\n" +
//                "- **Problem Solving:** (Rating / 10)\n" +
//                "- **Communication:** (Rating / 10)\n" +
//                "- **Overall Score:** (Rating / 10)\n\n" +
//                "### ✅ Key Strengths\n" +
//                "(List 2-3 things they did well)\n\n" +
//                "### ⚠️ Areas for Improvement\n" +
//                "(List specific technical concepts or soft skills they lacked)\n\n" +
//                "### 📚 Personalized Study Plan\n" +
//                "(Suggest 2-3 specific topics/technologies they must study to pass next time. Be specific, e.g., 'Study React useEffect dependency array' instead of just 'Study React')\n\n" +
//                "### 🎯 Final Decision\n" +
//                "**(Hire / No Hire / Weak Hire / Strong Hire)**";
//
//        return callGemini(prompt);
//    }
//
//    private String buildQuestionPrompt(MockInterview interview, String lastUserResponse) {
//        int round = interview.getCurrentRound();
//        String domain = interview.getDomain();
//        
//        // Inject randomness: Pick a random focus area
//        String focus = focusAreas[random.nextInt(focusAreas.length)];
//
//        String roundInstruction = "";
//        switch (round) {
//            case 1:
//                roundInstruction = "Round 1: Technical Screening. Ask a fundamental conceptual question related to " + domain + ". " +
//                        "Focus on core definitions, basic syntax, or standard patterns. Do not make it too hard yet.";
//                break;
//            case 2:
//                roundInstruction = "Round 2: Deep Dive & System Design. Ask a complex, scenario-based technical question about " + domain + ". " +
//                        "The candidate should explain a flow, solve a bug, or design a small component. " +
//                        "Specifically focus the question on **" + focus + "**. Challenge them.";
//                break;
//            case 3:
//                roundInstruction = "Round 3: Behavioral & Logical. Ask a situational question (e.g., conflict resolution, tight deadlines, production bugs) " +
//                        "OR a logical puzzle/aptitude question. Do NOT ask purely coding syntax questions here.";
//                break;
//        }
//
//        // Limit context to last few messages to save tokens but keep flow
//        List<String> historyList = interview.getChatHistory();
//        String recentHistory;
//        if (historyList.size() > 6) {
//             recentHistory = String.join("\n", historyList.subList(historyList.size() - 6, historyList.size()));
//        } else {
//             recentHistory = String.join("\n", historyList);
//        }
//
//        return "You are a strict but professional technical interviewer for a " + domain + " role.\n" +
//               "Current Status: " + roundInstruction + "\n" +
//               "Recent Transcript:\n" + recentHistory + "\n\n" +
//               "Candidate's last response: \"" + lastUserResponse + "\"\n" +
//               "Your Task: \n" +
//               "1. Briefly validate the candidate's last answer (e.g., 'Good point' or 'Not quite, the issue is...'). Keep this very short.\n" +
//               "2. Ask the NEXT question based on the Round instructions above.\n" +
//               "3. **CRITICAL:** Ensure the question is UNIQUE and PRACTICAL. Avoid generic 'What is X?' questions if possible. Use scenarios.\n" +
//               "4. Keep your response concise and professional.";
//    }
//
//    private String callGemini(String prompt) {
//        try {
//            String escapedPrompt = escapeJson(prompt);
//            
//            String requestBody = "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + escapedPrompt + "\" }] }] }";
//            
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
//            
//            String response = restTemplate.postForObject(apiUrl + "?key=" + apiKey, entity, String.class);
//            JsonNode root = objectMapper.readTree(response);
//            return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "Connection error. Please continue or refresh.";
//        }
//    }
//
//    private String escapeJson(String input) {
//        if (input == null) return "";
//        return input.replace("\\", "\\\\")
//                    .replace("\"", "\\\"")
//                    .replace("\n", "\\n")
//                    .replace("\r", "");
//    }
//}

package com.project.marketplace.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.marketplace.entity.MockInterview;
import com.project.marketplace.repository.MockInterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIInterviewService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Autowired
    private MockInterviewRepository interviewRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();

    // Random focus areas for Question 6 (Deep Tech)
    private final String[] deepTechFocus = {
        "preventing SQL injection & XSS", 
        "optimizing API response time", 
        "handling high traffic concurrency", 
        "database normalization vs denormalization", 
        "microservices vs monolith trade-offs", 
        "caching strategies (Redis/Memcached)"
    };

    public String getAIResponse(MockInterview interview, String userResponse) {
        // 1. Update History with User's input
        interview.getChatHistory().add("Candidate: " + userResponse);
        
        // Increment question count
        // Start(0->1) + 9 Answers = 10 exchanges total
        interview.setQuestionCount(interview.getQuestionCount() + 1);

        // 2. Check if Interview is finishing (After 9th answer)
        if (interview.getQuestionCount() >= 10) {
            interview.setCompleted(true);
            String feedback = generateFeedback(interview);
            interview.getChatHistory().add("System: " + feedback);
            interviewRepository.save(interview);
            return feedback;
        }

        // 3. Handle Round Transitions
        int qCount = interview.getQuestionCount();
        String systemNote = "";
        
        if (qCount == 4) {
            interview.setCurrentRound(2);
            systemNote = "**[SYSTEM: Round 1 Cleared. Moving to Round 2: System Design & Deep Tech]**\n\n";
        } else if (qCount == 7) {
            interview.setCurrentRound(3);
            systemNote = "**[SYSTEM: Round 2 Cleared. Moving to Round 3: HR & Behavioral]**\n\n";
        }

        // 4. Build Prompt for Next Question based on EXACT Sequence
        String context = buildQuestionPrompt(interview, userResponse);
        
        // 5. Call Gemini
        String aiReply = callGemini(context);
        
        // 6. Update History & Save
        interview.getChatHistory().add("Interviewer: " + aiReply);
        interviewRepository.save(interview);
        
        return systemNote + aiReply;
    }

    private String buildQuestionPrompt(MockInterview interview, String lastUserResponse) {
        int qNum = interview.getQuestionCount(); // This represents the question we are ABOUT to ask (1st, 2nd, etc.)
        String domain = interview.getDomain();
        String topicInstruction = "";

        // --- STRICT INTERVIEW SEQUENCE ---
        switch (qNum) {
            // ROUND 1: SCREENING & BASICS
            case 1:
                topicInstruction = "Start the interview. Ask the candidate to briefly introduce themselves and explain their experience with " + domain + ".";
                break;
            case 2:
                topicInstruction = "Ask a CORE conceptual question specific to " + domain + " (e.g., Lifecycle, Virtual DOM for React, JVM for Java, etc.). Test their theoretical base.";
                break;
            case 3:
                topicInstruction = "Ask a basic Problem Solving question. Ask them to explain logic for a simple algorithm (e.g., finding duplicates, string reversal) relevant to " + domain + ".";
                break;
            
            // ROUND 2: DEEP TECH & SCENARIOS
            case 4:
                topicInstruction = "Give them a practical CODING SCENARIO or DEBUGGING problem. Describe a bug or a feature requirement in " + domain + " and ask how they would approach it.";
                break;
            case 5:
                topicInstruction = "Ask a SYSTEM DESIGN or ARCHITECTURE question. For example, how to structure a scalable API, database schema, or component hierarchy for " + domain + ".";
                break;
            case 6:
                // Randomize the deep dive topic
                String focus = deepTechFocus[random.nextInt(deepTechFocus.length)];
                topicInstruction = "Ask an ADVANCED question focusing specifically on **" + focus + "** within the context of " + domain + ". Check their depth.";
                break;

            // ROUND 3: BEHAVIORAL & LOGICAL
            case 7:
                topicInstruction = "Ask a BEHAVIORAL question using the STAR method. Example: 'Tell me about a time you faced a tight deadline or a conflict in a team.'";
                break;
            case 8:
                topicInstruction = "Ask a SITUATIONAL question. 'What would you do if production goes down?' or 'How do you handle a disagreement with a manager?'";
                break;
            case 9:
                topicInstruction = "Ask a LOGICAL PUZZLE or estimation question to test critical thinking (e.g., 'How many tennis balls fit in a bus?' or a simple logic riddle).";
                break;
                
            default:
                topicInstruction = "Ask a relevant follow-up question.";
        }

        // Limit context to last few messages to save tokens but keep flow
        List<String> historyList = interview.getChatHistory();
        String recentHistory;
        if (historyList.size() > 6) {
             recentHistory = String.join("\n", historyList.subList(historyList.size() - 6, historyList.size()));
        } else {
             recentHistory = String.join("\n", historyList);
        }

        return "You are a professional Technical Interviewer for a top tech company. Role: " + domain + ".\n" +
               "Current Progress: Question " + qNum + " of 9.\n" +
               "YOUR INSTRUCTION FOR THIS TURN: " + topicInstruction + "\n\n" +
               "Candidate's last response: \"" + lastUserResponse + "\"\n" +
               "Transcript Context:\n" + recentHistory + "\n\n" +
               "Guidelines:\n" +
               "1. Briefly acknowledge the candidate's last answer (e.g. 'Good point', 'That is partially correct').\n" +
               "2. Ask the NEXT question based strictly on the INSTRUCTION above.\n" +
               "3. Keep the question clear, professional, and challenging.\n" +
               "4. Do NOT ask multiple questions at once. Ask only ONE question.";
    }

    private String generateFeedback(MockInterview interview) {
        String history = String.join("\n", interview.getChatHistory());
        
        String prompt = "You are a Hiring Manager. The interview for '" + interview.getDomain() + "' is finished.\n" +
                "Transcript:\n" + history + "\n\n" +
                "Generate a detailed Feedback Report in this format:\n" +
                "### 📊 Scorecard\n" +
                "- Tech Skills: ?/10\n" +
                "- Problem Solving: ?/10\n" +
                "- Communication: ?/10\n" +
                "- **Final Verdict: (HIRE / NO HIRE)**\n\n" +
                "### ✅ Pros\n(2-3 bullet points)\n" +
                "### ⚠️ Cons\n(2-3 bullet points)\n" +
                "### 💡 Improvement Plan\n(Specific topics they need to study)";

        return callGemini(prompt);
    }

    private String callGemini(String prompt) {
        try {
            String escapedPrompt = escapeJson(prompt);
            String requestBody = "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + escapedPrompt + "\" }] }] }";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            
            String response = restTemplate.postForObject(apiUrl + "?key=" + apiKey, entity, String.class);
            JsonNode root = objectMapper.readTree(response);
            return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        } catch (Exception e) {
            e.printStackTrace();
            return "Connection error. Please continue.";
        }
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}