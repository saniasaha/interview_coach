package com.interviewcoach.repository;

import com.interviewcoach.entity.InterviewTurn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewTurnRepository extends JpaRepository<InterviewTurn, Long> {
    List<InterviewTurn> findBySessionIdOrderByTurnNumberAsc(Long sessionId);
}