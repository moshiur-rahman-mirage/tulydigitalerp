"use client";
import React, { useCallback, useEffect, useLayoutEffect, useRef, useState } from "react";
import {
  TextField,
  Box,
  Checkbox,
  FormControlLabel,
  Button,
  Grid,
  FormControl,
} from "@mui/material";
import { useAuth } from "@/app/utils/authProvider";
import Caption from "@/app/utils/Caption";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import Swal from "sweetalert2";
import axiosInstance from "@/app/utils/axiosInstance";
import GenericList from "@/app/ui/sharedcomponent/GenericList";
import { handleSearch } from "@/app/utils/handleSearch";

const User = () => {
  const { authData } = useAuth();
  const { zid } = authData;

  const apiUrl = `api/users?zid=${zid}`;
  const [selectedItem, setSelectedItem] = useState(null);
  const [dropdownPosition, setDropdownPosition] = useState({ top: 0, left: 0 });
  const [staffDropdownPosition, setStaffDropdownPosition] = useState({ top: 0, left: 0 });
  const [formData, setFormData] = useState({
    zid,
    zemail: "",
    xpassword: "",
    xrole: "",
    xwh: "",
    xstaff: "",
    zactive: false,
  });
  const [searchResults, setSearchResults] = useState([]);
  const [staffResult, setStaffResult] = useState([]);
  const [isDropdownOpen, setDropdownOpen] = useState(false);
  const [isStaffOpen, setStaffOpen] = useState(false);
  const [updateCount, setUpdateCount] = useState(0);
  const triggerRef = useRef(null);
  const staffRef = useRef(null);

  const fieldConfig = [
    { header: "Login ID", field: "zemail" },
    { header: "Store", field: "xwh" },
    // { header: "Role", field: "xrole" },
    { header: "Employee ID", field: "xstaff" },
  ];

  const staffConfig = [
    { header: "Employee ID", field: "xstaff" },
    { header: "Name", field: "xname" },
    { header: "Department", field: "xdeptname" },
  ];

  // Position updates for dropdowns
  const updateDropdownPosition = (ref, setter) => {
    if (ref.current) {
      const rect = ref.current.getBoundingClientRect();
      const scrollTop = document.documentElement.scrollTop || document.body.scrollTop;
      const scrollLeft = document.documentElement.scrollLeft || document.body.scrollLeft;
      setter({
        top: scrollTop + rect.bottom,
        left: scrollLeft + rect.left,
        width: rect.width + 300,
      });
    }
  };
useEffect(() => {
  if (selectedItem) {
    setFormData(prev => ({
      ...prev,
      ...selectedItem,
      zid,
      zactive: parseInt(selectedItem.zactive) === 1,
    }));
  }
}, [selectedItem, zid]);

  useLayoutEffect(() => {
    updateDropdownPosition(triggerRef, setDropdownPosition);
    const handler = () => updateDropdownPosition(triggerRef, setDropdownPosition);
    window.addEventListener("resize", handler);
    window.addEventListener("scroll", handler);
    return () => {
      window.removeEventListener("resize", handler);
      window.removeEventListener("scroll", handler);
    };
  }, [formData.zemail, isDropdownOpen]);

  useLayoutEffect(() => {
    updateDropdownPosition(staffRef, setStaffDropdownPosition);
    const handler = () => updateDropdownPosition(staffRef, setStaffDropdownPosition);
    window.addEventListener("resize", handler);
    window.addEventListener("scroll", handler);
    return () => {
      window.removeEventListener("resize", handler);
      window.removeEventListener("scroll", handler);
    };
  }, [formData.xstaff, isDropdownOpen]);

  const handleResultClick = useCallback((result) => {
    setFormData((prev) => ({ ...prev, ...result, zid, zactive: parseInt(result.zactive) === 1 }));
    setDropdownOpen(false);
  }, [zid]);

  const handleStaffClick = useCallback((result) => {
    setFormData((prev) => ({ ...prev, ...result, zid, zactive: parseInt(result.zactive) === 1 }));
    setStaffOpen(false);
  }, [zid]);

  const handleChange = (e) => setFormData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  const handleCheckboxChange = (e) => setFormData((prev) => ({ ...prev, zactive: e.target.checked ? 1 : 0 }));

  const handleDropdownSelect = (fieldName, value) => setFormData((prev) => ({ ...prev, [fieldName]: value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      // Backend login only accepts zactive "1"; the checkbox state may be a boolean or a number.
      const zactive = formData.zactive === true || String(formData.zactive) === "1" ? "1" : "0";
      await axiosInstance.post("/api/users", { ...formData, zactive }, { headers: { "Content-Type": "application/json" } });
      setUpdateCount((prev) => prev + 1);
      Swal.fire({ title: "Success", text: "User saved successfully!", icon: "success" });
    } catch (error) {
      console.log(error)
      Swal.fire({ title: "Error", text: error?.response?.data || "Submission failed", icon: "error" });
    }
  };

  const handleDelete = async () => {
    if (!window.confirm("Are you sure you want to delete this user?")) return;
    try {
      await axiosInstance.delete(`/api/users/${formData.zid}/${formData.zemail}`);
      setUpdateCount((prev) => prev + 1);
      Swal.fire({ title: "Deleted", text: "User deleted successfully", icon: "success" });
    } catch (error) {
      Swal.fire({ title: "Error", text: "Deletion failed", icon: "error" });
    }
  };

  const handleClear = () => {
    if (!window.confirm("Clear the form?")) return;
    setFormData({ zid, zemail: "", xpassword: "", xwh: "", xstaff: "", zactive: false });
  };

  return (
    <Box className="grid grid-cols-12 gap-6">
      {/* Form Section */}
      <Box
        sx={{
          gridColumn: "span 6",
          borderRadius: 3,
          boxShadow: 3,
          p: 4,
          bgcolor: "background.paper",
        }}
      >
        <Caption title="User Entry" sx={{ mb: 2, fontWeight: 600, fontSize: "1.3rem" }} />
        <Box component="form" onSubmit={handleSubmit} sx={{ display: "grid", gap: 3 }}>
          {/* Email & Password */}
          <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3}>
            <TextField
              ref={triggerRef}
              id="zemail"
              name="zemail"
              label="Login ID"
              size="small"
              value={formData.zemail}
              variant="standard"
              fullWidth
              onChange={(e) => {
                handleChange(e);
                handleSearch(e.target.value, `api/users/search?zid=${parseInt(zid)}&searchtext={query}`, fieldConfig, setSearchResults, setDropdownOpen, triggerRef);
              }}
            />
            <TextField
              id="xpassword"
              name="xpassword"
              label="Password"
              type="password"
              size="small"
              value={formData.xpassword}
              variant="standard"
              fullWidth
              onChange={handleChange}
            />
          </Box>

          {/* Staff & Store */}
          <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3}>
            <TextField
              ref={staffRef}
              id="xstaff"
              name="xstaff"
              label="Employee ID"
              size="small"
              value={formData.xstaff}
              variant="standard"
              fullWidth
              onChange={(e) => {
                handleChange(e);
                handleSearch(e.target.value, `api/employee/common/${parseInt(zid)}/search?searchText={query}&searchFields=xstaff,xname,xmobile`, staffConfig, setStaffResult, setStaffOpen, staffRef, setStaffDropdownPosition);
              }}
            />
            <XcodesDropdown
              id="xwh"
              name="xwh"
             variant="standard"
              label="Store"
              size="small"
              type="Store"
              apiUrl={`api/users/search?zid=${zid}`}
              onSelect={(value) => handleDropdownSelect("xwh", value)}
              value={formData.xwh}
            />
          </Box>

          {/* Active Checkbox */}
          <FormControlLabel
            control={<Checkbox checked={!!formData.zactive} onChange={handleCheckboxChange} />}
            label="Active?"
          />

          {/* Buttons */}
          <Box display="flex" justifyContent="space-between" mt={2}>
            <Button type="submit" variant="contained" sx={{ borderRadius: 2, px: 4 }}>Save</Button>
            <Button variant="contained" color="error" onClick={handleDelete} sx={{ borderRadius: 2, px: 4 }}>Delete</Button>
            <Button variant="outlined" onClick={handleClear} sx={{ borderRadius: 2, px: 4 }}>Clear</Button>
          </Box>
        </Box>

        {/* Dynamic Dropdowns */}
        <DynamicDropdown isOpen={isDropdownOpen} onClose={() => setDropdownOpen(false)} triggerRef={triggerRef} data={searchResults} dropdownPosition={dropdownPosition} headers={fieldConfig.map(f => f.header)} onSelect={handleResultClick} dropdownWidth={800} dropdownHeight={400} />
        <DynamicDropdown isOpen={isStaffOpen} onClose={() => setStaffOpen(false)} triggerRef={staffRef} data={staffResult} dropdownPosition={staffDropdownPosition} headers={staffConfig.map(f => f.header)} onSelect={handleStaffClick} dropdownWidth={800} dropdownHeight={400} />
      </Box>

      {/* List Section */}
      <Box
        sx={{
          gridColumn: "span 6",
          borderRadius: 3,
          boxShadow: 3,
          p: 4,
          bgcolor: "background.paper",
        }}
      >
        <GenericList
          apiUrl={apiUrl}
          caption="User List"
          columns={[
            { field: "zemail", title: "User ID" },
            { field: "xstaff", title: "Employee ID" },
            { field: "xwh", title: "Store" },
            // { field: "xrole", title: "Role" },
          ]}
          onItemSelect={(item) => setSelectedItem(item)}
          onRefresh={updateCount}
          captionFont="1rem"
          bodyFont="0.875rem"
          xclass="custom-class"
        />
      </Box>
    </Box>
  );
};

export default User;
