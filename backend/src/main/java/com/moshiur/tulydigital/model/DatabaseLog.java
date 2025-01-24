package com.moshiur.tulydigital.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "database_log_table")
@Data
public class DatabaseLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "operation_id")
    private Long operationId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    @Column(name = "column_name", nullable = false)
    private String columnName;

    @Column(name = "primary_key_trn", nullable = false)
    private String primaryKeyTrn;

    @Column(name = "primary_key_row")
    private String primaryKeyRow;

    @Column(name = "old_data")
    private String oldData;

    @Column(name = "new_data")
    private String newData;
}