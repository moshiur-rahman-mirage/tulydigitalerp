"use client";
import React from "react";
import AppBar from "@mui/material/AppBar";
import Toolbar from "@mui/material/Toolbar";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import Avatar from "@mui/material/Avatar";
import ProfileDropdown from "@/app/ui/navbar/ProfileDropdown";
import { useAuth } from "@/app/utils/authProvider";
import { FiBell } from "react-icons/fi";

const Navbar = () => {
  const { authData } = useAuth();
  const { imageSrc, zorg } = authData;


  return (
    <AppBar position="static" elevation={0} sx={{ bgcolor: "#ffffff", padding: "0 20px", borderBottom: "1px solid #dfe9e3", color: "#173b36" }}>
      <Toolbar sx={{ minHeight: "64px !important", px: "0 !important" }}>
        {/* Business Logo */}
        <Box sx={{ display: "flex", alignItems: "center", gap: 1.25 }}>
          {imageSrc ? (
            <Avatar
              src={imageSrc}
              alt="Business Logo"
              sx={{ width: 32, height: 32, bgcolor: "#e8f3ee", border: "1px solid #cfe3d8" }}
            />
          ) : (
            <Box sx={{ width: 30, height: 30, borderRadius: "6px", bgcolor: "#0E7C6B", color: "#fff", display: "grid", placeItems: "center", fontWeight: 700, fontSize: 14 }}>T</Box>
          )}
          {/* Business Name */}
          <Box>
            <Typography component="div" sx={{ color: "#173b36", fontSize: 15, fontWeight: 600, lineHeight: 1.1 }}>
              {zorg || "TulyDigital ERP"}
            </Typography>
            <Typography component="div" sx={{ color: "#71857f", fontSize: 11, mt: 0.25 }}>
              Operations workspace
            </Typography>
          </Box>
        </Box>

        {/* Right Side (Profile Dropdown) */}
        <Box sx={{ marginLeft: "auto", display: "flex", alignItems: "center", gap: 1 }}>
          <Box component="button" type="button" aria-label="Notifications" sx={{ display: { xs: "none", sm: "grid" }, placeItems: "center", width: 34, height: 34, border: 0, borderRadius: "8px", bgcolor: "transparent", color: "#547069", cursor: "pointer", "&:hover": { bgcolor: "#e8f3ee", color: "#238a78" } }}>
            <FiBell size={17} />
          </Box>
          <ProfileDropdown />
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Navbar;
