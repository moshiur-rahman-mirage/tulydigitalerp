package com.moshiur.tulydigital.dashboard.web;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final JdbcTemplate jdbcTemplate;

    public DashboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary(
            @RequestParam int zid,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate) {
        return Map.of(
                "payable", buildLedger(zid, "Supplier", fromDate, toDate),
                "receivable", buildLedger(zid, "Customer", fromDate, toDate)
        );
    }

    private Map<String, Object> buildLedger(int zid, String partyType, LocalDate fromDate, LocalDate toDate) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT cf.xcus AS party_code,
                       COALESCE(NULLIF(p.xorg, ''), cf.xcus) AS party_name,
                       COALESCE(NULLIF(p.xgtype, ''), 'Other') AS party_group,
                       COALESCE(NULLIF(cf.xwh, ''), 'Unassigned') AS branch,
                       cf.xvoucher AS reference,
                       cf.xtypetrn AS transaction_type,
                       cf.xgrnnum AS source_reference,
                       cf.xdate AS transaction_date,
                       cf.xdatedue AS due_date,
                       cf.xprime AS amount,
                       cf.xsign AS sign
                FROM cash_flows cf
                LEFT JOIN party p ON p.zid = cf.zid AND p.xcus = cf.xcus
                WHERE cf.zid = ? AND cf.xtype = ?
                ORDER BY cf.xdate DESC NULLS LAST, cf.xvoucher DESC
                """, zid, partyType);

        Map<String, Map<String, Object>> branchMap = new LinkedHashMap<>();
        List<Map<String, Object>> activity = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String branchName = String.valueOf(row.get("branch"));
            String partyCode = String.valueOf(row.get("party_code"));
            Map<String, Object> branch = branchMap.computeIfAbsent(branchName, key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", branchName);
                item.put("total", 0.0);
                item.put("parties", new LinkedHashMap<String, Map<String, Object>>());
                return item;
            });
            @SuppressWarnings("unchecked")
            Map<String, Map<String, Object>> branchParties =
                    (Map<String, Map<String, Object>>) branch.get("parties");
            Map<String, Object> party = branchParties.computeIfAbsent(partyCode, key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("code", partyCode);
                item.put("name", row.get("party_name"));
                item.put("group", row.get("party_group"));
                item.put("branch", branchName);
                item.put("total", 0.0);
                item.put("overdue", 0.0);
                item.put("transactions", new ArrayList<Map<String, Object>>());
                return item;
            });

            double amount = number(row.get("amount"));
            int sign = row.get("sign") == null ? 1 : ((Number) row.get("sign")).intValue();
            String type = String.valueOf(row.get("transaction_type"));
            boolean reduction = partyType.equals("Supplier") ? sign > 0 : type.equalsIgnoreCase("Collection") || type.equalsIgnoreCase("Sales Return");
            double balanceImpact = reduction ? -amount : amount;
            party.put("total", number(party.get("total")) + balanceImpact);
            branch.put("total", number(branch.get("total")) + balanceImpact);

            Object dueDate = row.get("due_date");
            if (dueDate instanceof java.sql.Date date && date.toLocalDate().isBefore(LocalDate.now()) && balanceImpact > 0) {
                party.put("overdue", number(party.get("overdue")) + balanceImpact);
            }

            Map<String, Object> transaction = new LinkedHashMap<>();
            transaction.put("reference", row.get("reference"));
            transaction.put("sourceReference", row.get("source_reference"));
            transaction.put("store", branchName);
            transaction.put("type", type);
            transaction.put("date", row.get("transaction_date"));
            transaction.put("dueDate", dueDate);
            transaction.put("amount", amount);
            transaction.put("direction", reduction ? "reduction" : "charge");
            transaction.put("balanceImpact", balanceImpact);
            ((List<Map<String, Object>>) party.get("transactions")).add(transaction);

            if (fromDate != null && toDate != null && row.get("transaction_date") instanceof java.sql.Date date
                    && !date.toLocalDate().isBefore(fromDate) && !date.toLocalDate().isAfter(toDate)) {
                activity.add(transactionWithParty(transaction, party));
            }
        }

        List<Map<String, Object>> branches = new ArrayList<>();
        List<Map<String, Object>> parties = new ArrayList<>();
        for (Map<String, Object> branch : branchMap.values()) {
            @SuppressWarnings("unchecked")
            Map<String, Map<String, Object>> branchParties =
                    (Map<String, Map<String, Object>>) branch.get("parties");
            List<Map<String, Object>> visibleParties = branchParties.values().stream()
                    .filter(party -> number(party.get("total")) > 0)
                    .peek(party -> {
                        party.put("total", round(number(party.get("total"))));
                        parties.add(party);
                    }).toList();
            if (!visibleParties.isEmpty()) {
                branch.put("total", round(number(branch.get("total"))));
                branch.put("parties", visibleParties);
                branches.add(branch);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", round(parties.stream().mapToDouble(party -> number(party.get("total"))).sum()));
        result.put("partyCount", parties.size());
        result.put("transactionCount", parties.stream().mapToInt(party -> ((List<?>) party.get("transactions")).size()).sum());
        result.put("overdue", round(parties.stream().mapToDouble(party -> number(party.get("overdue"))).sum()));
        result.put("branches", branches);
        result.put("groups", branches);
        result.put("activity", activity.stream().limit(8).toList());
        return result;
    }

    private Map<String, Object> transactionWithParty(Map<String, Object> transaction, Map<String, Object> party) {
        Map<String, Object> result = new LinkedHashMap<>(transaction);
        result.put("partyCode", party.get("code"));
        result.put("partyName", party.get("name"));
        return result;
    }

    private double number(Object value) {
        return value instanceof Number number ? number.doubleValue() : 0.0;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
