"use client";
import React, { useEffect, useState } from "react";
import {
  Box,
  Typography,
  Divider,
  Card,
  CardContent,
  CircularProgress,
  Paper,
} from "@mui/material";
import axiosInstance from "@/app/utils/axiosInstance";
import Caption from "@/app/utils/Caption";

const GenericList = ({
  apiUrl, // API endpoint for fetching data
  caption, // Caption for the list
  columns, // Array of column configurations (field and title)
  onItemSelect, // Callback when an item is selected
  onRefresh, // Callback for refreshing data
  additionalParams = {},
  captionFont,
  bodyFont,
  xclass,
}) => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [hoveredIndex, setHoveredIndex] = useState(null);

  const handleMouseEnter = (index) => setHoveredIndex(index);
  const handleMouseLeave = () => setHoveredIndex(null);

  const fetchData = async () => {
    try {
      setLoading(true);
      setError(null); // Reset error state on each fetch attempt
      const response = await axiosInstance.get(apiUrl, {
        params: additionalParams,
      });
      setItems(response.data.data || response.data || []);
    } catch (error) {
      setError("No items available"); // Set error state if fetching fails
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (onRefresh) {
      onRefresh(() => fetchData());
    }
  }, [onRefresh]);

  useEffect(() => {
    fetchData();
  }, []);

  return (
    <Card
      className={`${xclass} w-full px-4 py-4 mx-auto shadow-lg rounded`}
      sx={{ overflowY: "auto", borderRadius: 2 }}
    >
      <Caption title={caption} />

      {columns && columns.length > 0 && (
        <Box
          display="flex"
          justifyContent="space-between"
          mt={2}
          mb={1}
          borderBottom={1}
          pb={1}
        >
          {columns.map((col, idx) => (
            <Typography
              key={idx}
              variant="subtitle1"
              sx={{
                fontWeight: "bold",
                fontSize: captionFont || "1rem",
                width: col.width || "20%",
                color: "#3f51b5",
              }}
            >
              {col.title}
            </Typography>
          ))}
        </Box>
      )}

      {/* Loading/Error/Content */}
      {loading ? (
        <Box
          display="flex"
          justifyContent="center"
          alignItems="center"
          height="200px"
        >
          <CircularProgress />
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
        <Box>
          {items.map((item, index) => (
            <Paper
              key={index}
              onClick={() => onItemSelect(item)}
              onMouseEnter={() => handleMouseEnter(index)}
              onMouseLeave={handleMouseLeave}
              sx={{
                backgroundColor:
                  hoveredIndex === index ? "#f5f5f5" : "transparent",
                cursor: "pointer",
                padding: "12px 16px",
                marginBottom: "8px",
                boxShadow: hoveredIndex === index ? 2 : 1,
                borderRadius: 2,
                transition: "all 0.2s ease",
              }}
            >
              <Box display="flex" justifyContent="space-between" mb={1}>
                {columns.map((col, idx) => (
                  <Box
                    key={idx}
                    flex={col.flex || "1"}
                    sx={{
                      width: col.width || "auto",
                      fontSize: bodyFont || "1rem",
                    }}
                  >
                    <Typography
                      sx={{
                        fontSize: bodyFont || "1rem",
                        fontWeight: "normal",
                        color: "#333",
                      }}
                      variant="body1"
                      align={col.align || "left"}
                    >
                      {item && item[col.field] !== undefined
                        ? item[col.field]
                        : "N/A"}
                    </Typography>
                  </Box>
                ))}
              </Box>
              {index < items.length - 1 && <Divider />}
            </Paper>
          ))}
        </Box>
      )}
    </Card>
  );
};

export default GenericList;
