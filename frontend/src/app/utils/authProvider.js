"use client";

import React, { createContext, useContext, useEffect, useState, useMemo, useCallback } from "react";
import axiosInstance from "./axiosInstance";

export const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [authData, setAuthData] = useState({
    token: null,
    zid: null,
    xwh: null,
    xstaff: null,
    xname: null,
    xroles: null,
    xmadd: null,
    zorg: null,
    xcontactphone: null,
    zemail: null,
    imageSrc: null,
  });
  const [isLoading, setIsLoading] = useState(true);

  // Initialize authData from localStorage on mount
  useEffect(() => {
    const token = localStorage.getItem("token");
    const zid = localStorage.getItem("zid");
    const xwh = localStorage.getItem("xwh");
    const xname = localStorage.getItem("xname");
    const xstaff = localStorage.getItem("xstaff");
    const xmadd = localStorage.getItem("xmadd");
    const xroles = localStorage.getItem("xroles");
    const zorg = localStorage.getItem("zorg");
    const zemail = localStorage.getItem("zemail");
    const cachedLogo = localStorage.getItem("logoBase64");
    const xcontactphone = localStorage.getItem("xcontactphone");

    setAuthData({
      token,
      zid,
      xwh,
      xname,
      xstaff,
      xmadd,
      xroles,
      zorg,
      zemail,
      xcontactphone,
      imageSrc: cachedLogo || null,
    });
    setIsLoading(false);
  }, []);

  const convertLogoToBase64 = useCallback(async (url, maxWidth = 100, maxHeight = 100) => {
    try {
      const response = await fetch(url);
      const blob = await response.blob();
      const imageBitmap = await createImageBitmap(blob);

      let { width, height } = imageBitmap;
      const aspectRatio = width / height;
      if (width > maxWidth) {
        width = maxWidth;
        height = Math.round(width / aspectRatio);
      }
      if (height > maxHeight) {
        height = maxHeight;
        width = Math.round(height * aspectRatio);
      }

      const canvas = document.createElement("canvas");
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext("2d");
      ctx.drawImage(imageBitmap, 0, 0, width, height);

      return canvas.toDataURL("image/png");
    } catch (error) {
      console.error("Error converting logo:", error);
      return null;
    }
  }, []);

  const fetchAndConvertLogo = useCallback(async (zid) => {
    try {
      const response = await axiosInstance.get(`/api/business/${zid}`);
      const address = response.data.xmadd;
      const xcontactphone = response.data.xcontactphone;
      localStorage.setItem("xmadd", address);
      localStorage.setItem("xcontactphone", xcontactphone);

      if (response.data.imageUrl) {
        const base64Logo = await convertLogoToBase64(response.data.imageUrl, 100, 100);
        localStorage.setItem("logoBase64", base64Logo);
        setAuthData(prev => ({
          ...prev,
          imageSrc: base64Logo,
          xmadd: address,
          xcontactphone
        }));
      }
    } catch (error) {
      console.error("Failed to load logo:", error);
    }
  }, [convertLogoToBase64]);

  useEffect(() => {
    if (authData.zid && !authData.imageSrc) {
      fetchAndConvertLogo(authData.zid);
    }
  }, [authData.zid, authData.imageSrc, fetchAndConvertLogo]);

  const login = useCallback((data) => {
    const { token, zid, xwh, xstaff, xname, xroles, zorg, zemail, xmadd, xcontactphone } = data;
    localStorage.setItem("token", token);
    localStorage.setItem("zid", zid);
    localStorage.setItem("xwh", xwh);
    localStorage.setItem("xname", xname);
    localStorage.setItem("xmadd", xmadd);
    localStorage.setItem("xstaff", xstaff);
    localStorage.setItem("xroles", xroles);
    localStorage.setItem("zorg", zorg);
    localStorage.setItem("zemail", zemail);
    localStorage.setItem("xcontactphone", xcontactphone);
    setAuthData({ token, zid, xwh, xstaff, xname, xroles, zorg, zemail, xmadd, xcontactphone });
  }, []);

  const logout = useCallback(() => {
    localStorage.clear();
    setAuthData({
      token: null,
      zid: null,
      xwh: null,
      xstaff: null,
      xname: null,
      xroles: null,
      zorg: null,
      zemail: null,
      xmadd: null,
      xcontactphone: null,
      imageSrc: null
    });
    window.location.href = "/";
  }, []);

  // Validate token periodically
  useEffect(() => {
    const validateToken = async () => {
      if (!authData.token) return;
      try {
        await axiosInstance.get("/api/auth/validate", {
          headers: { Authorization: `Bearer ${authData.token}` },
        });
      } catch (error) {
        if (error.response?.status === 401) {
          logout();
        } else {
          console.error("Token validation request failed:", error);
        }
      }
    };
    validateToken();
    const interval = setInterval(validateToken, 5 * 60 * 1000);
    return () => clearInterval(interval);
  }, [authData.token, logout]);

  const contextValue = useMemo(() => ({ authData, login, logout, isLoading }), [authData, login, logout, isLoading]);

  if (isLoading) return <div>Loading on provider...</div>;

  return <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>;
};
