"use client";

import React, { createContext, useContext, useEffect, useState } from "react";
import axiosInstance from "./axiosInstance";

export const AuthContext = createContext(null);

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
    const [authData, setAuthData] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [isInitialized, setIsInitialized] = useState(false);

    // Initialize authData from localStorage on mount
    useEffect(() => {
        if (isInitialized) return;

        const initializeAuthData = () => {
            console.log("Initializing auth data...");
            const token = localStorage.getItem("token");
            const zid = localStorage.getItem("zid");
            const xwh = localStorage.getItem("xwh");
            const xname = localStorage.getItem("xname");
            const xroles = localStorage.getItem("xroles");
            const zorg = localStorage.getItem("zorg");

            if (token && zid) {
                setAuthData({ token, zid, xwh, xname, xroles, zorg });
            } else {
                setAuthData({
                    token: null,
                    zid: null,
                    xwh: null,
                    xname: null,
                    xroles: null,
                    zorg: null,
                });
            }

            setIsInitialized(true);
            setIsLoading(false);
        };

        initializeAuthData();
    }, [isInitialized]);

    const login = (data) => {
        console.log("Login function called with data:", data);
        const { token, zid, xwh, xname, xroles, zorg } = data;

        // Save data to localStorage
        localStorage.setItem("token", token);
        localStorage.setItem("zid", zid);
        localStorage.setItem("xwh", xwh);
        localStorage.setItem("xname", xname);
        localStorage.setItem("xroles", xroles);
        localStorage.setItem("zorg", zorg);

        // Update state
        setAuthData({ token, zid, xwh, xname, xroles, zorg });
        console.log("Auth data after login:", { token, zid, xwh, xname, xroles, zorg });
    };

    const logout = () => {
        console.log("Logout function called");
        setAuthData({
            token: null,
            zid: null,
            xwh: null,
            xname: null,
            xroles: null,
            zorg: null,
        });

        localStorage.clear();
        window.location.href = "/";
    };

    useEffect(() => {
        const validateUser = async () => {
            if (!authData?.token) return;

            try {
                await axiosInstance.get("/auth/validate", {
                    headers: { Authorization: `Bearer ${authData.token}` },
                });
            } catch (error) {
                console.error("Session expired. Logging out...");
                logout();
            }
        };

        validateUser();
    }, [authData?.token]);

    useEffect(() => {
        console.log("Auth data state updated:", authData);
    }, [authData]);

    if (isLoading) {
        return <div>Loading...</div>;
    }

    return (
        <AuthContext.Provider value={{ authData, logout, login }}>
            {children}
        </AuthContext.Provider>
    );
};
