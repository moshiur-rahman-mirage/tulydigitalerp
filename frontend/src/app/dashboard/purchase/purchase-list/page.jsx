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
import SortableList from "@/app/ui/components/SortableList";

export default function Receive() {
  const zid=localStorage.getItem('zid');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [filters, setFilters] = useState({
    store: "",
    fromDate: "",
    toDate: "",
    search: "",
  });
  const [rows, setRows] = useState([]);
  const apiUrl = `api/pogrnheader/grnlist/${zid}`;
  const columns = [
    { field: 'xgrnnum', title: 'Receive No' },
    { field: 'xdate', title: 'Date' },
    { field: 'xcus', title: 'Supplier' },
    { field: 'xwh', title: 'Store' },
    { field: 'xstatus', title: 'Status' },
  ];

  const handleUpdate={

  }
  const handleDelete={

  }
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
          label="Status"
          variant="outlined"
          size="small"
          value={filters.status}
          onChange={(e) => handleFilterChange("status", e.target.value)}
        />
        <Button variant="contained" color="success" onClick={handleSearch}>
          Search
        </Button>
      </Box>

      {/* Table */}
      <SortableList
        apiUrl={apiUrl}
        columns={columns}
        onUpdate={handleUpdate}
        onDelete={handleDelete}
        additionalParams={{}} // Optional: Add extra parameters if needed
      />

      {/* Modal */}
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
          <ProductReceiveForm onClose={handleCloseModal} />
        </Box>
      </Modal>
    </Box>
  );
}
