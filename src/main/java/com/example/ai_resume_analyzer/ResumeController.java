package com.example.ai_resume_analyzer;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ResumeController {
	 private final ResumeService resumeService;
	    private final GeminiService geminiService;

	    public ResumeController(ResumeService resumeService,
	                            GeminiService geminiService) {
	        this.resumeService = resumeService;
	        this.geminiService = geminiService;
	    }

	    // Resume Analysis
	    @PostMapping("/upload")
	    public String uploadResume(
	            @RequestParam("resume") MultipartFile file,
	            Model model) throws IOException {

	        if (file == null || file.isEmpty()) {
	            model.addAttribute("error", "Please select a resume!");
	            return "result";
	        }

	        String resumeText = resumeService.extractText(file);

	        if (resumeText == null || resumeText.trim().isEmpty()) {
	            model.addAttribute("error", "No text found in the uploaded PDF.");
	            return "result";
	        }

	        String analysis = geminiService.analyzeResume(resumeText);

	        if (analysis == null || analysis.trim().isEmpty()) {
	            model.addAttribute("error", "AI analysis could not be generated.");
	            return "result";
	        }

	        String score = "N/A";

	        Pattern pattern = Pattern.compile(
	                "(?i)Score\\s*:\\s*(\\d{1,3})");

	        Matcher matcher = pattern.matcher(analysis);

	        if (matcher.find()) {
	            score = matcher.group(1);
	        }

	        String skills = extractSection(
	                analysis, "Key Skills", "Strengths");

	        String strengths = extractSection(
	                analysis, "Strengths", "Weaknesses");

	        String weaknesses = extractSection(
	                analysis, "Weaknesses",
	                "Suggestions for Improvement");

	        String suggestions = extractSection(
	                analysis, "Suggestions for Improvement", null);

	        model.addAttribute("score", score);
	        model.addAttribute("analysis", analysis);
	        model.addAttribute("skills", skills);
	        model.addAttribute("strengths", strengths);
	        model.addAttribute("weaknesses", weaknesses);
	        model.addAttribute("suggestions", suggestions);
	        model.addAttribute("resumeText", resumeText);

	        return "result";
	    }

	    // Extract AI Analysis Sections
	    private String extractSection(
	            String text, String startHeading, String endHeading) {

	        String lowerText = text.toLowerCase();

	        int start = lowerText.indexOf(startHeading.toLowerCase());

	        if (start == -1) {
	            return "Information not available.";
	        }

	        start += startHeading.length();

	        int end = text.length();

	        if (endHeading != null) {
	            int endIndex = lowerText.indexOf(
	                    endHeading.toLowerCase(), start);

	            if (endIndex != -1) {
	                end = endIndex;
	            }
	        }

	        String section = text.substring(start, end).trim();

	        if (section.isEmpty()) {
	            return "Information not available.";
	        }

	        return section;
	    }

	    // Open Job Matching Page
	    @GetMapping("/job-match")
	    public String showJobMatchPage() {
	        return "job-match";
	    }

	    // Analyze Resume Against Job Description
	    @PostMapping("/match-job")
	    public String matchJob(
	            @RequestParam("resume") MultipartFile file,
	            @RequestParam("jobDescription") String jobDescription,
	            Model model) throws IOException {

	        if (file == null || file.isEmpty()) {
	            model.addAttribute("error", "Please upload your resume PDF.");
	            return "job-match";
	        }

	        if (jobDescription == null || jobDescription.isBlank()) {
	            model.addAttribute("error", "Please enter a job description.");
	            return "job-match";
	        }

	        String resumeText = resumeService.extractText(file);

	        if (resumeText == null || resumeText.isBlank()) {
	            model.addAttribute("error", "No text found in the uploaded PDF.");
	            return "job-match";
	        }

	        String matchResult = geminiService.matchResumeWithJob(
	                resumeText, jobDescription);

	        String matchScore = "N/A";

	        Pattern scorePattern = Pattern.compile(
	                "(?is)Match\\s+Score.*?(\\d{1,3})\\s*/\\s*100");

	        Matcher scoreMatcher = scorePattern.matcher(matchResult);

	        if (scoreMatcher.find()) {
	            matchScore = scoreMatcher.group(1);
	        }
	        

	        model.addAttribute("matchScore", matchScore);
	        model.addAttribute("matchResult", matchResult);

	        return "job-match-result";
	    }
}