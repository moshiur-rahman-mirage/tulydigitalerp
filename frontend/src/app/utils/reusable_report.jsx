"use client";

import React, {
  useState,
  useEffect,
  useMemo,
  useRef,
  useCallback,
  useLayoutEffect,
} from "react";
import {
  Box,
  Typography,
  Grid,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  MenuItem,
  FormControl,
  InputLabel,
  Select,
  Pagination,
  TableFooter,
} from "@mui/material";
import { DatePicker } from "@mui/x-date-pickers/DatePicker";
import { LocalizationProvider } from "@mui/x-date-pickers/LocalizationProvider";
import { AdapterDateFns } from "@mui/x-date-pickers/AdapterDateFns";
import { utils, writeFile } from "xlsx";
import jsPDF from "jspdf";
import "jspdf-autotable";
import axiosInstance from "@/app/utils/axiosInstance";
import XcodesDropdown from "@/app/ui/components/XcodesDropdown";
import DynamicDropdown from "../ui/components/DynamicDropdown";
import { handleSearch } from "./handleSearch";
import { useAuth } from "./authProvider";
import _ from "lodash";

// Styling constants for consistent UI
const borderColor = "#e0e0e0";
const headerBgColor = "#f0f2ff";
const rowHoverColor = "#f8f9fa";

