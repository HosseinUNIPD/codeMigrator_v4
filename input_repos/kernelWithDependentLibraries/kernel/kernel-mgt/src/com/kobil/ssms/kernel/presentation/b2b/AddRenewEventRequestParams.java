package com.kobil.ssms.kernel.presentation.b2b;

import java.math.BigInteger;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * Class represents the data container (data transfer object) holding the data that are transferred to external services.
 * 
 * See a description of all parameters in the respective setter methods of the parameters.
 *
 */
@XmlType
@XmlRootElement(name = "AddRenewEventRequestParams")
@XmlAccessorType(XmlAccessType.FIELD)
public class AddRenewEventRequestParams {
	
	@XmlElement(required=true)
	private String issuerDn;
	
	@XmlElement(required=true)
	private BigInteger certSN;
	
	@XmlElement(required = true, defaultValue = "false")
	private boolean lockOldCertificate;

	@XmlElement(required=true)
	private String newPassword;

		
	public AddRenewEventRequestParams(String issuerDn, BigInteger certSN, boolean lockOldCertificate, String newPassword) {
		this.issuerDn = issuerDn;
		this.certSN = certSN;
		this.lockOldCertificate = lockOldCertificate;
		this.newPassword = newPassword;
	}
	
	public AddRenewEventRequestParams() { }

	public String getIssuerDn() {
		return issuerDn;
	}

	/**
	 * This value is required.
	 * 
	 * @param issuerDn
	 * 			The issuerDn of the certificate to renew.
	 */
	public void setIssuerDn(String issuerDn) {
		this.issuerDn = issuerDn;
	}

	public BigInteger getCertSN() {
		return certSN;
	}

	/**
	 * This value is required.
	 * 
	 * @param certSN
	 * 			The certSN of the certificate to renew.
	 */
	public void setCertSN(BigInteger certSN) {
		this.certSN = certSN;
	}

	public boolean isLockOldCertificate() {
		return lockOldCertificate;
	}

	/**
	 * This value is required (default value is false).
	 * 
	 * @param lockOldCertificate
	 * 			<code>true</code> The old certificate will be locked.
	 * 			<code>false</code> The old certificate won't be locked.
	 */
	public void setLockOldCertificate(boolean lockOldCertificate) {
		this.lockOldCertificate = lockOldCertificate;
	}

	public String getNewPassword() {
		return newPassword;
	}

	/**
	 * This value is required.
	 * 
	 * @param newPassword
	 * 			The new password for the renewed certificate.
	 */
	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	@Override
	public String toString() {
		return "AddRenewEventRequestParams [issuerDn=" + issuerDn + ", certSN=" + certSN + ", lockOldCertificate="
				+ lockOldCertificate + "]";
	}

}
