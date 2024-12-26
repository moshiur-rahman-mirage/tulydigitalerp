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
  TableContainer,
  Table,
  TableHead,
  TableBody,
  TableRow,
  TableCell,
  Paper,
  Snackbar,
  Alert,
} from "@mui/material";

import { Close as CloseIcon } from "@mui/icons-material";
import { MdAddCircleOutline, MdDeleteForever } from "react-icons/md";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import { handleSearch } from "@/app/utils/handleSearch";
import axiosInstance from "@/app/utils/axiosInstance";
import Swal from "sweetalert2";

export default function ItemUpdate({ onClose, itemData, itemNumber }) {
  const [supDropdownOpen, setSupDropdownOpen] = useState("");
  const id = localStorage.getItem("zid");
  const [dropdownState, setDropdownState] = useState([]); // Track dropdown state per row

  const [errors, setErrors] = useState({});

  const [alertInfo, setAlertInfo] = useState({
    open: false,
    severity: "success", // 'success', 'error', 'warning', 'info'
    message: "",
  });
  const zid = localStorage.getItem("zid");
  const supplierRef = useRef(null);
  const itemRefs = useRef([]);
  const [searchResults, setSearchResults] = useState([]);
  const [itemDropdownPositions, setItemDropdownPositions] = useState({});
  const today = new Date().toISOString().split("T")[0];

  const [formData, setFormData] = useState({
    heading: {
      zid: id,
      zauserid: "",
      ztime: "",
      xitem: itemNumber,
      xdesc: "",
      xgitem: "",
      xcatitem: "",
      xcfpur: 1,
      xunit: "",
      xunitpur: "",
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
          zid: localStorage.getItem("zid"),
          zauserid: itemData.zauserid || "",
          ztime: itemData.ztime || "",
          xitem: itemData.xitem || itemNumber,
          xdesc: itemData.xdesc || "",
          xcfpur: itemData.xcfpur || 1,
          xunit: itemData.xunit || "",
          xunitpur: itemData.xunitpur || "",
          xgitem: itemData.xgitem || "",
          xcatitem: itemData.xcatitem || "",
        },
      });
    }
  }, [itemData, itemNumber]);

  const [itemdropdownPosition, setItemDropdownPosition] = useState({});

  const itemConfig = [
    { header: "Item Code", field: "xitem" },
    { header: "Name", field: "xdesc" },
    { header: "Unit", field: "xunit" },
  ];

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
      itemRefs.current.forEach((el, index) => {
        calculateDropdownPosition(el, index);
      });
    });
    window.addEventListener("scroll", () => {
      itemRefs.current.forEach((el, index) => {
        calculateDropdownPosition(el, index);
      });
    });

    return () => {
      window.removeEventListener("resize", () => {
        itemRefs.current.forEach((el, index) => {
          calculateDropdownPosition(el, index);
        });
      });
      window.removeEventListener("scroll", () => {
        itemRefs.current.forEach((el, index) => {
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
          xitem: "",
          xdesc: "",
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
      xitem: formData.heading.xitem,
      zid: localStorage.getItem("zid"),
      xdesc: formData.heading.xdesc,
      xunit: formData.heading.xunit,
      xunitpur: formData.heading.xunitpur,
      xgitem: formData.heading.xgitem,
      xcatitem: formData.heading.xcatitem,
      xcfpur: formData.heading.xcfpur,
      zauserid: localStorage.getItem("zemail"),
    });

    const requestBody = transformFormData(formData);
    console.log("Request Body:", requestBody);

    try {
      const response = await axiosInstance.post(
        "/api/items/createOrUpdate",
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
          xitem: createItem,
        },
      }));

      const alertTitle = itemNumber ? "Item Updated" : "Item Created";
      const alertMessage = itemNumber
        ? "The item was updated successfully."
        : `Product: ${response.data} Created.`;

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

    if (!formData.heading.xdesc) errors.xdesc = "Item Name is required";
    if (!formData.heading.xgitem) errors.xgitem = "Group is required";
    if (!formData.heading.xcfpur || isNaN(heading.xcfpur))
      errors.xcfpur = "Conversion Factor must be a number";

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
            Item Information Entry
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="Item Code"
                name="heading.xitem"
                value={formData.heading.xitem}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xitem")}
                error={Boolean(errors.xitem)}
                helperText={errors.xitem}
                InputProps={{
                  readOnly: true,
                }}
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xitem),
                }}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Name"
                type="text"
                name="heading.xdesc"
                value={formData.heading.xdesc}
                fullWidth
                size="small"
                // InputLabelProps={{ shrink: true }}
                onChange={(e) => handleInputChange(e, "heading", "xdesc")}
                error={!!errors.xdesc}
                helperText={errors.xdesc}
              />
            </Grid>

            <Grid item xs={6}>
              <XcodesDropdown
                id="xunit"
                name="xunit"
                label="Inventory Unit"
                type="Product Unit"
                onSelect={(value) => handleDropdownSelect("xunit", value)}
                value={formData.heading.xunit}
              />
            </Grid>

            <Grid item xs={6}>
              <XcodesDropdown
                id="xunitpur"
                name="xunitpur"
                label="Purchase Unit"
                type="Product Unit"
                onSelect={(value) => handleDropdownSelect("xunitpur", value)}
                value={formData.heading.xunitpur}
              />
            </Grid>
            <Grid item xs={6}>
              <XcodesDropdown
                id="xgitem"
                name="xgitem"
                label="Product Group"
                type="Product Group"
                onSelect={(value) => handleDropdownSelect("xgitem", value)}
                value={formData.heading.xgitem}
              />
            </Grid>

            <Grid item xs={6}>
              <XcodesDropdown
                id="xcatitem"
                name="xcatitem"
                label="Product Category"
                type="Product Category"
                onSelect={(value) => handleDropdownSelect("xcatitem", value)}
                value={formData.heading.xcatitem}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Conversion Factor Purchase"
                name="heading.xcfpur"
                value={formData.heading.xcfpur}
                fullWidth
                size="small"
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xcfpur),
                }}
                onChange={(e) => handleInputChange(e, "heading", "xcfpur")}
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
