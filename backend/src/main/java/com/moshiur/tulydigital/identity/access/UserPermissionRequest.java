package com.moshiur.tulydigital.identity.access;

import lombok.Data;

@Data
class UserPermissionRequest {
    private boolean canAdd;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canViewReport;
}