"use client";
import React, {
  useCallback,
  useEffect,
  useLayoutEffect,
  useRef,
  useState,
} from "react";
import {
  TextField,
  Box,
  Checkbox,
  FormControlLabel,
  Button,
  Grid,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from "@mui/material";
import { useAuth } from "@/app/utils/authProvider";
import LoadingPage from "@/app/ui/sharedcomponent/LoadingPage";
import Caption from "@/app/utils/Caption";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import { handleSearch } from "@/app/utils/handleSearch";
import SortableList from "@/app/ui/components/SortableList";
import GenericList from "@/app/ui/sharedcomponent/GenericList";
import Swal from "sweetalert2";
import axiosInstance from "@/app/utils/axiosInstance";

const User = () => {
  const { authData } = useAuth();
  const { zid } = authData;

  const apiUrl = `api/users?zid=${zid}`;
  const [selectedItem, setSelectedItem] = useState(null);

  const [dropdownPosition, setDropdownPosition] = useState({ top: 0, left: 0 });
  const [staffDropdownPosition, setStaffDropdownPosition] = useState({
    top: 0,
    left: 0,
  });
  const [formData, setFormData] = useState({
    zid: zid,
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
  const [errors, setErrors] = useState({});
  const [isStaffOpen, setStaffOpen] = useState(false);
  const [updateCount, setUpdateCount] = useState(0);
  const triggerRef = useRef(null);
  const staffRef = useRef(null);

  const variant = "outlined";
  const apiBaseUrl = `api/users/search?zid=${parseInt(
    zid
  )}&searchtext={query}`;
  const apiStaffUrl = `api/employee/common/${parseInt(
    zid
  )}/search?searchText={query}&searchFields=xstaff,xname,xmobile`;
  const fieldConfig = [
    { header: "Login ID", field: "zemail" },
    { header: "Store", field: "xwh" },
    { header: "Role", field: "xrole" },
    { header: "Employee ID", field: "xstaff" },
  ];
  const staffConfig = [
    { header: "Employee ID", field: "xstaff" },
    { header: "Name", field: "xname" },
    { header: "Department", field: "xdeptname" },
  ];

  useLayoutEffect(() => {
    const handlePositionUpdate = () => {
      if (triggerRef.current) {
        const triggerRect = triggerRef.current.getBoundingClientRect();
        const parentScrollTop =
          document.documentElement.scrollTop || document.body.scrollTop;
        const parentScrollLeft =
          document.documentElement.scrollLeft || document.body.scrollLeft;

        if (triggerRect) {
          setDropdownPosition({
            top: parentScrollTop + triggerRect.bottom,
            left: parentScrollLeft + triggerRect.left,
            width: triggerRect.width + 300,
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
  }, [formData.zemail, isDropdownOpen, triggerRef]);

  useLayoutEffect(() => {
    const handlePositionUpdate = () => {
      if (staffRef.current) {
        const staffRect = staffRef.current.getBoundingClientRect();
        const parentScrollTop =
          document.documentElement.scrollTop || document.body.scrollTop;
        const parentScrollLeft =
          document.documentElement.scrollLeft || document.body.scrollLeft;

        if (staffRect) {
          setStaffDropdownPosition({
            top: parentScrollTop + staffRect.bottom,
            left: parentScrollLeft + staffRect.left,
            width: staffRect.width + 300,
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
  }, [formData.xstaff, isDropdownOpen, staffRef]);

  const handleItemSelect = useCallback((item) => {
    setSelectedItem(item);
  }, []);

  useEffect(() => {
    if (selectedItem) {
      setFormData({
        ...selectedItem,
      });
    }
  }, [selectedItem]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => {
      if (prev[name] !== value) {
        return { ...prev, [name]: value };
      }
      return prev;
    });
  };

  const handleCheckboxChange = (event) => {
    const isChecked = event.target.checked;
    setFormData((prevState) => ({
      ...prevState,
      zid: zid,
      zactive: isChecked ? 1 : 0,
    }));
  };

  const handleResultClick = (result) => {
    setFormData((prev) => ({
      ...prev,
      ...result,
      zid,
      zactive: parseInt(result.zactive) === 1,
    }));
    setDropdownOpen(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    console.log(formData);
    try {
      const response = await axiosInstance.post("/api/users", formData, {
        headers: {
          "Content-Type": "application/json",
        },
      });

      setUpdateCount((prevCount) => prevCount + 1);

      Swal.fire({
        title: "Process Done",
        text: "Done",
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

  const handleStaffClick = (result) => {
    setFormData((prev) => ({
      ...prev,
      ...result,
      zid,
      zactive: parseInt(result.zactive) === 1,
    }));
    setStaffOpen(false);
  };

  const handleDelete = async () => {
    try {
      const response = await axiosInstance.delete(
        `/api/users/${formData.zid}/${formData.zemail}`,
        {
          method: "DELETE",
        }
      );
      setUpdateCount((prevCount) => prevCount + 1);

      if (response.status === 204) {
        alert("Deleted successfully!");
      } else if (response.status === 404) {
        alert("Record not found!");
      } else {
        alert("Failed to delete! Something went wrong.");
      }
    } catch (error) {
      console.error("Error while deleting:", error);
      alert("Error occurred while deleting the record.");
    }
  };

const handleClear = () => {
  if (window.confirm("Are you sure you want to clear the form?")) {
    setFormData(prev => ({
      ...prev,
     zid: zid,
    zemail: "",
    xpassword: "",
    xrole: "",
    xwh: "",
    xstaff: "",
    zactive: false,
    }));
  }
};


  const handleDropdownSelect = (fieldName, value) => {
    setFormData((prevState) => ({
      ...prevState,
      [fieldName]: value,
    }));
  };

  return (
    <div className="grid grid-cols-12 gap-5">
      <Box
        sx={{
          gridColumn: "span 6",
          borderRadius: "8px",
        }}
      >
        <div className="shadow-lg rounded">
          <div className="w-full  mx-auto">
            <Caption title="User Entry" />
            <Box
              component="form"
              sx={{
                "& > :not(style)": { my: 2 },
                mx: "auto",
                gap: 3,
                borderRadius: 2,
                bgcolor: "background.paper", // Soft background color
                boxShadow: 1, // Soft shadow for depth
                padding: 3, // Added padding to the form container
                maxWidth: "600px", // Limiting form width for better layout
              }}
              autoComplete="off"
              onSubmit={handleSubmit}
            >
              <Box
                display="grid"
                gridTemplateColumns="repeat(2, 1fr)"
                gap={3}
                mb={3}
              >
                <DynamicDropdown
                  isOpen={isDropdownOpen}
                  onClose={() => setDropdownOpen(false)}
                  triggerRef={triggerRef}
                  data={searchResults}
                  dropdownPosition={dropdownPosition}
                  headers={fieldConfig.map((config) => config.header)}
                  onSelect={handleResultClick}
                  dropdownWidth={800}
                  dropdownHeight={400}
                />
                <TextField
                  ref={triggerRef}
                  id="zemail"
                  name="zemail"
                  label="Login ID"
                  size="small"
                  value={formData.zemail || ""}
                  variant="outlined" // A cleaner and more modern outline variant
                  fullWidth
                  onChange={(e) => {
                    handleChange(e);
                    handleSearch(
                      e.target.value,
                      apiBaseUrl,
                      fieldConfig,
                      setSearchResults,
                      setDropdownOpen,
                      triggerRef
                    );
                  }}
                  sx={{ gridColumn: "span 1" }}
                />

                <TextField
                  id="xpassword"
                  name="xpassword"
                  label="Password"
                  type="password"
                  size="small"
                  value={formData.xpassword || ""}
                  variant="outlined"
                  fullWidth
                  onChange={handleChange}
                  sx={{ gridColumn: "span 1" }}
                />
              </Box>

              <Box
                display="grid"
                gridTemplateColumns="repeat(2, 1fr)"
                gap={3}
                mb={3}
              >
                <FormControl
                  fullWidth
                  size="small"
                  variant="outlined"
                  sx={{ gridColumn: "span 1" }}
                >
                  <InputLabel id="xrole-label">Role</InputLabel>
                  <Select
                    id="xrole"
                    name="xrole"
                    labelId="xrole-label"
                    value={formData.xrole || ""}
                    onChange={handleChange}
                    label="Role"
                  >
                    <MenuItem value="ADMIN">Admin</MenuItem>
                    <MenuItem value="USER">User</MenuItem>
                    <MenuItem value="GUEST">Guest</MenuItem>
                    
                  </Select>
                </FormControl>
                
                <XcodesDropdown
                  id="xwh"
                  name="xwh"
                  variant="outlined"
                  label="Store"
                  size="small"
                  type="Store"
                  apiUrl={apiBaseUrl}
                  onSelect={(value) => handleDropdownSelect("xwh", value)}
                  value={formData.xwh || ""}
                  defaultValue=""
                />
              </Box>

              <Box
                display="grid"
                gridTemplateColumns="repeat(2, 1fr)"
                gap={3}
                mb={3}
              >
                <TextField
                  id="xstaff"
                  ref={staffRef}
                  name="xstaff"
                  label="Employee ID"
                  size="small"
                  value={formData.xstaff || ""}
                  variant="outlined"
                  fullWidth
                  onChange={(e) => {
                    handleChange(e);
                    handleSearch(
                      e.target.value,
                      apiStaffUrl,
                      staffConfig,
                      setStaffResult,
                      setStaffOpen,
                      staffRef,
                      setDropdownPosition
                    );
                  }}
                  sx={{ gridColumn: "span 1" }}
                />
                <DynamicDropdown
                  isOpen={isStaffOpen}
                  onClose={() => setStaffOpen(false)}
                  triggerRef={staffRef}
                  dropdownPosition={staffDropdownPosition}
                  data={staffResult}
                  headers={staffConfig.map((config) => config.header)}
                  onSelect={handleStaffClick}
                  dropdownWidth={800}
                  dropdownHeight={400}
                />
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={formData.zactive || false}
                      onChange={handleCheckboxChange}
                      name="Activate?"
                      disableRipple
                      color="primary"
                    />
                  }
                  label="Active?"
                  sx={{ gridColumn: "span 1" }}
                />
              </Box>

              <Box display="flex" justifyContent="space-between" mt={4}>
                <Button
                  type="submit"
                  variant="contained"
                  color="primary"
                  sx={{
                    borderRadius: "20px", // Rounded corners for a modern look
                    "&:hover": {
                      bgcolor: "primary.dark", // Darker shade on hover
                    },
                  }}
                >
                  Save
                </Button>
                <Button
                  variant="contained"
                  color="warning"
                  onClick={handleDelete}
                  sx={{
                    borderRadius: "20px",
                    "&:hover": {
                      bgcolor: "warning.dark",
                    },
                  }}
                >
                  Delete
                </Button>
                <Button
                  variant="outlined"
                  color="secondary"
                  onClick={handleClear}
                  sx={{
                    borderRadius: "20px",
                    "&:hover": {
                      bgcolor: "secondary.main",
                      color: "white", // Change text color on hover
                    },
                  }}
                >
                  Clear
                </Button>
              </Box>
            </Box>
          </div>
        </div>
      </Box>
      <Box
        sx={{
          gridColumn: "span 6",
          borderRadius: "8px",
        }}
      >
        <GenericList
          apiUrl={apiUrl}
          caption="User List"
          columns={[
            { field: "zemail", title: "User ID" },
            { field: "xstaff", title: "Employee ID" },
            { field: "xwh", title: "Store" },
            { field: "xrole", title: "Role" },
          ]}
          onItemSelect={handleItemSelect}
          onRefresh={updateCount}
          additionalParams={{ someParam: "value" }}
          captionFont="1rem"
          bodyFont="0.875rem"
          xclass="custom-class"
        />
      </Box>
    </div>
  );
};

export default User;
