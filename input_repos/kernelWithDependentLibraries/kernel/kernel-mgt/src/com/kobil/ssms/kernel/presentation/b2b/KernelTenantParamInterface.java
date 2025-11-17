package com.kobil.ssms.kernel.presentation.b2b;

public interface KernelTenantParamInterface {
	
	public boolean isShared();
	
	public String getContactEmail();
	
	public String getTenantLoginId();
	
	public String getContactPhone();
	
	public boolean isDefaultTenant();

}
