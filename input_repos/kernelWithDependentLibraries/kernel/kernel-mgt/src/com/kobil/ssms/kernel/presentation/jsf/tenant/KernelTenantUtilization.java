package com.kobil.ssms.kernel.presentation.jsf.tenant;

import java.io.Serializable;

public class KernelTenantUtilization implements Serializable {

	private static final long serialVersionUID = -7224731119987056638L;

	private String tenantId;
	private String utilizationType;
	private int amount;

	public int getAmount() {
		return amount;
	}

	public void setAmount(int amount) {
		this.amount = amount;
	}

	public String getTenantId() {
		return tenantId;
	}

	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}

	public String getUtilizationType() {
		return utilizationType;
	}

	public void setUtilizationType(String utilizationType) {
		this.utilizationType = utilizationType;
	}

 

}