package com.moshiur.tulydigital.service;


import com.moshiur.tulydigital.model.DatabaseLog;
import com.moshiur.tulydigital.repository.DatabaseLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChangeLogService {

    @Autowired
    private DatabaseLogRepository databaseLogRepository;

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
        Map<String, Object> oldData = convertEntityToMap(oldEntity);
        Map<String, Object> newData = convertEntityToMap(newEntity);

        for (Map.Entry<String, Object> entry : newData.entrySet()) {
            String columnName = entry.getKey();
            Object newValue = entry.getValue();
            Object oldValue = oldData.get(columnName);

            // Check if the value has changed
            if (oldValue == null || !oldValue.equals(newValue)) {
                DatabaseLog log = new DatabaseLog();
                log.setUserId(userId);
                log.setTimestamp(LocalDateTime.now());
                log.setTableName(tableName);
                log.setColumnName(columnName);
                log.setPrimaryKeyTrn(primaryKeyTrn);
                log.setPrimaryKeyRow(primaryKeyRow);
                log.setOldData(oldValue != null ? oldValue.toString() : null);
                log.setNewData(newValue != null ? newValue.toString() : null);

                // Save the log
                databaseLogRepository.save(log);
            }
        }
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

        // Use reflection to get all fields of the entity
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true); // Allow access to private fields
            try {
                Object value = field.get(entity);
                map.put(field.getName(), value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return map;
    }
}