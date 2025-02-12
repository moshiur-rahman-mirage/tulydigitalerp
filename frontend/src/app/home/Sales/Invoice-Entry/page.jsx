 "use client";

import { useState, useRef, useLayoutEffect } from "react";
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
import { useAuth } from "@/app/utils/authProvider";
import ReportTemplate from "@/app/utils/Report";
import ReactDOMServer from "react-dom/server";

export default function SalesEntry() {
  const { authData } = useAuth();
  const { zid, zorg, xname, imageSrc, xmadd,xcontactphone } = authData;
  console.log(authData);
  const customerRef = useRef(null);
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
  const [loading, setLoading] = useState(false);
  const [cusDropdownOpen, setCusDropdownOpen] = useState(false);
  const [additionalParams, setAdditionalParams] = useState({});
  const [searchClicked, setSearchClicked] = useState(0);
  const [count, setCount] = useState(0);
  const [filteredData, setFilteredData] = useState([]);
  const apiUrl = `api/sales/by-filter/${parseInt(zid)}/Sales`;
  const [pageSize, setPageSize] = useState(10);
  const [localSearch, setLocalSearch] = useState("");
  // Removed pdfData state since we now open PDF in a new tab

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

  const handlePrintPdf_two_tab = async (row) => {
    try {
      // Fetch detailed data for the selected invoice
      const response = await axiosInstance.get(
        `/api/sales/${zid}/${row.xinvoicenumber}`
      );
      const apiData = response.data;

      // Map the API data to the structure expected by the ReportTemplate component
      const mappedPdfData = {
        heading: {
          xinvoicenumber: apiData.xinvoicenumber || "N/A",
          xdate: apiData.xdate || "N/A",
          xcus: apiData.xcus || "N/A",
          xcusdesc: apiData.xcusdesc || "N/A",
          xmadd: apiData.xmadd || "N/A",
          xphone: apiData.cusphone || "N/A",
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

      // Render ReportTemplate to a static HTML string
      const reportHtml = ReactDOMServer.renderToStaticMarkup(
        <ReportTemplate
          data={mappedPdfData}
          leftHeadingColumns={[
            { field: "xorg", title: "Customer" },
            { field: "xmadd", title: "Address" },
            { field: "xphone", title: "Phone" },
          ]}
          rightHeadingColumns={[
            { field: "xinvoicenumber", title: "Invoice No" },
            { field: "xdate", title: "Date" },
          ]}
          detailColumns={[
            { field: "xdesc", header: "Item", width: "50%" },
            { field: "xqty", header: "Quantity", width: "25%" },
            { field: "xrate", header: "Rate", width: "10%" },
            { field: "xlineamt", header: "Amount", width: "15%" },
          ]}
          caption=""
          reportName="Invoice"
          organizationName={zorg || "Tuly Digital Studio"}
          footerInfo={{ preparer: xname || "Unknown" }}
          logo={imageSrc}
          address={xmadd || "Address"}
          phone={xcontactphone || ""}
        />
      );

      const pdfWindow = window.open("", "_blank");
      pdfWindow.document.write(`
        <html>
          <head>
            <title>Invoice - ${mappedPdfData.heading.xinvoicenumber}</title>
            <style>
             @media print {
          -webkit-print-color-adjust: exact;
          print-color-adjust: exact;
        }
          </style>
          </head>
          <body>${reportHtml}</body>
        </html>
      `);
      pdfWindow.document.close();
      pdfWindow.focus();
      pdfWindow.print();
    } catch (error) {
      console.error("Failed to fetch invoice data for PDF generation:", error);
    }
  };

  const handlePrintPdf = async (row) => {
    try {
      const response = await axiosInstance.get(
        `/api/sales/${zid}/${row.xinvoicenumber}`
      );
      const apiData = response.data;
  
      const mappedPdfData = {
        heading: {
          xinvoicenumber: apiData.xinvoicenumber || "N/A",
          xdate: apiData.xdate || "N/A",
          xcus: apiData.xcus || "N/A",
          xcusdesc: apiData.xcusdesc || "N/A",
          xmadd: apiData.xmadd || "N/A",
          xphone: apiData.cusphone || "N/A",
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
  
      const reportHtml = ReactDOMServer.renderToStaticMarkup(
        <ReportTemplate
          data={mappedPdfData}
          leftHeadingColumns={[
            { field: "xorg", title: "Customer" },
            { field: "xmadd", title: "Address" },
            { field: "xphone", title: "Phone" },
          ]}
          rightHeadingColumns={[
            { field: "xinvoicenumber", title: "Invoice No" },
            { field: "xdate", title: "Date" },
          ]}
          detailColumns={[
            { field: "xdesc", header: "Item", width: "50%" },
            { field: "xqty", header: "Quantity", width: "25%" },
            { field: "xrate", header: "Rate", width: "10%" },
            { field: "xlineamt", header: "Amount", width: "15%" },
          ]}
          caption=""
          reportName="Invoice"
          organizationName={zorg || "Tuly Digital Studio"}
          footerInfo={{ preparer: xname || "Unknown" }}
          logo={imageSrc}
          address={xmadd || "Address"}
          phone={xcontactphone || ""}
        />
      );
  
      // Get the hidden iframe from the modal
      let iframe = document.getElementById("printIframe");
  
      if (!iframe) {
        iframe = document.createElement("iframe");
        iframe.style.position = "absolute";
        iframe.style.width = "0px";
        iframe.style.height = "0px";
        iframe.style.border = "none";
        iframe.id = "printIframe";
        document.body.appendChild(iframe);
      }
  
      const doc = iframe.contentWindow.document;
      doc.open();
      doc.write(`
        <html>
          <head>
            <title>Invoice - ${mappedPdfData.heading.xinvoicenumber}</title>
            <style>
              @media print {
                -webkit-print-color-adjust: exact;
                print-color-adjust: exact;
              }
            </style>
          </head>
          <body>${reportHtml}</body>
        </html>
      `);
      doc.close();
  
      // Print when content is loaded
      iframe.contentWindow.focus();
      iframe.contentWindow.print();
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
    setLoading(true);
    try {
      const response = await axiosInstance.get(apiUrl, {
        params: formattedFilters,
      });
      setFilteredData(response.data);
    } catch (error) {
      console.error("Failed to fetch filtered data:", error);
    }
    setLoading(false);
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
    </Box>
  );
}
