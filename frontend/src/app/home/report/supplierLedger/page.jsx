"use client";

import React from "react";
import ReusableReport from "../../../utils/reusable_report";

const headerFields = [
  { key: "xvoucher", label: "Trxn" },
  { key: "xtypetrn", label: "Type" },
  { key: "xcusdesc", label: "Supplier" },
  { key: "xwh", label: "Warehouse" },
  { key: "xdate", label: "Date" },
  { key: "xlineamt", label: "Amount" }
];



const supConfig = [
  { header: "Supplier ID", field: "xcus" },
  { header: "Name", field: "xorg" },
  { header: "Address", field: "xmadd" },
];

const CustomerLedger = () => {
  return (
    <div>
      <ReusableReport
        apiUrl="/api/cash-flow/date-wise-report?type=Supplier"
        title="Date Wise Supplier Ledger"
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

export default CustomerLedger;
