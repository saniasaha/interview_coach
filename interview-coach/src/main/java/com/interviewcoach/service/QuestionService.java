package com.interviewcoach.service;

import com.interviewcoach.entity.Scenario;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

// PLACEHOLDER: we will replace this with the real AI later
@Service
public class QuestionService {

    public static final int TOTAL_QUESTIONS = 5;

    private static final Map<String, List<String>> QUESTIONS = Map.of(
        "TECHNICAL", List.of(
            "What is the difference between an interface and an abstract class in Java?",
            "Explain how HashMap works internally.",
            "What is dependency injection in Spring Boot?",
            "What is the difference between @Component, @Service and @Repository?",
            "How would you design a REST API for a library system?"),
        "HR", List.of(
            "Tell me about a time you faced a difficult challenge and how you handled it.",
            "What is your biggest strength and weakness?",
            "Describe a time you worked in a team and disagreed with someone.",
            "Why should we hire you?",
            "Where do you see yourself in five years?"),
        "COMMUNICATION", List.of(
            "Please introduce yourself in about one minute.",
            "What are you most passionate about, and why?",
            "Tell me about a project you are proud of.",
            "How do you handle pressure or tight deadlines?",
            "What would you like to improve about yourself?"));

    public String questionFor(Scenario scenario, int turnNumber) {
        String category = scenario.getCategory() == null ? "HR" : scenario.getCategory();
        List<String> list = QUESTIONS.getOrDefault(category, QUESTIONS.get("HR"));
        return list.get((turnNumber - 1) % list.size());
    }
}