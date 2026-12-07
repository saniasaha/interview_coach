package com.interviewcoach.dto;

import com.interviewcoach.entity.InterviewSession;
import java.time.LocalDateTime;

public record SessionResponse(
        Long id,
        String scenarioTitle,
        String status,
        LocalDateTime startedAt,
        Integer overallScore,
        String currentQuestion) {

    public static SessionResponse from(InterviewSession s) {
        return from(s, null);
    }

    public static SessionResponse from(InterviewSession s, String currentQuestion) {
        return new SessionResponse(
                s.getId(),
                s.getScenario().getTitle(),
                s.getStatus(),
                s.getStartedAt(),
                s.getOverallScore(),
                currentQuestion);
    }
}