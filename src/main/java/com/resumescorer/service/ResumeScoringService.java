package com.resumescorer.service;

import com.resumescorer.model.ResumeScore;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ResumeScoringService {
    
    // Common technical skills keywords
    private static final Set<String> TECHNICAL_SKILLS = Set.of(
        "java", "python", "javascript", "typescript", "react", "angular", "vue",
        "spring", "spring boot", "hibernate", "jpa", "mysql", "postgresql", "mongodb",
        "docker", "kubernetes", "aws", "azure", "gcp", "git", "ci/cd", "jenkins",
        "microservices", "rest api", "graphql", "node.js", "express", "html", "css",
        "sql", "nosql", "redis", "kafka", "rabbitmq", "elasticsearch", "machine learning",
        "ai", "data science", "agile", "scrum", "devops", "linux", "unix"
    );
    
    // Education keywords
    private static final Set<String> EDUCATION_KEYWORDS = Set.of(
        "bachelor", "master", "phd", "doctorate", "degree", "diploma", "certification",
        "university", "college", "education", "gpa", "graduated", "graduation"
    );
    
    // Experience indicators
    private static final Pattern EXPERIENCE_PATTERN = Pattern.compile(
        "(\\d+)\\s*(year|years|yr|yrs)\\s+(of\\s+)?(experience|exp)",
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern DATE_PATTERN = Pattern.compile(
        "(jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)\\s+\\d{4}|\\d{4}\\s*-\\s*\\d{4}",
        Pattern.CASE_INSENSITIVE
    );
    
    public ResumeScore calculateScore(String extractedText) {
        if (extractedText == null || extractedText.trim().isEmpty()) {
            return createEmptyScore();
        }
        
        String normalizedText = extractedText.toLowerCase();
        
        // Calculate individual scores
        double skillsScore = calculateSkillsScore(normalizedText);
        double experienceScore = calculateExperienceScore(normalizedText);
        double educationScore = calculateEducationScore(normalizedText);
        
        // Calculate overall score (weighted average)
        double overallScore = (skillsScore * 0.4) + (experienceScore * 0.4) + (educationScore * 0.2);
        
        // Generate analysis
        String skillsAnalysis = generateSkillsAnalysis(normalizedText, skillsScore);
        String experienceAnalysis = generateExperienceAnalysis(normalizedText, experienceScore);
        String educationAnalysis = generateEducationAnalysis(normalizedText, educationScore);
        
        ResumeScore resumeScore = new ResumeScore();
        resumeScore.setSkillsScore(roundToTwoDecimals(skillsScore));
        resumeScore.setExperienceScore(roundToTwoDecimals(experienceScore));
        resumeScore.setEducationScore(roundToTwoDecimals(educationScore));
        resumeScore.setOverallScore(roundToTwoDecimals(overallScore));
        resumeScore.setSkillsAnalysis(skillsAnalysis);
        resumeScore.setExperienceAnalysis(experienceAnalysis);
        resumeScore.setEducationAnalysis(educationAnalysis);
        
        return resumeScore;
    }
    
    private double calculateSkillsScore(String text) {
        long matchedSkills = TECHNICAL_SKILLS.stream()
            .filter(text::contains)
            .count();
        
        // Score based on number of matched skills (max 100)
        // 0-5 skills: 0-50 points
        // 6-10 skills: 50-75 points
        // 11+ skills: 75-100 points
        if (matchedSkills == 0) {
            return 0.0;
        } else if (matchedSkills <= 5) {
            return (matchedSkills / 5.0) * 50.0;
        } else if (matchedSkills <= 10) {
            return 50.0 + ((matchedSkills - 5) / 5.0) * 25.0;
        } else {
            return Math.min(75.0 + ((matchedSkills - 10) / 10.0) * 25.0, 100.0);
        }
    }
    
    private double calculateExperienceScore(String text) {
        double score = 0.0;
        
        // Check for years of experience mentioned
        var experienceMatcher = EXPERIENCE_PATTERN.matcher(text);
        int maxYears = 0;
        while (experienceMatcher.find()) {
            try {
                int years = Integer.parseInt(experienceMatcher.group(1));
                maxYears = Math.max(maxYears, years);
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
        
        // Score based on years of experience
        if (maxYears > 0) {
            score += Math.min(maxYears * 10.0, 60.0); // Max 60 points for years
        }
        
        // Check for date patterns (employment history)
        var dateMatcher = DATE_PATTERN.matcher(text);
        int dateCount = 0;
        while (dateMatcher.find()) {
            dateCount++;
        }
        
        // Score based on date patterns (employment history)
        if (dateCount >= 2) {
            score += Math.min((dateCount - 2) * 5.0, 40.0); // Max 40 points for employment history
        }
        
        // Check for job-related keywords
        Set<String> jobKeywords = Set.of("worked", "employed", "position", "role", "responsibilities",
            "achieved", "managed", "developed", "implemented", "led", "team", "project");
        long jobKeywordCount = jobKeywords.stream()
            .filter(text::contains)
            .count();
        
        if (jobKeywordCount > 0) {
            score += Math.min(jobKeywordCount * 2.0, 20.0); // Max 20 points for job keywords
        }
        
        return Math.min(score, 100.0);
    }
    
    private double calculateEducationScore(String text) {
        double score = 0.0;
        
        // Check for education keywords
        long educationKeywordCount = EDUCATION_KEYWORDS.stream()
            .filter(text::contains)
            .count();
        
        if (educationKeywordCount > 0) {
            score += Math.min(educationKeywordCount * 10.0, 60.0); // Max 60 points
        }
        
        // Check for degree levels
        if (text.contains("phd") || text.contains("doctorate")) {
            score += 40.0;
        } else if (text.contains("master")) {
            score += 30.0;
        } else if (text.contains("bachelor")) {
            score += 20.0;
        }
        
        // Check for GPA mention
        if (text.contains("gpa")) {
            score += 10.0;
        }
        
        return Math.min(score, 100.0);
    }
    
    private String generateSkillsAnalysis(String text, double score) {
        List<String> foundSkills = TECHNICAL_SKILLS.stream()
            .filter(text::contains)
            .collect(Collectors.toList());
        
        if (foundSkills.isEmpty()) {
            return "No technical skills detected in the resume.";
        }
        
        StringBuilder analysis = new StringBuilder();
        analysis.append(String.format("Found %d technical skill(s): %s. ", 
            foundSkills.size(), 
            String.join(", ", foundSkills.subList(0, Math.min(10, foundSkills.size())))));
        
        if (score >= 75) {
            analysis.append("Excellent technical skill coverage.");
        } else if (score >= 50) {
            analysis.append("Good technical skill coverage.");
        } else {
            analysis.append("Limited technical skill coverage. Consider adding more relevant skills.");
        }
        
        return analysis.toString();
    }
    
    private String generateExperienceAnalysis(String text, double score) {
        var experienceMatcher = EXPERIENCE_PATTERN.matcher(text);
        int maxYears = 0;
        while (experienceMatcher.find()) {
            try {
                int years = Integer.parseInt(experienceMatcher.group(1));
                maxYears = Math.max(maxYears, years);
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
        
        StringBuilder analysis = new StringBuilder();
        
        if (maxYears > 0) {
            analysis.append(String.format("Detected %d year(s) of experience. ", maxYears));
        } else {
            analysis.append("No explicit years of experience mentioned. ");
        }
        
        if (score >= 75) {
            analysis.append("Strong work experience demonstrated.");
        } else if (score >= 50) {
            analysis.append("Moderate work experience demonstrated.");
        } else {
            analysis.append("Limited work experience information. Consider adding more details about your professional experience.");
        }
        
        return analysis.toString();
    }
    
    private String generateEducationAnalysis(String text, double score) {
        StringBuilder analysis = new StringBuilder();
        
        boolean hasPhd = text.contains("phd") || text.contains("doctorate");
        boolean hasMaster = text.contains("master");
        boolean hasBachelor = text.contains("bachelor");
        
        if (hasPhd) {
            analysis.append("Doctorate degree detected. ");
        } else if (hasMaster) {
            analysis.append("Master's degree detected. ");
        } else if (hasBachelor) {
            analysis.append("Bachelor's degree detected. ");
        } else {
            analysis.append("No clear degree level detected. ");
        }
        
        if (score >= 75) {
            analysis.append("Strong educational background.");
        } else if (score >= 50) {
            analysis.append("Good educational background.");
        } else {
            analysis.append("Consider adding more educational details.");
        }
        
        return analysis.toString();
    }
    
    private ResumeScore createEmptyScore() {
        ResumeScore score = new ResumeScore();
        score.setSkillsScore(0.0);
        score.setExperienceScore(0.0);
        score.setEducationScore(0.0);
        score.setOverallScore(0.0);
        score.setSkillsAnalysis("No text extracted from resume.");
        score.setExperienceAnalysis("No text extracted from resume.");
        score.setEducationAnalysis("No text extracted from resume.");
        return score;
    }
    
    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

