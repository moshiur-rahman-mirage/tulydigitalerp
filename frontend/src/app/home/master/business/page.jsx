"use client";
import React, { useEffect, useState } from "react";
import {
  Box,
  Button,
  TextField,
  Typography,
  Grid,
  Snackbar,
  Alert,
} from "@mui/material";

import axiosInstance from "@/app/utils/axiosInstance";
import Swal from "sweetalert2";
import { useAuth } from "@/app/utils/authProvider";

export default function Business() {
  const { authData } = useAuth();
  const id = authData.zid;
  const [showZid, setShowZid] = useState(false);
  const [errors, setErrors] = useState({});
  const [logoFile, setLogoFile] = useState(null);
  const [alertInfo, setAlertInfo] = useState({
    open: false,
    severity: "success",
    message: "",
  });

const initialFormState = {
  zauserid: "",
  ztime: "",
  xbin: "",
  xtin: "",
  xname: "",
  xmadd: "",
  xcontactphone:""
};


const [formData, setFormData] = useState(() => ({
  ...initialFormState,
  zid: localStorage.getItem("zid") || ""
}));

  const handleLogoChange = (e) => {
    const file = e.target.files[0];

    setLogoFile(file);
  };

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await axiosInstance.get(`/api/business/${id}`);
        const data = response.data;

        setFormData({
          zauserid: data.zauserid || "",
          ztime: data.ztime || "",
          xbin: data.xbin || "",
          xtin: data.xtin || "",
          xname: data.xname || "",
          xmadd: data.xmadd || "",
          xcontactphone:data.xcontactphone || ""
        });
      } catch (error) {
        console.error("Error fetching data:", error);
      }
    };

    fetchData();
  }, []);

  const handleInputChange = (e, field) => {
    setFormData((prevData) => ({
      ...prevData,
      [field]: e.target.value,
    }));
  };

  const handleClearForm = async () => {
    const { isConfirmed } = await Swal.fire({
      title: "Confirm Clear",
      text: "Are you sure you want to clear the form?",
      icon: "warning",
      showCancelButton: true,
    });

    if (isConfirmed) {
      setFormData(initialFormState);
      setLogoFile(null);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const formDataToSend = new FormData();
    formDataToSend.append("xname", formData.xname);
    formDataToSend.append("xmadd", formData.xmadd);
    formDataToSend.append("xbin", formData.xbin);
    formDataToSend.append("xtin", formData.xtin);
    formDataToSend.append("xcontactphone", formData.xcontactphone);
    if (logoFile) {
      formDataToSend.append("logo", logoFile);
    }

    try {
      const response = await axiosInstance.patch(
        `/api/business/${localStorage.getItem("zid")}`,
        formDataToSend,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );

      Swal.fire({
        icon: "success",
        title: "Success!",
        text: "Business profile updated successfully!",
      });
      setLogoFile(null);
      setErrors({});
    } catch (error) {
      Swal.fire({
        icon: "error",
        title: "Error!",
        text: error.response?.data?.message || "Failed to update profile",
      });
    }
  };

  return (
    <Box
      sx={{
        position: "absolute",
        top: "50%",
        left: "50%",
        transform: "translate(-50%, -50%)",
        width: 800,
        bgcolor: "background.paper",
        boxShadow: 24,
        maxHeight: "90vh",
        p: 4,
        borderRadius: 2,
        overflowY: "auto",
      }}
    >
      <form onSubmit={handleSubmit} className="bg-[#FCFCFC]" autoComplete="off">
        <Typography variant="h6" mb={2}>
          Business Profile
        </Typography>
        <Grid container spacing={2} mb={4}>
          {/* Existing form fields remain the same */}
          {/* ... (keep all existing TextField components) */}

          {/* File input section remains the same */}

          {showZid && ( // Conditionally render the TextField
            <Grid item xs={6}>
              <TextField
                label="ID"
                name="zid"
                value={formData.zid}
                fullWidth
                size="small"
                readOnly
                onChange={(e) => handleInputChange(e, "zid")}
                error={Boolean(errors.zid)}
                helperText={errors.zid}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
          )}

          <Grid item xs={6}>
            <TextField
              label="Name"
              name="xname"
              value={formData.xname}
              fullWidth
              size="small"
              onChange={(e) => handleInputChange(e, "xname")}
              InputProps={{
              readOnly: true,      
          }}
            />
          </Grid>

          <Grid item xs={6}>
            <TextField
              label="Address"
              name="xmadd"
              value={formData.xmadd}
              fullWidth
              multiline
              size="small"
              onChange={(e) => handleInputChange(e, "xmadd")}
            />
          </Grid>

          <Grid item xs={6}>
            <TextField
              label="Phone"
              name="xcontactphone"
              value={formData.xcontactphone}
              fullWidth
              multiline
              size="small"
              onChange={(e) => handleInputChange(e, "xcontactphone")}
            />
          </Grid>

          <Grid item xs={6}>
            <Box
              sx={{
                display: "flex",
                border: "1px solid",
                borderColor: "rgba(0, 0, 0, 0.23)",
                borderRadius: "4px",
                height: "37px",
                boxSizing: "border-box",
                "&:hover": {
                  borderColor: "text.primary",
                },
                "&:focus-within": {
                  borderColor: "primary.main",
                },
              }}
            >
              <input
                type="file"
                accept=".png,.jpeg,.jpg"
                onChange={handleLogoChange}
                style={{ display: "none" }}
                id="logo-upload"
              />

              <label htmlFor="logo-upload" style={{ flex: 1 }}>
                <Button
                  variant="outlined"
                  component="span"
                  fullWidth
                  sx={{
                    border: "0px",
                    height: "100%",
                    minWidth: 120,
                    borderRight: "1px solid",
                    borderColor: "divider",
                    borderRadius: "4px 0 0 4px",
                    textTransform: "none",
                    color: "text.secondary",

                    fontSize: "0.875rem",
                    backgroundColor: "background.paper",
                    "&:hover": {
                      backgroundColor: "action.hover",
                    },
                  }}
                >
                  Choose File
                </Button>
              </label>

              <Snackbar
                open={alertInfo.open}
                autoHideDuration={6000}
                onClose={() =>
                  setAlertInfo((prev) => ({ ...prev, open: false }))
                }
              >
                <Alert severity={alertInfo.severity}>{alertInfo.message}</Alert>
              </Snackbar>

              <Box
                sx={{
                  flex: 4,
                  padding: "8px 12px",
                  height: "100%",

                  display: "flex",
                  alignItems: "center",
                  backgroundColor: "background.paper",
                  borderRadius: "0 4px 4px 0",
                  fontSize: "0.875rem",
                }}
              >
                <Typography
                  variant="body2"
                  sx={{
                    color: "text.secondary",
                    overflow: "hidden",
                    textOverflow: "ellipsis",
                    whiteSpace: "nowrap",
                    fontSize: "0.875rem",
                  }}
                >
                  {logoFile ? logoFile.name : "No file selected"}
                </Typography>
              </Box>
            </Box>
          </Grid>

          <Grid item xs={6}>
            <TextField
              label="BIN"
              name="xbin"
              value={formData.xbin}
              fullWidth
              size="small"
              onChange={(e) => handleInputChange(e, "xbin")}
            />
          </Grid>

          <Grid item xs={6}>
            <TextField
              label="TIN"
              name="xtin"
              value={formData.xtin}
              fullWidth
              size="small"
              onChange={(e) => handleInputChange(e, "xtin")}
            />
          </Grid>
        </Grid>

        <Box
          sx={{
            display: "flex",
            justifyContent: "center",
            gap: "20px",
            marginTop: "4",
          }}
        >
          <Button
            onClick={handleClearForm}
            variant="contained"
            color="default"
            style={{ backgroundColor: "#90CAF9", width: "120px" }}
          >
            Clear
          </Button>
          <Button
            type="submit"
            variant="contained"
            color="primary"
            style={{ backgroundColor: "#1976D2", width: "120px" }}
          >
            Save
          </Button>
        </Box>
      </form>
    </Box>
  );
}
