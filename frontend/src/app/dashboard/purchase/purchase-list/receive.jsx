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
} from "@mui/material";
import { Close as CloseIcon } from "@mui/icons-material";
import { MdAddCircleOutline, MdDeleteForever } from "react-icons/md";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import { handleSearch } from "@/app/utils/handleSearch";
import axiosInstance from "@/app/utils/axiosInstance";

export default function Receive({ onClose }) {
  const [supDropdownOpen, setSupDropdownOpen] = useState("");
  const id=localStorage.getItem("zid")
  const [dropdownState, setDropdownState] = useState([]); // Track dropdown state per row

  const [formData, setFormData] = useState({
    heading: {
      zid:id,
      zauserid:'',
      ztime:'',
      xgrnnum: "",
      xcus: "",
      xcusdesc: "",
      xwh: "",
      xdate: "",
      xref: "",
      xnote: "",
    },
    details: [{ xitem: "", xqtygrn: 0, xrate: 0 }],
  });

  const [errors, setErrors] = useState({});
  const zid = localStorage.getItem("zid");
  const supplierRef = useRef(null);
  const itemRefs = useRef([]);
  const [searchResults, setSearchResults] = useState([]);
  const [itemDropdownPositions, setItemDropdownPositions] = useState({});

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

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
    const { name, value } = e.target;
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
  

  const handleDetailChange = (index, e, field) => {
    const { value } = e.target;
    const updatedProducts = [...formData.details];
    updatedProducts[index][field] = value;
    setFormData((prevData) => ({
      ...prevData,
      details: updatedProducts,
    }));
  };

  const handleDetailAdd = () => {
    setFormData((prevData) => ({
      ...prevData,
      details: [...prevData.details, { xitem: "", xqtygrn: 0, xrate: 0 }],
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
            top: parentScrollTop + triggerRect.bottom -25,
            left: parentScrollLeft + triggerRect.left - 285,
            width: triggerRect.width+100,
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
    // Recalculate dropdown positions on resize or scroll events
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

  const handleDetailRemove = (index) => {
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
          zauserid: '',
          ztime: '',
          xgrnnum: '',
          xcus: '',
          xcusdesc: '',
          xwh: '',
          xdate: '',
          xref: '',
          xnote: '',
        },
        details: [],
      });
    }
  };
  

  const handleSubmit = async (e) => {
    console.log("Form submitted!");
    e.preventDefault();
  
  
    const transformFormData = (formData) => ({
      xgrnnum:formData.heading.xgrnnum,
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
    console.log("Submitting Form Data:", requestBody);
  
    try {
      // Make the API call using Axios
      const response = await axiosInstance.post("/api/grn/createOrUpdate", requestBody, {
        headers: {
          "Content-Type": "application/json",
        },
      });
  
      console.log(response)
      const createdGrnNumber = response.data; 

      setFormData((prevFormData) => ({
        ...prevFormData,
        heading: {
          ...prevFormData.heading,
          xgrnnum: createdGrnNumber,
        },
      }));
  
      // Handle success
      alert(`Form submitted successfully! GRN Number: ${response.data}`);
      setErrors({}); // Clear errors if any
    } catch (error) {
      // Handle and log errors
      console.error("Error during form submission:", error);
  
      // Customize error messages
      if (error.response && error.response.data) {
        alert(`Error: ${error.response.data.message || "An error occurred."}`);
      } else {
        alert("Failed to submit the form. Please try again.");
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

    const apiSearchUrl = `api/products/${zid}/search?searchText=${query}&searchFields=xitem,xdesc,xunit`;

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


  const handleUpdate = async () => {
    if (!formData.xgrnnum) {
      alert("GRN number is required!");
      return;
    }

    setLoading(true);
    setResponseMessage("");


    const transformFormData = (formData) => ({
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
      const response = await axios.patch("api/grn/update", requestBody, {
        headers: { "Content-Type": "application/json" },
      });
      setResponseMessage(response.data);
    } catch (error) {
      console.error(error);
      setResponseMessage(
        error.response?.data || "An error occurred while updating GRN."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal open={true} onClose={onClose}>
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
        <IconButton
          onClick={onClose}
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
              {/* Supplier ID Field */}
              <TextField
                ref={supplierRef}
                id="xcus"
                name="Supplier"
                label="Supplier Code"
                size="small"
                value={formData.heading.xcus || ""}
                variant="outlined"
                fullWidth
                onChange={(e) => {
                  handleChange(e, "heading", "xcus");
                  const query = e.target.value;
                  const apiSearchUrl = `api/cacus/${zid}/search?searchText=${query}&searchFields=xcus,xorg,xmobile`;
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
              <TextField
                label="Supplier Name"
                name="heading.xcusdesc"
                value={formData.heading.xcusdesc}
                fullWidth
                size="small"
                InputProps={{
                  readOnly: true,
                }}
              />
            </Grid>
            <Grid item xs={6}>
              <XcodesDropdown
                id="xwh"
                name="xwh"
                label="Branch"
                type="Branch"
                onSelect={(value) => handleDropdownSelect("xwh", value)}
                value={formData.heading.xwh}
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
                label="Remarks"
                name="heading.xnote"
                value={formData.heading.xnote}
                fullWidth
                multiline
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xnote")}
              />
            </Grid>
          </Grid>

          <Typography variant="h6" mb={2}>
            Details
          </Typography>
          {formData.details.map((product, index) => {
            // Unique ref for each row
            const isDropdownOpen = dropdownState[index] || false;

            return (
              <Grid
                container
                spacing={1}
                alignItems="center"
                mb={1}
                key={index}
              >
                <Grid item xs={3}>
                  <TextField
                    ref={(el) => (itemRefs.current[index] = el)}
                    id={`xitem-${index}`}
                    name={`details[${index}].xitem`}
                    label="Item Code"
                    size="small"
                    value={formData.details[index].xitem || ""}
                    variant="outlined"
                    fullWidth
                    onChange={(e) => handleItemSearch(index, e)}
                    // onChange={(e) => {
                    //   const query = e.target.value;
                    //   const ref = itemRefs.current[index];
                    //   calculateDropdownPosition(ref, index);
                    //   const updatedProducts = [...formData.products];
                    //   updatedProducts[index].xitem = query;
                    //   setFormData((prevData) => ({
                    //     ...prevData,
                    //     products: updatedProducts,
                    //   }));
                    //   const apiSearchUrl = `api/products/${zid}/search?searchText=${query}&searchFields=xitem,xdesc,xunit`;
                    //   handleSearch(
                    //     e.target.value,
                    //     apiSearchUrl,
                    //     itemConfig,
                    //     setSearchResults,
                    //     (isOpen) => {
                    //       const newState = [...dropdownState];
                    //       newState[index] = isOpen;
                    //       setDropdownState(newState);
                    //     },
                    //     itemRefs.current[index],
                    //     { zid }
                    //   );
                    // }}
                  />
                </Grid>

                <Grid item xs={4}>
                  <TextField
                    label="Name"
                    type="text"
                    name={`details[${index}].xdesc`}
                    value={formData.details[index].xdesc || ""}
                    fullWidth
                    size="small"
                    InputProps={{
                      readOnly: true,
                    }}
                  />
                </Grid>
                <Grid item xs={2}>
                  <TextField
                    label="Quantity"
                    type="number"
                    name={`details[${index}].xqtygrn`}
                    value={product.xqtygrn || ""}
                    fullWidth
                    size="small"
                    onChange={(e) => handleDetailChange(index, e, "xqtygrn")}
                    error={Boolean(errors[`product[${index}].xqtygrn`])}
                    helperText={errors[`product[${index}].xqtygrn`] || ""}
                  />
                </Grid>
                <Grid item xs={2}>
                  <TextField
                    label="Rate"
                    type="number"
                    name={`details[${index}].xrate`}
                    value={product.xrate || ""}
                    fullWidth
                    size="small"
                    onChange={(e) => handleDetailChange(index, e, "xrate")}
                    error={Boolean(errors[`product[${index}].xrate`])}
                    helperText={errors[`product[${index}].xrate`] || ""}
                  />
                </Grid>

                <Grid item xs={1}>
                  <IconButton
                    onClick={() => handleDetailRemove(index)}
                    sx={{
                      fontSize: "2rem",
                    }}
                  >
                    <MdDeleteForever color="red" />
                  </IconButton>
                </Grid>
                <Grid item xs={3}>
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
                </Grid>
              </Grid>
            );
          })}

          <Grid container spacing={1} mb={4}>
            <Grid item xs={2}></Grid>
            <Grid item xs={9} />
            <Grid item xs={1}>
              <IconButton
                onClick={handleDetailAdd}
                sx={{
                  fontSize: "2rem", // Increase size
                }}
              >
                <MdAddCircleOutline color="green" />
              </IconButton>
            </Grid>
          </Grid>

          <Box sx={{ display: "flex", justifyContent: "center" ,gap:"20px" }}>
            <Button onClick={handleClearForm} type="" variant="outlined" color="warning">
              Clear
            </Button>
            <Button type="submit" variant="outlined" color="primary">
              Submit
            </Button>
            <Button type="submit" variant="outlined" color="primary">
              Confirm
            </Button>
          </Box>
        </form>
      </Box>
    </Modal>
  );
}
