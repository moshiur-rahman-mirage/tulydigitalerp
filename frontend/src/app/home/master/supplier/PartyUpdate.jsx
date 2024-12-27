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
  Alert
} from "@mui/material";

import { Close as CloseIcon } from "@mui/icons-material";
import axiosInstance from "@/app/utils/axiosInstance";
import Swal from "sweetalert2";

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
    heading: {
      zid: id,
      zauserid: "",
      ztime: "",
      xcus: itemNumber,
      xorg: "",
      xgtype: "Local",
      xtype: "Supplier",
      xmadd: "",
      xphone: "",
      xemail: "",
      xcontact: "",
      xcontactmobile: "",
    },
  });

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

  useEffect(() => {
    if (itemData) {
      setFormData({
        heading: {
          zid: id,
          xcus: itemData.xcus || itemNumber,
          xorg: itemData.xorg,
          xgtype: itemData.xgtype,
          xtype: itemData.xtype,
          xmadd: itemData.xmadd,
          xphone: itemData.xphone,
          xemail: itemData.xemail,
          xcontact: itemData.xcontact,
          xcontactmobile: itemData.xcontactmobile,
        },
      });
    }
  }, [itemData, itemNumber]);

  const [itemdropdownPosition, setItemDropdownPosition] = useState({});

  const handleInputChange = (e, section, field) => {
    const { value } = e.target;
    setFormData((prevData) => ({
      ...prevData,
      [section]: {
        ...prevData[section],
        [field]: value,
      },
    }));
  };

  const handleChange = (e, section, field) => {
    const { value } = e.target;
    setFormData((prevData) => ({
      ...prevData,
      [section]: {
        ...prevData[section],
        [field]: value,
      },
    }));
  };

  const handleCloseAlert = () => {
    setAlertInfo({ ...alertInfo, open: false });
  };

  const handleResultClick = (result) => {
    setFormData((prevData) => ({
      ...prevData,
      heading: {
        ...prevData.heading,
        xcus: result.xcus,
        xcusdesc: result.xorg,
      },
    }));
    setSupDropdownOpen(false);
  };

  const handleDropdownSelect = (fieldName, value) => {
    setFormData((prevState) => ({
      ...prevState,
      heading: {
        ...prevState.heading,
        [fieldName]: value,
      },
    }));
  };

  const handleProductChange = (index, e, field) => {
    const { value } = e.target;
    const updatedProducts = [...formData.details];
    updatedProducts[index][field] = value;
    setFormData((prevData) => ({
      ...prevData,
      details: updatedProducts,
    }));
  };

  useLayoutEffect(() => {
    const handlePositionUpdate = () => {
      if (supplierRef.current) {
        const triggerRect = supplierRef.current.getBoundingClientRect();
        const parentScrollTop =
          document.documentElement.scrollTop || document.body.scrollTop;
        const parentScrollLeft =
          document.documentElement.scrollLeft || document.body.scrollLeft;

        if (triggerRect) {
          //   console.log(triggerRect.bottom);
          setDropdownPosition({
            top: parentScrollTop + triggerRect.bottom - 25,
            left: parentScrollLeft + triggerRect.left - 285,
            width: triggerRect.width + 100,
          });
        }
      }
    };

    handlePositionUpdate();

    window.addEventListener("resize", handlePositionUpdate);
    window.addEventListener("scroll", handlePositionUpdate);

    return () => {
      window.removeEventListener("resize", handlePositionUpdate);
      window.removeEventListener("scroll", handlePositionUpdate);
    };
  }, [formData.heading.xcus]);

  const calculateDropdownPosition = (ref, index) => {
    if (ref) {
      const triggerRect = ref.getBoundingClientRect();
      const parentScrollTop =
        document.documentElement.scrollTop || document.body.scrollTop || 0;
      const parentScrollLeft =
        document.documentElement.scrollLeft || document.body.scrollLeft || 0;

      // Set position for dropdown dynamically for each row
      setItemDropdownPosition((prevState) => ({
        ...prevState,
        [index]: {
          top: parentScrollTop + triggerRect.bottom + 40, // Add space below
          left: parentScrollLeft + triggerRect.left,
          width: triggerRect.width,
        },
      }));
    }
  };

  useLayoutEffect(() => {
    window.addEventListener("resize", () => {
      supRef.current.forEach((el, index) => {
        calculateDropdownPosition(el, index);
      });
    });
    window.addEventListener("scroll", () => {
      supRef.current.forEach((el, index) => {
        calculateDropdownPosition(el, index);
      });
    });

    return () => {
      window.removeEventListener("resize", () => {
        supRef.current.forEach((el, index) => {
          calculateDropdownPosition(el, index);
        });
      });
      window.removeEventListener("scroll", () => {
        supRef.current.forEach((el, index) => {
          calculateDropdownPosition(el, index);
        });
      });
    };
  }, [formData.details]);

  const handleClearForm = () => {
    if (window.confirm("Are you sure you want to clear the form?")) {
      setFormData({
        heading: {
          zid: id,
          zauserid: "",
          ztime: "",
          xcus: "",
          xorg: "",
          xgitem: "",
          xcatitem: "",
          xcfpur: 1,
        },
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

    const transformFormData = (formData) => ({
      xcus: formData.heading.xcus,
      zid: localStorage.getItem("zid"),
      xorg: formData.heading.xorg,
      xmadd: formData.heading.xmadd,
      xtype:"Supplier",
      xgtype:"Local",
      xphone: formData.heading.xphone,
      xcontact: formData.heading.xcontact,
      xcontactmobile: formData.heading.xcontactmobile,
      zauserid: localStorage.getItem("zemail"),
    });

    const requestBody = transformFormData(formData);
    console.log("Request Body:", requestBody);

    try {
      const response = await axiosInstance.post(
        "/api/parties/createOrUpdate",
        requestBody,
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      const createItem = response.data;

      setFormData((prevFormData) => ({
        ...prevFormData,
        heading: {
          ...prevFormData.heading,
          xcus: createItem,
        },
      }));

      const alertTitle = itemNumber ? "Item Updated" : "Item Created";
      const alertMessage = itemNumber
        ? "Party updated successfully."
        : `Party: ${response.data} Created.`;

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
    const { heading } = formData;

    if (!formData.heading.xorg) errors.xorg = "Item Name is required";
    // if (!formData.heading.xgtype) errors.xgtype = "Group is required";
    if (!formData.heading.xphone) errors.xphone = "Conversion Factor must be a number";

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
      shouldCloseOnOverlayClick={false}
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
            Supplier Information Entry
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="Supplier Code"
                name="heading.xcus"
                value={formData.heading.xcus}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xcus")}
                error={Boolean(errors.xcus)}
                helperText={errors.xcus}
                InputProps={{
                  readOnly: true,
                }}
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xcus),
                }}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Name"
                type="text"
                name="heading.xorg"
                value={formData.heading.xorg}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xorg")}
                error={!!errors.xorg}
                helperText={errors.xorg}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Mobile Number"
                name="heading.xphone"
                value={formData.heading.xphone}
                fullWidth
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xphone),
                }}
                onChange={(e) => handleInputChange(e, "heading", "xphone")}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Address"
                name="heading.xmadd"
                value={formData.heading.xmadd}
                fullWidth
                size="small"
                multiline
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xmadd),
                }}
                onChange={(e) => handleInputChange(e, "heading", "xmadd")}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Contact Person"
                name="heading.xcontact"
                value={formData.heading.xcontact}
                fullWidth
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xcontact),
                }}
                onChange={(e) => handleInputChange(e, "heading", "xcontact")}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Contact Person Address"
                name="heading.xcontactmobile"
                value={formData.heading.xcontactmobile}
                fullWidth
                multiline
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xcontactmobile),
                }}
                onChange={(e) => handleInputChange(e, "heading", "xcontactmobile")}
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
