package com.moshiur.tulydigital.shared.security;

import java.security.Principal;

/**
 * The authenticated user and the business (tenant) they belong to, both taken from the
 * verified access token. Requests never choose their own business.
 *
 * <p>{@link #toString()} returns the username, so code that reads the principal as a string
 * keeps working.
 */
public record TenantPrincipal(String username, int zid) implements Principal {

    @Override
    public String getName() {
        return username;
    }

    @Override
    public String toString() {
        return username;
    }
}
