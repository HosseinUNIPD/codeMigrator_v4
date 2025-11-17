package com.kobil.ssms.kernel.logic.logic.tenant;

import java.util.Collection;
import java.util.UUID;

public class TenantBaseModel {
    private UUID tenantId;
    private Collection<Integer> roles;

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public Collection<Integer> getRoles() {
        return roles;
    }

    public void setRoles(Collection<Integer> roles) {
        this.roles = roles;
    }
}