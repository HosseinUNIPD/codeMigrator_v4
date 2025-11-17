package com.kobil.ssms.kernel.logic.tenant;

import java.util.UUID;

import javax.enterprise.context.RequestScoped;

import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;

/**
 * 
 * @author Tarana
 *
 */

@RequestScoped
public class TenantContextMock extends TenantContext {
	
	private static final long serialVersionUID = 1L;

	@Override
	public UUID getKsTenantId() {
		try {
			UUID ksTenantId = super.getKsTenantId();
			
			if(ksTenantId == null) {
				return masterTenant.getKsTenantId();
			}
			
			return ksTenantId;
			
		} catch (KernelTenantRuntimeException e) {
			switch (e.getErrorCode()) {
			case TENANT_NOT_INITIALIZED:
				return masterTenant.getKsTenantId(); 
			default:
				throw e;
			}
		}
	}	
	
	@Override
	public String getTenantId() {
		try {
			String tenantId = super.getTenantId();
			
			if(tenantId == null) {
				return masterTenant.getMasterTenant().getTenantId();
			}
			
			return tenantId;
			
		} catch (KernelTenantRuntimeException e) {
			switch (e.getErrorCode()) {
			case TENANT_NOT_INITIALIZED:
				return masterTenant.getMasterTenant().getTenantId(); 
			default:
				throw e;
			}
		}
	}	
	
	@Override
	public boolean isSuspended() throws KernelTenantException {
		try {
			
			return super.isSuspended();
			
		} catch (KernelTenantRuntimeException e) {
			switch (e.getErrorCode()) {
			case TENANT_NOT_INITIALIZED:
				return masterTenant.getMasterTenant().isSuspended(); 
			default:
				throw e;
			}
		}
	}
}