const ReusableReport = ({
  apiUrl,
  title = "Report",
  excelFileName = "report.xlsx",
  pdfFileName = "report.pdf",
  headerFields,
  detailFields,
  party,
  partyConfig,
}) => {
  const { authData } = useAuth();
  const zid = authData.zid;

  // State management
  const [data, setData] = useState([]);
  const [currentPage, setCurrentPage] = useState(0);
  const [pageInfo, setPageInfo] = useState(null);
  const [pageSize, setPageSize] = useState(10);
  const [localSearch, setLocalSearch] = useState("");
  const [supDropdownOpen, setSupDropdownOpen] = useState(false);
  const [searchResults, setSearchResults] = useState([]);
  const supplierRef = useRef(null);

  const isNumericHeader = (label) =>
    ["Amount", "Total", "Qty", "Price"].some((term) => label.includes(term));

  const formatCellValue = (value) =>
    typeof value === "number" ? value.toFixed(2) : value;

  // Filter state with default dates
  const [filters, setFilters] = useState({
    fromDate: new Date(),
    toDate: new Date(),
    store: "",
    supplier: "",
    grnStatus: "",
  });

  const fetchData = useCallback(async () => {
    try {
      const params = {
        startDate: filters.fromDate, //.toISOString().split("T")[0],
        endDate: filters.toDate, //.toISOString().split("T")[0],
        store: filters.store,
        partyId: filters.supplier,
        status: filters.grnStatus,
        page: currentPage,
        size: pageSize,
      };
      console.log(params);
      //   const today = new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Dhaka' }).format(new Date());

      const response = await axiosInstance.get(apiUrl, { params });

      const responseData = response.data;

      setData(responseData.content || []);
      setPageInfo(responseData.page || {});
    } catch (error) {
      console.error("Error fetching data:", error);
    }
  }, [filters, currentPage, pageSize, apiUrl]);

  // Data fetch effect
  useEffect(() => {
    fetchData();
  }, [fetchData]);

  // Search handler with debouncing
  const handleSearchChange = useMemo(
    () =>
      _.debounce((query) => {
        const apiSearchUrl = `api/parties/common/${zid}/search?searchText=${query}&searchFields=xcus,xorg,xcontact&where=xtype&value=${party}`;
        handleSearch(
          query,
          apiSearchUrl,
          partyConfig,
          setSearchResults,
          setSupDropdownOpen,
          supplierRef,
          { zid }
        );
      }, 300),
    [zid, party, partyConfig]
  );

  // const filteredData = useMemo(() => {
  //   if (!localSearch) return data;

  //   const searchTerm = localSearch.toLowerCase();

  //   return data.filter((record) => {
  //     // Check header fields

  //     const headerMatch = headerFields?.some((field) => {
  //       const value = record[field.key];
  //       return value?.toString().toLowerCase().includes(searchTerm);
  //     });

  //     const detailMatch = record.details?.some((detail) =>

  //       detailFields?.some((field) => {
  //         const value = detail[field.key];

  //         return value?.toString().toLowerCase().includes(searchTerm);
  //       })

  //     );

  //     return headerMatch || detailMatch;
  //   });

  // }, [data, localSearch, headerFields, detailFields]);

  const filteredData = useMemo(() => {
    if (!localSearch) return data;

    const searchTerm = localSearch.toLowerCase();

    return data.filter((record) => {
      const headerMatch = headerFields?.some((field) => {
        const value = record[field.key];
        return value?.toString().toLowerCase().includes(searchTerm);
      });
      const detailMatch = detailFields
        ? record.details?.some((detail) =>
            detailFields.some((field) => {
              const value = detail[field.key];
              return value?.toString().toLowerCase().includes(searchTerm);
            })
          )
        : false;

      return headerMatch || detailMatch;
    });
  }, [data, localSearch, headerFields, detailFields]);

  const exportToExcel = useCallback(() => {
    // Create data structure based on report type (detailed vs flat)
    const flattenedData = detailFields
      ? // Detailed Mode: Combine header data with detail records
        filteredData.flatMap((record) => {
          // Extract header information
          const headerData = headerFields.reduce((obj, field) => {
            obj[field.label] = record[field.key];
            return obj;
          }, {});

          // Handle records without details
          if (!record.details || record.details.length === 0) {
            const emptyDetails = detailFields.reduce((obj, field) => {
              obj[field.label] = ""; // Empty value for detail columns
              return obj;
            }, {});
            return [{ ...headerData, ...emptyDetails }];
          }

          // Combine header data with each detail row
          return record.details.map((detail) => {
            const detailData = detailFields.reduce((obj, field) => {
              const value = detail[field.key];
              // Format numbers with 2 decimal places
              obj[field.label] =
                typeof value === "number" ? Number(value.toFixed(2)) : value;
              return obj;
            }, {});

            return { ...headerData, ...detailData };
          });
        })
      : // Flat Mode: Directly use header fields as columns
        filteredData.map((record) =>
          headerFields.reduce((obj, field) => {
            const value = record[field.key];
            // Format numbers with 2 decimal places
            obj[field.label] =
              typeof value === "number" ? Number(value.toFixed(2)) : value;
            return obj;
          }, {})
        );

    // Create combined column headers
    const combinedFields = detailFields
      ? [
          ...headerFields.map((f) => f.label),
          ...detailFields.map((f) => f.label),
        ]
      : headerFields.map((f) => f.label);

    // Create worksheet with automatic type detection
    const ws = utils.json_to_sheet(flattenedData, {
      header: combinedFields,
      // Preserve numeric types in Excel
      cellStyles: true,
      dateNF: "yyyy-mm-dd", // Date format
    });

    // Add auto-filter to all columns
    const range = utils.decode_range(ws["!ref"]);
    ws["!autofilter"] = { ref: utils.encode_range(range) };

    // Calculate dynamic column widths based on content
    const colWidths = combinedFields.map((_, colIndex) => {
      const maxWidth = flattenedData.reduce((max, row) => {
        const value = row[combinedFields[colIndex]]?.toString() || "";
        return Math.max(max, value.length);
      }, combinedFields[colIndex].length); // Minimum width = header length

      // Constrain between 10 and 30 characters
      return { wch: Math.min(Math.max(maxWidth + 2, 10), 30) };
    });

    // Apply column widths to worksheet
    ws["!cols"] = colWidths;

    // Create workbook and save file
    const wb = utils.book_new();
    utils.book_append_sheet(wb, ws, "Report Data");
    writeFile(wb, excelFileName);
  }, [filteredData, headerFields, detailFields, excelFileName]);

  return (
    <LocalizationProvider dateAdapter={AdapterDateFns}>
      <Box sx={{ p: 3, bgcolor: "#fff", minHeight: "100vh" }}>
        {/* Header Section */}
        <Box sx={{ display: "flex", justifyContent: "space-between", mb: 3 }}>
          <Typography variant="h5" fontWeight="bold" color="textPrimary">
            {title}
          </Typography>
          <Box>
            <Button
              variant="contained"
              color="primary"
              onClick={exportToExcel}
              sx={{ mr: 1 }}
            >
              Excel
            </Button>
          </Box>
        </Box>

        {/* Filter Controls */}
        <FilterControls
          filters={filters}
          setFilters={setFilters}
          supplierRef={supplierRef}
          supDropdownOpen={supDropdownOpen}
          setSupDropdownOpen={setSupDropdownOpen}
          searchResults={searchResults}
          handleSearchChange={handleSearchChange}
          partyConfig={partyConfig}
          zid={zid}
          party={party}
          handleSearch={handleSearch}
          setCurrentPage={setCurrentPage}
          fetchData={fetchData}
        />

        {/* Pagination & Search Controls */}
        <ControlBar
          pageSize={pageSize}
          setPageSize={setPageSize}
          localSearch={localSearch}
          setLocalSearch={setLocalSearch}
        />

        {/* {filteredData.length === 0 ? (
          <Typography variant="body1">No records found.</Typography>
        ) : (
          filteredData.map((record, index) => (
            <ReportItem
              key={`report-${index}-${record.xgrnnum}`}
              record={record}
              headerFields={headerFields}
              detailFields={detailFields}
            />
          ))
        )} */}

        {filteredData.length === 0 ? (
          <Typography variant="body1">No records found.</Typography>
        ) : detailFields ? ( // Render mode selector
          // Detailed mode: Card view with nested tables
          filteredData.map((record, index) => (
            <ReportItem
              key={`report-${index}`}
              record={record}
              headerFields={headerFields}
              detailFields={detailFields}
            />
          ))
        ) : (
          // Flat mode: Single table view
          <SingleTable data={filteredData} headerFields={headerFields} />
        )}

        {/* Pagination */}
        {pageInfo?.totalPages > 1 && (
          <Box sx={{ display: "flex", justifyContent: "center", mt: 2 }}>
            <Pagination
              count={pageInfo.totalPages}
              page={currentPage + 1}
              onChange={(e, value) => setCurrentPage(value - 1)}
              color="primary"
            />
          </Box>
        )}
      </Box>
    </LocalizationProvider>
  );
};

