import { useState } from "react";
import AuthPage from "./pages/AuthPage";
import Dashboard from "./pages/Dashboard";
import InterviewPage from "./pages/InterviewPage";

export default function App() {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("user"));
    } catch {
      return null;
    }
  });

  const [session, setSession] = useState(null);

  function handleLoggedIn(result) {
    localStorage.setItem("token", result.token);

    const info = {
      name: result.name,
      email: result.email,
    };

    localStorage.setItem("user", JSON.stringify(info));
    setUser(info);
  }

  function handleLogout() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setUser(null);
    setSession(null);
  }

  if (!user) {
    return <AuthPage onLoggedIn={handleLoggedIn} />;
  }

  if (session) {
    return (
      <InterviewPage
        session={session}
        onBack={() => setSession(null)}
      />
    );
  }

  return (
    <Dashboard
      user={user}
      onLogout={handleLogout}
      onStart={setSession}
    />
  );
}