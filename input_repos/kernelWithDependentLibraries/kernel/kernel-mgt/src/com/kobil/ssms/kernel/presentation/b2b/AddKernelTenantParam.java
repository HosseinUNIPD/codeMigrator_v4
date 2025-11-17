package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**The object holds all required data for the new tenant:
 * <ul>
 *   <li>tenantLoginId: This parameter will become the tenant's name.</li>
 *   <li>commonName: Together with the tenant an according tenant operator will be created. This parameter will become the name of the operator and also the common name part (cn) of the subjectDn of his certificate.</li>
 *   <li>organization: Together with the tenant an according tenant operator will be created. This parameter will become the 'organization' part (o) of the subjectDn of his certificate and also the 'fullname' of the tenant in database.</li>
 *   <li>countryCode: Together with the tenant an according tenant operator will be created. This parameter will become the country part (c) of the subjectDn of his certificate.</li>
 *   <li>contactEmail: Together with the tenant an according tenant operator will be created. This email address will be written to the operator (column 'email' of database table 'kernel_x509certificates') and to the tenant (column 'contactEmail' of database table 'kernel_tenants').</li>
 *   <li>contactPhone: This parameter will be stored in column 'contactPhone' of database table 'kernel_tenants'.</li>
 *   <li>passPhrase: The pass phrase to protect the operator's certificate.</li>
 *   <li>confirmPassPhrase: Confirmation of the pass phrase to protect the operator's certificate.</li>
 *   <li>caKeyStorePassphrase: To create the operator's certificate SSMS must access the signer CA (SSMS-CA). This is the pass phrase to access the signers key and certificate.</li>
 *   <li>shared: If set true, an operator of the master tenant can access the new tenant.</li>
 *   <li>defaultTenant: If set true, this tenant becomes the default tenant (provided no default tenant is currently set).</li>
 * </ul>
 */
@XmlType(propOrder = { "tenantLoginId", "shared", "commonName", "organization", "countryCode", "contactEmail",
		"contactPhone", "passPhrase", "confirmPassPhrase", "defaultTenant", "caKeyStorePassphrase" })
@XmlRootElement(name = "tenant")
@XmlAccessorType(XmlAccessType.FIELD)
public class AddKernelTenantParam implements KernelTenantParamInterface {

	@XmlElement(required = true)
	private String tenantLoginId;
	
	@XmlElement(required = true, defaultValue = "false")
	private boolean shared;

	@XmlElement(required = true)
	private String commonName;

	@XmlElement(required = true)
	private String organization;

	@XmlElement(required = true)
	private String countryCode;

	@XmlElement(required = true)
	private String contactEmail;

	@XmlElement(required = true)
	private String contactPhone;

	@XmlElement(required = true)
	private String passPhrase;

	@XmlElement(required = true)
	private String confirmPassPhrase;

	@XmlElement(required = true, defaultValue = "false")
	private boolean defaultTenant;

	@XmlElement(required = true)
	private String caKeyStorePassphrase;

	public String getTenantLoginId() {
		return tenantLoginId;
	}
	
	public void setTenantLoginId(String tenantLoginId) {
		this.tenantLoginId = tenantLoginId;
	}

	public String getCommonName() {
		return commonName;
	}

	public void setCommonName(String commonName) {
		this.commonName = commonName;
	}

	public String getOrganization() {
		return organization;
	}

	public void setOrganization(String organization) {
		this.organization = organization;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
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

	public String getPassPhrase() {
		return passPhrase;
	}

	public void setPassPhrase(String passPhrase) {
		this.passPhrase = passPhrase;
	}

	public String getConfirmPassPhrase() {
		return confirmPassPhrase;
	}

	public void setConfirmPassPhrase(String confirmPassPhrase) {
		this.confirmPassPhrase = confirmPassPhrase;
	}

	public String getCaKeyStorePassphrase() {
		return caKeyStorePassphrase;
	}

	public void setCaKeyStorePassphrase(String caKeyStorePassphrase) {
		this.caKeyStorePassphrase = caKeyStorePassphrase;
	}
	
	public boolean isShared() {
		return shared;
	}

	public void setShared(boolean shared) {
		this.shared = shared;
	}

	public boolean isDefaultTenant() {
		return defaultTenant;
	}

	public void setDefaultTenant(boolean defaultTenant) {
		this.defaultTenant = defaultTenant;
	}

	@Override
	public String toString() {
		return "AddKernelTenantParam [tenantLoginId=" + tenantLoginId + ", shared=" + shared + ", commonName="
				+ commonName + ", organization=" + organization + ", countryCode=" + countryCode + ", contactEmail="
				+ contactEmail + ", contactPhone=" + contactPhone + ", defaultTenant=" + defaultTenant + "]";
	}
}