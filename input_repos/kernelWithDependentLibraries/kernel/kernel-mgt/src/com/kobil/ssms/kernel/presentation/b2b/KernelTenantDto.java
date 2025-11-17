package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import com.kobil.ssms.kernel.logic.tenant.TenantStatus;

/**
 * 
 * @author Tarana Desai / Kobil Systems GmbH
 *
 */
public class KernelTenantDto implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private UUID id;
	private String tenantId;
	// TODO: Here we add operator organisation?
	//private String fullName;
	private String contactEmail;
	private String contactPhone;
	private Date deactivateDate;
	private TenantStatus status;
	private boolean shared;
	private boolean defaultTenant;
	private boolean master;
	private boolean suspended;
	
	public KernelTenantDto(UUID id, String tenantId, String contactEmail, String contactPhone, Date deactivateDate,
			TenantStatus status, boolean shared, boolean defaultTenant, boolean master, boolean suspended) {
		super();
		this.id = id;
		this.tenantId = tenantId;
		this.contactEmail = contactEmail;
		this.contactPhone = contactPhone;
		this.deactivateDate = deactivateDate;
		this.status = status;
		this.shared = shared;
		this.defaultTenant = defaultTenant;
		this.master = master;
		this.suspended = suspended;
	}
	public UUID getId() {
		return id;
	}
	public void setId(UUID id) {
		this.id = id;
	}
	public String getTenantId() {
		return tenantId;
	}
	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}
	public String getContactEmail() {
		return contactEmail;
	}
	public void setContactEmail(String contactEmail) {
		this.contactEmail = contactEmail;
	}
	public String getContactPhone() {
		return contactPhone;
	}
	public void setContactPhone(String contactPhone) {
		this.contactPhone = contactPhone;
	}
	public Date getDeactivateDate() {
		return deactivateDate;
	}
	public void setDeactivateDate(Date deactivateDate) {
		this.deactivateDate = deactivateDate;
	}
	public TenantStatus getStatus() {
		return status;
	}
	public void setStatus(TenantStatus status) {
		this.status = status;
	}
	public boolean isShared() {
		return shared;
	}
	public void setShared(boolean isShared) {
		this.shared = isShared;
	}
	public boolean isDefaultTenant() {
		return defaultTenant;
	}
	public void setDefaultTenant(boolean defaultTenant) {
		this.defaultTenant = defaultTenant;
	}
	public boolean isMaster() {
		return master;
	}
	public void setMaster(boolean master) {
		this.master = master;
	}
	public boolean isSuspended() {
		return suspended;
	}
	public void setSuspended(boolean suspended) {
		this.suspended = suspended;
	}
}
