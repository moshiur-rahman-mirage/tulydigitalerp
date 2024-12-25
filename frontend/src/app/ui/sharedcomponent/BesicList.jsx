import React, { useEffect, useState } from "react";
import {
  Table,
  TableHead,
  TableBody,
  TableRow,
  TableCell,
  Paper,
  CircularProgress,
  Typography,
  TableContainer,
} from "@mui/material";
import axiosInstance from "@/app/utils/axiosInstance";

const BesicList = ({ xtype, zid, onItemSelect,count }) => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchData = async () => {
    try {
      const response = await axiosInstance.get(
        `/api/xcodes/dropdownlist?zid=${zid}&xtype=${xtype}`
      );
      setItems(response.data);
    } catch (error) {
      console.error("Error fetching list items:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [zid, xtype,count]);

  return (
    <Paper elevation={3} style={{ marginTop: "15px", borderRadius: "4px" }}>
      <TableContainer style={{ maxHeight: "400px" }}>
        {loading ? (
          <div style={{ textAlign: "center", padding: "16px" }}>
            <CircularProgress size={24} />
          </div>
        ) : items.length === 0 ? (
          <Typography
            variant="body2"
            color="textSecondary"
            align="center"
            style={{ padding: "16px" }}
          >
            No items available
          </Typography>
        ) : (
          <Table stickyHeader>
            {/* Table Head */}
            <TableHead>
              <TableRow>
                <TableCell style={{ fontWeight: "bold" }}>Type</TableCell>
                <TableCell style={{ fontWeight: "bold" }}>Code</TableCell>
              </TableRow>
            </TableHead>
            {/* Table Body */}
            <TableBody>
              {items.map((item, index) => (
                <TableRow
                  key={index}
                  hover
                  onClick={() => onItemSelect(item)}
                  style={{ cursor: "pointer" }}
                >
                  <TableCell>{item.xtype || "N/A"}</TableCell>
                  <TableCell>{item.xcode || "N/A"}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        )}
      </TableContainer>
    </Paper>
  );
};

export default BesicList;
