package com.kobil.ssms.kernel.logic.logic.eventrequest;

import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigInteger;

@XmlRootElement(name ="renewOperator")
public class RenewCertificateRequest extends OperatorRequest{
	/**
	 * 
	 */
	private static final long serialVersionUID = 5321054159757010571L;
	
	private String issuerDN;
	private BigInteger certSN;

	public RenewCertificateRequest() {
	}

	public RenewCertificateRequest(OperatorRequest operatorRequest) {
		setName(operatorRequest.getName());
		setEmail(operatorRequest.getEmail());
		setRoleId(operatorRequest.getRoleId());
		setPassword(operatorRequest.getPassword());
	}

	public String getIssuerDN() {
		return issuerDN;
	}

	public void setIssuerDN(String issuerDN) {
		this.issuerDN = issuerDN;
	}

	public BigInteger getCertSN() {
		return certSN;
	}

	public void setCertSN(BigInteger certSN) {
		this.certSN = certSN;
	}

	public boolean isLockOldCert() {
		return issuerDN != null && certSN != null;
	}
}