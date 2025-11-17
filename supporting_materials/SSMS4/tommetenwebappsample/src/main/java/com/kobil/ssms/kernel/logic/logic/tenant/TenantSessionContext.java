package com.kobil.ssms.kernel.logic.logic.tenant;

import java.io.Serializable;
import java.util.UUID;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException.ErrorCode;

@SessionScoped
public class TenantSessionContext implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = LogManager.getLogger(TenantSessionContext.class);
	
    private KernelTenant currentTenant;

	@Inject
	private KernelTenantLogic kernelTenantLogic;
	
	public void setCurrentTenant(UUID ksTenantId) {
        try {
            KernelTenant tenant = kernelTenantLogic.validateAndGetTenantLight(ksTenantId);
            
            this.currentTenant = tenant;

			LOGGER.debug(String.format("Initialized Tenant session context with [%s, %s]", tenant.getId(),
					tenant.getTenantId()));
            
            kernelTenantLogic.enableFilter(tenant.getId());
            
        } catch (KernelTenantException e) {
            throw new KernelTenantRuntimeException(ErrorCode.GENERAL_ERROR, e.getMessage());
        }
	}

    /**
     * Returns current Tenant, if it is set, otherwise throws {@link KernelTenantRuntimeException}.
     * 
     * @return KernelTenant object.
     * 
     * @throws KernelTenantRuntimeException if current tenant has not been set in the tenant session context.
     */
	public KernelTenant getCurrentTenant() {
		if (this.currentTenant == null) {
			throw new KernelTenantRuntimeException(ErrorCode.TENANT_NOT_INITIALIZED,
					TenantContext.MSG_TENANT_NOT_INITIALIZED);
		}
		return this.currentTenant;
	}
}
