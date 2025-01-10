package com.moshiur.tulydigital.rbac;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@IdClass(UserRoleId.class)
@Table(name="user_roles")
public class UserRole {
    @Id
    private int zid;

    @Id
    @Column(nullable = false)
    private String zemail;

    @Id
    @Column(name="role_name")
    private String role;

    @Column(name="xadd")
    private boolean add;
    @Column(name="xupdate")
    private boolean update;
    @Column(name="xdelete")
    private boolean delete;
    @Column(name="xget")
    private boolean get;
}
