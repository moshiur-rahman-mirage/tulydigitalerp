package com.moshiur.tulydigital.audit.service;

import com.moshiur.tulydigital.audit.config.AuditProperties;
import com.moshiur.tulydigital.audit.domain.DatabaseLog;
import com.moshiur.tulydigital.audit.repository.DatabaseLogRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class ChangeLogService {


    private final DatabaseLogRepository databaseLogRepository;

    private final EntityManager entityManager;
    private final AuditProperties auditProperties;

    // List of fields to exclude from comparison and logging
    private static final Set<String> EXCLUDED_FIELDS = new HashSet<>(Arrays.asList(
            "zauserid", "zuuserid", "ztime", "zutime","class"
    ));

    // Date/time formatters
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ChangeLogService(DatabaseLogRepository databaseLogRepository, EntityManager entityManager,
                            AuditProperties auditProperties) {
        this.databaseLogRepository = databaseLogRepository;
        this.entityManager = entityManager;
        this.auditProperties = auditProperties;
    }

    /**
     * Logs changes between the old and new data.
     */
    public void logChanges(String userId, String tableName, String primaryKeyTrn, String primaryKeyRow,
                           Object oldEntity, Object newEntity) {
        Map<String, Object> oldData = convertEntityToMap(oldEntity);
        Map<String, Object> newData = convertEntityToMap(newEntity);

        for (Map.Entry<String, Object> entry : newData.entrySet()) {
            String columnName = entry.getKey();
            Object newValue = entry.getValue();
            Object oldValue = oldData.get(columnName);

            
            
            

            if (EXCLUDED_FIELDS.contains(columnName)) continue;

            String normalizedOldValue = normalizeValue(oldValue);
            String normalizedNewValue = normalizeValue(newValue);

            if (!areValuesEqual(normalizedOldValue, normalizedNewValue) && auditProperties.isLog()) {
                saveLog(userId, tableName, primaryKeyTrn, primaryKeyRow,
                        columnName, normalizedOldValue, normalizedNewValue);
            }
        }
    }

    /**
     * Saves the log entry to the database.
     */
    private void saveLog(String userId, String tableName, String primaryKeyTrn, String primaryKeyRow,
                         String columnName, String oldValue, String newValue) {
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
    }

    /**
     * Compares two values with proper type handling.
     */
    private boolean areValuesEqual(Object oldValue, Object newValue) {
        if (oldValue == null && newValue == null) return true;
        if (oldValue == null || newValue == null) return false;

        if (isTemporal(oldValue) && isTemporal(newValue)) {
            return compareTemporalValues(oldValue, newValue);
        }

        if (isNumeric(oldValue) && isNumeric(newValue)) {
            return compareNumericValues(oldValue, newValue);
        }

        return Objects.equals(oldValue, newValue);
    }

    /**
     * Compares temporal values (LocalDate/LocalDateTime).
     */
    private boolean compareTemporalValues(Object oldValue, Object newValue) {
        if (oldValue instanceof LocalDate && newValue instanceof LocalDate) {
            return ((LocalDate) oldValue).isEqual((LocalDate) newValue);
        }
        if (oldValue instanceof LocalDateTime && newValue instanceof LocalDateTime) {
            return ((LocalDateTime) oldValue).isEqual((LocalDateTime) newValue);
        }
        return false;
    }

    /**
     * Compares numeric values.
     */
    private boolean compareNumericValues(Object oldValue, Object newValue) {
        BigDecimal oldDecimal = toBigDecimal(oldValue);
        BigDecimal newDecimal = toBigDecimal(newValue);
        return oldDecimal.compareTo(newDecimal) == 0;
    }

    /**
     * Checks if value is numeric.
     */
    private boolean isNumeric(Object value) {
        if (value instanceof Number) return true;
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
     * Checks if value is a temporal type.
     */
    private boolean isTemporal(Object value) {
        return value instanceof LocalDate ||
                value instanceof LocalDateTime ||
                (value instanceof String && isTemporalString((String) value));
    }

    /**
     * Checks if string represents a valid date/time.
     */
    private boolean isTemporalString(String value) {
        try {
            parseTemporal(value);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Converts string to temporal type.
     */
    private Object parseTemporal(String value) {
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(value, DATE_FORMATTER);
            } catch (DateTimeParseException e2) {
//                throw new IllegalArgumentException("Invalid date format: " + value);
                throw e2;
            }
        }
    }

    /**
     * Normalizes values for consistent comparison.
     */
    private String normalizeValue(Object value) {
        if (value == null) return null;

        if (value instanceof LocalDate) {
            return ((LocalDate) value).format(DATE_FORMATTER);
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(DATE_TIME_FORMATTER);
        }
        if (value instanceof String && isTemporal(value)) {
            return normalizeTemporalString((String) value);
        }
        if (isNumeric(value)) {
            return toBigDecimal(value).stripTrailingZeros().toPlainString();
        }

        return value.toString();
    }

    /**
     * Normalizes temporal strings to standard format.
     */
    private String normalizeTemporalString(String value) {
        Object temporal = parseTemporal(value);
        if (temporal instanceof LocalDate) {
            return ((LocalDate) temporal).format(DATE_FORMATTER);
        }
        return ((LocalDateTime) temporal).format(DATE_TIME_FORMATTER);
    }

    /**
     * Converts numeric objects to BigDecimal.
     */
    private BigDecimal toBigDecimal(Object value) {
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof String) return new BigDecimal((String) value);
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        throw new IllegalArgumentException("Unsupported numeric type: " + value.getClass());
    }

    /**
     * Converts entity to map of field values.
     */
    private Map<String, Object> convertEntityToMap(Object entity) {
        Map<String, Object> map = new HashMap<>();
        if (entity == null) return map;

        Class<?> clazz = entity.getClass();
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(entity);
                    map.put(field.getName(), value);
                } catch (IllegalAccessException e) {
                    // Handle reflection error
                }
            }
            clazz = clazz.getSuperclass();
        }

        for (Method method : entity.getClass().getMethods()) {
            if (method.getName().startsWith("get") && method.getParameterCount() == 0) {
                String fieldName = method.getName().substring(3);
                fieldName = Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
                try {
                    Object value = method.invoke(entity);
                    map.put(fieldName, value);
                } catch (Exception e) {
                    // Handle invocation error
                }
            }
        }

        return map;
    }

    /**
     * Retrieves filtered audit logs with pagination.
     */
    public Page<DatabaseLog> getAuditLog(String user, String table, String column, String trn,
                                         LocalDate fromDate, LocalDate toDate,
                                         int page, int size, String sortBy, boolean ascending) {

        StringBuilder baseQuery = new StringBuilder("SELECT dl FROM DatabaseLog dl WHERE 1=1");
        StringBuilder countQuery = new StringBuilder("SELECT COUNT(dl) FROM DatabaseLog dl WHERE 1=1");

        Map<String, Object> params = new HashMap<>();

        if (user != null && !user.isEmpty()) {
            appendCondition(baseQuery, countQuery, "dl.userId = :user");
            params.put("user", user);
        }
        if (table != null && !table.isEmpty()) {
            appendCondition(baseQuery, countQuery, "dl.table = :table");
            params.put("table", table);
        }
        if (column != null && !column.isEmpty()) {
            appendCondition(baseQuery, countQuery, "dl.column = :column");
            params.put("column", column);
        }
        if (trn != null && !trn.isEmpty()) {
            appendCondition(baseQuery, countQuery, "dl.trn = :trn");
            params.put("trn", trn);
        }
        if (fromDate != null ) {
            appendCondition(baseQuery, countQuery, "dl.timestamp >= :fromDate");
            params.put("fromDate", fromDate);
        }
        if (toDate != null) {
            appendCondition(baseQuery, countQuery, "dl.timestamp <= :toDate");
            params.put("toDate", toDate);
        }

        handleSorting(baseQuery, sortBy, ascending);

        TypedQuery<DatabaseLog> dataQuery = entityManager.createQuery(baseQuery.toString(), DatabaseLog.class);
        TypedQuery<Long> countQueryObj = entityManager.createQuery(countQuery.toString(), Long.class);

        params.forEach((key, value) -> {
            dataQuery.setParameter(key, value);
            countQueryObj.setParameter(key, value);
        });

        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<DatabaseLog> results = dataQuery.getResultList();
        long total = countQueryObj.getSingleResult();

        return new PageImpl<>(results, PageRequest.of(page, size), total);
    }

    private void appendCondition(StringBuilder base, StringBuilder count, String condition) {
        base.append(" AND ").append(condition);
        count.append(" AND ").append(condition);
    }

    private void handleSorting(StringBuilder query, String sortBy, boolean ascending) {
        if (sortBy != null && !sortBy.isEmpty()) {
            query.append(" ORDER BY dl.").append(sortBy)
                    .append(ascending ? " ASC" : " DESC");
        } else {
            query.append(" ORDER BY dl.timestamp DESC");
        }
    }


}