"use client";

import React, { useEffect, useRef, useState } from "react";
import {
  Box,
  TextField,
  List,
  ListItem,
  Button,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from "@mui/material";
import axiosInstance from "@/app/utils/axiosInstance";
import { useAuth } from "@/app/utils/authProvider";
import Caption from "@/app/utils/Caption";
import BesicList from "./BesicList";
import LoadingPage from "./LoadingPage";
import Swal from "sweetalert2";

const BesicXcodes = ({ title, xtype }) => {
  const variant = "outlined";
  const inputRef = useRef(null);
  const [count, setCount] = useState(0);
  const formRef = useRef(null);
  const [searchResults, setSearchResults] = useState([]);
  const [isListOpen, setListOpen] = useState(false);
  const [dropdownPosition, setDropdownPosition] = useState({ top: 0, left: 0 });
  const [loading, setLoading] = useState(true);
  const [refreshList, setRefreshList] = useState(() => () => {});
  const { authData } = useAuth();
  const {zid}=authData

  const [formData, setFormData] = useState({
    zid: zid,
    xtype: "",
    xcode: "",
  });

  useEffect(() => {
    if (zid) {
      setLoading(false);
      refreshList();
    }
  }, [zid, formData.xtype]);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (formRef.current && !formRef.current.contains(event.target)) {
        setListOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));

    if (name === "xcode") {
      fetchSearchResults(value);
    }
  };

  const fetchSearchResults = async (query) => {
    if (!query) {
      setSearchResults([]);
      setListOpen(false);
      return;
    }
    try {
      const response = await axiosInstance.get(
        `/api/xcodes/search?zid=${parseInt(zid)}&xtype=${formData.xtype}&searchText=${query}`
      );
      setSearchResults(response.data);
      setListOpen(true);

      if (inputRef.current) {
        const rect = inputRef.current.getBoundingClientRect();
        setDropdownPosition({
          top: rect.bottom + window.scrollY,
          left: rect.left + window.scrollX,
        });
      }
    } catch (error) {
      console.error("Error fetching search results:", error);
    }
  };

  const handleResultClick = (result) => {
    setFormData({
      zid: zid,
      xcode: result.xcode,
      xtype: result.xtype,
    });
    setListOpen(false);
  };

  const handleAction = async (method) => {
    const endpoint = `/api/xcodes`;
    const data = { ...formData, zid };

    try {
      await axiosInstance({
        method,
        url: endpoint,
        data,
      });
      if (method === "DELETE") {
        setFormData({
          zid: zid,
          xcode: "",
          xtype: formData.xtype,
        });
        Swal.fire({
          icon: "success",
          title: "Deleted!",
          text: "The item was successfully deleted.",
        });
      } else if (method === "POST") {
        Swal.fire({
          icon: "success",
          title: "Saved!",
          text: "The item was successfully Saved.",
        });
      }
      refreshList();
      setCount((prev) => prev + 1);
    } catch (error) {
      console.error("Error handling action:", error);
    }
  };

  const handleKeyDown = (event) => {
    if (event.key === "Enter") {
      event.preventDefault(); 
      handleAction('POST');
    }
  };

  return (
    <div className="grid grid-cols-12 gap-3">
      <div className="col-span-11 gap-5 flex flex-col">
        {/* Form Section */}
        <div className="border shadow-lg border-gray-500 rounded ">
          <div className="w-full px-2 py-2 mx-auto">
            <Caption title="Code Entry" />
            <Box
              component="form"
              onKeyDown={handleKeyDown}
              sx={{
                display: "grid",
                gap: 2,
                gridTemplateColumns: "repeat(6, 1fr)",
                borderRadius: 2,
                bgcolor: "white",
                paddingTop: 1,
              }}
              noValidate
              autoComplete="off"
            >
              <TextField
                ref={inputRef}
                id="xcode"
                name="xcode"
                label="Name"
                value={formData.xcode}
                onChange={handleChange}
                variant={variant}
                sx={{ gridColumn: "span 4" }}
                size="small"
              />
              <FormControl
                variant="outlined"
                size="small"
                fullWidth
                sx={{ gridColumn: "span 1" }}
              >
                <InputLabel>Type</InputLabel>
                <Select
                  name="xtype"
                  label="Type"
                  value={formData.xtype || ""} // Ensures the default value is an empty string
                  onChange={handleChange}
                >
                  <MenuItem value="">Select One</MenuItem>
                  <MenuItem value="Product Group">Product Group</MenuItem>
                  <MenuItem value="Product Category">Product Category</MenuItem>
                  <MenuItem value="Product Unit">Product Unit</MenuItem>
                  <MenuItem value="Store">Store</MenuItem>
                  <MenuItem value="Department">Department</MenuItem>
                  <MenuItem value="Designation">Designation</MenuItem>
                  <MenuItem value="Status">Status</MenuItem>
                  {/* <MenuItem value="Customer Group">Customer Group</MenuItem>
                  <MenuItem value="Supplier Group">Supplier Group</MenuItem> */}
                </Select>
              </FormControl>

              <Box
                sx={{
                  gridColumn: "span 1",
                  display: "flex",
                  justifyContent: "center",
                  alignItems: "center",
                  gap: 2,
                }}
              >
                <Button onClick={() => handleAction("POST")} variant="outlined">
                  Save
                </Button>
                <Button
                  onClick={() => handleAction("DELETE")}
                  variant="outlined"
                  color="error"
                >
                  Delete
                </Button>
              </Box>
            </Box>
          </div>
        </div>

        {/* List Section */}
        <div className="border shadow-lg border-gray-500 rounded p-2 py-1">
          <Caption title={`List of ${formData.xtype}`} />
          <BesicList
            xtype={formData.xtype}
            zid={zid}
            onItemSelect={(item) =>
              setFormData({ xcode: item.xcode, xtype: item.xtype })
            }
            style={{ marginTop: "1px" }}
            count={count}
            onRefresh={(fetchData) => setRefreshList(() => fetchData)}
          />
        </div>
      </div>
    </div>
  );
};

export default BesicXcodes;
