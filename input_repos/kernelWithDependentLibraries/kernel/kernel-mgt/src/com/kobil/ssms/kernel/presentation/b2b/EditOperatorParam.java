package com.kobil.ssms.kernel.presentation.b2b;

import java.math.BigInteger;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "EditOperatorParam")
@XmlAccessorType(XmlAccessType.FIELD)
public class EditOperatorParam {
	
	@XmlElement(required=true)
	private String issuerDn;
	@XmlElement(required=true)
	private BigInteger certSN;
	private String email;
	private String roleId;
	private String oldPassword;
	private String newPassword;
	private String confirmNewPassword;
		
	public EditOperatorParam(String issuerDn, BigInteger certSN, String email, String roleId, String oldPassword,
			String newPassword, String confirmNewPassword) {
		this.issuerDn = issuerDn;
		this.certSN = certSN;
		this.email = email;
		this.roleId = roleId;
		this.oldPassword = oldPassword;
		this.newPassword = newPassword;
		this.confirmNewPassword = confirmNewPassword;
	}
	
	public EditOperatorParam() { }
	
	/**
	 * @return the issuerDn
	 */
	public String getIssuerDn() {
		return issuerDn;
	}
	/**
	 * @param issuerDn the issuerDn to set
	 */
	public void setIssuerDn(String issuerDn) {
		this.issuerDn = issuerDn;
	}
	/**
	 * @return the certSN
	 */
	public BigInteger getCertSN() {
		return certSN;
	}
	/**
	 * @param certSN the certSN to set
	 */
	public void setCertSN(BigInteger certSN) {
		this.certSN = certSN;
	}
	/**
	 * @return the email
	 */
	public String getEmail() {
		return email;
	}
	/**
	 * @param email the email to set
	 */
	public void setEmail(String email) {
		this.email = email;
	}
	/**
	 * @return the roleId
	 */
	public String getRoleId() {
		return roleId;
	}
	/**
	 * Note: Allowed values are the name of the role (e.g. "ADMIN") or an int (as String) according to the ks_id in database table 'kernel_role'.
	 * 
	 * @param roleId the roleId to set
	 */
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
	/**
	 * @return the oldPassword
	 */
	public String getOldPassword() {
		return oldPassword;
	}
	/**
	 * @param oldPassword the oldPassword to set
	 */
	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}
	/**
	 * @return the newPassword
	 */
	public String getNewPassword() {
		return newPassword;
	}
	/**
	 * @param newPassword the newPassword to set
	 */
	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}
	/**
	 * @return the confirmNewPassword
	 */
	public String getConfirmNewPassword() {
		return confirmNewPassword;
	}
	/**
	 * @param confirmNewPassword the confirmNewPassword to set
	 */
	public void setConfirmNewPassword(String confirmNewPassword) {
		this.confirmNewPassword = confirmNewPassword;
	}
	
	
}
