package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;

/**
 * Container class (data transfer object) for exposing operator data to external services.
 * 
 * <br>See a description of all parameters in the respective getter methods
 * <ul>
 * <li>{@link #getName()}
 * <li>{@link #getRole()}
 * <li>{@link #getState()}
 * <li>{@link #getNotBefore()}
 * <li>{@link #getNotAfter()}
 * <li>{@link #getSubjectDN()}
 * <li>{@link #getCertSN()}
 * <li>{@link #getLastLogin()}
 * <li>{@link #getFailedLogins()}
 * </ul> 
 * 
 * @author erdinckocaman
 *
 */
public class OperatorDto implements Serializable {

	private static final long serialVersionUID = 1L;
	private String name;
	private String issuerDN;
	private String role;
	private String state;
	private Date notBefore;
	private Date notAfter;
	private String subjectDN;
	private String certSN;
	private Date lastLogin;
	private short failedLogins;

	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return operator name as contained in the subjectDN of the related certificate
	 */
	public String getName() {
		return name;
	}

	public void setRole(String role) {
		this.role = role;
	}

	/**
	 * @return the role that is assigned to the operator's certificate
	 */
	public String getRole() {
		return role;
	}

	public void setState(String state) {
		this.state = state;
	}

	/**
	 * @return the state of the related certificate. It can be either 'Produced', 'Delivered', or 'Locked'.
	 * <br>It has state 'Produced' after the certificate was generated, but not has not been downloaded yet.
	 * <br>It has state 'Delivered' after the certificate was downloaded via the GUI.
	 * <br>It has state 'Locked' if the operator is locked.
	 */
	public String getState() {
		return state;
	}

	public void setNotBefore(Date notBefore) {
		this.notBefore = notBefore;
	}

	/**
	 * @return the start of the validity time of the related certificate
	 */
	public Date getNotBefore() {
		return notBefore;
	}

	public void setNotAfter(Date notAfter) {
		this.notAfter = notAfter;
	}

	/**
	 * @return the end of the validity time of the related certificate
	 */
	public Date getNotAfter() {
		return notAfter;
	}

	public void setSubjectDN(String subjectDN) {
		this.subjectDN = subjectDN;
	}

	/**
	 * @return the unique name of the owner of the related certificate
	 */
	public String getSubjectDN() {
		return subjectDN;
	}

	
	/**
	 * @return the unique Issuer number of the related certificate
	 */
	public String getIssuerDN() {
		return issuerDN;
	}

	public void setIssuerDN(String issuerDN) {
		this.issuerDN = issuerDN;
	}

	public void setCertSN(String certSN) {
		this.certSN = certSN;
	}

	/**
	 * @return the unique serial number of the related certificate
	 */
	public String getCertSN() {
		return certSN;
	}

	public void setLastLogin(Date lastLogin) {
		this.lastLogin = lastLogin;
	}

	/**
	 * @return the date of the last successful login
	 */
	public Date getLastLogin() {
		return lastLogin;
	}

	public void setFailedLogins(short failedLogins) {
		this.failedLogins = failedLogins;
	}

	/**
	 * @return the number of failed login attempts since the last successful login
	 */
	public short getFailedLogins() {
		return failedLogins;
	}

	/**
	 * Returns a human readable string representation of this object.
	 */
	public String toString() {

		StringBuilder builder = new StringBuilder();
		builder.append("[");

		builder.append("name=" + name);
		builder.append(",");
		builder.append("role=" + role);
		builder.append(",");
		builder.append("state=" + state);
		builder.append(",");
		builder.append("notBefore=" + notBefore);
		builder.append(",");
		builder.append("notAfter=" + notAfter);
		builder.append(",");
		builder.append("subjectDN=" + subjectDN);
		builder.append(",");
		builder.append("certSN=" + certSN);
		builder.append(",");
		builder.append("lastUsed=" + lastLogin);
		builder.append(",");
		builder.append("failedLogins=" + failedLogins);
		builder.append("]");

		return builder.toString();
	}
}
