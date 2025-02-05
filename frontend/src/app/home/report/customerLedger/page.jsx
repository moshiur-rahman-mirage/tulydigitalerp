"use client";

import React from "react";
import ReusableReport from "../../../utils/reusable_report";

const headerFields = [
  { key: "xvoucher", label: "Trxn" },
  { key: "xtypetrn", label: "Type" },
  { key: "xcusdesc", label: "Customer" },
  { key: "xwh", label: "Warehouse" },
  { key: "xdate", label: "Date" },
  { key: "xlineamt", label: "Amount" }
];



const supConfig = [
  { header: "Customer ID", field: "xcus" },
  { header: "Name", field: "xorg" },
  { header: "Address", field: "xmadd" },
];

const CustomerLedger = () => {
  return (
    <div>
      <ReusableReport
        apiUrl="/api/cash-flow/date-wise-report?type=Customer"
        title="Date Wise Customer Ledger"
        pdfFileName="adjustment-report.pdf"
        excelFileName="adjustment-report.xlsx"
        headerFields={headerFields}
        // detailFields={detailFields}
        party="Customer"
        partyConfig={supConfig}
      />
    </div>
  );
};

export default CustomerLedger;
