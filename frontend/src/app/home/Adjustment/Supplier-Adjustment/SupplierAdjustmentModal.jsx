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
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from "@mui/material";

import { Close as CloseIcon } from "@mui/icons-material";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import { handleSearch } from "@/app/utils/handleSearch";
import axiosInstance from "@/app/utils/axiosInstance";
import Swal from "sweetalert2";

export default function SupplierAdjustmentModal({ onClose, trnData, trnNumber }) {
  const [supDropdownOpen, setSupDropdownOpen] = useState("");
  const id = localStorage.getItem("zid");
  const [dropdownState, setDropdownState] = useState([]); // Track dropdown state per row

  const [errors, setErrors] = useState({});
  console.log(trnData);
  const [alertInfo, setAlertInfo] = useState({
    open: false,
    severity: "success", // 'success', 'error', 'warning', 'info'
    message: "",
  });
  const zid = localStorage.getItem("zid");
  const customerRef = useRef(null);
  const itemRefs = useRef([]);
  const [searchResults, setSearchResults] = useState([]);
  const [itemDropdownPositions, setItemDropdownPositions] = useState({});
  const today = new Date().toISOString().split("T")[0];

  const [formData, setFormData] = useState({
    heading: {
      zid: id,
      zauserid: "",
      ztime: "",
      xtrnnumber: trnNumber,
      xcus: "",
      xcusdesc: "",
      xwh: "",
      xdate: today,
      xref: "",
      xnote: "",
      xstatus: "",
      xlineamt: "",
      xadjtype: "",
      xtype: "Supplier",
    },
  });

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

  useEffect(() => {
    if (trnData) {
      setFormData({
        heading: {
          zid: localStorage.getItem("zid"),
          zauserid: trnData.zauserid || "",
          ztime: trnData.ztime || "",
          xtrnnumber: trnData.xtrnnumber || trnNumber,
          xcus: trnData.xcus || "",
          xcusdesc: trnData.xorg || "",
          xwh: trnData.xwh || "",
          xdate: trnData.xdate || "",
          xstatus: trnData.xstatus || "",
          xlineamt: trnData.xlineamt || "",
          xref: trnData.xref || "",
          xadjtype: trnData.xadjtype || "",
          xnote: trnData.xnote || "",
        },
      });
    }
  }, [trnData, trnNumber]);

  const [itemdropdownPosition, setItemDropdownPosition] = useState({});

  const cusConfig = [
    { header: "Supplier ID", field: "xcus" },
    { header: "Name", field: "xorg" },
    { header: "Address", field: "xmadd" },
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
    setSupDropdownOpen(false); // Close the dropdown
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

  const handleConfirm = async () => {
    const requestBody = {
      zid: localStorage.getItem("zid"),
      zemail: localStorage.getItem("zemail"),
      xtrnxnum: formData.heading.xtrnnumber
    };
    try {
      const response = await axiosInstance.post(
        "/api/adjustment/confirm",
        requestBody,
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      console.log(response);
      if (response.status == "200") {
        Swal.fire({
          icon: "success",
          title: "Success!",
          text: "Supplier Adjustment Confirmation successful!",
          confirmButtonText: "OK",
        });

        setFormData((prevFormData) => ({
          ...prevFormData,
          heading: {
            ...prevFormData.heading,
            xstatus: response.data.xstatus,
          },
        }));
      } else {
        const error = await response.data.message;
        Swal.fire({
          icon: "error",
          title: "Error!",
          text: error,
          confirmButtonText: "OK",
        });
      }
    } catch (err) {
      const error = err.response.data.message;
      Swal.fire({
        icon: "error",
        title: "Error!",
        text: error,
        confirmButtonText: "OK",
      });
    }
  };

  useLayoutEffect(() => {
    const handlePositionUpdate = () => {
      if (customerRef.current) {
        const triggerRect = customerRef.current.getBoundingClientRect();
        const parentScrollTop =
          document.documentElement.scrollTop || document.body.scrollTop;
        const parentScrollLeft =
          document.documentElement.scrollLeft || document.body.scrollLeft;

        if (triggerRect) {
          setDropdownPosition({
            top: parentScrollTop + triggerRect.bottom - 25,
            left: parentScrollLeft + triggerRect.left - 230,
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

      setItemDropdownPosition((prevState) => ({
        ...prevState,
        [index]: {
          top: parentScrollTop + triggerRect.bottom + 40, // Add space below
          left: parentScrollLeft + triggerRect.left,
          width: triggerRect.width + 400,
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
          xtrnnumber: "",
          xcus: "",
          xcusdesc: "",
          xwh: "",
          xdate: "",
          xref: "",
          xnote: "",
        },
      });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const transformFormData = (formData) => ({
      xtrnnumber: formData.heading.xtrnnumber,
      zid: parseInt(localStorage.getItem("zid")),
      xref: formData.heading.xref,
      xnote: formData.heading.xnote,
      xwh: formData.heading.xwh,
      xadjtype:formData.heading.xadjtype,
      xcus: formData.heading.xcus,
      xdate: formData.heading.xdate,
      xlineamt: formData.heading.xlineamt,
      xtype: "Supplier",
    });
    console.log(formData);
    const requestBody = transformFormData(formData);

    try {
      const response = await axiosInstance.post(
        "/api/adjustment",
        requestBody,
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      const createdTrnNumber = response.data.xtrnnumber;

      setFormData((prevFormData) => ({
        ...prevFormData,
        heading: {
          ...prevFormData.heading,
          xtrnnumber: createdTrnNumber,
        },
      }));
      console.log(response);
      setAlertInfo({
        open: true,
        severity: "success",
        message: ` ${response.data.message}`,
      });

      setErrors({});
    } catch (error) {
      console.error("Error during form submission:", error);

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

  const handleItemSearch = (index, e) => {
    const query = e.target.value;
    const ref = itemRefs.current[index];

    calculateDropdownPosition(ref, index);

    const updatedProducts = [...formData.details];
    updatedProducts[index].xitem = query;

    setFormData((prevData) => ({
      ...prevData,
      details: updatedProducts,
    }));

    const apiSearchUrl = `api/items/${zid}/search?searchText=${query}&searchFields=xitem,xdesc,xunit`;

    handleSearch(
      query,
      apiSearchUrl,
      itemConfig,
      setSearchResults,
      (isOpen) => {
        const newState = [...dropdownState];
        newState[index] = isOpen;
        setDropdownState(newState);
      },
      itemRefs.current[index],
      { zid }
    );
  };

  const validateForm = () => {
    const errors = {};
    const { heading, details } = formData;

    if (!heading.xcus) errors.xcus = "Supplier ID is required";
    if (!heading.xdate) errors.xdate = "Date is required";
    if (!heading.xwh) errors.xwh = "Store is required";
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
            Supplier Adjustment
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="Adjustment No"
                name="heading.xtrnnumber"
                value={formData.heading.xtrnnumber}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xtrnnumber")}
                error={Boolean(errors.xtrnnumber)}
                helperText={errors.xtrnnumber}
                InputProps={{
                  readOnly: true,
                }}
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xtrnnumber),
                }}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Date"
                type="date"
                name="heading.xdate"
                value={formData.heading.xdate}
                fullWidth
                autoComplete="off"
                size="small"
                InputLabelProps={{ shrink: true }}
                onChange={(e) => handleInputChange(e, "heading", "xdate")}
                error={Boolean(errors.xdate)}
                helperText={errors.xdate}
              />
            </Grid>

            <Grid item xs={6}>
              <DynamicDropdown
                isOpen={supDropdownOpen}
                onClose={() => setSupDropdownOpen(false)}
                triggerRef={customerRef}
                data={searchResults}
                headers={cusConfig.map((config) => config.header)}
                onSelect={handleResultClick}
                dropdownWidth={800}
                dropdownHeight={400}
                dropdownPosition={dropdownPosition}
              />

              <TextField
                ref={customerRef}
                id="xcus"
                name="Supplier"
                label="Supplier Code"
                size="small"
                autoComplete="off"
                value={formData.heading.xcus || ""}
                variant="outlined"
                fullWidth
                onChange={(e) => {
                  handleChange(e, "heading", "xcus");
                  const query = e.target.value;
                  const apiSearchUrl = `api/parties/common/${zid}/search?searchText=${query}&searchFields=xcus,xorg,xcontact&where=xtype&value=Supplier`;
                  handleSearch(
                    e.target.value,
                    apiSearchUrl,
                    cusConfig,
                    setSearchResults,
                    setSupDropdownOpen,
                    customerRef,
                    setDropdownPosition,
                    { zid }
                  );
                }}
              />
            </Grid>

            <Grid item xs={6}>
              <XcodesDropdown
                id="xwh"
                name="xwh"
                label="Store"
                type="Store"
                onSelect={(value) => handleDropdownSelect("xwh", value)}
                value={formData.heading.xwh}
              />
            </Grid>
            <Grid item xs={6}>
              {/* <TextField
                label="Adjustment Type"
                name="heading.xadjtype"
                value={formData.heading.xadjtype}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xadjtype")}
              /> */}

              <FormControl fullWidth size="small">
                <InputLabel id="entry-type-label" >Adjustment Type</InputLabel>
                <Select
                
                  labelId="entry-type-label"
                  value={formData.heading.xadjtype}
                  onChange={(e) => handleInputChange(e, "heading", "xadjtype")}
                  label="Adjustment Type"
                >
                  <MenuItem value="Debit">Debit</MenuItem>
                  <MenuItem value="Credit">Credit</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Amount"
                name="heading.xlineamt"
                value={formData.heading.xlineamt}
                fullWidth
                autoComplete="off"
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xlineamt")}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                label="Note"
                name="heading.xnote"
                value={formData.heading.xnote}
                fullWidth
                autoComplete="off"
                multiline
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xnote")}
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
              disabled={formData.heading.xstatus === "Confirmed"}
              style={{ backgroundColor: "#1976D2", width: "120px" }}
            >
              Save
            </Button>
            <Button
              onClick={handleConfirm}
              variant="contained"
              color="success"
              disabled={formData.heading.xstatus === "Confirmed"}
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
