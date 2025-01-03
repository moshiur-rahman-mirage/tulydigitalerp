"use client";
import React, { useEffect, useState } from "react";
import {
  Box,
  Typography,
  Card,
  CircularProgress,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
} from "@mui/material";
import axiosInstance from "@/app/utils/axiosInstance";
import Caption from "@/app/utils/Caption";

const GenericList = ({
  apiUrl,
  caption,
  columns,
  onItemSelect,
  onRefresh,
  additionalParams = {},
  captionFont,
  bodyFont,
  xclass,
}) => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchData = async () => {
    try {
      setLoading(true);
      setError(null);
      const response = await axiosInstance.get(apiUrl, {
        params: additionalParams,
      });
      setItems(response.data.data || response.data || []);
    } catch (error) {
      setError("No items available");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [onRefresh]);

  useEffect(() => {
    fetchData();
  }, []);

  return (
    <Card
      className={`${xclass} w-full mx-auto shadow-lg rounded`}
      sx={{ overflowY: "auto", borderRadius: 2, padding: 0 }}
    >
      <Caption title={caption} />

      {loading ? (
        <Box display="flex" justifyContent="center" alignItems="center" height="150px">
          <CircularProgress size={24} />
        </Box>
      ) : error ? (
        <Typography variant="body1" color="error" align="center">
          {error}
        </Typography>
      ) : items.length === 0 ? (
        <Typography variant="body1" align="center">
          No items available
        </Typography>
      ) : (
        <TableContainer component={Paper}>
          <Table size="small">
            <TableHead>
              <TableRow>
                {columns.map((col, idx) => (
                  <TableCell
                    key={idx}
                    sx={{
                      fontWeight: "bold",
                      fontSize: captionFont || "0.9rem",
                      color: "#3f51b5",
                    }}
                  >
                    {col.title}
                  </TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {items.map((item, index) => (
                <TableRow
                  key={index}
                  onClick={() => onItemSelect(item)}
                  sx={{
                    cursor: "pointer",
                    "&:hover": {
                      backgroundColor: "#f5f5f5",
                    },
                  }}
                >
                  {columns.map((col, idx) => (
                    <TableCell key={idx} align={col.align || "left"}>
                      <Typography
                        sx={{ fontSize: bodyFont || "0.9rem", color: "#333" }}
                        variant="body2"
                      >
                        {item && item[col.field] !== undefined ? item[col.field] : "N/A"}
                      </Typography>
                    </TableCell>
                  ))}
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Card>
  );
};

export default GenericList;
