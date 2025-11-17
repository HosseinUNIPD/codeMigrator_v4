package com.kobil.ssms.kernel.presentation.b2b;

import java.math.BigInteger;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "KernelRenewCertificateRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class KernelRenewCertificateRequest extends KernelOperatorRequest {	
	
	@XmlElement()
	private String issuerDN;
	@XmlElement()
	private BigInteger certSN;
	
	@XmlElement(required = false, defaultValue = "false")
	private boolean lockOldCertificate;

	public KernelRenewCertificateRequest(String email, String keyPass, Integer roleId, String roleName,  String name, String issuerDN, BigInteger certSN) {
		super(email, keyPass, roleId, roleName,  name);
		this.issuerDN = issuerDN;
		this.certSN = certSN;
	}

	public KernelRenewCertificateRequest() {
		super();
	}

	public KernelRenewCertificateRequest(KernelOperatorRequest operatorRequest) {
		super(operatorRequest.getEmail(), operatorRequest.getKeyPass(), operatorRequest.getRoleId(), operatorRequest.getRoleName(),  operatorRequest.getName());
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

	public boolean isLockOldCertificate() {
		return lockOldCertificate;
	}

	public void setLockOldCertificate(boolean lockOldCertificate) {
		this.lockOldCertificate = lockOldCertificate;
	}
}