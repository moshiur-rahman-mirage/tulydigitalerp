import React, { useState, useEffect } from "react";
import {
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  CircularProgress,
  FormHelperText,
} from "@mui/material";
import axiosInstance from "@/app/utils/axiosInstance";

const XcodesDropdown = ({
  value, // Value passed down from parent
  label,
  type,
  onSelect,
  fontWeight = 400,
  defaultValue = "",
  helperText,
  error,
  fontSize = "0.875rem",
  captionSize = "0.875rem",
}) => {
  const zid = localStorage.getItem("zid");
  const [options, setOptions] = useState([]); // Store options fetched from API
  const [loading, setLoading] = useState(false); // Show loading indicator
  const [selectedValue, setSelectedValue] = useState(defaultValue); // Track selected value
  const [open, setOpen] = useState(false); // Track dropdown open/close state

  // Fetch options dynamically based on type
  useEffect(() => {
    const fetchOptions = async () => {
      setLoading(true);
      try {
        const response = await axiosInstance.get(
          `api/xcodes/search?zid=${zid}&xtype=${type}`
        );

        
        const data = response.data || [];
        setOptions(data); // Update state with API response
      } catch (error) {
        console.error(`Error fetching ${type} options:`, error);
      } finally {
        setLoading(false); // Hide loading indicator
      }
    };

    if (type) fetchOptions(); // Fetch only if type is provided
  }, [type, zid]); // Add zid and type as dependencies

  useEffect(() => {
    if (value !== undefined) {
      setSelectedValue(value); // Ensure the `value` prop is applied correctly
    }
  }, [value]);

  // Handle selection change
  const handleChange = (event) => {
    const newValue = event.target.value;
    setSelectedValue(newValue); // Update selected value
    setOpen(false); // Close the dropdown
    if (onSelect) onSelect(newValue); // Call parent callback
  };

  return (
    <FormControl fullWidth variant="outlined" size="small" error={error}>
      <InputLabel
        sx={{
        //   fontSize: "1rem",
        //   fontWeight: fontWeight,
        }}
      >
        {label}
      </InputLabel>

      {loading ? (
        <CircularProgress
          size={24}
          sx={{
            margin: "auto",
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
          }}
        />
      ) : (
        <Select
          value={selectedValue || ""} // Use selectedValue for the dropdown value
          onChange={handleChange}
          onClose={() => setOpen(false)} // Ensure dropdown closes on item select or outside click
          onOpen={() => setOpen(true)} // Track dropdown open state
          open={open} // Control open/close state programmatically
          label={label}
        //   sx={{
        //     "& .MuiMenuItem-root": {
        //       fontSize,
        //     },
        //     fontSize,
        //   }}
        >
          <MenuItem value="">
            <span style={{ fontSize }}>&nbsp;</span>{" "}
          </MenuItem>
          {options.map((option, index) => (
            <MenuItem
              key={index}
              value={option.xcode} // Use xcode as the value
              sx={{
                fontSize,
              }}
            >
              {option.xcode}-{option.xlong}
            </MenuItem>
          ))}
        </Select>
      )}

      {error && helperText && (
        <FormHelperText sx={{ color: "red", fontSize: captionSize }}>
          {helperText}
        </FormHelperText>
      )}
    </FormControl>
  );
};

export default XcodesDropdown;
