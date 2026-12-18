package com.moshiur.tulydigital.shared.security;

import com.moshiur.tulydigital.shared.dto.HeaderRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TenantRequestBodyAdviceTest {

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void bodyZidIsReplacedWithTheTokenBusiness() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new TenantPrincipal("alice@example.com", 42), null, List.of()));
        HeaderRequest body = new HeaderRequest();
        body.setZid(7);

        TenantRequestBodyAdvice.bindToCallerBusiness(body);

        assertThat(body.getZid()).isEqualTo(42);
    }

    @Test
    void unauthenticatedBodiesAreLeftAlone() {
        HeaderRequest body = new HeaderRequest();
        body.setZid(7);

        TenantRequestBodyAdvice.bindToCallerBusiness(body);

        assertThat(body.getZid()).isEqualTo(7);
    }
}
