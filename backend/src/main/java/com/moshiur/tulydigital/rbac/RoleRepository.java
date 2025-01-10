package com.moshiur.tulydigital.rbac;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// RoleRepository.java
public interface RoleRepository extends JpaRepository<Role,RoleId> {
    Optional<Role> findByZidAndName(int zid,String name);
}
