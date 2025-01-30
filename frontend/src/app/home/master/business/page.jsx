"use client";
import React, { useEffect, useState } from "react";
import {
  Box,
  Button,
  TextField,
  Typography,
  Grid,

} from "@mui/material";


import axiosInstance from "@/app/utils/axiosInstance";
import Swal from "sweetalert2";
import { useAuth } from "@/app/utils/authProvider";

export default function Business() {

  const {authData}=useAuth();
  const id=authData.zid;
  const [errors, setErrors] = useState({});
  const [alertInfo, setAlertInfo] = useState({
    open: false,
    severity: "success", // 'success', 'error', 'warning', 'info'
    message: "",
  });


  const [formData, setFormData] = useState({
      zid: localStorage.getItem("zid"),
      zauserid: "",
      ztime: "",
      xbin: "",
      xtin: "",
      xname: "",
      xmadd: ""
    
  });



  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await axiosInstance.get(`/api/business/${id}`); // Replace with your actual API URL
        const data = response.data; 

        // Set the received data to the form state
        setFormData({
          zauserid: data.zauserid || "",
          ztime: data.ztime || "",
          xbin: data.xbin || "",
          xtin: data.xtin || "",
          xname: data.xname || "",
          xmadd: data.xmadd || ""
        });
      } catch (error) {
        console.error("Error fetching data:", error);
      }
    };

    fetchData();
  }, []);


  const handleInputChange = (e, field) => {
    const { value } = e.target;
    setFormData((prevData) => ({
      ...prevData,
        [field]: value,
    }));
  };





  const handleClearForm = () => {
    if (window.confirm("Are you sure you want to clear the form?")) {
      setFormData({
        
        // zid: localStorage.getItem("zid"),
        zauserid: "",
        ztime: "",
        xbin: "",
        xtin: "",
        xname: "",
        xmadd: ""
      });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    console.log(formData)

    try {
      const response = await axiosInstance.patch(
        `/api/business/${localStorage.getItem("zid")}`,
        formData,
        
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );


      setFormData((prevFormData) => ({
        ...prevFormData
      }));
      setAlertInfo({
        open: true,
        severity: "success",
        message: `Payment: ${response.data.message}`,
      });


      setErrors({});
    } catch (error) {

      if (error.response && error.response.data) {
        setAlertInfo({
          open: true,
          severity: "error",
          message: `Error: ${
            error.response.data.message || "An error occurred."
          }`,
        });
      } else {
        setAlertInfo({
          open: true,
          severity: "error",
          message: "Failed to submit the form. Please try again.",
        });
      }
    }
  };



  return (
  
      <Box
        sx={{
          position: "absolute",
          top: "50%",
          left: "50%",
          transform: "translate(-50%, -50%)",
          width: 900,
          bgcolor: "background.paper",
          boxShadow: 24,
          maxHeight: "90vh",
          p: 4,
          borderRadius: 2,
          overflowY: "auto",
          scrollbarGutter: "stable",
          outline: "none",
        }}
      >


        <form onSubmit={handleSubmit} className=" bg-[#FCFCFC]">
          <Typography variant="h6" mb={2}>
            Business Profile
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="ID"
                name="zid"
                value={formData.zid}
                fullWidth
                size="small"
                readOnly
                onChange={(e) =>
                  handleInputChange(e,  "zid")
                }
                error={Boolean(errors.zid)}
                helperText={errors.zid}
                InputProps={{
                  readOnly: true,
                }}
                InputLabelProps={{
                  shrink: true,
                }}
              />
            </Grid>


            <Grid item xs={6}>
              <TextField
                label="Name"
                name="xname"
                value={formData.xname}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xname")}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Address"
                name="xmadd"
                value={formData.xmadd}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xmadd")}
              />
            </Grid>


            <Grid item xs={6}>
              <TextField
                label="Logo"
                name="xlogo"
                value={formData.xlogo}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xlogo")}
              />
            </Grid>


            <Grid item xs={6}>
              <TextField
                label="BIN"
                name="xbin"
                value={formData.xbin}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xbin")}
              />
            </Grid>


            <Grid item xs={6}>
              <TextField
                label="TIN"
                name="xtin"
                value={formData.xtin}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xtin")}
              />
            </Grid>


          </Grid>


          <Grid container mb={4}></Grid>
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
