package com.moshiur.tulydigital.audit.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "dblog")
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

    @Column(name = "xtable", nullable = false)
    private String table;

    @Column(name = "xcolumn", nullable = false)
    private String column;

    @Column(name = "trn", nullable = false)
    private String trn;

    @Column(name = "row")
    private String row;

    @Column(name = "old_data")
    private String oldData;

    @Column(name = "new_data")
    private String newData;
}