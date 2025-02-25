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

export default function ReceiveModal({ onClose, grnData, grnNumber }) {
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
      xgrnnum: grnNumber,
      xcus: "",
      xcusdesc: "",
      xwh: "",
      xdate: today,
      xref: "",
      xnote: "",
    },
    details: [],
  });

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

  useEffect(() => {
    if (grnData) {
      setFormData({
        heading: {
          zid: localStorage.getItem("zid"),
          zauserid: grnData.zauserid || "",
          ztime: grnData.ztime || "",
          xgrnnum: grnData.xgrnnum || grnNumber,
          xcus: grnData.xcus || "",
          xcusdesc: grnData.xcusdesc || "",
          xwh: grnData.xwh || "",
          xdate: grnData.xdate || "",
          xref: grnData.xref || "",
          xnote: grnData.xnote || "",
        },
        details: grnData.details?.length
          ? grnData.details
          : [{ xitem: "", xqtygrn: 0, xrate: 0 }],
      });
    }
  }, [grnData, grnNumber]);

  const [itemdropdownPosition, setItemDropdownPosition] = useState({});

  const supConfig = [
    { header: "Supplier ID", field: "xcus" },
    { header: "Name", field: "xorg" },
    { header: "Address", field: "xmadd" },
  ];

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
    setErrors((prevErrors) => ({
      ...prevErrors,
      [fieldName]: "", // Clear the specific field's error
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

  const handleProductAdd = () => {
    setFormData((prevData) => ({
      ...prevData,
      details: [...prevData.details, { xitem: "", xqtygrn: 0, xrate: 0 }],
    }));
  };

  const handleConfirm = async () => {
    const requestBody = {
      zid: localStorage.getItem("zid"),
      zemail: localStorage.getItem("zemail"),
      xgrnnum: formData.heading.xgrnnum,
      xdate: formData.heading.xdate,
      xwh: formData.heading.xwh,
      len: 8,
    };

    try {
      const response = await axiosInstance.post(
        "/api/receive/confirmGRN",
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
          text: "GRN Confirmation successful!",
          confirmButtonText: "OK",
        });

        setFormData((prevFormData) => ({
          ...prevFormData,
          heading: {
            ...prevFormData.heading,
            xstatusgrn: response.data.xstatusgrn,
          },
        }));
      } else {
        const error = await response.data.message; // Read error message
        Swal.fire({
          icon: "error",
          title: "Error!",
          text: error,
          confirmButtonText: "OK",
        });
      }
    } catch (err) {
      console.log(err.response.data.message);
      const error = err.response.data.message; // Read error message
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
      if (supplierRef.current) {
        const triggerRect = supplierRef.current.getBoundingClientRect();
        const parentScrollTop =
          document.documentElement.scrollTop || document.body.scrollTop;
        const parentScrollLeft =
          document.documentElement.scrollLeft || document.body.scrollLeft;

        if (triggerRect) {
          setDropdownPosition({
            top: parentScrollTop + triggerRect.bottom - 25,
            left: parentScrollLeft + triggerRect.left - 185,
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

  const handleProductRemove = (index) => {
    const updatedProducts = formData.details.filter((_, idx) => idx !== index);
    setFormData((prevData) => ({
      ...prevData,
      details: updatedProducts,
    }));
  };

  const handleClearForm = () => {
    if (window.confirm("Are you sure you want to clear the form?")) {
      setFormData({
        heading: {
          zid: id,
          zauserid: "",
          ztime: "",
          xgrnnum: "",
          xcus: "",
          xcusdesc: "",
          xwh: "",
          xdate: "",
          xref: "",
          xnote: "",
        },
        details: [],
      });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    validateForm();
    // if (!validateForm()) {
    //   Swal.fire({
    //     title: "Validation Error",
    //     text: "Please check the form and fill out all required fields.",
    //     icon: "error",
    //     confirmButtonText: "OK",
    //     customClass: {
    //       popup: "my-swal-popup",
    //     },
    //   });
    //   return;
    // }

    const transformFormData = (formData) => ({
      xgrnnum: formData.heading.xgrnnum,
      zid: localStorage.getItem("zid"),
      xref: formData.heading.xref,
      xnote: formData.heading.xnote,
      xwh: formData.heading.xwh,
      xcus: formData.heading.xcus,
      xdate: formData.heading.xdate,
      zauserid: localStorage.getItem("zemail"),
      items: formData.details.map((product) => ({
        xitem: product.xitem,
        xqtygrn: product.xqtygrn,
        xrate: product.xrate,
      })),
    });

    const requestBody = transformFormData(formData);

    try {
      const response = await axiosInstance.post(
        "/api/receive/createOrUpdate",
        requestBody,
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      const createdGrnNumber = response.data;

      setFormData((prevFormData) => ({
        ...prevFormData,
        heading: {
          ...prevFormData.heading,
          xgrnnum: createdGrnNumber,
        },
      }));

      Swal.fire({
        icon: "success",
        title: "Success!",
        text: `${response.data} Saved.`,
        confirmButtonText: "OK",
      });

      setErrors({});
    } catch (error) {
      if (error.response && error.response.data) {
        Swal.fire({
          icon: "error",
          title: "Error!",
          text: `Error: ${error.response.data.message || "An error occurred."}`,
          confirmButtonText: "OK",
        });
      } else {
        Swal.fire({
          icon: "error",
          title: "Error!",
          text: `Error: Failed to submit form, try again later!`,
          confirmButtonText: "OK",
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

    const apiSearchUrl = `api/items/common/${zid}/search?searchText=${query}&searchFields=xitem,xdesc,xunit`;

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

    // Product Validation
    details.forEach((product, index) => {
      if (!product.xitem)
        errors[`product[${index}].xitem`] = "Product ID is required";
      if (product.xqtygrn <= 0)
        errors[`product[${index}].xqtygrn`] = "Quantity must be greater than 0";
      if (product.xrate < 0)
        errors[`product[${index}].xrate`] = "Rate must be non-negative";
    });
    setErrors(errors);
    // return Object.keys(errors).length === 0;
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
            Product Receive
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="Receive No"
                name="heading.xgrnnum"
                value={formData.heading.xgrnnum}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xgrnnum")}
                error={Boolean(errors.xgrnnum)}
                helperText={errors.xgrnnum}
                InputProps={{
                  readOnly: true,
                }}
                InputLabelProps={{
                  shrink: Boolean(formData.heading.xgrnnum),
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
                triggerRef={supplierRef}
                data={searchResults}
                headers={supConfig.map((config) => config.header)}
                onSelect={handleResultClick}
                dropdownWidth={800}
                dropdownHeight={400}
                dropdownPosition={dropdownPosition}
              />

              <TextField
                ref={supplierRef}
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
                  const apiSearchUrl = `api/parties/common/${zid}/search?searchText=${query}&searchFields=xcus,xorg&where=xtype&value=Supplier`;
                  handleSearch(
                    e.target.value,
                    apiSearchUrl,
                    supConfig,
                    setSearchResults,
                    setSupDropdownOpen,
                    supplierRef,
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
                // error={errors}
                helperText={errors.xwh}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Challan No"
                name="heading.xref"
                value={formData.heading.xref}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xref")}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                label="Note"
                name="heading.xnote"
                value={formData.heading.xnote}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xnote")}
              />
            </Grid>
          </Grid>
          <Typography variant="h6" mb={2}>
            Details
          </Typography>

          <TableContainer
            component={Paper}
            container="true"
            alignitems="center"
          >
            <Table sx={{ minWidth: 650, border: "1px solid #e0e0e0" }}>
              <TableHead sx={{ paddingBottom: 0 }}>
                <TableRow
                  sx={{
                    backgroundColor: "#f5f5f5",
                    paddingY: 0, // Remove vertical padding from TableRow
                    "& .MuiTableCell-root": {
                      paddingTop: 0, // Remove top padding from cells
                      paddingBottom: 0, // Remove bottom padding from cells
                    },
                  }}
                >
                  <TableCell
                    sx={{
                      fontWeight: "bold",
                      color: "#424242",
                      borderRight: "1px solid #e0e0e0",
                      width: "15%",
                    }}
                  >
                    Item Code
                  </TableCell>
                  <TableCell
                    sx={{
                      fontWeight: "bold",
                      color: "#424242",
                      borderRight: "1px solid #e0e0e0",
                      width: "35%",
                    }}
                  >
                    Item Name
                  </TableCell>
                  <TableCell
                    sx={{
                      fontWeight: "bold",
                      color: "#424242",
                      borderRight: "1px solid #e0e0e0",
                      width: "18%",
                    }}
                  >
                    Quantity
                  </TableCell>
                  <TableCell
                    sx={{
                      fontWeight: "bold",
                      color: "#424242",
                      borderRight: "1px solid #e0e0e0",
                      width: "18%",
                    }}
                  >
                    Rate
                  </TableCell>
                  <TableCell
                    sx={{ fontWeight: "bold", color: "#424242", width: "10%" }}
                  >
                    Action
                  </TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {formData.details.map((product, index) => {
                  const isDropdownOpen = dropdownState[index] || false; // Moved outside JSX
                  return (
                    <TableRow
                      key={index}
                      sx={{
                        
                        "&:nth-of-type(odd)": { backgroundColor: "#fafafa" },
                        "& .MuiTableCell-root": {
                          paddingTop: 0,
                          paddingBottom: 0,
                        },
                      }}
                    >
                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          ref={(el) => (itemRefs.current[index] = el)}
                          id={`xitem-${index}`}
                          name={`details[${index}].xitem`}
                          required
                          // label="Item Code"
                          size="small"
                          value={formData.details[index].xitem || ""}
                          variant="outlined"
                          fullWidth
                          autoComplete="off"
                          onChange={(e) => handleItemSearch(index, e)}
                          // error={Boolean(errors[`product[${index}].xitem`])}
                          // helperText={errors[`product[${index}].xitem`] || " "}
                          sx={{
                            "& .MuiInputBase-root": {
                              border: "none",
                            },
                          }}
                        />

                        <DynamicDropdown
                          isOpen={isDropdownOpen}
                          onClose={() => {
                            const newState = [...dropdownState];
                            newState[index] = false;
                            setDropdownState(newState);
                          }}
                          triggerRef={itemRefs.current[index]}
                          data={searchResults}
                          headers={itemConfig.map((config) => config.header)}
                          onSelect={(selectedItem) => {
                            const updatedProducts = [...formData.details];
                            updatedProducts[index].xitem = selectedItem.xitem;
                            updatedProducts[index].xdesc = selectedItem.xdesc; // Update description
                            setFormData((prevData) => ({
                              ...prevData,
                              details: updatedProducts,
                            }));
                            const newState = [...dropdownState];
                            newState[index] = false;
                            setDropdownState(newState);
                          }}
                          dropdownWidth={800}
                          dropdownHeight={400}
                          dropdownPosition={itemdropdownPosition}
                        />
                      </TableCell>
                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          // label="Name"
                          type="text"
                          name={`details[${index}].xdesc`}
                          value={formData.details[index].xdesc || ""}
                          fullWidth
                          size="small"
                          InputProps={{
                            readOnly: true,
                          }}
                        />
                      </TableCell>

                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          // label="Quantity"
                          type="number"
                          name={`details[${index}].xqtygrn`}
                          value={product.xqtygrn || ""}
                          fullWidth
                          size="small"
                          required
                          onChange={(e) =>
                            handleProductChange(index, e, "xqtygrn")
                          }
                          // error={Boolean(errors[`product[${index}].xqtygrn`])}
                          // helperText={errors[`product[${index}].xqtygrn`] || ""}
                          sx={{
                            "& input[type='number']": {
                              appearance: "none", // Standard for modern browsers
                            },
                            "& .MuiOutlinedInput-root": {
                              "&.Mui-error fieldset": {
                                borderColor: "red", // Custom red border for error state
                              },
                            },
                          }}
                        />
                      </TableCell>
                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          // label="Rate"
                          type="number"
                          name={`details[${index}].xrate`}
                          value={product.xrate || ""}
                          fullWidth
                          size="small"
                          required
                          onChange={(e) =>
                            handleProductChange(index, e, "xrate")
                          }
                          // error={Boolean(errors[`product[${index}].xrate`])}
                          // helperText={errors[`product[${index}].xrate`] || ""}
                        />
                      </TableCell>
                      <TableCell>
                        <IconButton
                          onClick={() => handleProductRemove(index)}
                          sx={{
                            fontSize: "2rem",
                          }}
                        >
                          <MdDeleteForever color="red" />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>

              {/* <TableBody>
                {formData.details.map((product, index) => {
                  const isDropdownOpen = dropdownState[index] || false; // Moved outside JSX
                  return (
                    <TableRow
                      key={index}
                      sx={{
                        "&:nth-of-type(odd)": { backgroundColor: "#fafafa" },
                        "& .MuiTableCell-root": {
                          paddingTop: 0,
                          paddingBottom: 0,
                        },
                      }}
                    >
                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          ref={(el) => (itemRefs.current[index] = el)}
                          id={`xitem-${index}`}
                          name={`details[${index}].xitem`}
                          required
                          size="small"
                          value={formData.details[index].xitem || ""}
                          variant="outlined"
                          fullWidth
                          autoComplete="off"
                          onChange={(e) => handleItemSearch(index, e)}
                          sx={{
                            "& .MuiOutlinedInput-root": {
                              "& fieldset": { border: "none" },
                            },
                          }}
                        />

                        <DynamicDropdown
                          isOpen={isDropdownOpen}
                          onClose={() => {
                            const newState = [...dropdownState];
                            newState[index] = false;
                            setDropdownState(newState);
                          }}
                          triggerRef={itemRefs.current[index]}
                          data={searchResults}
                          headers={itemConfig.map((config) => config.header)}
                          onSelect={(selectedItem) => {
                            const updatedProducts = [...formData.details];
                            updatedProducts[index].xitem = selectedItem.xitem;
                            updatedProducts[index].xdesc = selectedItem.xdesc; // Update description
                            setFormData((prevData) => ({
                              ...prevData,
                              details: updatedProducts,
                            }));
                            const newState = [...dropdownState];
                            newState[index] = false;
                            setDropdownState(newState);
                          }}
                          dropdownWidth={800}
                          dropdownHeight={400}
                          dropdownPosition={itemdropdownPosition}
                        />
                      </TableCell>
                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          type="text"
                          name={`details[${index}].xdesc`}
                          value={formData.details[index].xdesc || ""}
                          fullWidth
                          size="small"
                          InputProps={{
                            readOnly: true,
                          }}
                          sx={{
                            "& .MuiOutlinedInput-root": {
                              "& fieldset": { border: "none" },
                            },
                          }}
                        />
                      </TableCell>

                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          type="number"
                          name={`details[${index}].xqtygrn`}
                          value={product.xqtygrn || ""}
                          fullWidth
                          size="small"
                          required
                          onChange={(e) =>
                            handleProductChange(index, e, "xqtygrn")
                          }
                          sx={{
                            "& .MuiOutlinedInput-root": {
                              "& fieldset": { border: "none" },
                            },
                            "& input[type='number']": {
                              appearance: "none",
                            },
                          }}
                        />
                      </TableCell>
                      <TableCell sx={{ borderRight: "1px solid #e0e0e0" }}>
                        <TextField
                          type="number"
                          name={`details[${index}].xrate`}
                          value={product.xrate || ""}
                          fullWidth
                          size="small"
                          required
                          onChange={(e) =>
                            handleProductChange(index, e, "xrate")
                          }
                          sx={{
                            "& .MuiOutlinedInput-root": {
                              "& fieldset": { border: "none" },
                            },
                          }}
                        />
                      </TableCell>
                      <TableCell>
                        <IconButton
                          onClick={() => handleProductRemove(index)}
                          sx={{
                            fontSize: "2rem",
                          }}
                        >
                          <MdDeleteForever color="red" />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody> */}

           
            </Table>
            <IconButton
              onClick={handleProductAdd}
              sx={{
                fontSize: "2rem",
                marginLeft: 1,
              }}
            >
              <MdAddCircleOutline color="green" />
            </IconButton>
          </TableContainer>

          <Grid container mb={4}></Grid>
          <Box
            sx={{
              display: "flex",
              justifyContent: "flex-end",
              gap: "20px",
              marginTop: "4",
            }}
          >
            <Button
              onClick={handleClearForm}
              variant="outlined"
              color="default"
              sx={{
                px: 3,
                borderRadius: 2,
                borderColor: "#bdbdbd",
                color: "#616161",
                "&:hover": {
                  borderColor: "#9e9e9e",
                  backgroundColor: "rgba(158,158,158,0.1)",
                },
              }}
            >
              Clear
            </Button>
            <Button
              type="submit"
              variant="contained"
              color="primary"
              disabled={formData.heading.xstatusgrn === "confirmed"}
              // style={{ backgroundColor: "#1976D2", width: "120px" }}
              sx={{
                px: 3,
                borderRadius: 2,
                bgcolor: "#1976d2",
                "&:hover": { bgcolor: "#1565c0" },
              }}
            >
              Save
            </Button>
            <Button
              onClick={handleConfirm}
              variant="contained"
              color="success"
              disabled={formData.heading.xstatusgrn === "confirmed"}
              // style={{ backgroundColor: "#388E3C", width: "120px" }}
              sx={{
                px: 3,
                borderRadius: 2,
                bgcolor: "#2e7d32",
                "&:hover": { bgcolor: "#1b5e20" },
              }}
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
