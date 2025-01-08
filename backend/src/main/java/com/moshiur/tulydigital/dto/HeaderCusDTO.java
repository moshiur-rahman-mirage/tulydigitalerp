package com.moshiur.tulydigital.dto;


import com.moshiur.tulydigital.model.Receiveheader;
import com.moshiur.tulydigital.model.Returnheader;
import lombok.Data;

@Data
public class HeaderCusDTO {
        private Receiveheader header;
        private String supplierName;
        private Returnheader returnHeader;

        // Constructor
        public HeaderCusDTO(Receiveheader header, String supplierName) {
            this.header = header;
            this.supplierName = supplierName;
        }

    public HeaderCusDTO(Returnheader header, String supplierName) {
        this.returnHeader = header;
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

