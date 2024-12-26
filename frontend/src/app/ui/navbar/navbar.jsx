"use client";
import React from "react";
import AppBar from "@mui/material/AppBar";
import Toolbar from "@mui/material/Toolbar";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import ProfileDropdown from "@/app/ui/navbar/ProfileDropdown";

const Navbar = () => {
  return (
    <AppBar position="static" sx={{ bgcolor: "#4d4896" }}>
      <Toolbar>
        <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
          Tuly Digital Studio
        </Typography>
        <Box>
          <ProfileDropdown />
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Navbar;
