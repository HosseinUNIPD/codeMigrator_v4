package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType(propOrder = { "tenantLoginId", "newTenantLoginId", "shared", "contactEmail", "contactPhone", "defaultTenant" })
@XmlRootElement(name = "tenant")
@XmlAccessorType(XmlAccessType.FIELD)
public class EditKernelTenantParam implements KernelTenantParamInterface {

	@XmlElement(required = true)
	private String tenantLoginId;
	
	@XmlElement(required = false)
	private String newTenantLoginId;

	@XmlElement(required = true, defaultValue = "false")
	private boolean shared;

	@XmlElement(required = true)
	private String contactEmail;

	@XmlElement(required = true)
	private String contactPhone;

	@XmlElement(required = true, defaultValue = "false")
	private boolean defaultTenant;

	public String getTenantLoginId() {
		return tenantLoginId;
	}

	/**
	 * This value is required.
	 * 
	 * @param tenantLoginId
	 * 			The current tenant name.
	 */
	public void setTenantLoginId(String tenantLoginId) {
		this.tenantLoginId = tenantLoginId;
	}

	public String getContactEmail() {
		return contactEmail;
	}

	/**
	 * This value is required. <br>
	 * 
	 * Note: The contactEmail (allowed is a maximum of 32 characters) must match the following pattern: ^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$
	 * 
	 * @param contactEmail
	 * 			The email address of an associated SSMS Operator.
	 */
	public void setContactEmail(String contactEmail) {
		this.contactEmail = contactEmail;
	}

	public String getContactPhone() {
		return contactPhone;
	}

	/**
	 * This value is required. <br>
	 * 
	 * Note: The contactPhone has a limit of 32 characters.
	 * 
	 * @param contactPhone
	 * 			The contact person's telephone number.
	 */
	public void setContactPhone(String contactPhone) {
		this.contactPhone = contactPhone;
	}

	public String getNewTenantLoginId() {
		return newTenantLoginId;
	}

	/**
	 * This value is optional. <br>
	 * 
	 * ATTENTION: Activated apps, which belong to the tenant to be changed, must be reactivated when the tenantId gets changed! <br>
	 * 
	 * Note: The new tenantId (allowed is a maximum of 64 characters) must match the following pattern: [a-zA-Z0-9\\-]+
	 * 
	 * @param newTenantLoginId
	 * 			The new tenant name.
	 */
	public void setNewTenantLoginId(String newTenantLoginId) {
		this.newTenantLoginId = newTenantLoginId;
	}

	public boolean isShared() {
		return shared;
	}

	/**
	 * This value is required (default value is false).
	 * 
	 * @param shared
	 * 			If set true, an operator of the master tenant can access the tenant.
	 */
	public void setShared(boolean shared) {
		this.shared = shared;
	}

	public boolean isDefaultTenant() {
		return defaultTenant;
	}

	/**
	 * This value is required (default value is false).
	 * 
	 * @param defaultTenant
	 * 			If set true, this tenant becomes the default tenant.
	 */
	public void setDefaultTenant(boolean defaultTenant) {
		this.defaultTenant = defaultTenant;
	}

	@Override
	public String toString() {
		return "EditKernelTenantParam [tenantLoginId=" + tenantLoginId + ", newTenantLoginId=" + newTenantLoginId
				+ ", shared=" + shared + ", contactEmail=" + contactEmail + ", contactPhone=" + contactPhone
				+ ", defaultTenant=" + defaultTenant + "]";
	}

}