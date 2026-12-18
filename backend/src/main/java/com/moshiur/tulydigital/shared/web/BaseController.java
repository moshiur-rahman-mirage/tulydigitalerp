package com.moshiur.tulydigital.shared.web;

import com.moshiur.tulydigital.shared.dto.ConfirmTrnDto;
import com.moshiur.tulydigital.shared.dto.DynamicRequest;
import com.moshiur.tulydigital.shared.dto.RequestBodyDto;
import com.moshiur.tulydigital.shared.security.CurrentUser;
import com.moshiur.tulydigital.shared.service.CommonService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Generic endpoints shared by the document controllers. Every query is limited to the caller's
 * business, taken from the access token ({@link CurrentUser#zid()}).
 */
@RestController
public abstract class BaseController<T, Id> {

    protected abstract CommonService<T, Id> getService();

    @GetMapping
    public ResponseEntity<Iterable<T>> findByZid() {
        return ResponseEntity.ok(getService().findByZid(CurrentUser.zid()));
    }

    @GetMapping("/transaction")
    public ResponseEntity<Optional<T>> findByZidAndTransactionNumber(
            @RequestParam String column,
            @RequestParam String transactionNumber) {
        Optional<T> result = getService().findByZidAndTransactionNumber(CurrentUser.zid(), column, transactionNumber);
        return result.isPresent() ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }

    @GetMapping("/rows")
    public ResponseEntity<List<T>> findRows(
            @RequestParam String column,
            @RequestParam String transactionNumber) {
        List<T> result = getService().findRowsOfTransaction(CurrentUser.zid(), column, transactionNumber);
        return result.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(result);
    }

    @DeleteMapping("/transaction")
    public ResponseEntity<Void> deleteByZidAndTransactionNumber(
            @RequestParam String column,
            @RequestParam String transactionNumber) {
        getService().deleteByZidAndTransactionNumber(CurrentUser.zid(), column, transactionNumber);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/delete/details")
    public ResponseEntity<Void> deleteByConditions(
            @RequestParam String column,
            @RequestParam String transactionNumber,
            @RequestParam int row) {
        getService().deleteByConditions(CurrentUser.zid(), column, transactionNumber, row);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<T>> findByZidWithPaginationAndSorting(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String sortBy,
            @RequestParam boolean ascending) {
        return ResponseEntity.ok(getService().findByZidWithPaginationAndSorting(CurrentUser.zid(), page, size, sortBy, ascending));
    }

    @PostMapping("/findByZidAndOther/{columnName}/{columnValue}")
    public ResponseEntity<Page<T>> getRecords(
            @PathVariable("columnName") String columnName,
            @PathVariable("columnValue") String columnValue,
            @RequestBody RequestBodyDto requestBody) {
        Page<T> result = getService().findByZidAndOtherWithPaginationAndSorting(
                CurrentUser.zid(), columnName, columnValue, requestBody.getPage(), requestBody.getSize(),
                requestBody.getSortBy(), requestBody.isAscending());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/common/search")
    public ResponseEntity<List<T>> getBySearchTextAndZid(
            @RequestParam String searchText,
            @RequestParam List<String> searchFields,
            @RequestParam(required = false) String where,
            @RequestParam(required = false) String value) {
        Map<String, Object> whereConditions = new HashMap<>();
        if (where != null && value != null) {
            whereConditions.put(where, value);
        }
        whereConditions.remove("zid");
        List<T> result = getService().getBySearchTextAndZid(CurrentUser.zid(), searchText, searchFields, whereConditions);
        if (searchText.length() < 3 || result == null || result.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(result);
    }

    /** Selected columns of this controller's table, always limited to the caller's business. */
    @PostMapping("/fetch")
    public ResponseEntity<?> getDynamicData(@RequestBody DynamicRequest dynamicRequest) {
        Map<String, Object> whereConditions = dynamicRequest.getWhereConditions() == null
                ? new HashMap<>() : new HashMap<>(dynamicRequest.getWhereConditions());
        whereConditions.put("zid", CurrentUser.zid());
        try {
            return ResponseEntity.ok(getService().getDynamicDataWithColumnNames(dynamicRequest.getSelectedFields(), whereConditions));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid input", "message", e.getMessage()));
        }
    }

    /** Updates rows of the caller's business only; {@code zid} itself cannot be changed. */
    @PatchMapping("common")
    public String updateTable(@RequestBody Map<String, Object> payload) {
        if (payload == null || !payload.containsKey("tableName") || !payload.containsKey("updates") || !payload.containsKey("whereConditions")) {
            return "Error: Missing required fields (tableName, updates, or whereConditions).";
        }
        String tableName = (String) payload.get("tableName");
        @SuppressWarnings("unchecked")
        Map<String, Object> updates = (Map<String, Object>) payload.get("updates");
        @SuppressWarnings("unchecked")
        Map<String, Object> whereConditions = (Map<String, Object>) payload.get("whereConditions");
        if (tableName == null || updates == null || whereConditions == null) {
            return "Error: Invalid data in the request.";
        }

        Map<String, Object> safeUpdates = new HashMap<>(updates);
        safeUpdates.remove("zid");
        Map<String, Object> scopedWhere = new HashMap<>(whereConditions);
        scopedWhere.put("zid", CurrentUser.zid());
        try {
            int updatedRows = getService().updateTableWithDynamicColumnsAndWhere(tableName, safeUpdates, scopedWhere);
            return updatedRows + " row(s) updated successfully!";
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    @PostMapping("/confirmRequest")
    public String confirmRequest(@RequestBody ConfirmTrnDto confirmTrnDto) {
        return getService().confirmRequest(CurrentUser.zid(), confirmTrnDto.getUser(), confirmTrnDto.getUser(),
                confirmTrnDto.getWh(), confirmTrnDto.getTornum(), confirmTrnDto.getRequest());
    }

    @PostMapping("/approveRequest")
    public ResponseEntity<String> approveRequest(@RequestBody ConfirmTrnDto confirmTrnDto) {
        if (confirmTrnDto.getUser() == null || confirmTrnDto.getPosition() == null || confirmTrnDto.getTornum() == null
                || confirmTrnDto.getStatus() == null || confirmTrnDto.getRequest() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: Missing required fields");
        }
        return ResponseEntity.ok(getService().approveRequest(CurrentUser.zid(), confirmTrnDto.getUser(), confirmTrnDto.getPosition(),
                confirmTrnDto.getTornum(), 0, confirmTrnDto.getStatus(), confirmTrnDto.getRequest()));
    }

    @GetMapping("/valid/{column}")
    public boolean validityCheck(@PathVariable String column, @RequestParam String trnnum) {
        return getService().isDataPresent(CurrentUser.zid(), column, trnnum);
    }
}
