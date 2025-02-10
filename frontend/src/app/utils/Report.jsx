import React from "react";
import { Document, Page, Text, View, Image, StyleSheet } from "@react-pdf/renderer";

// Define a default width for dynamic columns if not provided
const defaultDynamicColWidth = "20%";

const styles = StyleSheet.create({
  page: {
    padding: 40,
    fontSize: 10,
    fontFamily: "Helvetica",
  },
  headerContainer: {
    flexDirection: "row",
    justifyContent: "space-between", // Pushes items to both ends
    alignItems: "center",
    width: "100%",
    marginBottom: 20,
  },
  reportName: {
    fontSize: 26,
    padding: 5,
    fontWeight: "bold",
    textAlign: "left",
  },
  companyInfo: {
    alignItems: "flex-end",
  },
  companyName: {
    fontSize: 16,
    fontWeight: "bold",
  },
  address: {
    fontSize: 12,
    marginTop: 5,
  },
  invoiceDetails: {
    marginTop: 20,
    fontSize: 12,
  },
  detailRow: {
    flexDirection: "row",
    width: "100%",
    alignItems: "flex-start",
    marginBottom: 2,
  },
  detailLabel: {
    minWidth: 80,
    fontWeight: "bold",
    textAlign: "left",
    paddingRight: 5,
  },
  tableHeader: {
    flexDirection: "row",
    backgroundColor: "#f0f0f0",
    padding: 5,
    marginTop: 5,
    borderBottom: "1pt solid #000",
  },
  tableHeaderText: {
    fontWeight: "bold",
  },
  tableRow: {
    flexDirection: "row",
    padding: 5,
    borderBottom: "1pt solid #ddd",
  },
  totalSection: {
    marginTop: 10,
    paddingTop: 10,
    borderTop: "1pt solid #000",
  },
  totalRow: {
    flexDirection: "row",
    width: "100%",
  },
  totalLabel: {
    textAlign: "right",
    fontWeight: "bold",
    padding: 5,
  },
  totalValue: {
    textAlign: "right",
    fontWeight: "bold",
    padding: 5,
  },
  footer: {
    fontSize: 8,
    textAlign: "center",
    marginTop: 10,
    color: "#666",
  },
  // Optional: style for a company logo if provided
  logo: {
    width: 50,
    height: 50,
    objectFit: "contain",
  },
});

const PDFDocument = ({
  data,
  organizationName,
  address,
  headingColumns,
  detailColumns,
  caption,
  reportName,
  footerInfo,
  logo, // Optional prop for a company logo image URL
}) => {
  const headingData = data?.heading || {};
  const detailsData = data?.details || [];
  const moneySign = "$";
  const totalAmount = detailsData.reduce(
    (sum, item) => sum + (item.xlineamt || 0),
    0
  );

  return (
    <Document>
      <Page style={styles.page}>
        {/* Header Section */}
        <View style={styles.headerContainer}>
          <View style={{ flexDirection: "row", alignItems: "center" }}>
            {/* Optional Company Logo */}
            {logo && <Image style={styles.logo} src={logo} />}
            <Text style={styles.reportName}>
              {reportName || "INVOICE"}
            </Text>
          </View>

          {/* Company Details */}
          <View style={styles.companyInfo}>
            <Text style={styles.companyName}>{organizationName}</Text>
            <Text style={styles.address}>
              {address || localStorage.getItem("xmadd")}
            </Text>
          </View>
        </View>

        {/* Invoice Details Section */}
        <View style={styles.invoiceDetails}>
          {headingColumns.map((column, index) => (
            <View key={index} style={styles.detailRow}>
              <Text style={styles.detailLabel}>
                {column.title}:
              </Text>
              <Text style={{ textAlign: "left" }}>
                {headingData[column.field] || "N/A"}
              </Text>
            </View>
          ))}
        </View>

        {/* Uncomment the following section to include "Bill To" information if needed */}
        {/*
        <View style={styles.section}>
          <Text>Bill To:</Text>
          <Text>{headingData.xcusdesc || "Customer Name"}</Text>
          <Text>{headingData.xmadd || "Customer Address"}</Text>
          <Text>{headingData.xcity || "City, Country"}</Text>
        </View>
        */}

        {/* Items Table Header */}
        <View style={styles.tableHeader}>
          {detailColumns.map((column, index) => (
            <Text
              key={index}
              style={{
                width: column.width ? column.width : defaultDynamicColWidth,
                textAlign: ["Quantity", "Rate", "Amount"].includes(
                  column.header
                )
                  ? "right"
                  : "left",
                ...styles.tableHeaderText,
              }}
            >
              {column.header}
            </Text>
          ))}
        </View>

        {/* Items Table Rows */}
        {detailsData.map((item, index) => (
          <View key={index} style={styles.tableRow}>
            {detailColumns.map((column, colIndex) => (
              <Text
                key={colIndex}
                style={{
                  width: column.width ? column.width : defaultDynamicColWidth,
                  textAlign: ["xrate", "xlineamt", "xqty"].includes(
                    column.field
                  )
                    ? "right"
                    : "left",
                }}
              >
                {column.field === "xrate" || column.field === "xlineamt"
                  ? `${moneySign}${item[column.field]?.toFixed(2) || "0.00"}`
                  : item[column.field] || "N/A"}
              </Text>
            ))}
          </View>
        ))}

        {/* Total Section */}
        <View style={styles.totalSection}>
          <View style={styles.totalRow}>
            {detailColumns.map((column, index) => {
              const colWidth = column.width ? column.width : defaultDynamicColWidth;
              // Insert the total label and value in the last column (or the one with "xlineamt")
              if (column.field === "xlineamt") {
                return (
                  <React.Fragment key={index}>
                    <Text
                      style={{
                        width:
                          detailColumns[index - 1] && detailColumns[index - 1].width
                            ? detailColumns[index - 1].width
                            : defaultDynamicColWidth,
                        ...styles.totalLabel,
                      }}
                    >
                      Total :
                    </Text>
                    <Text
                      style={{
                        width: colWidth,
                        ...styles.totalValue,
                      }}
                    >
                      {moneySign}{totalAmount.toFixed(2)}
                    </Text>
                  </React.Fragment>
                );
              } else {
                return <Text key={index} style={{ width: colWidth }} />;
              }
            })}
          </View>
        </View>

        {/* Optional: Additional Section for Terms & Conditions, Payment Details, etc. */}
        {/*
        <View style={{ marginTop: 10, fontSize: 10 }}>
          <Text>Terms & Conditions:</Text>
          <Text>Payment is due within 30 days. Please contact us for any queries.</Text>
        </View>
        */}

        {/* Footer Section */}
        <Text style={styles.footer}>
          {caption || "Powered by"} {organizationName} | Prepared by:{" "}
          {footerInfo?.preparer || "Unknown"}
        </Text>
      </Page>
    </Document>
  );
};

export default PDFDocument;
