package com.interviewcoach.config;

import com.interviewcoach.entity.Scenario;
import com.interviewcoach.repository.ScenarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ScenarioRepository scenarioRepository;

    public DataSeeder(ScenarioRepository scenarioRepository) {
        this.scenarioRepository = scenarioRepository;
    }

    @Override
    public void run(String... args) {
        if (scenarioRepository.count() > 0) return;

        scenarioRepository.save(make("Java Developer Interview", "TECHNICAL",
            "Practice core Java, Spring Boot and database questions.",
            "You are a strict but fair technical interviewer for a fresher Java developer role. Ask one question at a time and follow up based on the answer."));

        scenarioRepository.save(make("HR Round", "HR",
            "Common HR and behavioral questions.",
            "You are an HR interviewer. Ask one behavioral question at a time and probe for specific examples."));

        scenarioRepository.save(make("Self Introduction", "COMMUNICATION",
            "Practice introducing yourself clearly and confidently.",
            "You are a friendly interviewer. Ask the candidate to introduce themselves, then ask follow-ups about what they said."));

        scenarioRepository.save(make("Public Speaking Practice", "COMMUNICATION",
            "Speak on a topic and get feedback on your delivery.",
            "You are a public speaking coach. Give the candidate a topic, let them speak, then ask follow-up questions."));
    }

    private Scenario make(String title, String category, String description, String aiInstruction) {
        Scenario s = new Scenario();
        s.setTitle(title);
        s.setCategory(category);
        s.setDescription(description);
        s.setAiInstruction(aiInstruction);
        return s;
    }
}