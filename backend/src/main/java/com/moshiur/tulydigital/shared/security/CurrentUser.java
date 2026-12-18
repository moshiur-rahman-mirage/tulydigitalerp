package com.moshiur.tulydigital.shared.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.OptionalInt;

/**
 * Reads the authenticated principal from the security context.
 * Lives in the shared kernel so business modules do not depend on the identity module's security wiring.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static String username() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "anonymous";
    }

    /**
     * The caller's business ID from the access token. This is the only source of {@code zid}
     * for data access: never take it from the URL, query string or request body.
     *
     * @throws AuthenticationCredentialsNotFoundException (HTTP 401) when the request has no valid token with a business
     */
    public static int zid() {
        return zidIfPresent().orElseThrow(() ->
                new AuthenticationCredentialsNotFoundException("The access token does not identify a business."));
    }

    /** The caller's business ID, or empty for unauthenticated requests (login, health checks). */
    public static OptionalInt zidIfPresent() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof TenantPrincipal principal) {
            return OptionalInt.of(principal.zid());
        }
        return OptionalInt.empty();
    }
}
