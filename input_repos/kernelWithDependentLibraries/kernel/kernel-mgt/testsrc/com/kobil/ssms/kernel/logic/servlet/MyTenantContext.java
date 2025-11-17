package com.kobil.ssms.kernel.logic.servlet;

import java.util.UUID;

import com.kobil.ssms.kernel.logic.tenant.TenantContext;

public class MyTenantContext extends TenantContext {
	private static final long serialVersionUID = 1L;
	public static final String TENANT_ID = "tenantId"; 

	public UUID getKsTenantId() {
		return null;
	}

	public String getTenantId() {
		return TENANT_ID;
	}
}
