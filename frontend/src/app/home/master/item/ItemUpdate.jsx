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
      xunit:"",
      xunitpur:""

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
          xunit:itemData.xunit || "",
          xunitpur:itemData.xunitpur || "",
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
    console.log("Form submitted!");
    console.log(formData)
    e.preventDefault();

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
    console.log("request body")
    console.log(requestBody)
    try {
      const response = await axiosInstance.post(
        "/api/items/createOrUpdate", requestBody,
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

      setAlertInfo({
        open: true,
        severity: "success",
        message: `GRN Number: ${response.data} Created.`,
      });

      setErrors({});
    } catch (error) {
      console.error("Error during form submission:", error);

      if (error.response && error.response.data) {
        setAlertInfo({
          open: true,
          severity: "error",
          message: `Error: ${error.response.data.message || "An error occurred."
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



  const validateForm = () => {
    const errors = {};
    const { heading, details } = formData;

    // Heading Validation
    if (!heading.xcus) errors.xcus = "Supplier ID is required";
    if (!heading.xdate) errors.xdate = "Date is required";
    if (!heading.xwh) errors.xwh = "Store is required";

    // Product Validation
    details.forEach((product, index) => {
      if (!product.xitem)
        errors[`product[${index}].xitem`] = "Product ID is required";
      if (product.xqtygrn <= 0)
        errors[`product[${index}].xqtygrn`] = "Quantity must be greater than 0";
      if (product.xrate < 0)
        errors[`product[${index}].xrate`] = "Rate must be non-negative";
    });

    return errors;
  };



  return (
    <Modal open={true} onClose={onClose}>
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
                error={Boolean(errors.xdesc)}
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
            <Button
              type="submit"
              variant="contained"
              color="success"
              style={{ backgroundColor: "#388E3C", width: "120px" }}
            >
              Confirm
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
