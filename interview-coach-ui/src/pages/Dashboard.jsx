import { useEffect, useState } from "react";
import { getScenarios, createSession } from "../api";

// Custom S logo
function BrandLogo({ large = false }) {
  return (
    <svg
      className={large ? "brand-logo large" : "brand-logo"}
      viewBox="0 0 180 150"
      xmlns="http://www.w3.org/2000/svg"
      aria-label="S logo"
      role="img"
    >
      <defs>
        <linearGradient id="sGradient" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stopColor="#e9c5ff" />
          <stop offset="45%" stopColor="#a855f7" />
          <stop offset="100%" stopColor="#5b21b6" />
        </linearGradient>
      </defs>

      <ellipse
        cx="88"
        cy="100"
        rx="76"
        ry="27"
        transform="rotate(-15 88 100)"
        fill="none"
        stroke="#7c3aed"
        strokeWidth="5"
        opacity="0.8"
      />

      <path
        d="M130 27 H79 C53 27 38 40 38 59
           C38 76 52 84 79 89
           L101 93 C114 96 120 102 120 112
           C120 125 109 132 91 132 H40"
        fill="none"
        stroke="url(#sGradient)"
        strokeWidth="20"
        strokeLinecap="square"
        strokeLinejoin="round"
      />

      <path
        d="M49 115 C55 104 69 99 86 99 H111"
        fill="none"
        stroke="#c084fc"
        strokeWidth="8"
        strokeLinecap="round"
      />

      <path
        d="M151 17 L155 27 L165 31 L155 35 L151 45 L147 35 L137 31 L147 27 Z"
        fill="#c084fc"
      />
    </svg>
  );
}

const scenarioIcons = {
  "Java Developer Interview": "💻",
  "HR Round": "🤝",
  "Self Introduction": "👋",
  "Public Speaking Practice": "🎤",
};

export default function Dashboard({ user, onLogout, onStart }) {
  const [scenarios, setScenarios] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [startingId, setStartingId] = useState(null);

  useEffect(() => {
    getScenarios()
      .then(setScenarios)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  async function handleStart(scenarioId) {
    try {
      setError("");
      setStartingId(scenarioId);

      const session = await createSession(scenarioId);
      onStart(session);
    } catch (err) {
      setError(err.message);
    } finally {
      setStartingId(null);
    }
  }

  return (
    <div className="dash">

      {/* HEADER */}
      <header className="dash-header">
        <div className="brand">
          <BrandLogo />
          <span className="brand-divider"></span>
          <span className="brand-title">Interview Coach</span>
        </div>

        <div className="dash-user">
          <span>Hi, {user.name} 👋</span>
          <button className="secondary" onClick={onLogout}>
            Log out
          </button>
        </div>
      </header>

      {/* WELCOME BANNER */}
      <section className="welcome-banner">
        <div>
          <span className="welcome-label">
            YOUR PERSONAL AI INTERVIEW PARTNER
          </span>

          <h2>Your next opportunity starts here.</h2>

          <p>
            Practice smarter, communicate better, and build the confidence
            to crack your next interview.
          </p>

          <a href="#practice" className="explore-link">
            Explore practice sessions ↓
          </a>
        </div>

        <div className="welcome-icon">
          <BrandLogo large />
        </div>
      </section>

      {/* PRACTICE SESSIONS */}
      <section id="practice" className="practice-section">
        <div className="section-heading">
          <div>
            <span className="section-label">LET'S GET STARTED</span>
            <h2>Choose your practice session</h2>
            <p>Select a session and start improving your skills.</p>
          </div>

          <span className="session-count">
            {scenarios.length} Sessions
          </span>
        </div>

        {loading && <p>Loading sessions...</p>}
        {error && <p className="error">{error}</p>}

        <div className="cards">
          {scenarios.map((s) => (
            <div className="card" key={s.id}>
              <div className="card-top">
                <div className="scenario-icon">
                  {scenarioIcons[s.title] || "✨"}
                </div>

                <span className="tag">{s.category}</span>
              </div>

              <h3>{s.title}</h3>
              <p>{s.description}</p>

              <button
                onClick={() => handleStart(s.id)}
                disabled={startingId !== null}
              >
                {startingId === s.id ? "Starting..." : "Start Practice →"}
              </button>
            </div>
          ))}
        </div>
      </section>

      <footer className="dash-footer">
        <p>✦ Interview Coach — Practice today. Perform better tomorrow.</p>
      </footer>
    </div>
  );
}