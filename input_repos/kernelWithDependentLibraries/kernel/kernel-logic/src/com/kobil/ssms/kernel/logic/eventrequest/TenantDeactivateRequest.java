package com.kobil.ssms.kernel.logic.eventrequest;

import java.util.UUID;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name ="tenant")
public class TenantDeactivateRequest implements EventRequest {
	
	private static final long serialVersionUID = 7830015130554877003L;
	
	private UUID tenantUuid;

	public UUID getTenantUuid() {
		return tenantUuid;
	}

	public void setTenantUuid(UUID tenantUuid) {
		this.tenantUuid = tenantUuid;
	}
	
	
}