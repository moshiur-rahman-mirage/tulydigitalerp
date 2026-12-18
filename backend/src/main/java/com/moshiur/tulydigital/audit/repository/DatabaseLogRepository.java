package com.moshiur.tulydigital.audit.repository;

import com.moshiur.tulydigital.audit.domain.DatabaseLog;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DatabaseLogRepository extends JpaRepository<DatabaseLog, Long> {

}