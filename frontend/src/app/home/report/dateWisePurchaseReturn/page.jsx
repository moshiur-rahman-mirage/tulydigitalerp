"use client";

import React from "react";
import ReusableReport from "../../../utils/reusable_report";

const headerFields = [
  { key: "xtrnxnum", label: "Trxn" },
  { key: "xstatus", label: "Status" },
  { key: "xcusdesc", label: "Supplier" },
  { key: "xwh", label: "Warehouse" },
  { key: "xdate", label: "Date" },
];

const detailFields = [
  { key: "xitem", label: "Item" },
  { key: "xdesc", label: "Description" },
  { key: "xqty", label: "Qty GRN" },
  { key: "xunitpur", label: "Unit" },
  { key: "xrate", label: "Rate" },
  { key: "xlineamt", label: "Line Amount" },
];

const supConfig = [
  { header: "Supplier ID", field: "xcus" },
  { header: "Name", field: "xorg" },
  { header: "Address", field: "xmadd" },
];

const PurchaseReturn = () => {
  return (
    <div>
      <ReusableReport
        apiUrl="/api/return/date-wise-report"
        title="Date Wise Purchase Return Report"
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

export default PurchaseReturn;
