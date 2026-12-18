package com.moshiur.tulydigital.shared.service;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public interface CommonService<T,Id> {

    Optional<T> findByZidAndTransactionNumber(int zid,String column, String transactionNumber);
    Iterable<T> findByZid(int zid);
    List<T> findRowsOfTransaction(int zid, String transactionNumberColumn, String transactionNumber);
    JpaRepository<T, Id> getRepository();
    String approveRequest(int zid, String user, String position, String tornum, int ypd, String status, String aprcs);
    void deleteByConditions(int zid, String column, String transactionNumber, int row);
    void deleteByZidAndTransactionNumber(int zid, String column, String transactionNumber);
    String confirmRequest(int zid, String user, String position, String wh, String tornum, String request);
    Page<T> findByZidWithPaginationAndSorting(int zid, int page, int size, String sortBy, boolean ascending);
    Page<T> findByZidAndOtherWithPaginationAndSorting(int zid, String columnName, String columnValue, int page, int size, String sortBy, boolean ascending);
    List<T> getBySearchTextAndZid(int zid, String searchText, List<String> searchFields, Map<String, Object> whereConditions);
    List<Object[]> getDynamicData(List<String> selectedFields, Map<String, Object> whereConditions);
    List<Map<String, Object>> getDynamicDataWithColumnNames(
            List<String> selectedFields, Map<String, Object> whereConditions);
    T save(T entity);
    int updateTableWithDynamicColumnsAndWhere(
            String tableName,
            Map<String, Object> updates,
            Map<String, Object> whereConditions
    );

    String generateTransactionNumber(String tableName, String columnName, String prefix, int length);

    String generateTransactionNumberWithYear(String tableName, String columnName, String prefix, int length, boolean includeYear);


    boolean isDataPresent(int zid, String transactionColumn, String transactionNumber);


}
