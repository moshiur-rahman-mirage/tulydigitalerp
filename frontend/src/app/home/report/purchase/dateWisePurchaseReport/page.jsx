"use client";

import React, { useState, useEffect } from 'react';
import { 
  Box,
  Typography,
  Grid,
  TextField,
  Button,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Modal
} from '@mui/material';
import { DatePicker } from '@mui/x-date-pickers/DatePicker';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns'; // or AdapterDayjs for dayjs
import { utils, writeFile } from 'xlsx';
import jsPDF from 'jspdf';
import 'jspdf-autotable';
import axiosInstance from '@/app/utils/axiosInstance';
import XcodesDropdown from '@/app/ui/components/XcodesDropdown';
import DynamicDropdown from '@/app/ui/components/DynamicDropdown';

const PurchaseReport = () => {
  const zid = localStorage.getItem("zid");
  const [data, setData] = useState([]);
  const [filters, setFilters] = useState({
    fromDate: new Date(),
    toDate: new Date(),
    store: '',
    supplier: '',
    grnStatus: ''
  });

  // Styling constants
  const borderColor = '#e0e0e0';
  const headerBgColor = '#f0f2ff';
  const rowHoverColor = '#f8f9fa';

  const fetchData = async () => {
    try {
      const response = await axiosInstance.get('/api/receive/date-wise-report', {
        params: {
          startDate: filters.fromDate.toISOString().split('T')[0],
          endDate: filters.toDate.toISOString().split('T')[0],
          store: filters.store,
          supplierId: filters.supplier,
          status: filters.grnStatus
        }
      });
      setData(response.data);
    } catch (error) {
      console.error('Error fetching data:', error);
    }
  };

  const exportToPDF = () => {
    const doc = new jsPDF();
    data.forEach((grn, index) => {
      if(index > 0) doc.addPage();
      doc.autoTable({
        head: [['GRN Number', 'Date', 'Supplier', 'Warehouse', 'Status']],
        body: [[grn.xgrnnum, grn.xdate, grn.xcusdesc, grn.xwh, grn.xstatusdoc]],
        theme: 'grid'
      });
      doc.autoTable({
        startY: doc.lastAutoTable.finalY + 10,
        head: [['Item Code', 'Description', 'Quantity', 'Unit', 'Rate', 'Total']],
        body: grn.details.map(detail => [
          detail.xitem,
          detail.xdesc,
          detail.xqtygrn,
          detail.xunitpur,
          detail.xrate,
          detail.xlineamt
        ]),
        theme: 'grid'
      });
    });
    doc.save('purchase-report.pdf');
  };

  const exportToExcel = () => {
    const headerWs = utils.json_to_sheet(data.map(grn => ({
      'GRN Number': grn.xgrnnum,
      Date: grn.xdate,
      Supplier: grn.xcusdesc,
      Warehouse: grn.xwh,
      Status: grn.xstatusdoc
    })));
    const detailWs = utils.json_to_sheet(data.flatMap(grn => 
      grn.details.map(detail => ({
        'GRN Number': grn.xgrnnum,
        'Item Code': detail.xitem,
        Description: detail.xdesc,
        Quantity: detail.xqtygrn,
        Unit: detail.xunitpur,
        Rate: detail.xrate,
        Total: detail.xlineamt
      }))
    ));
    const wb = utils.book_new();
    utils.book_append_sheet(wb, headerWs, "Headers");
    utils.book_append_sheet(wb, detailWs, "Details");
    writeFile(wb, 'purchase-report.xlsx');
  };

  return (
    <LocalizationProvider dateAdapter={AdapterDateFns}>
      <Box sx={{ p: 3, bgcolor: "#fff", minHeight: "100vh" }}>
        {/* Header Section */}
        <Box sx={{ display: "flex", justifyContent: "space-between", mb: 3 }}>
          <Typography variant="h5" fontWeight="bold" color="textPrimary">
            Date Wise Purchase Report
          </Typography>
          <Box>
            <Button 
              variant="contained" 
              color="primary" 
              onClick={exportToExcel}
              sx={{ mr: 1 }}
            >
              Excel
            </Button>
            <Button 
              variant="contained" 
              color="secondary"
              onClick={exportToPDF}
            >
              PDF
            </Button>
          </Box>
        </Box>

        {/* Filter Section */}
        <Box
          sx={{
            display: "grid",
            gridTemplateColumns: "repeat(5, 1fr)",
            gap: 2,
            mb: 3,
          }}
        >
          <DatePicker
            label="From Date"
            value={filters.fromDate}
            onChange={(newValue) => setFilters({...filters, fromDate: newValue})}
            sx={{ width: '100%' }}
            slotProps={{ textField: { size: 'small' } }}
          />
          <DatePicker
            label="To Date"
            value={filters.toDate}
            onChange={(newValue) => setFilters({...filters, toDate: newValue})}
            sx={{ width: '100%' }}
            slotProps={{ textField: { size: 'small' } }}
          />
          <XcodesDropdown
            id="store"
            label="Store"
            type="Store"
            onSelect={(value) => setFilters({...filters, store: value})}
            value={filters.store}
          />
          <XcodesDropdown
            id="supplier"
            label="Supplier"
            type="Supplier"
            onSelect={(value) => setFilters({...filters, supplier: value})}
            value={filters.supplier}
          />
          <Button
            variant="contained"
            color="success"
            onClick={fetchData}
            sx={{ height: '40px' }}
          >
            Generate
          </Button>
        </Box>

        {/* Report Data */}
        {data.map((grn) => (
          <Box 
            key={grn.xgrnnum}
            sx={{ 
              mb: 2,
              border: `1px solid ${borderColor}`,
              borderRadius: 1,
              overflow: 'hidden',
            }}
          >
            {/* Header Row */}
            <Box sx={{ 
              p: 2,
              display: 'flex',
              alignItems: 'center',
              backgroundColor: headerBgColor,
              borderBottom: `1px solid ${borderColor}`
            }}>
              <Grid container spacing={2}>
                <Grid item xs={3}>
                  <Typography variant="subtitle2">
                    <strong>GRN:</strong> {grn.xgrnnum}
                  </Typography>
                </Grid>
                <Grid item xs={3}>
                  <Typography variant="subtitle2">
                    <strong>Date:</strong> {grn.xdate}
                  </Typography>
                </Grid>
                <Grid item xs={4}>
                  <Typography variant="subtitle2">
                    <strong>Supplier:</strong> {grn.xcusdesc}
                  </Typography>
                </Grid>
                <Grid item xs={2}>
                  <Typography variant="subtitle2">
                    <strong>Status:</strong> {grn.xstatusdoc}
                  </Typography>
                </Grid>
              </Grid>
            </Box>

            {/* Detail Table */}
            <TableContainer component={Paper} elevation={0}>
              <Table size="small">
                <TableHead>
                  <TableRow sx={{ backgroundColor: headerBgColor }}>
                    <TableCell sx={{ fontWeight: 600 }}>Item Code</TableCell>
                    <TableCell sx={{ fontWeight: 600 }}>Description</TableCell>
                    <TableCell sx={{ fontWeight: 600 }} align="right">Qty</TableCell>
                    <TableCell sx={{ fontWeight: 600 }}>Unit</TableCell>
                    <TableCell sx={{ fontWeight: 600 }} align="right">Rate</TableCell>
                    <TableCell sx={{ fontWeight: 600 }} align="right">Total</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {grn.details.map((detail) => (
                    <TableRow 
                      key={`${grn.xgrnnum}-${detail.xitem}`}
                      hover
                      sx={{ '&:hover': { backgroundColor: rowHoverColor } }}
                    >
                      <TableCell>{detail.xitem}</TableCell>
                      <TableCell>{detail.xdesc}</TableCell>
                      <TableCell align="right">{detail.xqtygrn}</TableCell>
                      <TableCell>{detail.xunitpur}</TableCell>
                      <TableCell align="right">{detail.xrate?.toFixed(2)}</TableCell>
                      <TableCell align="right">{detail.xlineamt?.toFixed(2)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          </Box>
        ))}
      </Box>
    </LocalizationProvider>
  );
};

export default PurchaseReport;