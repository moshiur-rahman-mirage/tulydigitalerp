package com.moshiur.tulydigital.shared.exception;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.http.HttpStatus;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Turns PostgreSQL errors into messages that are safe to show to users.
 *
 * <p>Only errors whose cause is known are exposed: business-rule failures raised by stored
 * procedures ({@code RAISE EXCEPTION}, SQLSTATE P0001) and constraint violations. Everything
 * else (connection failures, SQL syntax errors, missing tables) stays internal.
 */
public final class DatabaseErrors {

    /** SQLSTATE of {@code RAISE EXCEPTION} in PL/pgSQL; our procedures use it for business rules. */
    private static final String RAISE_EXCEPTION = "P0001";

    public record UserError(HttpStatus status, String message) {
    }

    private DatabaseErrors() {
    }

    /** Classifies the first {@link SQLException} in the cause chain, if its cause is safe to report. */
    public static Optional<UserError> classify(Throwable ex) {
        SQLException sql = findSqlException(ex);
        if (sql == null || sql.getSQLState() == null) {
            return Optional.empty();
        }
        String state = sql.getSQLState();
        return switch (state) {
            case RAISE_EXCEPTION -> Optional.of(new UserError(HttpStatus.BAD_REQUEST, serverMessage(sql)));
            case "23505" -> Optional.of(new UserError(HttpStatus.CONFLICT, "A record with the same key already exists."));
            case "23503" -> Optional.of(new UserError(HttpStatus.CONFLICT,
                    "This record is linked to other records, or refers to a record that does not exist."));
            case "23502" -> Optional.of(new UserError(HttpStatus.BAD_REQUEST, "A required field is missing."));
            case "22001" -> Optional.of(new UserError(HttpStatus.BAD_REQUEST, "A value is longer than the field allows."));
            default -> state.startsWith("23")
                    ? Optional.of(new UserError(HttpStatus.CONFLICT, "The change conflicts with existing data."))
                    : Optional.empty();
        };
    }

    /** True when the cause chain contains a database error. */
    public static boolean isDatabaseError(Throwable ex) {
        return findSqlException(ex) != null;
    }

    /**
     * The message to show for a failed stored-procedure call: the procedure's own message for
     * business-rule failures, otherwise a generic text.
     */
    public static String userMessage(Throwable ex) {
        return classify(ex).map(UserError::message).orElse("The operation could not be completed.");
    }

    private static SQLException findSqlException(Throwable ex) {
        Throwable current = ex;
        for (int depth = 0; current != null && depth < 20; depth++) {
            if (current instanceof SQLException sql) {
                return sql;
            }
            if (current.getCause() == current) {
                break;
            }
            current = current.getCause();
        }
        return null;
    }

    /** The primary message without the "ERROR:" prefix and the "Where:" context lines. */
    private static String serverMessage(SQLException sql) {
        if (sql instanceof PSQLException psql) {
            ServerErrorMessage server = psql.getServerErrorMessage();
            if (server != null && server.getMessage() != null) {
                return server.getMessage().trim();
            }
        }
        String message = sql.getMessage() == null ? "" : sql.getMessage();
        int errorTag = message.indexOf("ERROR:");
        if (errorTag >= 0) {
            message = message.substring(errorTag + "ERROR:".length());
        }
        return message.split("\\R", 2)[0].trim();
    }
}
