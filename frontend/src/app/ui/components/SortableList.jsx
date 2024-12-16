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
} from "@mui/material";
import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import PrintIcon from "@mui/icons-material/Print";

import axiosInstance from "@/app/utils/axiosInstance";

const SortableList = ({
  apiUrl,
  columns,
  onUpdate,
  onDelete,
  searchClicked,
  additionalParams = {},
  defaultPageSize = 20,
}) => {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(defaultPageSize);
  const [totalPages, setTotalPages] = useState(0);
  const [xsortField, setSortField] = useState("");
  const [sortOrder, setSortOrder] = useState("asc");

  // Construct API URL with dynamic query params
  const constructApiUrl = useMemo(() => {
    const sortQuery = xsortField ? `&sortBy=${xsortField}&ascending=${sortOrder === "asc"}` : "";
    return `${apiUrl}?page=${page - 1}&size=${pageSize}${sortQuery}`;
  }, [apiUrl, page, pageSize, xsortField, sortOrder]);

  // Fetch data from the API
  const fetchData = async () => {
    setLoading(true);
    try {
      const response = await axiosInstance.get(constructApiUrl, {
        params: { ...additionalParams },
      });
      console.log({...additionalParams})
      console.log(response)
      setRows(response.data.content || []);
      setTotalPages(response.data.page.totalPages || 1);
    } catch (error) {
      console.error("Error fetching data:", error);
    } finally {
      setLoading(false);
      
    }
  };

  // Refetch data whenever page, pageSize, sort, or filters change
  useEffect(() => {
    fetchData();
  }, [constructApiUrl, additionalParams,searchClicked]);

  const handlePageChange = (event, newPage) => {
    setPage(newPage);
  };

  const handleSort = (field) => {
    setSortField(field);
    setSortOrder((prev) => (prev === "asc" ? "desc" : "asc"));
  };

  return (
    <Box>
      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              {columns.map((col) => (
                <TableCell
                  key={col.field}
                  sx={{ fontWeight: "bold", cursor: "pointer" }}
                  onClick={() => handleSort(col.field)}
                >
                  {col.title} {xsortField === col.field ? (sortOrder === "asc" ? "▲" : "▼") : ""}
                </TableCell>
              ))}
              <TableCell sx={{ fontWeight: "bold" }}>Action</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {loading ? (
              <TableRow>
                <TableCell colSpan={columns.length + 1} align="center">
                  <CircularProgress size={24} />
                </TableCell>
              </TableRow>
            ) : rows.length > 0 ? (
              rows.map((row, index) => (
                <TableRow
                  key={index}
                  sx={{
                    backgroundColor: index % 2 === 0 ? "#f9f9f9" : "#ffffff",
                    "&:hover": {
                      backgroundColor: "#f1f1f1",
                    },
                  }}
                >
                  {columns.map((col) => (
                    <TableCell key={col.field} sx={{ padding: "8px", fontSize: "0.875rem" }}>
                      {row[col.field] || "N/A"}
                    </TableCell>
                  ))}
                  <TableCell>
                    <Box sx={{ display: "flex", gap: 1 }}>
                      {row.xstatusdoc === "Open" ? (
                        <>
                          <IconButton color="success" onClick={() => onUpdate(row)}>
                            <EditIcon />
                          </IconButton>
                          <IconButton color="error" onClick={() => onDelete(row)}>
                            <DeleteIcon />
                          </IconButton>
                          <IconButton color="success" onClick={() => onDelete(row)}>
                          <CheckCircleIcon />
                          </IconButton>
                          <IconButton>
                          <PrintIcon/>
                          </IconButton>
                        </>
                      ) : (
                        <>
                          <IconButton disabled>
                            <EditIcon />
                          </IconButton>
                          <IconButton disabled>
                            <DeleteIcon />
                          </IconButton>
                        </>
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

      <Box display="flex" justifyContent="center" mt={2}>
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
