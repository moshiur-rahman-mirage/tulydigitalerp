package com.moshiur.tulydigital.dto;


import com.moshiur.tulydigital.model.Pogrnheader;

public class GrnHeaderWithSupplierDto {
        private Pogrnheader header;
        private String supplierName;

        // Constructor
        public GrnHeaderWithSupplierDto(Pogrnheader header, String supplierName) {
            this.header = header;
            this.supplierName = supplierName;
        }

        // Getters and setters
        public Pogrnheader getHeader() {
            return header;
        }

        public void setHeader(Pogrnheader header) {
            this.header = header;
        }

        public String getSupplierName() {
            return supplierName;
        }

        public void setSupplierName(String supplierName) {
            this.supplierName = supplierName;
        }
    }

