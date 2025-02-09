import React from "react";
import { Document, Page, Text, View, StyleSheet } from "@react-pdf/renderer";

const styles = StyleSheet.create({
  page: {
    padding: 40,
    fontSize: 10,
    fontFamily: "Helvetica",
  },
  header: {
    backgroundColor: "white",
    color: "black",
    padding: 20,
    textAlign: "center",
  },
  title: {
    fontSize: 20,
    fontWeight: "bold",
  },
  companyDetails: {
    marginTop: 5,
  },
  invoiceDetails: {
    marginTop: 10,
  },
  section: {
    marginVertical: 10,
    paddingBottom: 10,
  },
  tableHeader: {
    flexDirection: "row",
    backgroundColor: "#f0f0f0",
    padding: 5,
    borderBottom: "1pt solid #000",
  },
  tableRow: {
    flexDirection: "row",
    padding: 5,
    borderBottom: "1pt solid #ddd",
  },
  col1: { width: "20%" },
  col2: { width: "35%" },
  col3: { width: "15%" },
  col4: { width: "15%" },
  col5: { width: "15%" },

  totalSection: {
    backgroundColor: "white",
    color: "black",
    padding: 10,
    textAlign: "right",
    marginTop: 10,
  },
  footer: {
    fontSize: 8,
    textAlign: "center",
    marginTop: 10,
    color: "#666",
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
}) => {
  const headingData = data?.heading || {};
  const detailsData = data?.details || [];
  const totalAmount = detailsData.reduce(
    (sum, item) => sum + (item.xlineamt || 0),
    0
  );

  return (
    <Document>
      <Page style={styles.page}>
        {/* Header Section */}
        <View style={styles.header}>
          <Text style={styles.title}>{reportName || "INVOICE"}</Text>
          <Text style={styles.companyDetails}>{organizationName}</Text>
          <Text>{address}</Text>
        </View>

        {/* Invoice Details Section */}
        <View style={styles.invoiceDetails}>
          {headingColumns.map((column, index) => (
            <Text key={index}>
              {column.title}: {headingData[column.field] || "N/A"}
            </Text>
          ))}
        </View>

        {/* Bill To Section */}
        {/* <View style={styles.section}>
          <Text>Bill To:</Text>
          <Text>{headingData.xcusdesc || "Customer Name"}</Text>
          <Text>{headingData.xmadd || "Customer Address"}</Text>
          <Text>{headingData.xcity || "City, Country"}</Text>
        </View> */}

        {/* Items Table Header */}
        <View style={styles.tableHeader}>
          {detailColumns.map((column, index) => (
            <Text
              key={index}
              style={{
                width: column.width ? column.width : defaultDynamicColWidth,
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
                }}
              >
                {column.field === "xrate" || column.field === "xlineamt"
                  ? `$${item[column.field]?.toFixed(2) || "0.00"}`
                  : item[column.field] || "N/A"}
              </Text>
            ))}
          </View>
        ))}

        {/* Total Section */}
        {/* Total Section: Create a row with empty cells except for the "xlineamt" column */}
        <View style={styles.totalSection}>
          <View style={{ flexDirection: "row" }}>
            {detailColumns.map((column, index) => {
              const colWidth = column.width
                ? column.width
                : defaultDynamicColWidth;
              if (column.field === "xlineamt") {
                return (
                  <Text
                    key={index}
                    style={{
                      width: colWidth,
                      textAlign: "right",
                      fontWeight: "bold",
                    }}
                  >
                    TOTAL: ${totalAmount.toFixed(2)}
                  </Text>
                );
              } else {
                return <Text key={index} style={{ width: colWidth }} />;
              }
            })}
          </View>
        </View>

        {/* Notes Section */}
        {/* <View style={styles.section}>
          <Text>NOTES:</Text>
          <Text>{headingData.xnote || "Thank you for your business!"}</Text>
        </View> */}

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
