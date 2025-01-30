"use client";
import React from "react";
import AppBar from "@mui/material/AppBar";
import Toolbar from "@mui/material/Toolbar";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import ProfileDropdown from "@/app/ui/navbar/ProfileDropdown";
import { useAuth } from "@/app/utils/authProvider";

const Navbar = () => {

  const {authData} = useAuth();
  console.log(authData)
  return (
    <AppBar position="static" sx={{ bgcolor: "#4d4896" }}>
      <Toolbar>
        <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
          {authData.zorg}
        </Typography>
        <Box>
          <ProfileDropdown />
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Navbar;
