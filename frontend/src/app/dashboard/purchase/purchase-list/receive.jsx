"use client";
import React, { useState, useRef } from "react";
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
import SupWithDropdown from "@/app/ui/components/SupWithDropdown";
import ItemWithDropdown from "@/app/ui/components/ItemWithDropdown";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import { handleSearch } from "@/app/utils/handleSearch";

export default function ProductReceiveForm({ onClose }) {
  const [supDropdownOpen, setSupDropdownOpen] = useState("");
  const [itemDropdownOpen, setItemDropdownOpen] = useState("");
  const [formData, setFormData] = useState({
    heading: {
      xgrnnum: "",
      xcus: "",
      xcusdesc: "",
      xwh: "",
      xdate: "",
      xref: "",
      xrem: "",
    },
    products: [{ xitem: "", xqtygrn: 0, xrate: 0 }],
  });

  const [errors, setErrors] = useState({});
  const zid = localStorage.getItem("zid");
  const supplierRef = useRef(null);
  const itemRef = useRef(null);
  const [searchResults, setSearchResults] = useState([]);
  const [dropdownPosition, setDropdownPosition] = useState({ top: 0, left: 0 });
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
  const handleChange = (e) => {
    // console.log(e.target)
    const { name, value } = e.target;
    setFormData((prev) => {
      if (prev[name] !== value) {
        return { ...prev, [name]: value };
      }
      return prev;
    });
  };
  const handleResultClick = (result) => {
    setFormData((prev) => ({
      ...prev,
      ...result,
      zid,
    }));
    setSupDropdownOpen(false);
  };
  const handleDropdownSelect = (fieldName, value) => {
    setFormData((prevState) => ({
      ...prevState,
      [fieldName]: value,
    }));
  };
  const handleProductChange = (index, e, field) => {
    const { value } = e.target;
    const updatedProducts = [...formData.products];
    updatedProducts[index][field] = value;
    setFormData((prevData) => ({
      ...prevData,
      products: updatedProducts,
    }));
  };

  const handleProductAdd = () => {
    setFormData((prevData) => ({
      ...prevData,
      products: [...prevData.products, { xitem: "", xqtygrn: 0, xrate: 0 }],
    }));
  };

  const handleProductRemove = (index) => {
    const updatedProducts = formData.products.filter((_, idx) => idx !== index);
    setFormData((prevData) => ({
      ...prevData,
      products: updatedProducts,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const validationErrors = validateForm();
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    const payload = {
      zid,
      heading: formData.heading,
      products: formData.products.map((product) => ({
        xitem: product.xitem,
        xqtygrn: product.xqtygrn,
        xrate: product.xrate,
      })),
    };

    try {
      console.log("Submitting Form Data:", payload);

      const response = await fetch("/api/submit-product-receive", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        throw new Error(`Error: ${response.statusText}`);
      }

      const result = await response.json();
      console.log("API Response:", result);

      // Handle success
      alert("Form submitted successfully!");
      setFormData({
        heading: {
          xgrnnum: "",
          xcus: "",
          xcusdesc: "",
          xwh: "",
          xdate: "",
          xref: "",
          xrem: "",
        },
        products: [{ xitem: "", xqtygrn: 0, xrate: 0 }],
      });
      setErrors({});
    } catch (error) {
      console.error("Error during form submission:", error);
      alert("Failed to submit the form. Please try again.");
    }
  };

  const validateForm = () => {
    const errors = {};
    const { heading, products } = formData;

    // Heading Validation
    if (!heading.xcus) errors.xcus = "Supplier ID is required";
    if (!heading.xdate) errors.xdate = "Date is required";
    if (!heading.xwh) errors.xwh = "Store is required";

    // Product Validation
    products.forEach((product, index) => {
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

        <form onSubmit={handleSubmit}>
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
                disabled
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
                  handleChange(e);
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
            <Grid item xs={6}>
              <TextField
                label="Remarks"
                name="heading.xrem"
                value={formData.heading.xrem}
                fullWidth
                size="small"
                onChange={(e) => handleInputChange(e, "heading", "xrem")}
              />
            </Grid>
          </Grid>

          <Typography variant="h6" mb={2}>
            Product Section
          </Typography>
          {formData.products.map((product, index) => (
            <Grid container spacing={2} alignItems="center" mb={2} key={index}>
              <Grid item xs={4}>
                <DynamicDropdown
                  isOpen={itemDropdownOpen}
                  onClose={() => setItemDropdownOpen(false)}
                  triggerRef={itemRef}
                  data={searchResults}
                  headers={itemConfig.map((config) => config.header)}
                  onSelect={handleResultClick}
                  dropdownWidth={800}
                  dropdownHeight={400}
                />

                <TextField
                  ref={itemRef}
                  id="xitem"
                  name="Item"
                  label="Item Code"
                  size="small"
                  value={formData.xitem || ""}
                  variant="outlined"
                  fullWidth
                  onChange={(e) => {
                    handleChange(e);
                    const query = e.target.value;
                    const apiSearchUrl = `api/products/${zid}/search?searchText=${query}&searchFields=xitem,xdesc,xunit`;
                    handleSearch(
                      e.target.value,
                      apiSearchUrl,
                      itemConfig,
                      setSearchResults,
                      setItemDropdownOpen,
                      itemRef,
                      setDropdownPosition,
                      { zid }
                    );
                  }}
                />
              </Grid>
              <Grid item xs={3}>
                <TextField
                  label="Quantity"
                  type="number"
                  name={`products[${index}].xqtygrn`}
                  value={product.xqtygrn}
                  fullWidth
                  size="small"
                  onChange={(e) => handleProductChange(index, e, "xqtygrn")}
                  error={Boolean(errors[`product[${index}].xqtygrn`])}
                  helperText={errors[`product[${index}].xqtygrn`]}
                />
              </Grid>
              <Grid item xs={3}>
                <TextField
                  label="Rate"
                  type="number"
                  name={`products[${index}].xrate`}
                  value={product.xrate}
                  fullWidth
                  size="small"
                  onChange={(e) => handleProductChange(index, e, "xrate")}
                  error={Boolean(errors[`product[${index}].xrate`])}
                  helperText={errors[`product[${index}].xrate`]}
                />
              </Grid>
              <Grid item xs={2}>
                <IconButton onClick={() => handleProductRemove(index)}>
                  <MdDeleteForever color="red" />
                </IconButton>
              </Grid>
            </Grid>
          ))}
          <Button
            startIcon={<MdAddCircleOutline />}
            variant="outlined"
            onClick={handleProductAdd}
            sx={{ mb: 3 }}
          >
            Add Product
          </Button>

          <Box sx={{ display: "flex", justifyContent: "center" }}>
            <Button type="submit" variant="contained" color="primary">
              Submit
            </Button>
          </Box>
        </form>
      </Box>
    </Modal>
  );
}
