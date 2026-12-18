package com.moshiur.tulydigital.audit.web;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.audit.domain.DatabaseLog;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;
import com.moshiur.tulydigital.shared.web.DateParams;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final ChangeLogService service;

    public AuditController(ChangeLogService service) {
        this.service = service;
    }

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
        return service.getAuditLog(user.orElse(""), table.orElse(""), column.orElse(""), trn.orElse(""),
                DateParams.optional(fromDate, "fromDate"), DateParams.optional(toDate, "toDate"),
                page, size, sortBy, ascending);
    }
}
