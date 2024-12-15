"use client";

import { useState, useEffect } from "react";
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
import ProductReceiveForm from "./receive";
import ReceiveUpdate from "./ReceiveUpdate";
import axios from "axios";
import axiosInstance from "@/app/utils/axiosInstance";

export default function Receive() {
  const zid = localStorage.getItem("zid");
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isReceiveUpdateModalOpen, setIsReceiveUpdateModalOpen] = useState(false);
  const [selectedGrnNumber, setSelectedGrnNumber] = useState(null);
  const [grnData, setGrnData] = useState(null);
  const [filters, setFilters] = useState({
    store: "",
    fromDate: "",
    toDate: "",
    search: "",
  });

  const apiUrl = `api/pogrnheader/grnlist/${zid}`;
  const columns = [
    { field: "xgrnnum", title: "Receive No" },
    { field: "xdate", title: "Date" },
    { field: "xorg", title: "Supplier" },
    { field: "xlong", title: "Store" },
    { field: "xstatus", title: "Status" },
  ];

  const handleUpdate = async (row) => {
    setSelectedGrnNumber(row.xgrnnum);
    try {
      const response = await axiosInstance.get(`/api/grn/${zid}/${row.xgrnnum}`);
      console.log(response.data)
      setGrnData(response.data);
      setIsReceiveUpdateModalOpen(true);
    } catch (error) {
      console.error("Failed to fetch GRN data:", error);
    }
  };

  const handleOpenModal = () => setIsModalOpen(true);
  const handleCloseModal = () => setIsModalOpen(false);
  const handleReceiveUpdateCloseModal = () => setIsReceiveUpdateModalOpen(false);

  const handleFilterChange = (key, value) => {
    setFilters((prev) => ({ ...prev, [key]: value }));
  };

  const handleSearch = () => {
    console.log("Searching with filters:", filters);
    // Fetch filtered data
  };

  return (
    <Box sx={{ p: 3, bgcolor: "#f9fafb", minHeight: "100vh" }}>
      <Box sx={{ display: "flex", justifyContent: "space-between", mb: 3 }}>
        <Typography variant="h5" fontWeight="bold" color="textPrimary">
          Receive List
        </Typography>
        <Button variant="contained" color="primary" onClick={handleOpenModal}>
          + Product Receive
        </Button>
      </Box>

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

      <SortableList
        apiUrl={apiUrl}
        columns={columns}
        onUpdate={handleUpdate}
        additionalParams={{}}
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
          <ProductReceiveForm onClose={handleCloseModal} />
        </Box>
      </Modal>

      <Modal open={isReceiveUpdateModalOpen} onClose={handleReceiveUpdateCloseModal}>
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
          <ReceiveUpdate
            onClose={handleReceiveUpdateCloseModal}
            grnData={grnData}
            grnNumber={selectedGrnNumber}
          />
        </Box>
      </Modal>
    </Box>
  );
}
