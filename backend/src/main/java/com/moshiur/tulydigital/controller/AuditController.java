package com.moshiur.tulydigital.controller;


import com.moshiur.tulydigital.dto.PayAndReceieveBalanceDto;
import com.moshiur.tulydigital.model.DatabaseLog;
import com.moshiur.tulydigital.service.ChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

@Autowired
private ChangeLogService service;

    @GetMapping("/log")
    public Page<DatabaseLog> getAuditLog(
            @RequestParam Optional<String> user,
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @RequestParam Optional<String> table,
            @RequestParam Optional<String> column,
            @RequestParam Optional<String> trn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "xtrnnumber") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        String aLLuser = user.orElse("");
        String allTable = table.orElse("");
        String allColumn = column.orElse("");
//        String finalFromDate = fromDate.orElse("");
//        String finalToDate = toDate.orElse("");
        String allTrn = trn.orElse("");


        LocalDate finalFromDate = fromDate
                .map(date -> {
                    try {
                        return LocalDate.parse(date);
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Invalid date format for fromDate: " + date);
                    }
                }).orElse(null);

        LocalDate finalToDate = toDate
                .map(date -> {
                    try {
                        return LocalDate.parse(date);
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Invalid date format for toDate: " + date);
                    }
                }).orElse(null);

        return service.getAuditLog( aLLuser, allTable, allColumn, allTrn, finalFromDate, finalToDate,  page, size, sortBy, ascending);
    }
}
