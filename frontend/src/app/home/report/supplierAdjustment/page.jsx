"use client";

import React from "react";
import ReusableReport from "../../../utils/reusable_report";

const headerFields = [
  { key: "xtrnnumber", label: "Trxn" },
  { key: "xstatus", label: "Status" },
  { key: "xcusdesc", label: "Customer" },
  { key: "xwh", label: "Warehouse" },
  { key: "xdate", label: "Date" },
  { key: "xlineamt", label: "Amount" },
  { key: "xadjtype", label: "Adjustment Type" },
];

const detailFields = [
    { key: "xtrnnumber", label: "Trxn" },
    { key: "xstatus", label: "Status" },
    { key: "xcusdesc", label: "Supplier" },
    { key: "xwh", label: "Warehouse" },
    { key: "xdate", label: "Date" },
    { key: "xlineamt", label: "Amount" },
];

const supConfig = [
  { header: "Supplier ID", field: "xcus" },
  { header: "Name", field: "xorg" },
  { header: "Address", field: "xmadd" },
];

const SupplierAdjustment = () => {
  return (
    <div>
      <ReusableReport
        apiUrl="/api/adjustment/date-wise-report?type=Supplier"
        title="Date Wise Supplier Adjustment Report"
        pdfFileName="adjustment-report.pdf"
        excelFileName="adjustment-report.xlsx"
        headerFields={headerFields}
        // detailFields={detailFields}
        party="Supplier"
        partyConfig={supConfig}
      />
    </div>
  );
};

export default SupplierAdjustment;
