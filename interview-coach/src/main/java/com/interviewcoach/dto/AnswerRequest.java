package com.interviewcoach.dto;

import jakarta.validation.constraints.NotBlank;

public record AnswerRequest(
        @NotBlank String answer,
        Integer fillerWordCount,
        Integer wordsPerMinute) {
}