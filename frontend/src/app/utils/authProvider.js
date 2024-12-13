"use client";

import React, { createContext, useContext, useEffect, useState } from "react";

export const AuthContext = createContext(null);

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
    const [authData, setAuthData] = useState({
        token: null,
        zid: null,
        xwh: null,
        xname: null,
        xroles: null,
        zorg: null,
    });

    const [isLoading, setIsLoading] = useState(true);

    // Fetch data from localStorage on initial load
    useEffect(() => {
        const storedToken = localStorage.getItem("token");
        const storedZid = localStorage.getItem("zid");
        const storedXwh = localStorage.getItem("xwh");
        const storedXname = localStorage.getItem("xname");
        let storedXroles = localStorage.getItem("xroles");
        const storedZorg = localStorage.getItem("zorg");

        // Parse `xroles` if it exists


        if (storedToken && storedZid && storedXwh && storedXname && storedXroles && storedZorg) {
            setAuthData({
                token: storedToken,
                zid: storedZid,
                xwh: storedXwh,
                xname: storedXname,
                xroles: storedXroles,
                zorg: storedZorg,
            });
        }

        setIsLoading(false); // Mark loading as complete
    }, []);

    // Sync `authData` to localStorage whenever it changes
    useEffect(() => {
        if (authData.token) {
            localStorage.setItem("token", authData.token);
            localStorage.setItem("zid", authData.zid);
            localStorage.setItem("xwh", authData.xwh);
            localStorage.setItem("xname", authData.xname);
            localStorage.setItem("xroles", authData.xroles);
            localStorage.setItem("zorg", authData.zorg);
        }
    }, [authData]);

    const login = (data) => {
        setAuthData({
            token: data.token,
            zid: data.zid,
            xwh: data.xwh,
            xname: data.xname,
            xroles: data.xroles,
            zorg: data.zorg,
        });
    };

    const logout = () => {
        setAuthData({
            token: null,
            zid: null,
            xwh: null,
            xname: null,
            xroles: null,
            zorg: null,
        });

        localStorage.removeItem("token");
        localStorage.removeItem("zid");
        localStorage.removeItem("xwh");
        localStorage.removeItem("xname");
        localStorage.removeItem("xroles");
        localStorage.removeItem("zorg");
    };

    if (isLoading) {
        return <div>Loading...</div>; // Show a loading spinner or fallback
    }

    return (
        <AuthContext.Provider value={{ authData, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};
