package com.interviewcoach.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "interview_turns")
@Getter @Setter @NoArgsConstructor
public class InterviewTurn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "session_id")
    private InterviewSession session;

    // 1, 2, 3... the position of this question in the interview
    private int turnNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String question;

    // empty until the user answers
    @Column(columnDefinition = "TEXT")
    private String answer;

    // delivery measurements, filled in later
    private Integer fillerWordCount;
    private Integer wordsPerMinute;

    private LocalDateTime createdAt = LocalDateTime.now();
}