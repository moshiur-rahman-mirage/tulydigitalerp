import React from "react";
import { TableRow, TableCell, Skeleton } from "@mui/material";

const TableSkeleton = ({ columns, numberOfRows = 5 }) => {
  return (
    <>
      {Array.from({ length: numberOfRows }).map((_, rowIndex) => (
        <TableRow
          key={rowIndex}
          sx={{
            backgroundColor: rowIndex % 2 === 0 ? "#f9f9f9" : "#ffffff",
            "& .MuiTableCell-root": {
              paddingTop: 0,
              paddingBottom: 0,
              borderBottom: "1px solid rgba(224, 224, 224, 1)",
            },
          }}
        >
          {columns.map((col) => (
            <TableCell key={col.field} sx={{ padding: "8px", fontSize: "0.875rem" }}>
              <Skeleton variant="text" width="100%" />
            </TableCell>
          ))}
          {/* Render a skeleton for the action column */}
          <TableCell sx={{ padding: "8px", fontSize: "0.875rem" }}>
            <Skeleton variant="circular" width={24} height={24} />
          </TableCell>
        </TableRow>
      ))}
    </>
  );
};

export default TableSkeleton;
