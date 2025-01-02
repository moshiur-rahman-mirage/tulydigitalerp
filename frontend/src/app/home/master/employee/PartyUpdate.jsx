"use client";
import React, { useState, useRef, useEffect, useLayoutEffect } from "react";
import {
  Box,
  Button,
  Modal,
  TextField,
  Typography,
  IconButton,
  Grid,
  Snackbar,
  Alert,
  FormGroup,
  FormControlLabel,
  Checkbox,
} from "@mui/material";

import { Close as CloseIcon } from "@mui/icons-material";
import axiosInstance from "@/app/utils/axiosInstance";
import Swal from "sweetalert2";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";

export default function PartyUpdate({ onClose, itemData, itemNumber }) {
  const [supDropdownOpen, setSupDropdownOpen] = useState("");
  const id = localStorage.getItem("zid");

  const [errors, setErrors] = useState({});

  const [alertInfo, setAlertInfo] = useState({
    open: false,
    severity: "success", // 'success', 'error', 'warning', 'info'
    message: "",
  });
  const zid = localStorage.getItem("zid");
  const supplierRef = useRef(null);
  const supRef = useRef([]);
  const today = new Date().toISOString().split("T")[0];

  const [formData, setFormData] = useState({
   
      zid: id,
      zauserid: "",
      ztime: "",
      xstaff: itemNumber,
      xname: "",
      xdeptname: "",
      xdesignation: "",
      xmobile: "",
      xhomephone: "",
      xnid: "",
      xmadd: "",
      xpadd: "",
      is_active: "",
   
  });

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

  useEffect(() => {
    if (itemData) {
      setFormData({
       
          zid: id,
          xstaff: itemData.xstaff || itemNumber,
          xdeptname: itemData.xdeptname,
          xname: itemData.xname,
          xdesignation: itemData.xdesignation,
          xmobile: itemData.xmobile,
          xhomephone: itemData.xhomephone,
          xnid: itemData.xnid,
          xemail: itemData.xemail,
          xmadd: itemData.xmadd,
          xpadd: itemData.xpadd,
          is_active: itemData.is_active,
       
      });
    }
  }, [itemData, itemNumber]);

  const [itemdropdownPosition, setItemDropdownPosition] = useState({});

  // const handleInputChange = (e, section, field) => {
  //   const { value } = e.target;
  //   setFormData((prevData) => ({
  //     ...prevData,
  //     [section]: {
  //       ...prevData[section],
  //       [field]: value,
  //     },
  //   }));
  // };

  const handleInputChange = (e,  field) => {
    const { value } = e.target;
    setFormData((prevData) => {
      const updatedData = {
        ...prevData,
          [field]: value,
      };
      console.log("Updated formData:", updatedData); 
      return updatedData;
    });
  };

  const handleCloseAlert = () => {
    setAlertInfo({ ...alertInfo, open: false });
  };

  const handleClearForm = () => {
    if (window.confirm("Are you sure you want to clear the form?")) {
      setFormData({
      
          zid: id,
          zauserid: "",
          ztime: "",
          xstaff: "",
          xname: "",
          xdeptname: "",
          xdesignation: "",
          xmobile: "",
          xhomephone: "",
          xnid: "",
          xmadd: "",
          xpadd: "",
          is_active: "",
    
      });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) {
      Swal.fire({
        title: "Validation Error",
        text: "Please check the form and fill out all required fields.",
        icon: "error",
        confirmButtonText: "OK",
        customClass: {
          popup: "my-swal-popup",
        },
      });
      return;
    }
    console.log("formData is:", JSON.stringify(formData, null, 2));

    try {
      const response = await axiosInstance.post(
        "/api/employee/createOrUpdate",
        formData,
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      const createItem = response.data;

      setFormData((prevFormData) => ({
        ...prevFormData,
      }));

      const alertTitle = itemNumber ? "Item Updated" : "Item Created";
      const alertMessage = itemNumber
        ? "Employee updated successfully."
        : `Employee: ${response.data} Created.`;

      Swal.fire({
        title: alertTitle,
        text: alertMessage,
        icon: "success",
        confirmButtonText: "OK",
        customClass: {
          popup: "my-swal-popup",
        },
      });

      setErrors({});
    } catch (error) {
      console.error("Error during form submission:", error);

      const errorMessage =
        error.response && error.response.data
          ? error.response.data.message || "An error occurred."
          : "Failed to submit the form. Please try again.";

      Swal.fire({
        title: "Submission Error",
        text: errorMessage,
        icon: "error",
        confirmButtonText: "OK",
        customClass: {
          popup: "my-swal-popup",
        },
      });
    }
  };

  const validateForm = () => {
    const errors = {};
  

    if (!formData.xname) errors.xname = "Name is required";
    if (!formData.xnid) errors.xnid = "Nid is required";

    setErrors(errors);
    console.log(errors);
    return Object.keys(errors).length === 0; // Returns true if no errors
  };

  return (
    <Modal
      open={true}
      onClose={(event, reason) => {
        if (reason === "backdropClick" || reason === "escapeKeyDown") {
          return;
        }
        onClose();
      }}
    >
      <Box
        sx={{
          position: "absolute",
          top: "50%",
          left: "50%",
          transform: "translate(-50%, -50%)",
          width: 1000,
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
        <IconButton
          onClick={() => {
            onClose();
            // handleSubmit();
          }}
          sx={{ position: "absolute", top: 8, right: 8 }}
        >
          <CloseIcon />
        </IconButton>

        <form onSubmit={handleSubmit} className=" bg-[#FCFCFC]">
          <Typography variant="h6" mb={2}>
            Employee Information Entry
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="Employee Id"
                name="xstaff"
                value={formData.xstaff}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xstaff")}
                error={Boolean(errors.xstaff)}
                helperText={errors.xstaff}
                InputProps={{
                  readOnly: true,
                }}
                InputLabelProps={{
                  shrink: Boolean(formData.xstaff),
                }}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Employee Name"
                type="text"
                name="xname"
                value={formData.xname}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e,  "xname")}
                error={!!errors.xname}
                helperText={errors.xname}
              />
            </Grid>

            <Grid item xs={6}>
              <XcodesDropdown
                id="xdeptname"
                name="Department"
                label="Department"
                type="Department"
                onSelect={(value) => {
                  console.log("Selected value:", value);
                  handleInputChange(
                    { target: { name: "xdeptname", value } },
                    "xdeptname"
                  );
                }}
                value={formData.xdeptname}
              />
            </Grid>

            <Grid item xs={6}>
              <XcodesDropdown
                id="xdesignation"
                name="Designation"
                label="Designation"
                type="Designation"
                onSelect={(value) =>
                  handleInputChange(
                    { target: { name: "xdesignation", value } },
                   
                    "xdesignation"
                  )
                }
                value={formData.xdesignation}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Personal Mobile Number"
                name="xmobile"
                value={formData.xmobile}
                fullWidth
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.xmobile),
                }}
                onChange={(e) => handleInputChange(e,  "xmobile")}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Emergency Mobile Number"
                name="xhomephone"
                value={formData.xhomephone}
                fullWidth
                multiline
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.xhomephone),
                }}
                onChange={(e) => handleInputChange(e, "xhomephone")}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Current Address"
                name="xmadd"
                value={formData.xmadd}
                fullWidth
                multiline
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.xmadd),
                }}
                onChange={(e) => handleInputChange(e,  "xmadd")}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Permanent Address"
                name="xpadd"
                value={formData.xpadd}
                fullWidth
                multiline
                size="small"
                multiline
                InputLabelProps={{
                  shrink: Boolean(formData.xpadd),
                }}
                onChange={(e) => handleInputChange(e,"xpadd")}
              />
            </Grid>

            <Grid item xs={9}>
              <TextField
                label="NID"
                name="xnid"
                value={formData.xnid}
                fullWidth
                multiline
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.xnid),
                }}
                onChange={(e) => handleInputChange(e,  "xnid")}
              />
            </Grid>

            <Grid item xs={3}>
              <FormGroup>
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={formData.is_active || false}
                      onChange={(e) =>
                        handleInputChange(e,  "is_active")
                      }
                      name="Activate?"
                      size="small"
                      color="primary"
                    />
                  }
                  label="Is Active?"
                  sx={{
                    // size:'small',
                    "& .MuiFormControlLabel-label": {
                      fontSize: "0.875rem",
                      // fontWeight: '600',
                    },
                  }}
                />
              </FormGroup>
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
        <Snackbar
          open={alertInfo.open}
          autoHideDuration={6000}
          onClose={handleCloseAlert}
          anchorOrigin={{ vertical: "top", horizontal: "center" }}
        >
          <Alert
            onClose={handleCloseAlert}
            severity={alertInfo.severity}
            sx={{ width: "100%" }}
          >
            {alertInfo.message}
          </Alert>
        </Snackbar>
      </Box>
    </Modal>
  );
}
