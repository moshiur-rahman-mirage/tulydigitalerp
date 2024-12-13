"use client";
import { useState } from "react";
import ProductReceiveForm from "./receive";
import {
  Button,
  TextField,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Modal,
  Typography,
  Box,
} from "@mui/material";

export default function Receive() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [filters, setFilters] = useState({
    store: "",
    fromDate: "",
    toDate: "",
    search: "",
  });
  const [rows, setRows] = useState([]);

  const handleOpenModal = () => setIsModalOpen(true);
  const handleCloseModal = () => setIsModalOpen(false);

  const handleFilterChange = (key, value) => {
    setFilters((prev) => ({ ...prev, [key]: value }));
  };

  const handleSearch = () => {
    // TODO: Fetch filtered data
    console.log("Searching with filters:", filters);
  };

  return (
    <Box sx={{ p: 3, bgcolor: "#f9fafb", minHeight: "100vh" }}>
      {/* Header */}
      <Box sx={{ display: "flex", justifyContent: "space-between", mb: 3 }}>
        <Typography variant="h5" fontWeight="bold" color="textPrimary">
          Receive List
        </Typography>
        <Button variant="contained" color="primary" onClick={handleOpenModal}>
          + Product Receive
        </Button>
      </Box>

      {/* Filters */}
      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: "repeat(5, 1fr)",
          gap: 2,
          mb: 3,
        }}
      >
        <TextField
          label="Store"
          variant="outlined"
          size="small"
          value={filters.store}
          onChange={(e) => handleFilterChange("store", e.target.value)}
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
        <TextField
          label="Search"
          variant="outlined"
          size="small"
          value={filters.search}
          onChange={(e) => handleFilterChange("search", e.target.value)}
        />
        <Button variant="contained" color="success" onClick={handleSearch}>
          Search
        </Button>
      </Box>

      {/* Table */}
      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Receive No</TableCell>
              <TableCell>Date</TableCell>
              <TableCell>Supplier</TableCell>
              <TableCell>Store</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Action</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {rows.length > 0 ? (
              rows.map((row, index) => (
                <TableRow key={index}>
                  <TableCell>{row.xgrnnum}</TableCell>
                  <TableCell>{row.xdate}</TableCell>
                  <TableCell>{row.xcus}</TableCell>
                  <TableCell>{row.xwh}</TableCell>
                  <TableCell>{row.xstatus}</TableCell>
                  <TableCell>
                    <Box sx={{ display: "flex", gap: 1 }}>
                      {row.xstatus === "Open" ? (
                        <Button
                          size="small"
                          color="success"
                          onClick={() => handleUpdate(row)}
                        >
                          Update
                        </Button>
                      ) : (
                        <Button size="small" disabled>
                          Update
                        </Button>
                      )}
                      {row.xstatus === "Open" ? (
                        <Button
                          size="small"
                          color="error"
                          onClick={() => handleDelete(row)}
                        >
                          Delete
                        </Button>
                      ) : (
                        <Button size="small" disabled>
                          Delete
                        </Button>
                      )}
                    </Box>
                  </TableCell>
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={6} align="center">
                  No data available
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      {/* Modal */}
      <Modal open={isModalOpen} onClose={handleCloseModal}>
        <Box
          sx={{
            position: "absolute",
            top: "50%",
            left: "50%",
            transform: "translate(-50%, -50%)",
            // width: "80%",
            bgcolor: "background.paper",
            // boxShadow: 24,
            p: 4,
            borderRadius: 2,
          }}
        >
          <ProductReceiveForm onClose={handleCloseModal} />
        </Box>
      </Modal>
    </Box>
  );
}
