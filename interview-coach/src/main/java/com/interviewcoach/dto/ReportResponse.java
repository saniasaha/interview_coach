package com.interviewcoach.dto;

import java.util.List;

public record ReportResponse(
        Long sessionId,
        String scenarioTitle,
        String status,
        int questionsAnswered,
        int totalWords,
        int totalFillerWords,
        Integer averageWpm,
        int averageAnswerWords,
        int deliveryScore,
        List<String> tips,
        List<TurnReport> turns) {

    public record TurnReport(
            int turnNumber,
            String question,
            String answer,
            int wordCount,
            Integer fillerWordCount,
            Integer wordsPerMinute) {
    }
}