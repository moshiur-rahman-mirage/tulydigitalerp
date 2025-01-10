package com.moshiur.tulydigital.rbac;

import jakarta.persistence.*;
import lombok.Data;

import java.security.Permission;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "roles")
@IdClass(RoleId.class)
public class Role {
    @Id
    private int zid;
    @Id
    private String name;
    @Transient
    private Set<Permission> permissions = new HashSet<>();
}