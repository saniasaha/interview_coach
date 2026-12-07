const BASE_URL = "http://localhost:8080/api";

async function request(path, options = {}) {
  const token = localStorage.getItem("token");
  const headers = { "Content-Type": "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(`${BASE_URL}${path}`, { ...options, headers });

  let data = null;
  try {
    data = await res.json();
  } catch {
    // empty response body
  }

  if (!res.ok) {
    // expired or invalid token on a protected call: log out
    if (res.status === 401 && token && !path.startsWith("/auth")) {
      localStorage.removeItem("token");
      localStorage.removeItem("user");
      window.location.reload();
    }

    let message = "Something went wrong";
    if (data && data.error) message = data.error;
    else if (res.status === 400) message = "Please check your details (password needs at least 6 characters)";
    else if (res.status === 401) message = "Please log in again";
    throw new Error(message);
  }
  return data;
}

export const register = (name, email, password) =>
  request("/auth/register", {
    method: "POST",
    body: JSON.stringify({ name, email, password }),
  });

export const login = (email, password) =>
  request("/auth/login", {
    method: "POST",
    body: JSON.stringify({ email, password }),
  });

export const getScenarios = () => request("/scenarios");

export const createSession = (scenarioId) =>
  request("/sessions", {
    method: "POST",
    body: JSON.stringify({ scenarioId }),
  });

export const submitAnswer = (sessionId, answer, stats = {}) =>
  request(`/sessions/${sessionId}/answer`, {
    method: "POST",
    body: JSON.stringify({ answer, ...stats }),
  });