// components/PDFDocument.js
import React from "react";
import { Document, Page, Text, View, StyleSheet, Image } from "@react-pdf/renderer";

const styles = StyleSheet.create({
  page: {
    padding: 40,
    fontSize: 10,
    fontFamily: "Helvetica",
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    borderBottom: '1pt solid #000',
    paddingBottom: 10,
    marginBottom: 15,
  },
  companySection: {
    width: '60%',
  },
  invoiceInfo: {
    width: '35%',
    textAlign: 'right',
  },
  title: {
    fontSize: 20,
    fontWeight: 'bold',
    marginBottom: 5,
  },
  section: {
    marginBottom: 10,
  },
  subtitle: {
    fontSize: 12,
    fontWeight: 'bold',
    marginBottom: 5,
  },
  tableHeader: {
    flexDirection: 'row',
    backgroundColor: '#f0f0f0',
    padding: 5,
    borderBottom: '1pt solid #000',
  },
  tableRow: {
    flexDirection: 'row',
    padding: 5,
    borderBottom: '1pt solid #eee',
  },
  col1: { width: '20%' },
  col2: { width: '35%' },
  col3: { width: '15%' },
  col4: { width: '15%' },
  col5: { width: '15%' },
  totalRow: {
    flexDirection: 'row',
    justifyContent: 'flex-end',
    marginTop: 10,
    paddingTop: 5,
  },
  footer: {
    position: 'absolute',
    bottom: 20,
    left: 0,
    right: 0,
    textAlign: 'center',
    fontSize: 8,
    color: '#666',
  },
});

const PDFDocument = ({ data, organizationName, footerInfo }) => {
  const headingData = data?.heading || {};
  const detailsData = data?.details || [];
  const totalAmount = detailsData.reduce((sum, item) => sum + (item.xlineamt || 0), 0);

  return (
    <Document>
      <Page style={styles.page}>
        {/* Header Section */}
        <View style={styles.header}>
          <View style={styles.companySection}>
            <Text style={styles.title}>{organizationName}</Text>
            <Text>123 Business Street</Text>
            <Text>New York, NY 10001</Text>
            <Text>United States</Text>
          </View>

          <View style={styles.invoiceInfo}>
            <Text style={styles.title}>INVOICE</Text>
            <Text>Invoice #: {headingData.xinvoicenumber || 'N/A'}</Text>
            <Text>Date: {headingData.xdate || 'N/A'}</Text>
          </View>
        </View>

        {/* Bill To Section */}
        <View style={styles.section}>
          <Text style={styles.subtitle}>INVOICE TO:</Text>
          <Text>{headingData.xcusdesc || 'Customer Name'}</Text>
          <Text>{headingData.xmadd || 'Customer Address'}</Text>
          <Text>{headingData.xcity || 'City, Country'}</Text>
        </View>

        {/* Items Table */}
        <View style={styles.tableHeader}>
          <Text style={styles.col1}>ITEMS</Text>
          <Text style={styles.col2}>DESCRIPTION</Text>
          <Text style={styles.col3}>QTY</Text>
          <Text style={styles.col4}>PRICE</Text>
          <Text style={styles.col5}>AMOUNT</Text>
        </View>

        {detailsData.map((item, index) => (
          <View key={index} style={styles.tableRow}>
            <Text style={styles.col1}>{item.xitem || 'N/A'}</Text>
            <Text style={styles.col2}>{item.xdesc || 'N/A'}</Text>
            <Text style={styles.col3}>{item.xqty || 'N/A'}</Text>
            <Text style={styles.col4}>${item.xrate?.toFixed(2) || '0.00'}</Text>
            <Text style={styles.col5}>${item.xlineamt?.toFixed(2) || '0.00'}</Text>
          </View>
        ))}

        {/* Total Section */}
        <View style={styles.totalRow}>
          <View style={{ width: '30%' }}>
            <View style={styles.tableRow}>
              <Text style={styles.col4}>TOTAL:</Text>
              <Text style={styles.col5}>${totalAmount.toFixed(2)}</Text>
            </View>
          </View>
        </View>

        {/* Notes Section */}
        <View style={[styles.section, { marginTop: 15 }]}>
          <Text style={styles.subtitle}>NOTES:</Text>
          <Text>{headingData.xnote || 'Thank you for your business!'}</Text>
        </View>

        {/* Footer */}
        <Text style={styles.footer}>
          Powered by {organizationName}
        </Text>
      </Page>
    </Document>
  );
};

export default PDFDocument;