import React from "react";
import html2pdf from "html2pdf.js";
import { useAuth } from "./authProvider";
import { formatFieldValue } from "./formatFieldValue";

const ReportTemplate = ({
  data,
  leftHeadingColumns = [],
  rightHeadingColumns = [],
  detailColumns = [],
  caption = "",
  reportName = "Invoice",
  organizationName = "Graphic Design Invoice",
  footerInfo = {},
  logo,
  address,
  phone
}) => {

  const { heading = {}, details = [] } = data;

  const subtotal = details.reduce(
    (sum, item) => sum + (parseFloat(item.xlineamt) || 0),
    0
  );
  const tax = 50;
  const total = subtotal + tax;

  const generatePDF = () => {
    const element = document.getElementById("invoice");
    const opt = {
      margin: 10,
      filename: "invoice.pdf",
      image: { type: "jpeg", quality: 0.98 },
      html2canvas: { scale: 2 },
      jsPDF: { unit: "mm", format: "a4", orientation: "portrait" },
    };
    html2pdf().set(opt).from(element).save();
  };

  const currentDate = new Date();
  const formattedDate = `${currentDate.getDate()}-${currentDate.toLocaleString(
    "en-US",
    {
      month: "short",
    }
  )}-${currentDate.getFullYear()}`;

  return (
    <>
      <style>
        {`
        @media print {
  body {
    -webkit-print-color-adjust: exact !important; /* Ensures colors are printed */
    print-color-adjust: exact !important;
  }

  .header-top {
    display: block !important;
  }

  .report-name {
    text-align: center !important;
    width: 100% !important;
  }

  th, td {
    padding: 12px 10px !important;
    line-height: 1.6 !important;
    border: 1px solid #ddd !important;
  }

  .totalsContainer, .totalsRow {
    font-size: 14px !important;
  }

  .businessName, .headerText, .sectionTitle {
    color: black !important;
  }

  .table {
    width: 100% !important;
    border-collapse: collapse !important;
    background-color: #fff !important;
  }

  .th {
    background-color: #f5f5f5 !important;
    border-bottom: 2px solid #ddd !important;
    text-align: left !important;
  }

  .td {
    border-bottom: 1px solid #ddd !important;
    text-align: left !important;
  }

  .rightAligned {
    text-align: right !important;
  }
}

      `}
      </style>
      <div id="invoice" style={styles.container}>
        <div style={styles.header}>
          <div className="header-top" style={styles.headerTop}>
            <h1 style={styles.businessName}>{organizationName}</h1>
          </div>
          <h2 className="report-name" style={styles.reportName}>
            {reportName}
          </h2>
          <p style={styles.headerText}>
            {address}
          </p>
          <p style={styles.headerText}>
            {phone}
          </p>
        </div>

        {caption && <div style={styles.caption}>{caption}</div>}

        <div style={styles.flexContainer}>
          <div style={styles.billTo}>
            <h3 style={styles.sectionTitle}>Bill To</h3>
            {leftHeadingColumns.map((col, index) => (
              <p key={index} style={styles.text}>
                {heading[col.field] ||
                  (col.field === "xmadd") ||
                  "N/A"}
              </p>
            ))}
          </div>

          <div style={styles.invoiceInfo}>
            {rightHeadingColumns.map((col, index) => (
              <p key={index} style={styles.text}>
                <strong>{col.title}: </strong>
                <span style={col.field.toLowerCase().includes("status") ? {
                  color: /confirmed|approved/i.test(String(heading[col.field])) ? "#16805c" : "#b96829",
                  fontWeight: 700,
                } : undefined}>
                  {formatFieldValue(heading[col.field])}
                </span>
               
              </p>
            ))}
          </div>
        </div>

        <table style={styles.table}>
          <thead>
            <tr>
              {detailColumns.map((col, index) => {
                const lowerHeader = col.header.toLowerCase();
                const isRightAligned =
                  lowerHeader === "rate" ||
                  lowerHeader === "quantity" ||
                  lowerHeader === "amount";
                return (
                  <th
                    key={index}
                    style={{
                      ...styles.th,
                      ...(isRightAligned && styles.rightAligned),
                    }}
                  >
                    {col.header}
                  </th>
                );
              })}
            </tr>
          </thead>
          <tbody>
            {details.map((item, rowIndex) => (
              <tr key={rowIndex} style={rowIndex % 2 ? styles.rowAlt : {}}>
                {detailColumns.map((col, colIndex) => {
                  const lowerHeader = col.header.toLowerCase();
                  const isRightAligned =
                    lowerHeader === "rate" ||
                    lowerHeader === "quantity" ||
                    lowerHeader === "amount";
                  return (
                    <td
                      key={colIndex}
                      style={{
                        ...styles.td,
                        ...(isRightAligned && styles.rightAligned),
                      }}
                    >
                      {formatFieldValue(item[col.field])}
                      {/* {item[col.field]} */}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>

        <div style={styles.totalsContainer}>
          <div style={styles.totalsRow}>
            <span style={styles.totalLabel}>Subtotal:</span>
            <span style={styles.totalValue}>${subtotal.toFixed(2)}</span>
          </div>
          <div style={styles.totalsRow}>
            <span style={styles.totalLabel}>Tax:</span>
            <span style={styles.totalValue}>${tax.toFixed(2)}</span>
          </div>
          <div style={styles.totalsRow}>
            <span style={styles.totalLabel}>Total Amount:</span>
            <span style={styles.totalValue}>${total.toFixed(2)}</span>
          </div>
        </div>

        {footerInfo?.preparer && (
          <div style={styles.footer}>
            <p style={styles.preparedBy}>
              <strong>Prepared by:</strong> {footerInfo.preparer} |{" "}
              {formattedDate}
            </p>
          </div>
        )}
      </div>
    </>
  );
};

const styles = {
  container: {
    maxWidth: "800px",
    margin: "20px auto",
    padding: "20px",
    fontFamily: "Arial, sans-serif",
    backgroundColor: "#fff",
  },
  header: {
    backgroundColor: "#eaf3d5",
    padding: "20px",
    textAlign: "center",
  },
  headerTop: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
  },
  businessName: {
    fontSize: "22px",
    fontWeight: "bold",
    margin: 0,
    textAlign: "center",
    width: "100%",
  },
  reportName: {
    fontSize: "18px",
    fontWeight: "bold",
    marginTop: "5px",
    marginBottom: "10px",
    textAlign: "center",
    width: "100%",
  },
  headerText: {
    fontSize: "14px",
    color: "#555",
    margin: 0,
  },
  printIcon: {
    cursor: "pointer",
    padding: "5px",
  },
  caption: {
    textAlign: "center",
    margin: "10px 0",
    fontSize: "16px",
    color: "#444",
  },
  flexContainer: {
    display: "flex",
    justifyContent: "space-between",
    padding: "10px 0",
  },
  billTo: {
    flex: 1,
  },
  invoiceInfo: {
    flex: 1,
    textAlign: "right",
  },
  sectionTitle: {
    fontSize: "16px",
    fontWeight: "bold",
    color: "#333",
    margin: "0 0 5px 0",
  },
  text: {
    fontSize: "14px",
    color: "#555",
    margin: "2px 0",
    lineHeight: "1.2",
  },
  table: {
    width: "100%",
    borderCollapse: "collapse",
    marginBottom: "10px",
    backgroundColor: "#fff",
  },
  th: {
    borderBottom: "2px solid #ddd",
    padding: "10px",
    backgroundColor: "#f5f5f5",
    textAlign: "left",
    fontSize: "14px",
  },
  td: {
    borderBottom: "1px solid #ddd",
    padding: "10px",

    fontSize: "14px",
    color: "#555",
    lineHeight: "1.4",
  },
  rowAlt: {
    backgroundColor: "#f9f9f9",
  },
  rightAligned: {
    textAlign: "right",
  },
  totalsContainer: {
    textAlign: "right",
    fontSize: "14px",
    padding: "10px 0",
  },
  totalsRow: {
    display: "flex",
    justifyContent: "flex-end",
    alignItems: "center",
    fontSize: "16px",
    fontWeight: "bold",
    marginBottom: "5px",
  },
  totalLabel: {
    width: "150px",
    textAlign: "right",
    paddingRight: "10px",
  },
  totalValue: {
    minWidth: "80px",
    textAlign: "right",
  },
  footer: {
    marginTop: "30px",
    paddingTop: "15px",
    borderTop: "1px solid #eee",
  },
  preparedBy: {
    fontSize: "12px",
    color: "#555",
    textAlign: "right",
    marginTop: "10px",
  },
};

export default ReportTemplate;
