package com.interviewcoach.controller;

import com.interviewcoach.dto.AnswerRequest;
import com.interviewcoach.dto.SessionResponse;
import com.interviewcoach.dto.StartSessionRequest;
import com.interviewcoach.entity.InterviewSession;
import com.interviewcoach.entity.InterviewTurn;
import com.interviewcoach.entity.Scenario;
import com.interviewcoach.entity.User;
import com.interviewcoach.repository.InterviewSessionRepository;
import com.interviewcoach.repository.InterviewTurnRepository;
import com.interviewcoach.repository.ScenarioRepository;
import com.interviewcoach.repository.UserRepository;
import com.interviewcoach.service.QuestionService;
import com.interviewcoach.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final InterviewSessionRepository sessionRepository;
    private final InterviewTurnRepository turnRepository;
    private final UserRepository userRepository;
    private final ScenarioRepository scenarioRepository;
    private final QuestionService questionService;
    private final ReportService reportService;

    public SessionController(InterviewSessionRepository sessionRepository,
                             InterviewTurnRepository turnRepository,
                             UserRepository userRepository,
                             ScenarioRepository scenarioRepository,
                             QuestionService questionService,
                             ReportService reportService) {
        this.sessionRepository = sessionRepository;
        this.turnRepository = turnRepository;
        this.userRepository = userRepository;
        this.scenarioRepository = scenarioRepository;
        this.questionService = questionService;
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<?> start(@Valid @RequestBody StartSessionRequest req,
                                   Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not found"));
        }

        Scenario scenario = scenarioRepository.findById(req.scenarioId()).orElse(null);
        if (scenario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Scenario not found"));
        }

        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setScenario(scenario);
        sessionRepository.save(session);

        String question = questionService.questionFor(scenario, 1);
        InterviewTurn turn = new InterviewTurn();
        turn.setSession(session);
        turn.setTurnNumber(1);
        turn.setQuestion(question);
        turnRepository.save(turn);

        return ResponseEntity.ok(SessionResponse.from(session, question));
    }

    @PostMapping("/{id}/answer")
    public ResponseEntity<?> answer(@PathVariable Long id,
                                    @Valid @RequestBody AnswerRequest req,
                                    Authentication authentication) {
        InterviewSession session = sessionRepository.findById(id).orElse(null);
        if (session == null || !session.getUser().getEmail().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Session not found"));
        }
        if (!"IN_PROGRESS".equals(session.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "This interview is already completed"));
        }

        List<InterviewTurn> turns = turnRepository.findBySessionIdOrderByTurnNumberAsc(id);
        if (turns.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "This session has no questions. Start a new session."));
        }

        InterviewTurn current = turns.get(turns.size() - 1);
        current.setAnswer(req.answer());
        current.setFillerWordCount(req.fillerWordCount());
        current.setWordsPerMinute(req.wordsPerMinute());
        turnRepository.save(current);

        if (current.getTurnNumber() >= QuestionService.TOTAL_QUESTIONS) {
            session.setStatus("COMPLETED");
            session.setEndedAt(LocalDateTime.now());
            sessionRepository.save(session);
            return ResponseEntity.ok(Map.of(
                    "finished", true,
                    "message", "Interview complete"));
        }

        int nextNumber = current.getTurnNumber() + 1;
        String nextQuestion = questionService.questionFor(session.getScenario(), nextNumber);

        InterviewTurn next = new InterviewTurn();
        next.setSession(session);
        next.setTurnNumber(nextNumber);
        next.setQuestion(nextQuestion);
        turnRepository.save(next);

        return ResponseEntity.ok(Map.of(
                "finished", false,
                "turnNumber", nextNumber,
                "question", nextQuestion));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<?> report(@PathVariable Long id, Authentication authentication) {
        InterviewSession session = sessionRepository.findById(id).orElse(null);
        if (session == null || !session.getUser().getEmail().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Session not found"));
        }

        List<InterviewTurn> turns = turnRepository.findBySessionIdOrderByTurnNumberAsc(id);
        return ResponseEntity.ok(reportService.build(session, turns));
    }

    @GetMapping
    public List<SessionResponse> mySessions(Authentication authentication) {
        return sessionRepository.findByUserEmailOrderByStartedAtDesc(authentication.getName())
                .stream()
                .map(SessionResponse::from)
                .toList();
    }
}