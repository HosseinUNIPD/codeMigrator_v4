package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name ="details")
public class EventRequestDetails {

	private String name;
	private String email;
	private String roleName;
	private String password;
	private Boolean lockOldCert;
	private String rejectReason;
	
	private String webPortalSecureUrl;
	private String secureAsmUrl;
	private String asmUrl;
	
	private Boolean isTrustStoreUsed;
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}

	public String getRoleName() {
		return roleName;
	}
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public Boolean getLockOldCert() {
		return lockOldCert;
	}
	public void setLockOldCert(Boolean lockOldCert) {
		this.lockOldCert = lockOldCert;
	}
	public String getWebPortalSecureUrl() {
		return webPortalSecureUrl;
	}
	public void setWebPortalSecureUrl(String webPortalSecureUrl) {
		this.webPortalSecureUrl = webPortalSecureUrl;
	}
	public String getSecureAsmUrl() {
		return secureAsmUrl;
	}
	public void setSecureAsmUrl(String secureAsmUrl) {
		this.secureAsmUrl = secureAsmUrl;
	}
	@Deprecated
	public String getAsmUrl() {
		return asmUrl;
	}
	/**
	 * @deprecated
	 * This value is deprecated since SSMS 3.9.0.
	 */
	@Deprecated
	public void setAsmUrl(String asmUrl) {
		this.asmUrl = asmUrl;
	}
	public Boolean getIsTrustStoreUsed() {
		return isTrustStoreUsed;
	}
	public void setIsTrustStoreUsed(Boolean isTrustStoreUsed) {
		this.isTrustStoreUsed = isTrustStoreUsed;
	}
	public String getRejectReason() {
		return rejectReason;
	}
	public void setRejectReason(String rejectReason) {
		this.rejectReason = rejectReason;
	}
}