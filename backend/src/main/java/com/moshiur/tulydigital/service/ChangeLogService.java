package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.model.DatabaseLog;
import com.moshiur.tulydigital.repository.DatabaseLogRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ChangeLogService {

    @Autowired
    private DatabaseLogRepository databaseLogRepository;

    @Autowired
    private EntityManager entityManager;

    // List of fields to exclude from comparison and logging
    private static final Set<String> EXCLUDED_FIELDS = new HashSet<>(Arrays.asList(
            "zauserid", "zuuserid", "ztime", "zutime"
    ));

    /**
     * Logs changes between the old and new data.
     *
     * @param userId          The user making the change.
     * @param tableName       The name of the table being modified.
     * @param primaryKeyTrn   The primary key of the record (e.g., trnnumber).
     * @param primaryKeyRow   The row key for detail tables (optional).
     * @param oldEntity       The old entity from the database.
     * @param newEntity       The new entity from the request.
     */
    public void logChanges(String userId, String tableName, String primaryKeyTrn, String primaryKeyRow, Object oldEntity, Object newEntity) {
        System.out.println("Logging changes for table: " + tableName);
        System.out.println("Old Entity: " + oldEntity);
        System.out.println("New Entity: " + newEntity);

        Map<String, Object> oldData = convertEntityToMap(oldEntity);
        Map<String, Object> newData = convertEntityToMap(newEntity);

        System.out.println("Old Data: " + oldData);
        System.out.println("New Data: " + newData);

        for (Map.Entry<String, Object> entry : newData.entrySet()) {
            String columnName = entry.getKey();
            Object newValue = entry.getValue();
            Object oldValue = oldData.get(columnName);

            if (EXCLUDED_FIELDS.contains(columnName)) {
                System.out.println("Skipping excluded field: " + columnName);
                continue;
            }

            String normalizedOldValue = normalizeValue(oldValue);
            String normalizedNewValue = normalizeValue(newValue);

            if (!areValuesEqual(normalizedOldValue, normalizedNewValue)) {
                saveLog(userId, tableName, primaryKeyTrn, primaryKeyRow, columnName, normalizedOldValue, normalizedNewValue);
            }
        }
    }

    /**
     * Saves the log entry to the database.
     *
     * @param userId          The user making the change.
     * @param tableName       The name of the table being modified.
     * @param primaryKeyTrn   The primary key of the record (e.g., trnnumber).
     * @param primaryKeyRow   The row key for detail tables (optional).
     * @param columnName      The name of the column being changed.
     * @param oldValue        The old value of the column.
     * @param newValue        The new value of the column.
     */
    private void saveLog(String userId, String tableName, String primaryKeyTrn, String primaryKeyRow, String columnName, String oldValue, String newValue) {
        DatabaseLog log = new DatabaseLog();
        log.setUserId(userId);
        log.setTimestamp(LocalDateTime.now());
        log.setTable(tableName);
        log.setColumn(columnName);
        log.setTrn(primaryKeyTrn);
        log.setRow(primaryKeyRow);
        log.setOldData(oldValue);
        log.setNewData(newValue);

        databaseLogRepository.save(log);
        System.out.println("Log saved: " + log);
    }

    /**
     * Compares two values, handling numeric types and normalization.
     *
     * @param oldValue The old value.
     * @param newValue The new value.
     * @return True if the values are equal, false otherwise.
     */
    private boolean areValuesEqual(Object oldValue, Object newValue) {
        if (oldValue == null && newValue == null) {
            return true;
        }
        if (oldValue == null || newValue == null) {
            return false;
        }

        if (isNumeric(oldValue) && isNumeric(newValue)) {
            return compareNumericValues(oldValue, newValue);
        }

        if (isDate(oldValue) && isDate(newValue)) {
            return compareDateValues(oldValue, newValue);
        }

        return oldValue.equals(newValue);
    }

    /**
     * Compares two numeric values.
     *
     * @param oldValue The old numeric value.
     * @param newValue The new numeric value.
     * @return True if the values are equal, false otherwise.
     */
    private boolean compareNumericValues(Object oldValue, Object newValue) {
        BigDecimal oldDecimal = toBigDecimal(oldValue);
        BigDecimal newDecimal = toBigDecimal(newValue);
        return oldDecimal.compareTo(newDecimal) == 0;
    }

    /**
     * Compares two date values.
     *
     * @param oldValue The old date value.
     * @param newValue The new date value.
     * @return True if the values are equal, false otherwise.
     */
    private boolean compareDateValues(Object oldValue, Object newValue) {
        Date oldDate = toDate(oldValue);
        Date newDate = toDate(newValue);
        return oldDate.equals(newDate);
    }

    /**
     * Checks if an object is numeric.
     *
     * @param value The object to check.
     * @return True if the object is numeric, false otherwise.
     */
    private boolean isNumeric(Object value) {
        if (value instanceof Number) {
            return true;
        }
        if (value instanceof String) {
            try {
                new BigDecimal((String) value);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    /**
     * Converts a numeric object to BigDecimal.
     *
     * @param value The numeric object to convert.
     * @return The BigDecimal representation of the value.
     */
    private BigDecimal toBigDecimal(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof String) {
            return new BigDecimal((String) value);
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        throw new IllegalArgumentException("Value is not numeric: " + value);
    }

    /**
     * Checks if an object is a date.
     *
     * @param value The object to check.
     * @return True if the object is a date, false otherwise.
     */
    private boolean isDate(Object value) {
        return value instanceof java.util.Date ||
                value instanceof java.sql.Timestamp ||
                (value instanceof String && ((String) value).matches("\\d{4}-\\d{2}-\\d{2}( \\d{2}:\\d{2}:\\d{2}(\\.\\d+)?)?"));
    }

    /**
     * Converts an object to a java.util.Date.
     *
     * @param value The object to convert.
     * @return The java.util.Date representation of the value.
     */
    private Date toDate(Object value) {
        if (value instanceof java.util.Date) {
            return (java.util.Date) value;
        }
        if (value instanceof java.sql.Timestamp) {
            return new java.util.Date(((java.sql.Timestamp) value).getTime());
        }
        if (value instanceof String) {
            try {
                String dateStr = (String) value;
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
                return dateFormat.parse(dateStr);
            } catch (ParseException e) {
                e.printStackTrace();
                throw new IllegalArgumentException("Invalid date format: " + value);
            }
        }
        throw new IllegalArgumentException("Value is not a date: " + value);
    }

    /**
     * Normalizes a value to a consistent format (e.g., dates to "yyyy-MM-dd HH:mm:ss.SSS").
     *
     * @param value The value to normalize.
     * @return The normalized value as a String.
     */
    private String normalizeValue(Object value) {
        if (value == null) {
            return null;
        }

        if (isDate(value)) {
            Date date = toDate(value);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            return dateFormat.format(date);
        }

        if (isNumeric(value)) {
            BigDecimal decimalValue = toBigDecimal(value).setScale(2, BigDecimal.ROUND_HALF_UP);
            return decimalValue.toPlainString(); // Avoid scientific notation
        }

        return value.toString();
    }

    /**
     * Converts an entity object to a map of field names and values.
     *
     * @param entity The entity object to convert.
     * @return A map of field names and values.
     */
    private Map<String, Object> convertEntityToMap(Object entity) {
        Map<String, Object> map = new HashMap<>();
        if (entity == null) {
            return map;
        }

        // Get all fields, including those from superclasses
        Class<?> clazz = entity.getClass();
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true); // Allow access to private fields
                try {
                    Object value = field.get(entity);
                    map.put(field.getName(), value);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
            clazz = clazz.getSuperclass(); // Move to the superclass
        }

        // Also include fields accessed via getters
        for (Method method : entity.getClass().getMethods()) {
            if (method.getName().startsWith("get") && method.getParameterCount() == 0) {
                String fieldName = method.getName().substring(3);
                fieldName = fieldName.substring(0, 1).toLowerCase() + fieldName.substring(1); // Convert to camelCase
                try {
                    Object value = method.invoke(entity);
                    map.put(fieldName, value);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        return map;
    }




    /**
     * Retrieves filtered, sorted, and paginated audit logs.
     *
     * @param user        The user ID to filter by (optional).
     * @param table       The table name to filter by (optional).
     * @param column      The column name to filter by (optional).
     * @param trn         The transaction number to filter by (optional).
     * @param fromDate    The start date to filter by (optional).
     * @param toDate      The end date to filter by (optional).
     * @param page        The page number for pagination.
     * @param size        The number of records per page.
     * @param sortBy      The field to sort by.
     * @param ascending   Whether to sort in ascending order.
     * @return A paginated list of audit logs.
     */
    public Page<DatabaseLog> getAuditLog(
            String user, String table, String column, String trn,
            String fromDate, String toDate,
            int page, int size, String sortBy, boolean ascending) {

        // Base query for data
        StringBuilder baseQuery = new StringBuilder(
                "SELECT dl from DatabaseLog dl where 1=1"
        );

        // Base query for count
        StringBuilder countQuery = new StringBuilder(
                "SELECT COUNT(dl) FROM DatabaseLog dl WHERE 1=1"
        );

        // Dynamic conditions
        if (user != null && !user.isEmpty()) {
            baseQuery.append(" AND dl.userId = :user");
            countQuery.append(" AND dl.userId = :user");
        }
        if (table != null && !table.isEmpty()) {
            baseQuery.append(" AND dl.table = :table");
            countQuery.append(" AND dl.table = :table");
        }
        if (column != null && !column.isEmpty()) {
            baseQuery.append(" AND dl.column = :column");
            countQuery.append(" AND dl.column = :column");
        }
        if (trn != null && !trn.isEmpty()) {
            baseQuery.append(" AND dl.trn = :trn");
            countQuery.append(" AND dl.trn = :trn");
        }
        if (fromDate != null && !fromDate.isEmpty()) {
            baseQuery.append(" AND dl.timestamp >= :fromDate");
            countQuery.append(" AND dl.timestamp >= :fromDate");
        }
        if (toDate != null && !toDate.isEmpty()) {
            baseQuery.append(" AND dl.timestamp <= :toDate");
            countQuery.append(" AND dl.timestamp <= :toDate");
        }

        // Sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            baseQuery.append(" ORDER BY dl.").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            baseQuery.append(" ORDER BY dl.timestamp DESC"); // Default sorting
        }

        // Count query
        TypedQuery<Long> countTypedQuery = entityManager.createQuery(countQuery.toString(), Long.class);
        setParameters(countTypedQuery, user, table, column, trn, fromDate, toDate);
        long totalRecords = countTypedQuery.getSingleResult();

        // Data query with pagination
        TypedQuery<DatabaseLog> dataQuery = entityManager.createQuery(baseQuery.toString(), DatabaseLog.class);
        setParameters(dataQuery, user, table, column, trn, fromDate, toDate);

        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<DatabaseLog> results = dataQuery.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }

    /**
     * Sets query parameters dynamically.
     *
     * @param query      The query to set parameters for.
     * @param user       The user ID.
     * @param table      The table name.
     * @param column     The column name.
     * @param trn        The transaction number.
     * @param fromDate   The start date.
     * @param toDate     The end date.
     */
    private void setParameters(TypedQuery<?> query, String user, String table, String column, String trn, String fromDate, String toDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        if (user != null && !user.isEmpty()) query.setParameter("user", user);
        if (table != null && !table.isEmpty()) query.setParameter("table", table);
        if (column != null && !column.isEmpty()) query.setParameter("column", column);
        if (trn != null && !trn.isEmpty()) query.setParameter("trn", trn);
        if (fromDate != null && !fromDate.isEmpty()) query.setParameter("fromDate", LocalDateTime.parse(fromDate, formatter));
        if (toDate != null && !toDate.isEmpty()) query.setParameter("toDate", LocalDateTime.parse(toDate, formatter));
    }


}