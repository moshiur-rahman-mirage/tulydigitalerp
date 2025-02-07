"use client";

import { useState, useEffect, useRef, useLayoutEffect } from "react";
import {
  Button,
  TextField,
  Box,
  Typography,
  Modal,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from "@mui/material";
import SortableList from "@/app/ui/components/SortableList";

import axiosInstance from "@/app/utils/axiosInstance";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import EmpUpdate from "./EmpUpdate";
import { handleSearch } from "@/app/utils/handleSearch";
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";

export default function Item() {
  const zid = parseInt(localStorage.getItem("zid"));
  const supRef = useRef(null);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isReceiveUpdateModalOpen, setIsReceiveUpdateModalOpen] =
    useState(false);
  const [selectedTrnNumber, setSelectedTrnNumber] = useState(null);
  const [trnData, setTrnData] = useState(null);
  const [filters, setFilters] = useState({
    xstaff: "",
    xdeptname: "",
    xdesignation: "",
  });
  const [searchResults, setSearchResults] = useState([]);

  const [empDropdownOpen, setEmpDropdownOpen] = useState(false);
  const [additionalParams, setAdditionalParams] = useState({});
  const [searchClicked, setSearchClicked] = useState(0);
  const [filteredData, setFilteredData] = useState([]);
  const apiUrl = `api/employee/filteredEmployee/${parseInt(zid)}`;
  const [pageSize, setPageSize] = useState(10);
  const [localSearch, setLocalSearch] = useState("");

  const empConfig = [
    { field: "xstaff", title: "Employee ID" },
    { field: "xname", title: "Name" },
    { field: "xdeptname", title: "Department" },
    { field: "xdesignation", title: "Designation" },
    { field: "xmobile", title: "Mobile" },
    { field: "xmadd", title: "Address" },
  ];

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

  const handleLocalSearchChange = (event) => {
    const searchValue = event.target.value.toLowerCase();
    setLocalSearch(searchValue);
  };

  const handlePageSizeChange = (event) => {
    setPageSize(event.target.value);
  };

  const handleUpdate = async (row) => {
    setSelectedTrnNumber(row.xstaff);

    try {
      const response = await axiosInstance.get(
        `/api/employee/${zid}/transaction?column=xstaff&transactionNumber=${row.xstaff}`
      );

      setTrnData(response.data);

      setIsReceiveUpdateModalOpen(true);
    } catch (error) {
      console.error("Failed to fetch GRN data:", error);
    }
  };

  const handleOpenModal = () => setIsModalOpen(true);
  const handleCloseModal = () => {
    setSearchClicked((prev) => prev + 1);
    setIsModalOpen(false);
  };

  const handlePrintPdf = (row) => {};

  const handleReceiveUpdateCloseModal = () => {
    setIsReceiveUpdateModalOpen(false);
    setSearchClicked((prev) => prev + 1);
  };

  const handleFilterChange = (field, value) => {
    setFilters((prevFilters) => ({
      ...prevFilters,
      [field]: value,
    }));
  };

  const handleResultClick = (result) => {
    setFilters((prevFilters) => ({
      ...prevFilters,
      xstaff: result.xstaff,
    }));
    setEmpDropdownOpen(false);
  };

  const handleDropdownSelect = (field, value) => {
    setFilters((prevFilters) => ({
      ...prevFilters,
      [field]: value,
    }));
  };

  const handleFilterSearch = async () => {
    setAdditionalParams(filters);
    setSearchClicked((prev) => prev + 1);

    try {
      const response = await axiosInstance.get(apiUrl, { params: filters });

      setFilteredData(response.data); // Update search results based on the response
    } catch (error) {
      console.error("Failed to fetch filtered data:", error);
    }
  };

  useLayoutEffect(() => {
    const handlePositionUpdate = () => {
      if (supRef.current) {
        const triggerRect = supRef.current.getBoundingClientRect();
        const parentScrollTop =
          document.documentElement.scrollTop || document.body.scrollTop;
        const parentScrollLeft =
          document.documentElement.scrollLeft || document.body.scrollLeft;

        if (triggerRect) {
          //   console.log(triggerRect.bottom);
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
  }, [filters.xcus]);

  return (
    <Box sx={{ p: 3, bgcolor: "#fff", minHeight: "100vh" }}>
      <Box sx={{ display: "flex", justifyContent: "space-between", mb: 3 }}>
        <Typography variant="h5" fontWeight="bold" color="textPrimary">
          Employee List
        </Typography>
        <Button variant="contained" color="primary" onClick={handleOpenModal}>
          + Add New
        </Button>
      </Box>

      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: "repeat(4, 1fr)",
          gap: 2,
          mb: 3,
        }}
      >
        <DynamicDropdown
          isOpen={empDropdownOpen}
          onClose={() => setEmpDropdownOpen(false)}
          triggerRef={supRef}
          data={searchResults}
          headers={empConfig.map((config) => config.title)}
          onSelect={handleResultClick}
          dropdownWidth={800}
          dropdownHeight={400}
          dropdownPosition={dropdownPosition}
        />

        <TextField
          ref={supRef}
          id="xstaff"
          name="Employee"
          label="Employee Code"
          size="small"
          autoComplete="off"
          value={filters.xstaff || ""}
          variant="outlined"
          fullWidth
          onChange={(e) => {
            handleFilterChange("xstaff", e.target.value);
            const query = e.target.value;
            const apiSearchUrl = `api/employee/${zid}/search?searchText=${query}&searchFields=xstaff,xname,xmobile,xmadd`;
            handleSearch(
              e.target.value,
              apiSearchUrl,
              empConfig,
              setSearchResults,
              setEmpDropdownOpen,
              supRef,
              // setDropdownPosition,
              { zid }
            );
          }}
        />

        <XcodesDropdown
          id="xdeptname"
          name="xdeptname"
          label="Department"
          type="Department"
          onSelect={(value) => handleDropdownSelect("xdeptname", value)}
          value={filters.xdeptname}
        />

        <XcodesDropdown
          id="xdesignation"
          name="xdesignation"
          label="Designation"
          type="Designation"
          onSelect={(value) => handleDropdownSelect("xdesignation", value)}
          value={filters.xdesignation}
        />

        <Button
          variant="contained"
          color="success"
          onClick={handleFilterSearch}
        >
          Search
        </Button>
      </Box>

      <Box
        sx={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          mb: 3,
        }}
      >
        {/* Entry count selector */}
        <FormControl variant="outlined" size="small" sx={{ width: "150px" }}>
          <InputLabel id="entry-count-label">Entries per page</InputLabel>
          <Select
            labelId="entry-count-label"
            value={pageSize}
            onChange={handlePageSizeChange}
            label="Entries per page"
          >
            <MenuItem value={10}>10</MenuItem>
            <MenuItem value={20}>20</MenuItem>
            <MenuItem value={50}>50</MenuItem>
            <MenuItem value={100}>100</MenuItem>
          </Select>
        </FormControl>

        {/* Client-side search field */}
        <TextField
          label="Search in results"
          variant="outlined"
          size="small"
          sx={{ width: "300px" }}
          value={localSearch}
          onChange={handleLocalSearchChange}
        />
      </Box>

      <SortableList
        apiUrl={apiUrl}
        columns={empConfig}
        onUpdate={handleUpdate}
        additionalParams={additionalParams}
        searchClicked={searchClicked}
        searchInput={localSearch}
        pageSize={pageSize}
        printPdf={handlePrintPdf}
      />

      <Modal open={isModalOpen} onClose={handleCloseModal}>
        <Box
          sx={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            bgcolor: "background.paper",
            p: 4,
            borderRadius: 2,
          }}
        >
          <EmpUpdate onClose={handleCloseModal} />
        </Box>
      </Modal>

      <Modal
        open={isReceiveUpdateModalOpen}
        onClose={handleReceiveUpdateCloseModal}
      >
        <Box
          sx={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            bgcolor: "background.paper",
            p: 4,
            borderRadius: 2,
          }}
        >
          <EmpUpdate
            onClose={handleReceiveUpdateCloseModal}
            itemData={trnData}
            itemNumber={selectedTrnNumber}
          />
        </Box>
      </Modal>
    </Box>
  );
}
