package com.moshiur.tulydigital.shared.exception;

import com.moshiur.tulydigital.shared.logging.RequestLoggingFilter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .addFilters(new RequestLoggingFilter())
                .build();
    }

    @Test
    void accessDeniedIsForbidden() throws Exception {
        mvc.perform(get("/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have permission to perform this action."));
    }

    @Test
    void illegalArgumentIsBadRequestWithMessage() throws Exception {
        mvc.perform(get("/bad-argument"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity must be positive."));
    }

    @Test
    void notFoundIs404() throws Exception {
        mvc.perform(get("/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found"));
    }

    @Test
    void missingParameterIsBadRequest() throws Exception {
        mvc.perform(get("/needs-param")).andExpect(status().isBadRequest());
    }

    @Test
    void procedureBusinessErrorShowsProcedureMessage() throws Exception {
        mvc.perform(get("/procedure-rule"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient stock for item 1001"));
    }

    @Test
    void duplicateKeyIsConflict() throws Exception {
        mvc.perform(get("/duplicate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A record with the same key already exists."));
    }

    @Test
    void confirmationFailingForNonBusinessDatabaseReasonIsServerError() throws Exception {
        mvc.perform(get("/confirm-db-down"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void unexpectedErrorHidesDetailsAndReturnsRequestId() throws Exception {
        MvcResult result = mvc.perform(get("/bug"))
                .andExpect(status().isInternalServerError())
                .andExpect(header().exists(RequestLoggingFilter.REQUEST_ID_HEADER))
                .andReturn();
        String requestId = result.getResponse().getHeader(RequestLoggingFilter.REQUEST_ID_HEADER);
        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain("connection string with password");
        assertThat(body).contains("Reference: " + requestId);
    }

    @RestController
    static class ThrowingController {

        @GetMapping("/denied")
        void denied() {
            throw new AccessDeniedException("Access Denied");
        }

        @GetMapping("/bad-argument")
        void badArgument() {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        @GetMapping("/not-found")
        void notFound() {
            throw new NotFoundException("Employee not found");
        }

        @GetMapping("/needs-param")
        void needsParam(@RequestParam int zid) {
        }

        @GetMapping("/procedure-rule")
        void procedureRule() {
            PSQLException raised = new PSQLException(new ServerErrorMessage(
                    "SERROR\0CP0001\0MInsufficient stock for item 1001\0WPL/pgSQL function receive_confirm line 40\0"));
            throw new ReturnConfirmationException("ignored", new UncategorizedSQLException("CALL receive_confirm", "CALL", raised));
        }

        @GetMapping("/duplicate")
        void duplicate() {
            throw new DataIntegrityViolationException("insert", new SQLException("duplicate key", "23505"));
        }

        @GetMapping("/confirm-db-down")
        void confirmDbDown() {
            SQLException down = new SQLException("Connection refused", "08001");
            throw new ReturnConfirmationException("ignored", new UncategorizedSQLException("CALL", "CALL", down));
        }

        @GetMapping("/bug")
        void bug() {
            throw new IllegalStateException("connection string with password");
        }
    }
}
