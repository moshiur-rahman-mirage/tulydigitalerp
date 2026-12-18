package com.moshiur.tulydigital.audit.querylog;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "audittrail")
public class QueryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String query;
    private String parameters;
    private Long executionTime;
    private LocalDateTime timestamp;
    private String endpoint;
    private String method;
    private String username;
    private String ip;
    private boolean success;
    private String error;
}