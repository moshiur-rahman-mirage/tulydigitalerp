"use client";

import React, { createContext, useContext, useEffect, useState, useMemo } from "react";
import axiosInstance from "./axiosInstance";

export const AuthContext = createContext(null);

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  // Initialize authData with default values
  const [authData, setAuthData] = useState({
    token: null,
    zid: null,
    xwh: null,
    xstaff:null,
    xname: null,
    xroles: null,
    zorg: null,
    zemail: null,
  });
  const [isLoading, setIsLoading] = useState(true);

  // Initialize authData from localStorage on mount
  useEffect(() => {
    const token = localStorage.getItem("token");
    const zid = localStorage.getItem("zid");
    const xwh = localStorage.getItem("xwh");
    const xname = localStorage.getItem("xname");
    const xstaff = localStorage.getItem("xstaff");
    const xroles = localStorage.getItem("xroles");
    const zorg = localStorage.getItem("zorg");
    const zemail = localStorage.getItem("zemail");

    if (token && zid) {
      setAuthData({ token, zid,xstaff, xwh, xname, xroles, zorg, zemail });
    }
    setIsLoading(false);
  }, []);

  const login = (data) => {
    const { token, zid, xwh,xstaff, xname, xroles, zorg, zemail } = data;

    // Save data to localStorage
    localStorage.setItem("token", token);
    localStorage.setItem("zid", zid);
    localStorage.setItem("xwh", xwh);
    localStorage.setItem("xname", xname);
    localStorage.setItem("xstaff", xstaff);
    localStorage.setItem("xroles", xroles);
    localStorage.setItem("zorg", zorg);
    localStorage.setItem("zemail", zemail);

    // Update state
    setAuthData({ token, zid, xwh,xstaff, xname, xroles, zorg, zemail });
  };

  const logout = () => {
    // Clear authentication data
    setAuthData({
      token: null,
      zid: null,
      xwh: null,
      xname: null,
      xstaff:null,
      xroles: null,
      zorg: null,
      zemail: null,
    });
    localStorage.clear();
    window.location.href = "/";
  };

  // Validate user token whenever it changes
  useEffect(() => {
    if (!authData?.token) return;

    const validateUser = async () => {
      try {
        await axiosInstance.get("/api/auth/validate", {
          headers: { Authorization: `Bearer ${authData.token}` },
        });
      } catch (error) {
        console.error("Session expired. Logging out...");
        logout();
      }
    };

    validateUser();
  }, [authData?.token]);

  // Memoize the context value to avoid unnecessary re-renders
  const contextValue = useMemo(() => ({ authData, login, logout }), [authData]);

  if (isLoading) {
    return <div>Loading...</div>;
  }

  return (
    <AuthContext.Provider value={contextValue}>
      {children}
    </AuthContext.Provider>
  );
};
