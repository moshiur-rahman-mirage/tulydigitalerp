"use client";
import React, { useState, useEffect } from "react";
import AppBar from "@mui/material/AppBar";
import Toolbar from "@mui/material/Toolbar";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import Avatar from "@mui/material/Avatar";
import ProfileDropdown from "@/app/ui/navbar/ProfileDropdown";
import { useAuth } from "@/app/utils/authProvider";
import axiosInstance from "@/app/utils/axiosInstance";

const Navbar = () => {
  const { authData } = useAuth();
  const zid = authData.zid;
  const [imageSrc, setImageSrc] = useState(null);
  const [logoBase64,setLogoBase64]=useState(null);
  useEffect(() => {
    const fetchImage = async () => {
      if (!zid) return; // Prevent API call if zid is missing

      try {
        const response = await axiosInstance.get(`/api/business/${zid}`);
        const imageUrl = response.data.imageUrl; // Assuming the API returns an image URL

        if (imageUrl) {
          setImageSrc(response.data.imageUrl);
        }
      } catch (error) {
        console.error("Failed to load image:", error);
      }
    };

    fetchImage();
  }, [zid]);

  const convertLogoToBase64 = async (url) => {
    const response = await fetch(url);
    const blob = await response.blob();
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onloadend = () => resolve(reader.result);
      reader.onerror = reject;
      reader.readAsDataURL(blob);
    });
  };


useEffect(() => {
  convertLogoToBase64(imageSrc).then((base64) => setLogoBase64(base64));
}, [imageSrc]);

  return (
    <AppBar position="static" sx={{ bgcolor: "#4d4896", padding: "5px 15px" }}>
      <Toolbar>
        {/* Business Logo */}
        <Box sx={{ display: "flex", alignItems: "center", gap: 1 }}>
          {imageSrc ? (
            <Avatar
              src={imageSrc}
              alt="Business Logo"
              sx={{ width: 40, height: 40, bgcolor: "white" }}
            />
          ) : (
            <Avatar sx={{ width: 40, height: 40, bgcolor: "gray" }}>B</Avatar>
          )}
          {/* Business Name */}
          <Typography variant="h6" component="div">
            {authData.zorg}
          </Typography>
        </Box>

        {/* Right Side (Profile Dropdown) */}
        <Box sx={{ marginLeft: "auto" }}>
          <ProfileDropdown />
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Navbar;