// Sub-components for better code organization
const FilterControls = ({
  filters,
  setFilters,
  supplierRef,
  supDropdownOpen,
  setSupDropdownOpen,
  searchResults,
  handleSearchChange,
  partyConfig,
  zid,
  party,
  handleSearch,
  setCurrentPage,
  fetchData,
}) => {
  const handleResultClick = useCallback(
    (result) => {
      setFilters((prev) => ({ ...prev, supplier: result.xcus }));
      setSupDropdownOpen(false);
    },
    [setFilters, setSupDropdownOpen]
  );

  const [dropdownPosition, setDropdownPosition] = useState({
    top: 0,
    left: 0,
    width: 0,
  });

  useLayoutEffect(() => {
    const handlePositionUpdate = () => {
      if (supplierRef.current) {
        const triggerRect = supplierRef.current.getBoundingClientRect();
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
    <Box
      sx={{
        display: "grid",
        gridTemplateColumns: "repeat(5, 1fr)",
        gap: 2,
        mb: 3,
      }}
    >
      <DatePicker
        label="From Date"
        value={
          filters.fromDate ? new Date(`${filters.fromDate}T00:00:00`) : null
        }
        onChange={(newValue) => {
          if (newValue) {
            const year = newValue.getFullYear();
            const month = String(newValue.getMonth() + 1).padStart(2, "0");
            const day = String(newValue.getDate()).padStart(2, "0");
            setFilters((prev) => ({
              ...prev,
              fromDate: `${year}-${month}-${day}`,
            }));
          } else {
            setFilters((prev) => ({ ...prev, fromDate: null }));
          }
        }}
        sx={{ width: "100%" }}
        slotProps={{ textField: { size: "small" } }}
      />

      <DatePicker
        label="To Date"
        value={filters.toDate ? new Date(`${filters.toDate}T00:00:00`) : null}
        onChange={(newValue) => {
          if (newValue) {
            const year = newValue.getFullYear();
            const month = String(newValue.getMonth() + 1).padStart(2, "0");
            const day = String(newValue.getDate()).padStart(2, "0");
            setFilters((prev) => ({
              ...prev,
              toDate: `${year}-${month}-${day}`,
            }));
          } else {
            setFilters((prev) => ({ ...prev, toDate: null }));
          }
        }}
        sx={{ width: "100%" }}
        slotProps={{ textField: { size: "small" } }}
      />

      <XcodesDropdown
        id="store"
        label="Store"
        type="Store"
        onSelect={(value) => setFilters((prev) => ({ ...prev, store: value }))}
        value={filters.store}
      />

      <DynamicDropdown
        isOpen={supDropdownOpen}
        onClose={() => setSupDropdownOpen(false)}
        triggerRef={supplierRef}
        data={searchResults}
        headers={partyConfig.map((config) => config.header)}
        onSelect={handleResultClick}
        dropdownWidth={800}
        dropdownHeight={400}
        dropdownPosition={dropdownPosition}
      />

      <TextField
        ref={supplierRef}
        label={`${party} Code`}
        value={filters.supplier}
        onChange={(e) => {
          setFilters((prev) => ({ ...prev, supplier: e.target.value }));
          handleSearchChange(e.target.value);
        }}
        variant="outlined"
        size="small"
        fullWidth
      />

      <XcodesDropdown
        id="status"
        label="Status"
        type="Status"
        onSelect={(value) =>
          setFilters((prev) => ({ ...prev, grnStatus: value }))
        }
        value={filters.grnStatus}
      />

      {/* <Button
        variant="contained"
        color="success"
        onClick={() => {
          setCurrentPage(0);
          fetchData();
        }}
        sx={{ height: "40px" }}
      >
        Generate
      </Button> */}
    </Box>
  );
};

const ControlBar = ({ pageSize, setPageSize, localSearch, setLocalSearch }) => (
  <Box
    sx={{
      display: "flex",
      justifyContent: "space-between",
      alignItems: "center",
      mb: 3,
    }}
  >
    <FormControl variant="outlined" size="small" sx={{ width: "150px" }}>
      <InputLabel>Entries per page</InputLabel>
      <Select
        value={pageSize}
        onChange={(e) => setPageSize(e.target.value)}
        label="Entries per page"
      >
        {[10, 20, 50, 100].map((size) => (
          <MenuItem key={size} value={size}>
            {size}
          </MenuItem>
        ))}
      </Select>
    </FormControl>

    <TextField
      label="Search in results"
      value={localSearch}
      onChange={(e) => setLocalSearch(e.target.value)}
      variant="outlined"
      size="small"
      sx={{ width: "300px" }}
    />
  </Box>
);

const SingleTable = ({ data, headerFields }) => {
  // Calculate totals for numeric fields
  const totals = {};
  headerFields.forEach((field) => {
    if (["Amount", "Total", "Qty"].includes(field.label)) {
      totals[field.key] = data.reduce(
        (sum, record) => sum + (record[field.key] || 0),
        0
      );
    }
  });

  return (
    <TableContainer component={Paper} elevation={0} sx={{ mb: 2 }}>
      <Table size="small">
        <TableHead>
          <TableRow sx={{ bgcolor: headerBgColor }}>
            {headerFields.map((field) => (
              <TableCell
                key={field.key}
                sx={{ fontWeight: 600 }}
                align={
                  ["Amount", "Total", "Qty"].includes(field.label)
                    ? "right"
                    : "left"
                }
              >
                {field.label}
              </TableCell>
            ))}
          </TableRow>
        </TableHead>

        <TableBody>
          {data.map((record, idx) => (
            <TableRow
              key={`single-row-${idx}`}
              hover
              sx={{ "&:hover": { bgcolor: rowHoverColor } }}
            >
              {headerFields.map((field) => (
                <TableCell
                  key={`${field.key}-${idx}`}
                  align={
                    ["Amount", "Total", "Qty"].includes(field.label)
                      ? "right"
                      : "left"
                  }
                >
                  {typeof record[field.key] === "number"
                    ? record[field.key].toFixed(2)
                    : record[field.key]}
                </TableCell>
              ))}
            </TableRow>
          ))}
        </TableBody>

        <TableFooter>
          <TableRow>
            {headerFields.map((field, index) => (
              <TableCell
                key={`footer-${field.key}`}
                align={
                  ["Amount", "Total", "Qty"].includes(field.label)
                    ? "right"
                    : "left"
                }
                sx={{ fontWeight: 700 }}
              >
                {index === 0
                  ? "Total :"
                  : totals[field.key] !== undefined
                  ? totals[field.key].toFixed(2)
                  : ""}
              </TableCell>
            ))}
          </TableRow>
        </TableFooter>
      </Table>
    </TableContainer>
  );
};

const ReportItem = React.memo(({ record, headerFields, detailFields }) => {
  // Calculate totals for numeric fields in details
  const totals = {};
  detailFields.forEach((field) => {
    if (["Qty GRN", "Line Amount"].includes(field.label)) {
      totals[field.key] = record.details.reduce(
        (sum, detail) => sum + (detail[field.key] || 0),
        0
      );
    }
  });

  return (
    <Box
      sx={{
        mb: 2,
        border: `1px solid ${borderColor}`,
        borderRadius: 1,
        overflow: "hidden",
      }}
    >
      {/* Header Section */}
      <Box
        sx={{
          p: 2,
          bgcolor: headerBgColor,
          borderBottom: `1px solid ${borderColor}`,
        }}
      >
        <Grid container spacing={2} columns={10}>
          {headerFields.map((field) => (
            <Grid item xs={2} key={field.key}>
              <Typography variant="subtitle2">
                <strong>{field.label}:</strong> {record[field.key]}
              </Typography>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* Details Table */}
      {record.details?.length > 0 && (
        <TableContainer component={Paper} elevation={0}>
          <Table size="small">
            <TableHead>
              <TableRow sx={{ bgcolor: headerBgColor }}>
                {detailFields.map((field) => (
                  <TableCell
                    key={field.key}
                    sx={{ fontWeight: 600 }}
                    align={
                      ["Qty GRN", "Rate", "Line Amount"].includes(field.label)
                        ? "right"
                        : "left"
                    }
                  >
                    {field.label}
                  </TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {record.details.map((detail, idx) => (
                <TableRow
                  key={`${record.xgrnnum}-detail-${idx}`}
                  hover
                  sx={{ "&:hover": { bgcolor: rowHoverColor } }}
                >
                  {detailFields.map((field) => (
                    <TableCell
                      key={`${field.key}-${idx}`}
                      align={
                        ["Qty GRN", "Rate", "Line Amount"].includes(field.label)
                          ? "right"
                          : "left"
                      }
                    >
                      {typeof detail[field.key] === "number"
                        ? detail[field.key].toFixed(2)
                        : detail[field.key]}
                    </TableCell>
                  ))}
                </TableRow>
              ))}
            </TableBody>

            {/* Table Footer with Totals */}
            <TableFooter>
              <TableRow>
                {detailFields.map((field, index) => (
                  <TableCell
                    key={`footer-${field.key}`}
                    align={
                      ["Qty GRN", "Rate", "Line Amount"].includes(field.label)
                        ? "right"
                        : "left"
                    }
                    sx={{ fontWeight: 900 }}
                  >
                    {index === 0
                      ? "Total :"
                      : totals[field.key] !== undefined
                      ? totals[field.key].toFixed(2)
                      : ""}
                  </TableCell>
                ))}
              </TableRow>
            </TableFooter>
          </Table>
        </TableContainer>
      )}
    </Box>
  );
});

export default ReusableReport;
