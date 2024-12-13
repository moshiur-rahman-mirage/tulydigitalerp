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

    // Fetch data from localStorage on initial load
    useEffect(() => {
        const storedToken = localStorage.getItem("token");
        const storedZid = localStorage.getItem("zid");
        const storedXwh = localStorage.getItem("xwh");
        const storedXname = localStorage.getItem("xname");
        const storedXroles = localStorage.getItem("xroles");
        const storedZorg = localStorage.getItem("zorg");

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
    }, []);

    const login = (data) => {
       console.log(data)
        setAuthData({
            token: data.token,
            zid: data.zid,
            xwh: data.xwh,
            xname: data.xname,
            xroles: data.xroles,
            zorg: data.zorg,
        });

        // Store in localStorage for persistence across sessions
        localStorage.setItem("token", data.token);
        localStorage.setItem("zid", data.zid);
        localStorage.setItem("xwh", data.xwh);
        localStorage.setItem("xname", data.xname);
        localStorage.setItem("xroles", JSON.stringify(data.xroles));
        localStorage.setItem("zorg", data.zorg);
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

        // Remove from localStorage to clear the session
        localStorage.removeItem("token");
        localStorage.removeItem("zid");
        localStorage.removeItem("xwh");
        localStorage.removeItem("xname");
        localStorage.removeItem("xroles");
        localStorage.removeItem("zorg");
    };

    return (
        <AuthContext.Provider value={{ authData, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};
