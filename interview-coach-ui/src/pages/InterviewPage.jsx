import { useState, useRef, useEffect } from "react";
import { submitAnswer } from "../api";

function countWords(text) {
  const trimmed = text.trim();
  return trimmed ? trimmed.split(/\s+/).length : 0;
}

function countFillers(text) {
  const lower = text.toLowerCase();
  const patterns = [
    /\b(?:u+m+|u+h+|e+r+m*|a+h+)\b/g,
    /\byou know\b/g,
    /\bi mean\b/g,
    /\bbasically\b/g,
    /\bactually\b/g,
    /\bkind of\b/g,
    /\bsort of\b/g,
  ];
  return patterns.reduce((sum, re) => sum + (lower.match(re) || []).length, 0);
}

export default function InterviewPage({ session, onBack }) {
  const [answer, setAnswer] = useState("");
  const [question, setQuestion] = useState(session.currentQuestion);
  const [turnNumber, setTurnNumber] = useState(1);
  const [loading, setLoading] = useState(false);
  const [finished, setFinished] = useState(false);
  const [error, setError] = useState("");
  const [listening, setListening] = useState(false);

  const recognitionRef = useRef(null);
  const speakStartRef = useRef(null);
  const speakingMsRef = useRef(0);
  const spokenWordsRef = useRef(0);

  const progress = (turnNumber / 5) * 100;

  // Stop microphone when leaving the interview
  useEffect(() => {
    return () => {
      recognitionRef.current?.stop();
      window.speechSynthesis?.cancel();
    };
  }, []);

  function finishTiming() {
    if (speakStartRef.current) {
      speakingMsRef.current += Date.now() - speakStartRef.current;
      speakStartRef.current = null;
    }
  }

  // Read the current question aloud
  function readQuestion() {
    if (!window.speechSynthesis) {
      setError("Speech playback is not supported in this browser.");
      return;
    }

    window.speechSynthesis.cancel();

    const speech = new SpeechSynthesisUtterance(question);
    speech.lang = "en-IN";
    speech.rate = 0.9;

    window.speechSynthesis.speak(speech);
  }

  // Start voice input
  function startListening() {
    const SpeechRecognition =
      window.SpeechRecognition || window.webkitSpeechRecognition;

    if (!SpeechRecognition) {
      setError("Voice input is not supported. Please use Google Chrome or type your answer.");
      return;
    }

    setError("");

    const recognition = new SpeechRecognition();
    recognition.lang = "en-IN";
    recognition.continuous = true;
    recognition.interimResults = false;

    recognition.onresult = (event) => {
      let transcript = "";

      for (let i = event.resultIndex; i < event.results.length; i++) {
        if (event.results[i].isFinal) {
          transcript += event.results[i][0].transcript + " ";
        }
      }

      if (transcript) {
        spokenWordsRef.current += countWords(transcript);
        setAnswer((previous) =>
          (previous && !previous.endsWith(" ") ? previous + " " : previous) +
          transcript
        );
      }
    };

    recognition.onerror = (event) => {
      finishTiming();
      setError(`Microphone error: ${event.error}`);
      setListening(false);
    };

    recognition.onend = () => {
      finishTiming();
      setListening(false);
    };

    recognitionRef.current = recognition;

    try {
      recognition.start();
      speakStartRef.current = Date.now();
      setListening(true);
    } catch {
      setError("Could not start microphone. Please try again.");
    }
  }

  function stopListening() {
    finishTiming();
    recognitionRef.current?.stop();
    setListening(false);
  }

  async function handleSubmit(e) {
    e.preventDefault();

    if (!answer.trim()) {
      setError("Please enter or speak your answer first.");
      return;
    }

    try {
      stopListening();
      setLoading(true);
      setError("");

      const minutes = speakingMsRef.current / 60000;
      const wpm =
        spokenWordsRef.current > 0 && speakingMsRef.current >= 3000
          ? Math.round(spokenWordsRef.current / minutes)
          : null;

      const result = await submitAnswer(session.id, answer, {
        fillerWordCount: countFillers(answer),
        wordsPerMinute: wpm,
      });

      speakingMsRef.current = 0;
      spokenWordsRef.current = 0;

      if (result.finished) {
        setFinished(true);
      } else {
        setQuestion(result.question);
        setTurnNumber(result.turnNumber);
        setAnswer("");
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function handleBack() {
    stopListening();
    window.speechSynthesis?.cancel();
    onBack();
  }

  // Interview completion screen
  if (finished) {
    return (
      <div className="interview-page">
        <div className="completion-card">
          <div className="completion-icon">✓</div>

          <span className="section-label">SESSION COMPLETED</span>

          <h1>Excellent Work!</h1>

          <p>
            Congratulations! You have successfully completed your
            practice interview.
          </p>

          <div className="completion-stat">
            <strong>5 / 5</strong>
            <span>Questions completed</span>
          </div>

          <button onClick={onBack}>
            Return to Dashboard →
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="interview-page">
      <div className="interview-room">

        {/* HEADER */}
        <header className="room-header">
          <button className="secondary" onClick={handleBack}>
            ← Dashboard
          </button>

          <div className="room-status">
            <span className="status-dot"></span>
            Interview in progress
          </div>
        </header>

        {/* TITLE */}
        <div className="room-title">
          <span className="section-label">YOUR PRACTICE SESSION</span>
          <h1>{session.scenarioTitle}</h1>
          <p>Take your time. Think clearly. Give your best answer.</p>
        </div>

        {/* PROGRESS */}
        <div className="progress-section">
          <div className="progress-info">
            <span>Interview Progress</span>
            <strong>Question {turnNumber} of 5</strong>
          </div>

          <div className="progress-track">
            <div
              className="progress-fill"
              style={{ width: `${progress}%` }}
            ></div>
          </div>
        </div>

        {/* QUESTION */}
        <section className="ai-question-card">
          <div className="ai-avatar">
            ✦
          </div>

          <div className="question-heading">
            <div>
              <span className="section-label">AI INTERVIEWER</span>
              <h3>Your Question</h3>
            </div>

            <button
              className="speaker-button"
              type="button"
              onClick={readQuestion}
            >
              🔊 Read Aloud
            </button>
          </div>

          <p className="main-question">{question}</p>

          <span className="question-hint">
            Listen carefully and structure your answer.
          </span>
        </section>

        {/* ANSWER */}
        <section className="answer-section">
          <div className="answer-heading">
            <div>
              <span className="section-label">YOUR RESPONSE</span>
              <h3>Prepare your answer</h3>
            </div>

            <span className="answer-mode">Text + Voice</span>
          </div>

          <form onSubmit={handleSubmit}>
            <textarea
              value={answer}
              onChange={(e) => setAnswer(e.target.value)}
              placeholder="Start typing your answer here, or use the microphone to speak..."
              rows="6"
              disabled={loading}
            />

            <div className="answer-actions">
              <button
                type="button"
                className={listening ? "recording-button" : "secondary"}
                onClick={listening ? stopListening : startListening}
                disabled={loading}
              >
                {listening ? "⏹ Stop Recording" : "🎙 Speak Answer"}
              </button>

              <button type="submit" disabled={loading || listening}>
                {loading ? "Submitting..." : "Submit Answer →"}
              </button>
            </div>

            {listening && (
              <p className="recording-message">
                <span className="recording-dot"></span>
                Listening... Speak clearly into your microphone.
              </p>
            )}

            {error && <p className="error">{error}</p>}
          </form>
        </section>

        <footer className="room-footer">
          Your progress is saved as you answer each question.
        </footer>

      </div>
    </div>
  );
}