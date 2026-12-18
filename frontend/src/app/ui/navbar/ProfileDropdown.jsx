"use client";

import React, { useEffect, useState, useRef } from "react";
import {
  Avatar,
  Box,
  Button,
  Divider,
  Grid,
  IconButton,
  Menu,
  MenuItem,
  Modal,
  TextField,
  Typography,
  ListItemIcon,
} from "@mui/material";
import LogoutIcon from "@mui/icons-material/Logout";
import LockResetIcon from "@mui/icons-material/LockReset";
import { PersonPinCircleOutlined, CloudUpload } from "@mui/icons-material";
import Swal from "sweetalert2";
import axiosInstance from "@/app/utils/axiosInstance"; // Adjust path as needed
import { useAuth } from "@/app/utils/authProvider"; // Adjust path as needed

const ProfileDropdown = () => {
  const { authData, logout } = useAuth();
  const { zemail, xstaff, xname } = authData;

  // State for menu and modals
  const [anchorEl, setAnchorEl] = useState(null);
  const [openPasswordModal, setOpenPasswordModal] = useState(false);
  const [openProfileModal, setOpenProfileModal] = useState(false);

  // Profile image handling: existing image URL & new selected file
  const [imageSrc, setImageSrc] = useState(null);
  const [profileImage, setProfileImage] = useState(null);

  // Ref for file input
  const fileInputRef = useRef(null);

  // Password reset form state
  const [formData, setFormData] = useState({
    zemail,
    xpasswordold: "",
    xpasswordnew: "",
    xpasswordconfirm: "",
  });

  // Profile update form state
  const [profileFormData, setProfileFormData] = useState({
    xname: "",
    xdeptname: "",
    xdesignation: "",
    xmobile: "",
    xhomephone: "",
    xnid: "",
    xmadd: "",
    xpadd: "",
  });

  // Fetch profile data and image URL from the backend
  const fetchProfileData = async () => {
    if (!xstaff) return;
    try {
      const response = await axiosInstance.get(
        `/api/employee/${xstaff}`
      );

      const { employee, imageUrl } = response.data;
      setProfileFormData(employee);
      if (imageUrl) {
        setImageSrc(imageUrl);
      }
    } catch (error) {
      console.error("Failed to fetch profile data:", error);
      Swal.fire({
        title: "Error!",
        text: "Failed to fetch profile data",
        icon: "error",
        confirmButtonText: "OK",
      });
    }
  };

  // Fetch profile data when the component mounts or when xstaff changes
  useEffect(() => {
    fetchProfileData();
  }, [xstaff]);

  // Handlers for opening/closing menus and modals
  const handleMenuClick = (event) => setAnchorEl(event.currentTarget);
  const handleMenuClose = () => setAnchorEl(null);

  const handleOpenPasswordModal = () => {
    setOpenPasswordModal(true);
    handleMenuClose();
  };
  const handleClosePasswordModal = () => setOpenPasswordModal(false);

  const handleOpenProfileModal = async () => {
    await fetchProfileData();
    setOpenProfileModal(true);
    handleMenuClose();
  };
  const handleCloseProfileModal = () => setOpenProfileModal(false);

  // Handle logout
  const handleLogout = () => {
    if (window.confirm("Are you sure you want to logout?")) {
      logout();
      handleMenuClose();
    }
  };

  // Handle file selection for a new profile image
  const handleProfileImageChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      setProfileImage(file);
    }
  };

  // Handle clicking the avatar to trigger file input
  const handleAvatarClick = () => {
    fileInputRef.current.click();
  };

  // Handle changes in the profile update form
  const handleProfileChange = (e) => {
    const { name, value } = e.target;
    setProfileFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Submit handler for updating the profile
  const handleProfileSubmit = async (e) => {
    e.preventDefault();
    try {
      const formDataToSend = new FormData();
      formDataToSend.append("staff", xstaff);
      for (const key in profileFormData) {
        if (key === "zid") continue; // the server takes the business from the session
        formDataToSend.append(key, profileFormData[key]);
      }
      if (profileImage) {
        formDataToSend.append("profileImage", profileImage);
      }
      await axiosInstance.patch(
        "/api/employee/update-profile",
        formDataToSend,
        { headers: { Accept: "application/json" } }
      );
      Swal.fire({
        title: "Success!",
        text: "Profile updated successfully!",
        icon: "success",
        confirmButtonText: "OK",
      });
      handleCloseProfileModal();
      fetchProfileData(); // refresh data after update
    } catch (error) {
      console.error("Profile update error:", error);
      Swal.fire({
        title: "Error!",
        text: error.response?.data?.message || "Failed to update profile",
        icon: "error",
        confirmButtonText: "OK",
      });
    }
  };

  // Handle changes in the password reset form
  const handlePasswordChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Submit handler for password reset
  const handlePasswordSubmit = async (e) => {
    e.preventDefault();
    if (formData.xpasswordnew !== formData.xpasswordconfirm) {
      Swal.fire({
        title: "Error",
        text: "New password and confirmation do not match.",
        icon: "error",
        confirmButtonText: "OK",
      });
      return;
    }
    try {
      await axiosInstance.patch("/api/users/change-password", formData, {
        headers: { "Content-Type": "application/json" },
      });
      Swal.fire({
        title: "Success",
        text: "Password changed successfully.",
        icon: "success",
        confirmButtonText: "OK",
      });
      setFormData((prev) => ({
        ...prev,
        xpasswordold: "",
        xpasswordnew: "",
        xpasswordconfirm: "",
      }));
      handleClosePasswordModal();
    } catch (error) {
      console.error("Error during password change:", error);
      Swal.fire({
        title: "Error",
        text:
          error.response?.data?.message || error.message || "An error occurred",
        icon: "error",
        confirmButtonText: "OK",
      });
    }
  };

  return (
    <Box>
      {/* Dropdown Menu Trigger */}
      <IconButton onClick={handleMenuClick} sx={{ p: 0 }}>
        {imageSrc ? (
          <Avatar
            src={imageSrc}
            alt="Profile"
            sx={{ width: 40, height: 40, bgcolor: "white" }}
          />
        ) : (
          <Avatar sx={{ width: 40, height: 40, bgcolor: "gray" }}>B</Avatar>
        )}
      </IconButton>

      {/* Hidden file input */}
      <input
        type="file"
        ref={fileInputRef}
        hidden
        accept="image/*"
        onChange={handleProfileImageChange}
      />

      {/* Dropdown Menu */}
      <Menu
        anchorEl={anchorEl}
        open={Boolean(anchorEl)}
        onClose={handleMenuClose}
        PaperProps={{
          elevation: 8,
          sx: {
            mt: 1.5,
            "& .MuiAvatar-root": { width: 32, height: 32, ml: -0.5, mr: 1 },
          },
        }}
        transformOrigin={{ horizontal: "right", vertical: "top" }}
        anchorOrigin={{ horizontal: "right", vertical: "bottom" }}
      >
        <Typography variant="body1" fontWeight="bold" sx={{ px: 2, pt: 1 }}>
          {xname}
        </Typography>
        <Divider />
        <MenuItem onClick={handleOpenProfileModal}>
          <ListItemIcon>
            <LogoutIcon fontSize="small" />
          </ListItemIcon>
          Update Profile
        </MenuItem>
        <MenuItem onClick={handleOpenPasswordModal}>
          <ListItemIcon>
            <LockResetIcon fontSize="small" />
          </ListItemIcon>
          Change Password
        </MenuItem>
        <MenuItem onClick={handleLogout}>
          <ListItemIcon>
            <LogoutIcon fontSize="small" />
          </ListItemIcon>
          Logout
        </MenuItem>
      </Menu>

      {/* Password Reset Modal */}
      <Modal
        open={openPasswordModal}
        onClose={handleClosePasswordModal}
        aria-labelledby="reset-password-modal"
        aria-describedby="reset-password-description"
      >
        <Box
          component="form"
          onSubmit={handlePasswordSubmit}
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
            name="xpasswordold"
            value={formData.xpasswordold}
            onChange={handlePasswordChange}
            fullWidth
            required
            margin="normal"
          />
          <TextField
            label="New Password"
            type="password"
            name="xpasswordnew"
            value={formData.xpasswordnew}
            onChange={handlePasswordChange}
            fullWidth
            required
            margin="normal"
          />
          <TextField
            label="Confirm Password"
            type="password"
            name="xpasswordconfirm"
            value={formData.xpasswordconfirm}
            onChange={handlePasswordChange}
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

      {/* Profile Update Modal */}
      <Modal
        open={openProfileModal}
        onClose={handleCloseProfileModal}
        aria-labelledby="update-profile-modal"
      >
        <Box
          component="form"
          onSubmit={handleProfileSubmit}
          sx={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            width: { xs: "90%", sm: 600 },
            bgcolor: "background.paper",
            boxShadow: 24,
            p: 4,
            borderRadius: 2,
            maxHeight: "90vh",
            overflowY: "auto",
          }}
        >
          <Typography variant="h6" component="h2" mb={2} align="center">
            {xname}
          </Typography>
          <Grid container spacing={3}>
            {/* Profile Image Upload */}
            <Grid
              item
              xs={12}
              sx={{ display: "flex", justifyContent: "center" }}
            >
              <Box
                sx={{
                  display: "flex",
                  flexDirection: "column",
                  alignItems: "center",
                  gap: 2,
                }}
              >
                <Box sx={{ position: "relative" }}>
                  <Avatar
                    src={
                      profileImage
                        ? URL.createObjectURL(profileImage)
                        : imageSrc || ""
                    }
                    sx={{ width: 100, height: 100, cursor: "pointer" }}
                    onClick={handleAvatarClick}
                  >
                    {!(profileImage || imageSrc) && (
                      <PersonPinCircleOutlined fontSize="large" />
                    )}
                  </Avatar>
                  <Box
                    sx={{
                      position: "absolute",
                      bottom: 0,
                      right: 0,
                      backgroundColor: "rgba(0, 0, 0, 0.5)",
                      borderRadius: "50%",
                      padding: "4px",
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "center",
                    }}
                  >
                    <CloudUpload sx={{ color: "white", fontSize: "16px" }} />
                  </Box>
                </Box>

                <Box sx={{ mt: 1, textAlign: "center" }}>
                  <Typography variant="body1">
                    Department: {profileFormData.xdeptname}
                  </Typography>
                  <Typography variant="body1" sx={{ mt: 0.5 }}>
                    Designation: {profileFormData.xdesignation}
                  </Typography>
                </Box>
              </Box>
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                label="Mobile Number"
                name="xmobile"
                size="small"
                value={profileFormData.xmobile || ""}
                onChange={handleProfileChange}
                fullWidth
                required
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                label="Home Phone"
                name="xhomephone"
                size="small"
                value={profileFormData.xhomephone || ""}
                onChange={handleProfileChange}
                fullWidth
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                label="Mailing Address"
                name="xmadd"
                value={profileFormData.xmadd || ""}
                onChange={handleProfileChange}
                size="small"
                fullWidth
                multiline
                // rows={2}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                label="Permanent Address"
                name="xpadd"
                value={profileFormData.xpadd || ""}
                onChange={handleProfileChange}
                fullWidth
                size="small"
                multiline
                // rows={1}
              />
            </Grid>

            <Grid item xs={12}>
              <Button
                type="submit"
                variant="contained"
                color="primary"
                fullWidth
                size="large"
              >
                Update Profile
              </Button>
            </Grid>
          </Grid>
        </Box>
      </Modal>
    </Box>
  );
};

export default ProfileDropdown;
