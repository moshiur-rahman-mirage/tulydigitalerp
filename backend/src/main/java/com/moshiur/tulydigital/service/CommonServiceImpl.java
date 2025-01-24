package com.moshiur.tulydigital.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;

import java.sql.SQLOutput;
import java.sql.Types;
import java.time.Year;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public abstract class CommonServiceImpl<T, ID> implements CommonService<T, ID> {

    private static final Logger logger = LoggerFactory.getLogger(CommonServiceImpl.class);


    @Autowired
    protected NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    protected abstract NamedParameterJdbcTemplate getNamedParameterJdbcTemplate();

    @Override
    public abstract JpaRepository<T, ID> getRepository();

    @Autowired
    private EntityManager entityManager;


    public CommonServiceImpl() {
    }

    @Autowired
    public CommonServiceImpl(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public Optional<T> findByZidAndTransactionNumber(int zid, String transactionNumberColumn, String transactionNumber) {
        String sql = "SELECT * FROM " + getTableName() +
                " WHERE zid = :zid AND " + transactionNumberColumn + " = :transactionNumber";
        Map<String, Object> params = Map.of("zid", zid, "transactionNumber", transactionNumber);

        return namedParameterJdbcTemplate.query(sql, params, getRowMapper()).stream().findFirst();
    }

    @Override
    public List<T> findRowsOfTransaction(int zid, String transactionNumberColumn, String transactionNumber) {
        String sql = "SELECT * FROM " + getTableName() +
                " WHERE zid = :zid AND " + transactionNumberColumn + " = :transactionNumber";

        Map<String, Object> params = Map.of("zid", zid, "transactionNumber", transactionNumber);

        return namedParameterJdbcTemplate.query(sql, params, getRowMapper());
    }




    @Override
    public Iterable<T> findByZid(int zid) {
        String sql = "SELECT * FROM " + getTableName() + " WHERE zid = :zid";
        Map<String, Object> params = Map.of("zid", zid);
        return namedParameterJdbcTemplate.query(sql, params, getRowMapper());
    }

    @Override
    public void deleteByZidAndTransactionNumber(int zid, String column, String transactionNumber) {
        String sql = "DELETE FROM " + getTableName() + " WHERE zid = :zid AND " + column + " = :transactionNumber";
        Map<String, Object> params = Map.of("zid", zid, "transactionNumber", transactionNumber);
        namedParameterJdbcTemplate.update(sql, params);
    }


    @Override
    public void deleteByConditions(int zid, String column, String transactionNumber, int row) {
        String sql = "DELETE FROM " + getTableName() + " WHERE zid = :zid AND " + column + " = :transactionNumber and xrow = :row ";
        Map<String, Object> params = Map.of("zid", zid, "transactionNumber", transactionNumber, "row", row);
        namedParameterJdbcTemplate.update(sql, params);
    }

    @Override
    public Page<T> findByZidWithPaginationAndSorting(int zid, int page, int size, String sortBy, boolean ascending) {
        String sql = "SELECT * FROM " + getTableName() + " WHERE zid = :zid ORDER BY " + sortBy + (ascending ? " ASC" : " DESC");

        int offset = page * size;
        sql += " OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY";

        Map<String, Object> params = Map.of(
                "zid", zid,
                "size", size,
                "offset", offset
        );
        List<T> content = namedParameterJdbcTemplate.query(sql, params, getRowMapper());

        String countSql = "SELECT COUNT(1) FROM " + getTableName() + " WHERE zid = :zid";
        int totalCount = namedParameterJdbcTemplate.queryForObject(countSql, Map.of("zid", zid), Integer.class);
        Pageable pageable = PageRequest.of(page, size, Sort.by(ascending ? Sort.Order.asc(sortBy) : Sort.Order.desc(sortBy)));
        return new PageImpl<>(content, pageable, totalCount);
    }


    @Override
    public Page<T> findByZidAndOtherWithPaginationAndSorting(
            int zid,
            String columnName,
            String columnValue,
            int page,
            int size,
            String sortBy,
            boolean ascending
    ) {

        StringBuilder sql = new StringBuilder("SELECT * FROM " + getTableName() + " WHERE zid = :zid");
        if (columnName != null && columnValue != null) {
            sql.append(" AND ").append(columnName).append(" = :").append(columnName);
        }

        sql.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        int offset = page * size;
        sql.append(" OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY");

        Map<String, Object> params = new HashMap<>();
        params.put("zid", zid);
        if (columnName != null && columnValue != null) {
            params.put(columnName, columnValue);
        }
        params.put("size", size);
        params.put("offset", offset);

        List<T> content = namedParameterJdbcTemplate.query(sql.toString(), params, getRowMapper());

        StringBuilder countSql = new StringBuilder("SELECT COUNT(1) FROM " + getTableName() + " WHERE zid = :zid");
        if (columnName != null && columnValue != null) {
            countSql.append(" AND ").append(columnName).append(" = :").append(columnName);
        }

        int totalCount = namedParameterJdbcTemplate.queryForObject(countSql.toString(), params, Integer.class);
        Pageable pageable = PageRequest.of(page, size, Sort.by(ascending ? Sort.Order.asc(sortBy) : Sort.Order.desc(sortBy)));

        return new PageImpl<>(content, pageable, totalCount);
    }

    public List<T> getBySearchTextAndZid(int zid, String searchText, List<String> searchFields, Map<String, Object> whereConditions) {

        if (searchFields == null || searchFields.isEmpty()) {
            return Collections.emptyList();
        }

        // Build the initial search part of the WHERE clause
        String searchClause = searchFields.stream()
                .map(field -> field + " ILIKE :searchText")
                .collect(Collectors.joining(" OR "));

        // Initialize the final WHERE clause with zid and search clause
        StringBuilder whereClause = new StringBuilder("zid = :zid AND (" + searchClause + ")");

        // Add dynamic conditions if provided
        if (whereConditions != null && !whereConditions.isEmpty()) {
            String dynamicConditions = whereConditions.keySet().stream()
                    .map(key -> key + " = :" + key)
                    .collect(Collectors.joining(" AND "));
            whereClause.append(" AND ").append(dynamicConditions);
        }

        // Construct the final SQL query
        String sql = "SELECT * FROM " + getTableName() + " WHERE " + whereClause;
        System.out.println("Generated SQL: " + sql);

        // Use a mutable map to hold query parameters
        Map<String, Object> params = new HashMap<>();
        params.put("zid", zid);
        params.put("searchText", "%" + searchText + "%");

        // Add parameters for dynamic conditions
        if (whereConditions != null) {
            params.putAll(whereConditions);
        }

        // Execute query and handle results
        try {
            List<T> results = getNamedParameterJdbcTemplate().query(sql, params, getRowMapper());
            System.out.println("Query Results: " + results);
            return results.isEmpty() ? Collections.emptyList() : results;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }



    protected abstract String getTableName();

    protected abstract org.springframework.jdbc.core.RowMapper<T> getRowMapper();

    @Override
    public T save(T entity) {
        return getRepository().save(entity);
    }

    @Transactional
    @Override
    public int updateTableWithDynamicColumnsAndWhere(
            String tableName,
            Map<String, Object> updates,
            Map<String, Object> whereConditions
    ) {

        if (updates == null || updates.isEmpty()) {
            throw new IllegalArgumentException("Updates cannot be null or empty.");
        }

        StringBuilder queryBuilder = new StringBuilder("UPDATE " + tableName + " p SET ");

        // Build the SET clause
        boolean isFirstUpdate = true;
        for (String column : updates.keySet()) {
            if (!isFirstUpdate) {
                queryBuilder.append(", ");
            }
            queryBuilder.append("p.").append(column).append(" = :").append(column);
            isFirstUpdate = false;
        }

        if (isFirstUpdate) {
            throw new IllegalArgumentException("No valid columns to update.");
        }

        // Build the WHERE clause
        queryBuilder.append(" WHERE ");
        boolean isFirstCondition = true;
        for (String column : whereConditions.keySet()) {
            if (!isFirstCondition) {
                queryBuilder.append(" AND ");
            }
            queryBuilder.append("p.").append(column).append(" = :").append(column);
            isFirstCondition = false;
        }

        Query query = entityManager.createQuery(queryBuilder.toString());


        for (Map.Entry<String, Object> entry : updates.entrySet()) {

            try {
                setParameter(query, entry.getKey(), entry.getValue());
            } catch (Exception e) {

                e.printStackTrace();
            }
        }


        for (Map.Entry<String, Object> entry : whereConditions.entrySet()) {

            try {
                setParameter(query, entry.getKey(), entry.getValue());
            } catch (Exception e) {

                e.printStackTrace();
            }
        }

        try {

            int result = query.executeUpdate();

            return result;
        } catch (Exception e) {

            e.printStackTrace();
            throw e;
        }
    }

    private void setParameter(Query query, String paramName, Object value) {
        try {
            if (value instanceof String) {
                String valueStr = (String) value;
                if (valueStr.matches("\\d{4}-\\d{2}-\\d{2}")) { // If matches yyyy-MM-dd format
                    // Convert String to LocalDate, then to java.util.Date
                    java.time.LocalDate localDate = java.time.LocalDate.parse(valueStr);
                    java.util.Date utilDate = java.util.Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                    query.setParameter(paramName, utilDate);
                    return;
                }
            } else if (value instanceof java.time.LocalDate) {
                // Convert LocalDate to java.util.Date
                java.util.Date utilDate = java.util.Date.from(((java.time.LocalDate) value).atStartOfDay(ZoneId.systemDefault()).toInstant());
                query.setParameter(paramName, utilDate);
                return;
            } else if (value instanceof java.util.Date) {
                // Pass java.util.Date directly
                query.setParameter(paramName, value);
                return;
            }

            // Default case for other data types
            query.setParameter(paramName, value);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error setting parameter: " + paramName, e);
        }
    }



    public String confirmRequest(int zid, String user, String position, String wh, String tornum, String request) {
        System.out.println("Executing procedure with params:");
        System.out.println("zid: " + zid + ", user: " + user + ", tornum: " + tornum + ", wh: " + wh + ", position " + position);

        try {
            // Prepare the SQL query
            String sql = "EXEC zabsp_Confirmed_Request_SAS @zid = ?, @user = ?, @position=?,@wh=?,@tornum=?,@request=?";

            // Execute the query with parameter binding
            jdbcTemplate.update(sql, zid, user, position, wh, tornum, request);

            return "Procedure executed successfully!";
        } catch (Exception e) {
            throw new RuntimeException("Error executing procedure: " + e.getMessage(), e);
        }
    }


    public String approveRequest(int zid, String user, String position, String tornum, int ypd, String status, String aprcs) {
        System.out.println("here in service");

        try {
            SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate)
                    .withProcedureName("zabsp_apvprcs_SAS")
                    .declareParameters(
                            new SqlParameter("zid", Types.INTEGER),
                            new SqlParameter("user", Types.VARCHAR),
                            new SqlParameter("position", Types.VARCHAR),
                            new SqlParameter("reqnum", Types.VARCHAR),
                            new SqlParameter("ypd", Types.INTEGER),
                            new SqlParameter("status", Types.VARCHAR),
                            new SqlParameter("aprcs", Types.VARCHAR)
                    );

            SqlParameterSource inParams = new MapSqlParameterSource()
                    .addValue("zid", zid)
                    .addValue("user", user)
                    .addValue("position", position)
                    .addValue("reqnum", tornum)
                    .addValue("ypd", ypd)
                    .addValue("status", status)
                    .addValue("aprcs", aprcs);

            jdbcCall.execute(inParams);

            return "Procedure executed successfully!";
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException("Error executing procedure: " + e.getMessage(), e);
        }

    }


    @Transactional()
    public List<Object[]> getDynamicData(

            List<String> selectedFields,
            Map<String, Object> whereConditions) {


        StringBuilder queryBuilder = new StringBuilder("SELECT ");

        if (selectedFields == null || selectedFields.isEmpty()) {
            queryBuilder.append("p.* ");
        } else {
            for (String field : selectedFields) {
                queryBuilder.append("p.").append(field).append(", ");
            }
            queryBuilder.setLength(queryBuilder.length() - 2);
        }

        queryBuilder.append(" FROM ").append(getTableName()).append(" p");

        if (whereConditions != null && !whereConditions.isEmpty()) {
            queryBuilder.append(" WHERE ");
            boolean isFirstCondition = true;
            for (String column : whereConditions.keySet()) {
                if (!isFirstCondition) {
                    queryBuilder.append(" AND ");
                }
                queryBuilder.append("p.").append(column).append(" = :").append(column);
                isFirstCondition = false;
            }
        }

        Query query = entityManager.createQuery(queryBuilder.toString());

        if (whereConditions != null) {
            for (Map.Entry<String, Object> entry : whereConditions.entrySet()) {
                query.setParameter(entry.getKey(), entry.getValue());
            }
        }

        try {
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error executing dynamic query.", e);
        }
    }


    public List<Map<String, Object>> getDynamicDataWithColumnNames(
            List<String> selectedFields, Map<String, Object> whereConditions) {

        StringBuilder queryBuilder = new StringBuilder("SELECT ");

        if (selectedFields == null || selectedFields.isEmpty()) {
            queryBuilder.append("*");
        } else {
            queryBuilder.append(String.join(", ", selectedFields));
        }

        queryBuilder.append(" FROM ").append(getTableName()).append(" WHERE 1=1");

        if (whereConditions != null) {
            whereConditions.forEach((key, value) -> queryBuilder.append(" AND ").append(key).append(" = :").append(key));
        }

        Query query = entityManager.createNativeQuery(queryBuilder.toString(), Tuple.class);

        if (whereConditions != null) {
            whereConditions.forEach(query::setParameter);
        }

        List<Tuple> tuples = query.getResultList();

        // Convert Tuple results to a list of maps
        return tuples.stream().map(tuple -> {
            Map<String, Object> resultMap = new HashMap<>();
            tuple.getElements().forEach(element -> resultMap.put(element.getAlias(), tuple.get(element.getAlias())));
            return resultMap;
        }).collect(Collectors.toList());
    }


    @Override
    public boolean isDataPresent(int zid, String transactionColumn, String transactionNumber) {
        String query = String.format("SELECT COUNT(*) FROM %s WHERE zid = ? AND %s = ?", getTableName(), transactionColumn);
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, zid, transactionNumber);
        return count != null && count > 0;
    }


    @Override
    public String generateTransactionNumber(String tableName, String columnName, String prefix, int length) {
        String transactionNumber = "";
        System.out.println("Starting transaction number generation...");

        try {
            String query = String.format("SELECT %s FROM %s WHERE %s LIKE ? ORDER BY %s DESC LIMIT 1", columnName, tableName, columnName, columnName);
            String likePattern = prefix + "%"; // Match values starting with the prefix
            System.out.println("Query: " + query);
            System.out.println("Like Pattern: " + likePattern);

            // Execute the query
            String latestValue = jdbcTemplate.queryForObject(query, new Object[]{likePattern}, String.class);
            System.out.println("Latest Value: " + latestValue);

            int nextValue = 1; // Default value if no rows are found

            if (latestValue != null && !latestValue.isEmpty()) {
                // Remove the prefix from the latest value if it matches
                if (latestValue.startsWith(prefix)) {
                    latestValue = latestValue.substring(prefix.length());
                }

                // Extract the numeric part from the latest value
                Pattern pattern = Pattern.compile("\\d+$"); // Matches digits at the end of the string
                Matcher matcher = pattern.matcher(latestValue);

                if (matcher.find()) {
                    String numericPart = matcher.group();
                    nextValue = Integer.parseInt(numericPart) + 1; // Increment the numeric part
                    System.out.println("Extracted Numeric Part: " + numericPart);
                    System.out.println("Next Value: " + nextValue);
                }
            }

            // Format the transaction number
            String formattedNumber = String.format("%0" + length + "d", nextValue);
            transactionNumber = prefix.toUpperCase() + formattedNumber;
            System.out.println("Generated Transaction Number: " + transactionNumber);

        } catch (EmptyResultDataAccessException e) {
            System.out.println("No rows found. Using default value.");
            int nextValue = 1; // Default value
            String formattedNumber = String.format("%0" + length + "d", nextValue);
            transactionNumber = prefix.toUpperCase() + formattedNumber;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactionNumber;
    }

    @Override
    public String generateTransactionNumberWithYear(String tableName, String columnName, String prefix, int length, boolean includeYear) {
        String transactionNumber = "";
        System.out.println("Starting transaction number generation...");

        String yearSuffix = null;
        try {
            // Get the last two digits of the current year (if includeYear is true)
            yearSuffix = includeYear ? String.valueOf(Year.now().getValue()).substring(2) : "";
            System.out.println("Year Suffix: " + yearSuffix);

            // Append the year suffix to the prefix (if includeYear is true)
            String fullPrefix = prefix.toUpperCase() + yearSuffix;
            System.out.println("Full Prefix: " + fullPrefix);

            // Query to find the latest transaction number with the given prefix and year suffix
            String query = String.format("SELECT %s FROM %s WHERE %s LIKE ? ORDER BY %s DESC LIMIT 1", columnName, tableName, columnName, columnName);
            String likePattern = fullPrefix + "%"; // Match values starting with the full prefix
            System.out.println("Query: " + query);
            System.out.println("Like Pattern: " + likePattern);

            // Execute the query
            String latestValue = jdbcTemplate.queryForObject(query, new Object[]{likePattern}, String.class);
            System.out.println("Latest Value: " + latestValue);

            int nextValue = 1; // Default value if no rows are found

            if (latestValue != null && !latestValue.isEmpty()) {
                // Remove the full prefix from the latest value if it matches
                if (latestValue.startsWith(fullPrefix)) {
                    latestValue = latestValue.substring(fullPrefix.length());
                }

                // Extract the numeric part from the latest value
                Pattern pattern = Pattern.compile("\\d+$"); // Matches digits at the end of the string
                Matcher matcher = pattern.matcher(latestValue);

                if (matcher.find()) {
                    String numericPart = matcher.group();
                    nextValue = Integer.parseInt(numericPart) + 1; // Increment the numeric part
                    System.out.println("Extracted Numeric Part: " + numericPart);
                    System.out.println("Next Value: " + nextValue);
                }
            }

            // Format the transaction number
            String formattedNumber = String.format("%0" + length + "d", nextValue);
            transactionNumber = fullPrefix + formattedNumber;
            System.out.println("Generated Transaction Number: " + transactionNumber);

        } catch (EmptyResultDataAccessException e) {
            System.out.println("No rows found. Using default value.");
            int nextValue = 1; // Default value
            String formattedNumber = String.format("%0" + length + "d", nextValue);
            transactionNumber = prefix.toUpperCase() + (includeYear ? yearSuffix : "") + formattedNumber;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactionNumber;
    }
}
