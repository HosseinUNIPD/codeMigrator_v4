package com.kobil.ssms.kernel.logic.logic.tenant;

import java.io.Serializable;

import com.kobil.ssms.kernel.logic.entity.KernelTenant;

public class KernelTenantOperator implements Serializable {
	
	private static final long serialVersionUID = -4639703231232829395L;
	
	private KernelTenant kernelTenant;
	private Operator operator;
	private String newTenantLoginId;
	
	public KernelTenantOperator() {
		this.kernelTenant = new KernelTenant();
		this.operator = new Operator();
	}
	
	public KernelTenant getKernelTenant() {
		return kernelTenant;
	}

	public void setKernelTenant(KernelTenant kernelTenant) {
		this.kernelTenant = kernelTenant;
	}

	public Operator getOperator() {
		return operator;
	}

	public void setOperator(Operator operator) {
		this.operator = operator;
	}

	public String getNewTenantLoginId() {
		return newTenantLoginId;
	}

	public void setNewTenantLoginId(String newTenantLoginId) {
		this.newTenantLoginId = newTenantLoginId;
	}

	
}