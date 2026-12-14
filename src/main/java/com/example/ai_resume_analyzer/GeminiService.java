package com.example.ai_resume_analyzer;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;



import java.util.List;
import java.util.Map;

@Service
public class GeminiService {
	
	
	 @Value("${gemini.api.key}")
	    private String apiKey;
	 @PostConstruct
	 public void checkKey() {
	     System.out.println("API KEY LOADED: "
	         + (apiKey != null && !apiKey.isBlank()));
	 }

	    private final RestClient restClient = RestClient.create();

	    private final ObjectMapper objectMapper = new ObjectMapper();

	    public String analyzeResume(String resumeText) {

	        try {
	            String prompt = """
	                You are an expert professional resume evaluator.

	                Analyze the candidate's resume carefully.
	                The candidate is applying for an entry-level Java Full Stack Developer role.

	                SCORING RULES:
	                1. Technical skills and job relevance: 25 points
	                2. Projects and practical implementation: 25 points
	                3. Experience and practical exposure: 15 points
	                4. Education and certifications: 10 points
	                5. Resume structure and readability: 10 points
	                6. Evidence of achievements and impact: 15 points

	                Do not invent achievements, metrics, skills, or experience.
	                Do not treat virtual internships as full-time employment.
	                Be constructive and realistic.

	                OUTPUT FORMAT:
	                1. Resume Score
	                Score: XX/100

	                2. Key Skills
	                Programming Languages:
	                Backend Development:
	                Frontend Development:
	                Databases & Tools:
	                Core Concepts:

	                3. Strengths
	                4. Weaknesses
	                5. Suggestions for Improvement

	                Put every heading and bullet on a separate line.
	                Return readable plain text.

	                RESUME TO ANALYZE:
	                """ + resumeText;

	            Map<String, Object> requestBody = Map.of(
	                "contents", List.of(
	                    Map.of("parts", List.of(
	                        Map.of("text", prompt)
	                    ))
	                ),
	                "generationConfig", Map.of(
	                    "maxOutputTokens", 2048
	                )
	            );
                System.out.println("GEMINI KEY LENGTH: " + apiKey.length());
                System.out.println("GEMINI KEY LENGTH: " + apiKey.length());
                System.out.println("GEMINI KEY STARTS WITH AIza: " + apiKey.startsWith("AIza"));
	            String response = restClient.post()
	                .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent")
	                .header("x-goog-api-key", apiKey)

	                .contentType(MediaType.APPLICATION_JSON)
	                .body(requestBody)
	                .retrieve()
	                .body(String.class);

	            if (response == null || response.isBlank()) {
	                return "Gemini returned an empty response.";
	            }

	            Map<?, ?> responseMap =
	                objectMapper.readValue(response, Map.class);

	            List<?> candidates =
	                (List<?>) responseMap.get("candidates");

	            if (candidates == null || candidates.isEmpty()) {
	                return "Gemini did not generate an analysis.";
	            }

	            Map<?, ?> candidate =
	                (Map<?, ?>) candidates.get(0);

	            Map<?, ?> content =
	                (Map<?, ?>) candidate.get("content");

	            if (content == null) {
	                return "Gemini response content is missing.";
	            }

	            List<?> parts =
	                (List<?>) content.get("parts");

	            if (parts == null || parts.isEmpty()) {
	                return "Gemini response text is missing.";
	            }

	            StringBuilder analysis = new StringBuilder();

	            for (Object partObject : parts) {
	                Map<?, ?> part = (Map<?, ?>) partObject;
	                Object text = part.get("text");

	                if (text != null) {
	                    analysis.append(text).append("\n");
	                }
	            }

	            if (analysis.toString().isBlank()) {
	                return "Gemini returned no readable analysis.";
	            }

	            return analysis.toString().trim();

	        } catch (Exception e) {
	            e.printStackTrace();
	            return "Error analyzing resume: " + e.getMessage();
	        }
	    }

	    // Job Description Matching
	    public String matchResumeWithJob(
	            String resumeText, String jobDescription) {

	        String prompt = """
	            Compare the following resume with the job description.

	            RESUME:
	            """ + resumeText + """

	            JOB DESCRIPTION:
	            """ + jobDescription + """

	            Provide the result in this format:

	            1. Match Score out of 100
	            2. Matching Skills
	            3. Missing Skills
	            4. Relevant Experience
	            5. Suggestions to Improve Job Match

	            Be accurate. Do not invent skills or experience.
	            """;

	        try {
	            Map<String, Object> requestBody = Map.of(
	                "contents", List.of(
	                    Map.of("parts", List.of(
	                        Map.of("text", prompt)
	                    ))
	                ),
	                "generationConfig", Map.of(
	                    "maxOutputTokens", 2048
	                )
	            );

	            String response = restClient.post()
	                .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent")
	                .header("x-goog-api-key", apiKey)
	                .contentType(MediaType.APPLICATION_JSON)
	                .body(requestBody)
	                .retrieve()
	                .body(String.class);

	            Map<?, ?> json =
	                objectMapper.readValue(response, Map.class);

	            List<?> candidates =
	                (List<?>) json.get("candidates");

	            if (candidates == null || candidates.isEmpty()) {
	                return "Gemini could not generate job matching results.";
	            }

	            Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
	            Map<?, ?> content = (Map<?, ?>) candidate.get("content");
	            List<?> parts = (List<?>) content.get("parts");

	            StringBuilder result = new StringBuilder();

	            for (Object item : parts) {
	                Map<?, ?> part = (Map<?, ?>) item;
	                Object text = part.get("text");

	                if (text != null) {
	                    result.append(text).append("\n");
	                }
	            }

	            return result.toString().trim();

	        } catch (Exception e) {
	            e.printStackTrace();
	            return "Job matching failed: " + e.getMessage();
	        }
	    }
	}