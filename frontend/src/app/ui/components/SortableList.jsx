"use client";

import React, { useEffect, useMemo, useState } from "react";
import {
  Box,
  CircularProgress,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Pagination,
  IconButton,
  Typography,
} from "@mui/material";
import Skeleton from "@mui/material/Skeleton"; // If needed elsewhere
import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import CheckCircleIcon from "@mui/icons-material/CheckCircle";
import PrintIcon from "@mui/icons-material/Print";
import { FiEdit } from "react-icons/fi";
import { FaRegTrashAlt } from "react-icons/fa";

import axiosInstance from "@/app/utils/axiosInstance";
import { formatFieldValue } from "@/app/utils/formatFieldValue";
import TableSkeleton from "./TableSkeleton";
import { AdbOutlined, PrintOutlined } from "@mui/icons-material";
import { PrinterIcon } from "@heroicons/react/24/outline";
import { FiPrinter } from "react-icons/fi";
import { FaPrint } from "react-icons/fa";

const SortableList = ({
  apiUrl,
  columns,
  onUpdate,
  onDelete,
  printPdf,
  searchClicked,
  additionalParams = {},
  pageSize,
  searchInput,
  conditionColumn,
  conditionStatus,
}) => {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [originalRows, setOriginalRows] = useState([]);
  const [totalPages, setTotalPages] = useState(0);
  const [xsortField, setSortField] = useState("");
  const [sortOrder, setSortOrder] = useState("asc");
  const [totalEntries, setTotalEntries] = useState(0);

  useEffect(() => {
    setPage(1);
  }, [pageSize]);

  const constructApiUrl = useMemo(() => {
    const sortQuery = xsortField
      ? `&sortBy=${xsortField}&ascending=${sortOrder === "asc"}`
      : "";
    return `${apiUrl}?page=${page - 1}&size=${pageSize}${sortQuery}`;
  }, [apiUrl, page, pageSize, xsortField, sortOrder]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const response = await axiosInstance.get(constructApiUrl, {
        params: { ...additionalParams },
      });
      const fetchedRows = response.data.content || [];
      setOriginalRows(fetchedRows);
      setRows(fetchedRows);
      setTotalPages(response.data.page.totalPages || 1);
      setTotalEntries(response.data.page.totalElements || 0);
    } catch (error) {
      console.error("Error fetching data:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (searchClicked) {
      setPage(1);
    }
    fetchData();
  }, [constructApiUrl, additionalParams, searchClicked]);

  useEffect(() => {
    if (searchInput) {
      const filteredRows = originalRows.filter((row) =>
        columns.some((col) => {
          const cellValue = row[col.field]?.toString().toLowerCase() || "";
          return cellValue.includes(searchInput.toLowerCase());
        })
      );
      setRows(filteredRows);
      setTotalEntries(filteredRows.length);
    } else {
      setRows(originalRows);
      setTotalEntries(originalRows.length);
    }
  }, [searchInput, originalRows, columns]);

  const handlePageChange = (event, newPage) => {
    setPage(newPage);
  };

  const handleSort = (field) => {
    setSortField(field);
    setSortOrder((prev) => (prev === "asc" ? "desc" : "asc"));
  };

  return (
    <Box>
      <TableContainer component={Paper} sx={{ border: "1px solid #DFE2DA", borderRadius: "6px", boxShadow: "none", overflow: "hidden" }}>
        <Table sx={{ minWidth: 650 }}>
          <TableHead sx={{ paddingBottom: 0 }}>
            <TableRow
              sx={{
                backgroundColor: "#EEF0EA",
                "& .MuiTableCell-root": {
                  paddingTop: 0,
                  paddingBottom: 0,
                },
              }}
            >
              {columns.map((col) => (
                <TableCell
                  key={col.field}
                  sx={{
                    fontWeight: 600,
                    fontSize: "0.72rem",
                    color: "#66707D",
                    textTransform: "uppercase",
                    letterSpacing: "0.02em",
                    cursor: "pointer",
                    borderRight: "1px solid #DFE2DA",
                  }}
                  onClick={() => handleSort(col.field)}
                >
                  {col.title}{" "}
                  {xsortField === col.field
                    ? sortOrder === "asc"
                      ? "▲"
                      : "▼"
                    : ""}
                </TableCell>
              ))}
              <TableCell sx={{ fontWeight: "bold" }}>Action</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {loading ? (
              <TableSkeleton columns={columns} numberOfRows={5} />
            ) : rows.length > 0 ? (
              rows.map((row, index) => (
                <TableRow
                  key={index}
                  sx={{
                    backgroundColor: "#FFFFFF",
                    "&:hover": {
                      backgroundColor: "#FAFAF8",
                    },
                    "& .MuiTableCell-root": {
                      paddingTop: 0,
                      paddingBottom: 0,
                      borderBottom: "1px solid #DFE2DA",
                    },
                  }}
                >
                  {columns.map((col) => (
                    <TableCell
                      key={col.field}
                      sx={{ padding: "13px 16px", fontSize: "0.84rem" }}
                    >
                      {formatFieldValue(row[col.field])}
                    </TableCell>
                  ))}
                  <TableCell>
                    <Box sx={{ display: "flex", gap: 1 }}>
                      {row[conditionColumn] === conditionStatus ? (
                        <>
                          <IconButton
                            color="success"
                            onClick={() => onUpdate(row)}
                          >
                            {/* <EditIcon /> */}
                            <FiEdit />
                          </IconButton>
                          <IconButton
                            color="success"
                            onClick={() => onDelete(row)}
                          >
                            {/* <DeleteIcon /> */}
                            <FaRegTrashAlt/>
                          </IconButton>
                          <IconButton onClick={() => printPdf(row)}>
                            {/* <PrinterIcon /> */}
                            {/* <FiPrinter /> */}
                            <FaPrint/>
                          </IconButton>
                        </>
                      ) : (
                        <IconButton onClick={() => printPdf(row)}>
                          {/* <PrintIcon /> */}
                          <FaPrint/>
                        </IconButton>
                      )}
                    </Box>
                  </TableCell>
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={columns.length + 1} align="center">
                  No data available
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Box
        display="flex"
        justifyContent="space-between"
        alignItems="center"
        mt={2}
        px={2}
      >
        <Typography variant="body2">
          Showing {rows.length} entries of {totalEntries}
        </Typography>
        <Pagination
          count={totalPages}
          page={page}
          onChange={handlePageChange}
          size="small"
        />
      </Box>
    </Box>
  );
};

export default SortableList;
