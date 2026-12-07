package com.interviewcoach.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "interview_sessions")
@Getter @Setter @NoArgsConstructor
public class InterviewSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "scenario_id")
    private Scenario scenario;

    // IN_PROGRESS or COMPLETED
    @Column(nullable = false)
    private String status = "IN_PROGRESS";

    private LocalDateTime startedAt = LocalDateTime.now();

    private LocalDateTime endedAt;

    // filled in at the end, when the report is generated
    private Integer overallScore;
}