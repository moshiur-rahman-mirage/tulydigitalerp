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
  Typography,
  IconButton,
} from "@mui/material";
import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import axiosInstance from "@/app/utils/axiosInstance";

const SortableList = ({
  apiUrl,
  columns,
  onUpdate,
  onDelete,
  additionalParams = {},
  defaultPageSize = 20,
}) => {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(defaultPageSize);
  const [totalPages, setTotalPages] = useState(0);
  const [xsortField, setSortField] = useState("");
  const [searchTerm, setSearchTerm] = useState("");
  const [sortOrder, setSortOrder] = useState("asc");

  const constructApiUrl = useMemo(() => {
    return `${apiUrl}?page=${
      page - 1
    }&size=${pageSize}&sortBy=${xsortField}&ascending=${sortOrder === "desc"}`;
  }, [apiUrl, page, pageSize, xsortField, sortOrder]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const response = await axiosInstance.get(constructApiUrl, {
        params: {
          page: page - 1,
          size: pageSize,
          ...additionalParams,
        },
      });
      setRows(response.data.content || []);
      setTotalPages(response.data.page.totalPages || 1);
    } catch (error) {
      console.error("Error fetching data:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [page, pageSize]);

  const handlePageChange = (event, newPage) => {
    setPage(newPage);
  };

  const filteredRows = useMemo(() => {
    if (!searchTerm) return rows;
    return rows.filter((row) =>
      columns.some((col) =>
        String(row[col.field] || "")
          .toLowerCase()
          .includes(searchTerm.toLowerCase())
      )
    );
  }, [rows, searchTerm, columns]);

  return (
    <Box>
      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              {columns.map((col) => (
                <TableCell key={col.field} sx={{ fontWeight: "bold" }}>
                  {col.title}
                </TableCell>
              ))}
              <TableCell sx={{ fontWeight: "bold"}}>
                Action
              </TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {loading ? (
              <TableRow>
                <TableCell colSpan={columns.length + 1} align="center">
                  <CircularProgress size={24} />
                </TableCell>
              </TableRow>
            ) : filteredRows.length > 0 ? (
              filteredRows.map((row, index) => (
                <TableRow
                  key={index}
                  sx={{
                    backgroundColor: index % 2 === 0 ? "#f9f9f9" : "#ffffff", 
                    "&:hover": {
                      backgroundColor: "#f1f1f1",
                    },
                    height: '10px',
                  }}
                >
                  {columns.map((col) => (
                    <TableCell
                      key={col.field}
                      sx={{
                        padding: "0px 8px", // Reduce cell padding
                        fontSize: "0.875rem", // Adjust font size if needed
                      }}
                    >
                      {row[col.field] || "N/A"}
                    </TableCell>
                  ))}
                  <TableCell>
                    <Box sx={{ display: "flex", gap: 1 }}>
                      {row.xstatus === "Open" ? (
                        <IconButton
                          color="success"
                          onClick={() => onUpdate(row)}
                        >
                          <EditIcon />
                        </IconButton>
                      ) : (
                        <IconButton disabled>
                          <EditIcon />
                        </IconButton>
                      )}
                      {row.xstatus === "Open" ? (
                        <IconButton color="error" onClick={() => onDelete(row)}>
                          <DeleteIcon />
                        </IconButton>
                      ) : (
                        <IconButton disabled>
                          <DeleteIcon />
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
