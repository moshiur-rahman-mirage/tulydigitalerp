// src/app/utils/useSession.js
import { useState, useEffect } from "react";

// Custom hook to manage session based on JWT token in localStorage
export function useSession() {
  const [session, setSession] = useState(null);

  useEffect(() => {
    // Retrieve the JWT token from localStorage
    const token = localStorage.getItem("token");

    if (token) {
      // Optionally, decode and validate the token here (e.g., check expiration)
      setSession({ token }); // If a token exists, set the session
    } else {
      setSession(null); // If no token, set session to null
    }
  }, []); // Run once on component mount

  return { session };
}
