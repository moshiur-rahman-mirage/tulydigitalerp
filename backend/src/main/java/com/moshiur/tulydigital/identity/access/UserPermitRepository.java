package com.moshiur.tulydigital.identity.access;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPermitRepository extends JpaRepository<UserPermits, Long> {
    Optional<UserPermits> findByZemailAndResourceName(String zemail, String resource);

    void deleteByZemailAndResourceName(String zemail, String resourceName);
}
