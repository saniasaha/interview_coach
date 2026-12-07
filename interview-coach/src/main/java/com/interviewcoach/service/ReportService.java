package com.interviewcoach.service;

import com.interviewcoach.dto.ReportResponse;
import com.interviewcoach.dto.ReportResponse.TurnReport;
import com.interviewcoach.entity.InterviewSession;
import com.interviewcoach.entity.InterviewTurn;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    public ReportResponse build(InterviewSession session, List<InterviewTurn> turns) {
        List<TurnReport> turnReports = new ArrayList<>();
        int answered = 0;
        int totalWords = 0;
        int totalFillers = 0;
        int wpmSum = 0;
        int wpmCount = 0;

        for (InterviewTurn t : turns) {
            String answer = t.getAnswer();
            if (answer == null || answer.isBlank()) continue;

            int words = answer.trim().split("\\s+").length;
            answered++;
            totalWords += words;

            if (t.getFillerWordCount() != null) totalFillers += t.getFillerWordCount();
            if (t.getWordsPerMinute() != null) {
                wpmSum += t.getWordsPerMinute();
                wpmCount++;
            }

            turnReports.add(new TurnReport(
                    t.getTurnNumber(), t.getQuestion(), answer, words,
                    t.getFillerWordCount(), t.getWordsPerMinute()));
        }

        int avgWords = answered > 0 ? Math.round((float) totalWords / answered) : 0;
        Integer avgWpm = wpmCount > 0 ? Math.round((float) wpmSum / wpmCount) : null;
        double fillerRate = totalWords > 0 ? totalFillers * 100.0 / totalWords : 0;

        // Delivery score: answer length (40) + filler words (30) + pace (30, only if spoken)
        double earned = 0;
        double possible = 0;

        earned += Math.min(avgWords / 40.0, 1.0) * 40;
        possible += 40;

        earned += 30 * Math.max(0, 1 - fillerRate / 5.0);
        possible += 30;

        if (avgWpm != null) {
            double pace;
            if (avgWpm >= 110 && avgWpm <= 160) pace = 1.0;
            else if (avgWpm < 110) pace = Math.max(0, 1 - (110 - avgWpm) / 60.0);
            else pace = Math.max(0, 1 - (avgWpm - 160) / 60.0);
            earned += 30 * pace;
            possible += 30;
        }

        int score = answered == 0 ? 0 : (int) Math.round(earned * 100 / possible);

        List<String> tips = new ArrayList<>();
        if (answered == 0) {
            tips.add("Answer at least one question to get your report.");
        } else {
            if (avgWords < 25) {
                tips.add("Your answers were short. Aim for 40 to 80 words: give your point, a reason, and an example.");
            } else if (avgWords > 150) {
                tips.add("Your answers were long. Try to stay focused and finish within about a minute.");
            } else {
                tips.add("Good answer length. Keep structuring answers as point, reason, example.");
            }

            if (fillerRate > 3) {
                tips.add("You used filler words often. Pause quietly instead of saying 'um' or 'you know'.");
            } else {
                tips.add("You kept filler words low. Nice and clear.");
            }

            if (avgWpm == null) {
                tips.add("Answer by voice to get a speaking speed reading.");
            } else if (avgWpm < 110) {
                tips.add("You spoke a bit slowly (" + avgWpm + " words per minute). Aim for 110 to 160.");
            } else if (avgWpm > 160) {
                tips.add("You spoke quickly (" + avgWpm + " words per minute). Slow down so each point lands.");
            } else {
                tips.add("Your speaking pace (" + avgWpm + " words per minute) is in the comfortable range.");
            }
        }

        return new ReportResponse(
                session.getId(),
                session.getScenario().getTitle(),
                session.getStatus(),
                answered, totalWords, totalFillers,
                avgWpm, avgWords, score, tips, turnReports);
    }
}