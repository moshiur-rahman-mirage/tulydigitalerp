package com.moshiur.tulydigital.service;

public interface ValidationService {
    boolean isValidParty(int zid, String xcus);
    boolean isValidProductId(int zid,String xitem);

    boolean isValidEmp(int zid, String xstaff);

    boolean isValidNumber(String numberText);
    public boolean isDetailPresent(String tableName, String transactionColumn, String transactionNumber);
}
