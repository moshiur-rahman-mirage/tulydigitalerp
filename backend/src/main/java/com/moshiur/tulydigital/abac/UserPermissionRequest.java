package com.moshiur.tulydigital.abac;

import lombok.Data;

@Data
class UserPermissionRequest {
    private boolean canAdd;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canViewReport;
}