package com.moshiur.tulydigital.shared.web;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/** Parses optional ISO date request parameters (yyyy-MM-dd). */
public final class DateParams {

    private DateParams() {
    }

    /** The parsed date, or null when absent. Throws IllegalArgumentException (HTTP 400) when malformed. */
    public static LocalDate optional(Optional<String> value, String name) {
        return value.map(date -> {
            try {
                return LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date format for " + name + ": " + date);
            }
        }).orElse(null);
    }
}
