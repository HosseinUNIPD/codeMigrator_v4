package com.kobil.ssms.kernel.logic.tenant;

import java.util.UUID;

import javax.persistence.PrePersist;

import org.apache.log4j.Logger;

import com.kobil.ssms.UsedOutsideOfCDIContext;
import com.kobil.ssms.kernel.entity.KernelTenantBaseInterface;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

@UsedOutsideOfCDIContext
public class TenantEntityListener {
	
	private static final Logger logger = Logger.getLogger(TenantEntityListener.class);

	@PrePersist
	public void addTenantIdBeforePersist(KernelTenantBaseInterface entity) {
		try {
			
			if (entity.getKsTid() == null) { //if an entity does not contain tenantId - we will take it from context and assign
				TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);

				UUID currentTenantID = tenantCtx.getKsTenantId();
				entity.setKsTid(currentTenantID);
			}
			
		} catch (RuntimeException e) {
			logger.warn("Error during PrePersist tenant id setting. Tenant based class type: " + entity.getClass().getName(), e);
		}
	}

}
