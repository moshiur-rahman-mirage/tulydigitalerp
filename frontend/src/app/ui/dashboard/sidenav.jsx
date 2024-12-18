"use client";

import Link from "next/link";
import { Button, Box, IconButton } from "@mui/material";
import { PowerSettingsNew as PowerIcon } from "@mui/icons-material";
import NavLinks from "@/app/ui/dashboard/nav-links";
import { useAuth } from "@/app/utils/authProvider";
import { usePathname, redirect } from "next/navigation";
import { useEffect, useState } from "react";

export default function SideNav() {
  const { logout, authData } = useAuth();
  const pathname = usePathname();
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
  }, []);

  const handleLogout = () => {
    if (window.confirm("Are you sure you want to logout?")) {
      logout();
      redirect('/');
    }
  };

  if (!mounted) return null;

  return (
    <Box
      display="flex"
      flexDirection="column"
      height="100%"
      py={2}
       px={1}
      sx={{
        maxHeight: "100vh",
        overflowY: "auto",
        borderRight: "1px solid #FCFCFC",
        background: "#e0e0e0 ", 
        // borderRadius: "10px",
        boxShadow: "4px 0 20px rgba(0, 0, 0, 0.1)",
      }}
    >
      <Box flexGrow={1} display="flex" flexDirection="column" justifyContent="space-between">
        <NavLinks />

        {/* Sign Out Button */}
        <Box mt={2}>
          <form>
            <Button
              fullWidth
              variant="outlined"
              onClick={handleLogout}
              color="primary"
              startIcon={<PowerIcon />}
              sx={{
                justifyContent: { xs: "center", md: "start" },
                px: 3,
                py: 1.5,
                "&:hover": {
                  bgcolor: "grey.200",
                  color: "primary.main",
                },
                borderRadius: "8px", // Rounded corners
                boxShadow: "0px 4px 10px rgba(0, 0, 0, 0.1)",
                borderColor: "white", // Light border color for the button
              }}
            >
              Sign Out
            </Button>
          </form>
        </Box>
      </Box>
    </Box>
  );
}
