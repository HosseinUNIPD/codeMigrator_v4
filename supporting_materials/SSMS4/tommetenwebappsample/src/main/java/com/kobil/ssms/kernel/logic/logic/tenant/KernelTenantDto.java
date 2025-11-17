/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.tenant;

import java.util.Arrays;
import java.util.List;

import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;
import com.kobil.ssms.kernel.logic.entity.KernelTenant;

/**
 * @author emil
 *
 */
public class KernelTenantDto {

	private KernelTenant kernelTenant;
	private List<KernelEventRequest> kernelEventRequests;
	private String statusGUI;

	public KernelTenantDto(KernelTenant kernelTenant, List<KernelEventRequest> kernelEventRequests) {
		this.kernelTenant = kernelTenant;
		this.kernelEventRequests = kernelEventRequests;
	}

	public KernelTenantDto(KernelTenant kernelTenant, KernelEventRequest kernelEventRequest) {
		this.kernelTenant = kernelTenant;
		if (kernelEventRequest != null) {
			kernelEventRequests = Arrays.asList(kernelEventRequest);
		}

	}

	public KernelTenant getKernelTenant() {
		return kernelTenant;
	}

	public void setKernelTenant(KernelTenant kernelTenant) {
		this.kernelTenant = kernelTenant;
	}

	public List<KernelEventRequest> getKernelEventRequests() {
		return kernelEventRequests;
	}

	public void setKernelEventRequests(List<KernelEventRequest> kernelEventRequests) {
		this.kernelEventRequests = kernelEventRequests;
	}

	public String getStatusGUI() {
		return statusGUI;
	}

	public void setStatusGUI(String statusGUI) {
		this.statusGUI = statusGUI;
	}
}
