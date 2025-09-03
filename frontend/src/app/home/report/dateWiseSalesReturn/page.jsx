"use client";

import React from "react";
import ReusableReport from "../../../utils/reusable_report";

const headerFields = [
  { key: "xinvoicenumber", label: "Trxn" },
  { key: "xstatus", label: "Status" },
  { key: "xcusdesc", label: "Customer" },
  { key: "xwh", label: "Warehouse" },
  { key: "xdate", label: "Date" },
//   { key: "xlineamt", label: "Amount" },
];

const detailFields = [
    // { key: "xtrnnum", label: "Trxn" },
    { key: "xitem", label: "Item Code" },
    { key: "xdesc", label: "Name" },
    { key: "xqtygrn", label: "Qutntity" },
    { key: "xrate", label: "Rate" },
    { key: "xlineamt", label: "Amount" },
];

const supConfig = [
  { header: "Customer ID", field: "xcus" },
  { header: "Name", field: "xorg" },
  { header: "Address", field: "xmadd" },
];

const Sales = () => {
  return (
    <div>
      <ReusableReport
        apiUrl="/api/sales/date-wise-report?type=Sales Return"
        title="Date Wise Sales Return Report"
        pdfFileName="Sales-Return-report.pdf"
        excelFileName="Sales-Return-report.xlsx"
        headerFields={headerFields}
        detailFields={detailFields}
        party="Customer"
        partyConfig={supConfig}
      />
    </div>
  );
};

export default Sales;
