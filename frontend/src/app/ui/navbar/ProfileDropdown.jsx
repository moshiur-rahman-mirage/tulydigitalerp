"use client";
import React, { useState } from "react";
import {
  Avatar,
  Menu,
  MenuItem,
  ListItemIcon,
  Typography,
  Divider,
  Button,
  TextField,
  Box,
  Modal,
  IconButton,
} from "@mui/material";
import Logout from "@mui/icons-material/Logout";
import LockResetIcon from "@mui/icons-material/LockReset";
import { useAuth } from "@/app/utils/authProvider";
import { useRouter } from "next/router";

const ProfileDropdown = () => {
  const [anchorEl, setAnchorEl] = useState(null);
  const [openModal, setOpenModal] = useState(false);
  const open = Boolean(anchorEl);
  const { logout } = useAuth();
 

  const handleMenuClick = (event) => {
    setAnchorEl(event.currentTarget);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
  };

  const handleOpenModal = () => {
    setOpenModal(true);
    handleMenuClose();
  };

  const handleCloseModal = () => {
    setOpenModal(false);
  };

  const handleLogout = () => {
    if (window.confirm("Are you sure you want to logout?")) {
      logout();
      handleMenuClose();
    }
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    console.log("Password reset submitted.");
    // Add your password reset logic here
    handleCloseModal();
  };

  return (
    <Box>
      <IconButton onClick={handleMenuClick} sx={{ p: 0 }}>
        <Avatar
          sx={{
            cursor: "pointer",
            width: 40,
            height: 40,
            bgcolor: "primary.main",
            fontSize: 14,
          }}
        >
          MR
        </Avatar>
      </IconButton>
      <Menu
        anchorEl={anchorEl}
        open={open}
        onClose={handleMenuClose}
        PaperProps={{
          elevation: 8,
          sx: {
            mt: 1.5,
            "& .MuiAvatar-root": {
              width: 32,
              height: 32,
              ml: -0.5,
              mr: 1,
            },
          },
        }}
        transformOrigin={{ horizontal: "right", vertical: "top" }}
        anchorOrigin={{ horizontal: "right", vertical: "bottom" }}
      >
        <Typography
          variant="body1"
          fontWeight="bold"
          sx={{ px: 2, pt: 1 }}
        >
          Moshiur Rahman
        </Typography>
        <Divider />
        <MenuItem onClick={handleOpenModal}>
          <ListItemIcon>
            <LockResetIcon fontSize="small" />
          </ListItemIcon>
          Change Password
        </MenuItem>
        <MenuItem onClick={handleLogout}>
          <ListItemIcon>
            <Logout fontSize="small" />
          </ListItemIcon>
          Logout
        </MenuItem>
      </Menu>
      <Modal
        open={openModal}
        onClose={handleCloseModal}
        aria-labelledby="reset-password-modal"
        aria-describedby="reset-password-description"
      >
        <Box
          component="form"
          onSubmit={handleSubmit}
          sx={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            width: 400,
            bgcolor: "background.paper",
            boxShadow: 24,
            p: 4,
            borderRadius: 2,
          }}
        >
          <Typography
            id="reset-password-modal"
            variant="h6"
            component="h2"
            mb={2}
          >
            Reset Password
          </Typography>
          <TextField
            label="Previous Password"
            type="password"
            fullWidth
            required
            margin="normal"
          />
          <TextField
            label="New Password"
            type="password"
            fullWidth
            required
            margin="normal"
          />
          <TextField
            label="Confirm Password"
            type="password"
            fullWidth
            required
            margin="normal"
          />
          <Button
            type="submit"
            variant="contained"
            color="primary"
            sx={{ mt: 2, width: "100%" }}
          >
            Submit
          </Button>
        </Box>
      </Modal>
    </Box>
  );
};

export default ProfileDropdown;
