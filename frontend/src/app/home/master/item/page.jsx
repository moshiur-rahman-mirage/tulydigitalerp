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
import ItemUpdate from "./ItemUpdate";
import { handleSearch } from "@/app/utils/handleSearch";


export default function Item() {
  const zid = localStorage.getItem("zid");
  const itemRef = useRef(null);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isReceiveUpdateModalOpen, setIsReceiveUpdateModalOpen] =
    useState(false);
  const [selectedGrnNumber, setSelectedGrnNumber] = useState(null);
  const [grnData, setGrnData] = useState(null);
  const [filters, setFilters] = useState({
    xitem: "",
    xgitem: "",
    xcatitem: ""
  });
  const [searchResults, setSearchResults] = useState([]);

  const [itemDropDownOpen, setItemDropDownOpen] = useState(false);
  const [additionalParams, setAdditionalParams] = useState({});
  const [searchClicked, setSearchClicked] = useState(0);
  const [filteredData, setFilteredData] = useState([]);
  const apiUrl = `api/products/filteredItem/${zid}`;
  const [pageSize, setPageSize] = useState(10);
  const [localSearch, setLocalSearch] = useState("");


  const columns = [
    { field: "xitem", title: "Item Code" },
    { field: "xgitem", title: "Group" },
    { field: "xcatitem", title: "Category" },
    { field: "xunit", title: "Unit" },
    { field: "xcfpur", title: "Conversion" },
  ];

  const itemConfig = [
    { header: "Item Code", field: "xitem" },
    { header: "Name", field: "xdesc" },
    { header: "Group", field: "xgitem" },
    { header: "Category", field: "xcatitem" },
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
    setSelectedGrnNumber(row.xgrnnum);
    try {
      const response = await axiosInstance.get(
        `/api/grn/${zid}/${row.xgrnnum}`
      );
      console.log(response);
      setGrnData(response.data);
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

  const handlePrintPdf=(row)=>{
    console.log("pdf called "+row.xgrnnum)
  }

  const handleReceiveUpdateCloseModal = () => {
    setIsReceiveUpdateModalOpen(false);
    // setSearchClicked((prev) => !prev);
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
      xcus: result.xcus,
    }));
    setItemDropDownOpen(false);
  };

  const handleDropdownSelect = (field, value) => {
    console.log(field,value)
    setFilters((prevFilters) => ({
      ...prevFilters,
      [field]: value,
    }));
  };

  const handleFilterSearch = async () => {

    setAdditionalParams(filters);
    console.log(filters)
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
      if (itemRef.current) {
        const triggerRect = itemRef.current.getBoundingClientRect();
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
          Product List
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
        <XcodesDropdown
          id="xgitem"
          name="xgitem"
          label="Group"
          type="Product Group"
          onSelect={(value) => handleDropdownSelect("xgitem", value)}
          value={filters.xgitem}
        />

        <XcodesDropdown
          id="xcatitem"
          name="xcatitem"
          label="Category"
          type="Product Category"
          onSelect={(value) => handleDropdownSelect("xcatitem", value)}
          value={filters.xcatitem}
        />
        
        <TextField
          ref={itemRef}
          id="xitem"
          name="item"
          label="Item Code"
          size="small"
          value={filters.xitem || ""}
          variant="outlined"
          fullWidth
          onChange={(e) => {
            handleFilterChange("xitem", e.target.value);
            const query = e.target.value;
            const apiSearchUrl = `api/products/${zid}/search?searchText=${query}&searchFields=xitem,xdesc`;
            handleSearch(
              e.target.value,
              apiSearchUrl,
              itemConfig,
              setSearchResults,
              setItemDropDownOpen,
              itemRef,
              { zid }
            );
          }}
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
        columns={columns}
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
          <ItemUpdate onClose={handleCloseModal} />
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
          <ItemUpdate
            onClose={handleReceiveUpdateCloseModal}
            grnData={grnData}
            grnNumber={selectedGrnNumber}
          />
        </Box>
      </Modal>
    </Box>
  );
}
