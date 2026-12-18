package com.moshiur.tulydigital.identity.access;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "role_permits")
public class RolePermit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String resourceName;
    private Long roleId;
    private boolean canAdd;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canViewReport;


}

