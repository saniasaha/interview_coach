package com.interviewcoach.repository;

import com.interviewcoach.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findByUserEmailOrderByStartedAtDesc(String email);
}