"use client";

import React, { createContext, useContext, useEffect, useState } from "react";
import axiosInstance from "./axiosInstance";

export const AuthContext = createContext(null);

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
    const [zid, setZid] = useState(() => {
        const storedZid = localStorage.getItem('zid');
        return storedZid ? parseInt(storedZid) : null;
    });
    const [authData, setAuthData] = useState({
        token: null,
        zid: null,
        xwh: null,
        xname: null,
        xroles: null,
        zorg: null,
    });

    const [isLoading, setIsLoading] = useState(true);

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

    useEffect(() => {
        const storedToken = localStorage.getItem("token");
        const storedZid = localStorage.getItem("zid");
        const storedXwh = localStorage.getItem("xwh");
        const storedXname = localStorage.getItem("xname");
        const storedXroles = localStorage.getItem("xroles");
        const storedZorg = localStorage.getItem("zorg");
        setZid(storedZid)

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

        setIsLoading(false);
    }, []);



    const login = (data) => {
        setAuthData({
            token: data.token,
            zid: data.zid,
            xwh: data.xwh,
            xname: data.xname,
            xroles: data.xroles,
            zorg: data.zorg,
        });
        setZid(data.zid)
    };

    const logout = () => {
        localStorage.clear();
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
            try {
                await axiosInstance.get("/auth/validate", {
                    headers: { Authorization: `Bearer ${authData.token}` },
                });
            } catch (error) {
                console.error("Session expired. Logging out...");
                logout();
            }
        };

        if (authData.token) {
            validateUser();
        }
    }, [authData.token]);

    return (
        <AuthContext.Provider value={{ authData, zid, login, logout }}>
            {isLoading ? <div>Loading...</div> : children}
        </AuthContext.Provider>
    );
};
