package com.moshiur.tulydigital.identity.access;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermitRepository extends JpaRepository<RolePermit, Long> {
    List<RolePermit> findByRoleId(Long roleId);
}
