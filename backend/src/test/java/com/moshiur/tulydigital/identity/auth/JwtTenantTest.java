package com.moshiur.tulydigital.identity.auth;

import com.moshiur.tulydigital.identity.config.SecurityProperties;
import com.moshiur.tulydigital.shared.security.CurrentUser;
import com.moshiur.tulydigital.shared.security.TenantPrincipal;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The business ID comes only from a verified token. */
class JwtTenantTest {

    private static final byte[] KEY = "0123456789abcdef0123456789abcdef".getBytes();

    private final JwtTokenUtil tokens = new JwtTokenUtil(properties(KEY));
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokens);

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tokenCarriesBusinessId() throws Exception {
        authenticateWith(tokens.generateToken("alice@example.com", 2L, 42));

        assertThat(CurrentUser.zid()).isEqualTo(42);
        assertThat(CurrentUser.username()).isEqualTo("alice@example.com");
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(new TenantPrincipal("alice@example.com", 42));
    }

    @Test
    void tokenWithoutBusinessIdIsNotAccepted() throws Exception {
        String legacy = Jwts.builder().subject("alice@example.com").claim("roles", 2L)
                .expiration(new Date(System.currentTimeMillis() + 60_000)).signWith(Keys.hmacShaKeyFor(KEY)).compact();

        authenticateWith(legacy);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThatThrownBy(CurrentUser::zid).isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }

    @Test
    void tokenSignedWithAnotherKeyIsNotAccepted() throws Exception {
        JwtTokenUtil attacker = new JwtTokenUtil(properties("ffffffffffffffffffffffffffffffff".getBytes()));

        authenticateWith(attacker.generateToken("mallory@example.com", 0L, 7));

        assertThat(CurrentUser.zidIfPresent()).isEmpty();
    }

    @Test
    void tamperedBusinessIdIsNotAccepted() throws Exception {
        String[] parts = tokens.generateToken("alice@example.com", 2L, 42).split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1])).replace("\"zid\":42", "\"zid\":7");
        String forged = parts[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes()) + "." + parts[2];

        authenticateWith(forged);

        assertThat(CurrentUser.zidIfPresent()).isEmpty();
    }

    private void authenticateWith(String token) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/receive/by-filter");
        request.addHeader("Authorization", "Bearer " + token);
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
    }

    private static SecurityProperties properties(byte[] key) {
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret(Base64.getEncoder().encodeToString(key));
        return properties;
    }
}
