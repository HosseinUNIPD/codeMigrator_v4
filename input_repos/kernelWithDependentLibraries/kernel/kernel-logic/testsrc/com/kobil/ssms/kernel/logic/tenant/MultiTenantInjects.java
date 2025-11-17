package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;

/**
 * Injects required for Multi-Tenancy feature in Arquillian tests.
 * 
 * @author Marcus Lippert
 */
public class MultiTenantInjects {
	
	private MultiTenantInjects() {
		// illegal creation
	}
	
	public static final Class<?>[] INJECTIONS = { MasterTenant.class, TenantSessionContext.class,
			KernelTenantLogic.class, ReadonlyEntityManager.class, DefaultTenant.class, TenantContext.class};
	
	public static final Class<?>[] INJECTIONS_MOCKED = { MasterTenant.class, TenantSessionContext.class,
			KernelTenantLogic.class, ReadonlyEntityManager.class, DefaultTenant.class, TenantContextMock.class};


}
