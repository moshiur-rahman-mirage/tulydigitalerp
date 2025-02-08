// components/PDFDocument.js
import React from "react";
import {
  Document,
  Page,
  Text,
  View,
  StyleSheet,
  Image,
} from "@react-pdf/renderer";

// Define the styles for our PDF layout.
const styles = StyleSheet.create({
  page: {
    padding: 40,
    fontSize: 12,
    fontFamily: "Helvetica",
    position: "relative", // Required for absolute positioning of footer
  },
  header: {
    marginBottom: 20,
  },
  headerRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "flex-start",
    marginBottom: 10,
  },
  logo: {
    width: 50,
    height: 50,
    marginRight: 10,
  },
  businessInfo: {
    flexDirection: "column",
  },
  organizationName: {
    fontSize: 16,
    fontWeight: "bold",
  },
  reportName: {
    fontSize: 14,
  },
  caption: {
    fontSize: 12,
    marginTop: 8,
    fontStyle: "italic",
    textAlign: "left",
  },
  headingSection: {
    marginBottom: 20,
  },
  columnRow: {
    flexDirection: "row",
    justifyContent: "space-between",
    marginBottom: 4,
    textAlign: "left",
  },
  detailsSection: {
    marginBottom: 20,
  },
  detailHeaderRow: {
    flexDirection: "row",
    borderBottom: "1pt solid #000",
    paddingBottom: 4,
    marginBottom: 4,
  },
  detailHeaderCell: {
    flex: 1,
    fontWeight: "bold",
  },
  detailRow: {
    flexDirection: "row",
    borderBottom: "1pt solid #eee",
    paddingVertical: 4,
  },
  detailCell: {
    flex: 1,
  },
  // Footer is absolutely positioned at the bottom left.
  footer: {
    position: "absolute",
    bottom: 20,
    left: 20,
    fontSize: 12,
  },
});

const PDFDocument = ({
  data,
  headingColumns,
  detailColumns, // Optional detail columns
  caption,
  reportName,
  organizationName,
  footerInfo,
  logo,
}) => {
  // Data from the API is provided in the "data" prop.
  // We assume the API returns an object with a "heading" and "details" property.
  const headingData = data.heading;
  const detailsData = data.details || [];

  return (
    <Document>
      <Page style={styles.page}>
        {/* Header Section */}
        <View style={styles.header}>
          <View style={styles.headerRow}>
            {logo && <Image style={styles.logo} src={logo} />}
            <View style={styles.businessInfo}>
              <Text style={styles.organizationName}>{organizationName}</Text>
              <Text style={styles.reportName}>{reportName}</Text>
            </View>
          </View>
          {caption && <Text style={styles.caption}>{caption}</Text>}
        </View>

        {/* Dynamic Heading Section */}
        <View style={styles.headingSection}>
          {headingColumns.map((col, index) => (
            <View key={index} style={styles.columnRow}>
              <Text>{col.title}:</Text>
              <Text>
                {headingData[col.field] !== null &&
                headingData[col.field] !== undefined
                  ? headingData[col.field]
                  : "N/A"}
              </Text>
            </View>
          ))}
        </View>

        {/* Conditionally Render Details Section If detailColumns Are Provided */}
        {detailColumns && (
          <View style={styles.detailsSection}>
            <Text
              style={{
                marginBottom: 8,
                fontWeight: "bold",
                textAlign: "left",
              }}
            >
              Details
            </Text>
            {/* Detail Header Row */}
            <View style={styles.detailHeaderRow}>
              {detailColumns.map((col, index) => (
                <Text key={index} style={styles.detailHeaderCell}>
                  {col.header}
                </Text>
              ))}
            </View>

            {/* Render Detail Rows */}
            {detailsData.map((item, idx) => (
              <View key={idx} style={styles.detailRow}>
                {detailColumns.map((col, index) => (
                  <Text key={index} style={styles.detailCell}>
                    {item[col.field] !== null && item[col.field] !== undefined
                      ? item[col.field]
                      : "N/A"}
                  </Text>
                ))}
              </View>
            ))}
          </View>
        )}

        {/* Footer Section - Only render on the last page */}
        <Text
          style={styles.footer}
          render={({ pageNumber, totalPages }) =>
            pageNumber === totalPages
              ? `Prepared by: ${footerInfo?.preparer || "N/A"}`
              : ""
          }
        />
      </Page>
    </Document>
  );
};

export default PDFDocument;
