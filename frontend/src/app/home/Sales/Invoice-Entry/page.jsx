			 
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
import DynamicDropdown from "@/app/ui/components/DynamicDropdown";
import { handleSearch } from "@/app/utils/handleSearch";
import SalesModal from "./SalesModal";
import { PDFViewer } from "@react-pdf/renderer"; // Import PDFViewer for rendering the PDF
import PDFDocument from "@/app/utils/Report";
import { useAuth } from "@/app/utils/authProvider";

export default function SalesEntry() {
  const {authData} = useAuth();
  const {zid,zorg,xname}=authData;
  // const zid = localStorage.getItem("zid");
  const customerRef = useRef(null);
  const [imageSrc, setImageSrc] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isReceiveUpdateModalOpen, setIsSalesUpdateModalOpen] = useState(false);
					
  const [selectedInvNum, setSelectedGrnNumber] = useState(null);
  const [grnData, setSalesData] = useState(null);
  const [filters, setFilters] = useState({
    xwh: "",
    fromDate: "",
    toDate: "",
    status: "",
    xcus: "",
  });
  const [searchResults, setSearchResults] = useState([]);

  const [cusDropdownOpen, setCusDropdownOpen] = useState(false);
  const [additionalParams, setAdditionalParams] = useState({});
  const [searchClicked, setSearchClicked] = useState(0);
  const [count, setCount] = useState(0);
  const [filteredData, setFilteredData] = useState([]);
  const apiUrl = `api/sales/by-filter/${parseInt(zid)}/Sales`;
  const [pageSize, setPageSize] = useState(10);
  const [localSearch, setLocalSearch] = useState("");
  const [pdfData, setPdfData] = useState(null); // State to hold PDF data

  const columns = [
    { field: "xinvoicenumber", title: "Invoice No" },
    { field: "xdate", title: "Date" },
    { field: "xorg", title: "Customer" },
    { field: "xwh", title: "Store" },
    { field: "xstatussales", title: "Status" },
  ];

  const cusConfig = [
    { header: "Customer ID", field: "xcus" },
    { header: "Name", field: "xorg" },
    { header: "Address", field: "xmadd" },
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



  useEffect(() => {
    const fetchImage = async () => {
      if (!zid) return; // Prevent API call if zid is missing

      try {
        const response = await axiosInstance.get(`/api/business/${zid}`);
        const imageUrl = response.data.imageUrl; // Assuming the API returns an image URL

        if (imageUrl) {
          setImageSrc(response.data.imageUrl);
        }
      } catch (error) {
        console.error("Failed to load image:", error);
      }
    };

    fetchImage();
  }, [zid]); 



  const handleUpdate = async (row) => {
    setSelectedGrnNumber(row.xinvoicenumber);
    try {
      const response = await axiosInstance.get(
        `/api/sales/${zid}/${row.xinvoicenumber}`
      );
      console.log(response);

      setSalesData(response.data);
      setIsSalesUpdateModalOpen(true);
    } catch (error) {
      console.error("Failed to fetch Invoice data:", error);
    }
  };

  const handleOpenModal = () => setIsModalOpen(true);
  const handleCloseModal = () => {
    setSearchClicked((prev) => prev + 1);
    setIsModalOpen(false);
  };

  const handlePrintPdf = async (row) => {
    try {
      // Fetch the detailed data for the selected row from the API
      const response = await axiosInstance.get(
        `/api/sales/${zid}/${row.xinvoicenumber}`
      );

      console.log(response)

      const apiData = response.data;
  
      // Map the API data to the structure expected by the PDFDocument component
      const pdfData = {
        heading: {
          xinvoicenumber: apiData.xinvoicenumber || "N/A",
          xdate: apiData.xdate || "N/A",
          xcus: apiData.xcus || "N/A",
          xcusdesc: apiData.xcusdesc || "N/A",
          xnote: apiData.xnote || "N/A",
          xwh: apiData.xwh || "N/A",
          xorg: apiData.xorg || "N/A",
        },
        details: apiData.details.map((detail) => ({
          xitem: detail.xitem || "N/A",
          xdesc: detail.xdesc || "N/A",
          xqty: detail.xqty || "N/A",
          xrate: detail.xrate || "N/A",
          xlineamt: detail.xlineamt || "N/A",
        })),
      };
  
      // Set the PDF data to be used in the PDFDocument component
      setPdfData(pdfData);
      console.log(pdfData)
    } catch (error) {
      console.error("Failed to fetch invoice data for PDF generation:", error);
    }
  };

  const handleReceiveUpdateCloseModal = () => {
    setIsSalesUpdateModalOpen(false);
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
      xcus: result.xcus,
    }));
    setCusDropdownOpen(false);
  };

  const handleDropdownSelect = (field, value) => {
    setFilters((prevFilters) => ({
      ...prevFilters,
      [field]: value,
    }));
    console.log(filters);
  };

  

  const handleFilterSearch = async () => {
    const formattedFilters = {
      ...filters,

      fromDate: filters.fromDate
        ? new Date(filters.fromDate).toISOString().split("T")[0]
        : "",
      toDate: filters.toDate
        ? new Date(filters.toDate).toISOString().split("T")[0]
        : "",
    };

    setAdditionalParams(formattedFilters);
    setSearchClicked((prev) => prev + 1);

    try {
      const response = await axiosInstance.get(apiUrl, {
        params: formattedFilters,
      });
      setFilteredData(response.data); // Update search results based on the response
    } catch (error) {
      console.error("Failed to fetch filtered data:", error);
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
          Invoice List
        </Typography>
        <Button variant="contained" color="primary" onClick={handleOpenModal}>
          + Add New
        </Button>
      </Box>

      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: "repeat(6, 1fr)",
          gap: 2,
          mb: 3,
        }}
      >
        <XcodesDropdown
          id="xwh"
          name="xwh"
          label="Store"
          type="Store"
          onSelect={(value) => handleDropdownSelect("xwh", value)}
          value={filters.xwh}
        />
        <DynamicDropdown
          isOpen={cusDropdownOpen}
          onClose={() => setCusDropdownOpen(false)}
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
          name="Customer"
          label="Customer Code"
          size="small"
          value={filters.xcus || ""}
          variant="outlined"
          fullWidth
          onChange={(e) => {
            handleFilterChange("xcus", e.target.value);
            const query = e.target.value;
            const apiSearchUrl = `api/parties/common/${zid}/search?searchText=${query}&searchFields=xcus,xorg,xcontact&where=xtype&value=Customer`;
            handleSearch(
              e.target.value,
              apiSearchUrl,
              cusConfig,
              setSearchResults,
              setCusDropdownOpen,
              customerRef,
              // setDropdownPosition,
              { zid }
            );
          }}
        />

        <TextField
          label="From Date"
          type="date"
          variant="outlined"
          size="small"
          InputLabelProps={{ shrink: true }}
          value={filters.fromDate}
          onChange={(e) => handleFilterChange("fromDate", e.target.value)}
        />
        <TextField
          label="To Date"
          type="date"
          variant="outlined"
          size="small"
          InputLabelProps={{ shrink: true }}
          value={filters.toDate}
          onChange={(e) => handleFilterChange("toDate", e.target.value)}
        />
					  
						
							
					  
								
																											
			  

        <XcodesDropdown
          id="xstatussales"
          name="xstatussales"
          label="Status"
          type="Status"
          onSelect={(value) => handleDropdownSelect("status", value)}
          value={filters.status}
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
        conditionColumn="xstatussales"
        conditionStatus="Open"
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
          <SalesModal onClose={handleCloseModal} />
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
          <SalesModal
            onClose={handleReceiveUpdateCloseModal}
            salesData={grnData}
            invNumber={selectedInvNum}
          />
        </Box>
      </Modal>

      {/* PDF Viewer Modal */}
      <Modal open={!!pdfData} onClose={() => setPdfData(null)}>
        <Box
          sx={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            width: "80%",
            height: "90%",
            bgcolor: "background.paper",
            p: 4,
            borderRadius: 2,
          }}
        >
          <PDFViewer width="100%" height="100%">
            <PDFDocument
              data={pdfData}
              headingColumns={[
                { field: "xinvoicenumber", title: "Invoice No" },
                { field: "xdate", title: "Date" },
                { field: "xorg", title: "Customer" },
                { field: "xwh", title: "Store" },
              ]}
              detailColumns={[
                { field: "xdesc", header: "Item" },
                { field: "xqty", header: "Quantity" },
                { field: "xrate", header: "Rate" },
                { field: "xlineamt", header: "Amount" },
              ]}
              reportName="Invoice Report"
              organizationName={zorg}
              logo={logoBase64}
              footerInfo={{ preparer: `${xname}` }}
            />
          </PDFViewer>
        </Box>
      </Modal>
    </Box>
  );
}
