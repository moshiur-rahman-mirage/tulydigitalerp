package com.moshiur.tulydigital.dto;


import com.moshiur.tulydigital.model.Receiveheader;

public class GrnHeaderWithSupplierDto {
        private Receiveheader header;
        private String supplierName;

        // Constructor
        public GrnHeaderWithSupplierDto(Receiveheader header, String supplierName) {
            this.header = header;
            this.supplierName = supplierName;
        }

        // Getters and setters
        public Receiveheader getHeader() {
            return header;
        }

        public void setHeader(Receiveheader header) {
            this.header = header;
        }

        public String getSupplierName() {
            return supplierName;
        }

        public void setSupplierName(String supplierName) {
            this.supplierName = supplierName;
        }
    }

