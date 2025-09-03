"use client";

import React, {
  createContext,
  useContext,
  useEffect,
  useState,
  useMemo,
  useCallback,
} from "react";
import axiosInstance from "./axiosInstance";

export const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [authData, setAuthData] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  // Restore session on first load
  useEffect(() => {
    if (typeof window !== "undefined") {
      console.log("[Auth] useEffect - restoring session...");

      const stored = localStorage.getItem("authData");
      if (stored) {
        try {
          const parsed = JSON.parse(stored);
          console.log("[Auth] Restored authData from localStorage:", parsed);
          setAuthData(parsed);
        } catch (e) {
          console.error("[Auth] Failed to parse stored authData:", e);
          localStorage.removeItem("authData");
        }
      } else {
        console.log("[Auth] No stored authData, staying logged out");
      }

      setIsLoading(false);
    }
  }, []);

  // Login function
  const login = useCallback((data) => {
    console.log("[Auth] Login called with:", data);
    localStorage.setItem("authData", JSON.stringify(data));
    setAuthData(data);
    console.log("[Auth] Stored and set authData:", data);
  }, []);

  // Logout function
  const logout = useCallback(() => {
    console.log("[Auth] Logging out...");
    localStorage.removeItem("authData");
    setAuthData(null);
  }, []);

  const value = useMemo(
    () => ({
      authData,
      login,
      logout,
      isLoading,
    }),
    [authData, login, logout, isLoading]
  );

  useEffect(() => {
    console.log("[Auth] Current state changed:", authData, "isLoading:", isLoading);
  }, [authData, isLoading]);

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};
