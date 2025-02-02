"use client";

import React from "react";
import ReusableReport from "../../../utils/reusable_report";

const headerFields = [
  { key: "xgrnnum", label: "GRN No" },
  { key: "xstatusgrn", label: "Status" },
  { key: "xcusdesc", label: "Supplier" },
//   { key: "xref", label: "Reference" },
  { key: "xwh", label: "Warehouse" },
//   { key: "xmadd", label: "Address" },
  { key: "xdate", label: "Date" },
];

const detailFields = [
  { key: "xitem", label: "Item" },
  { key: "xdesc", label: "Description" },
  { key: "xqtygrn", label: "Qty GRN" },
  { key: "xunitpur", label: "Unit" },
  { key: "xrate", label: "Rate" },
  { key: "xlineamt", label: "Line Amount" },
];

const supConfig = [
  { header: "Supplier ID", field: "xcus" },
  { header: "Name", field: "xorg" },
  { header: "Address", field: "xmadd" },
];

const PurchaseReportPage = () => {
  return (
    <div>
      <ReusableReport
        apiUrl="/api/receive/date-wise-report"
        title="Date Wise Purchase Report"
        pdfFileName="purchase-report.pdf"
        excelFileName="purchase-report.xlsx"
        headerFields={headerFields}
        detailFields={detailFields}
        party="Supplier"
        partyConfig={supConfig}
      />
    </div>
  );
};

export default PurchaseReportPage;
