package com.kobil.ssms.kernel.logic.logic.internalpki.x509;

import java.security.cert.X509Certificate;

public class CertificateContainer {

	private CertificateProfileCSR profile;
	private X509Certificate x509Certificate;
	
	public CertificateProfileCSR getProfile() {
		return profile;
	}
	public void setProfile(CertificateProfileCSR profile) {
		this.profile = profile;
	}
	public X509Certificate getX509Certificate() {
		return x509Certificate;
	}
	public void setX509Certificate(X509Certificate x509Certificate) {
		this.x509Certificate = x509Certificate;
	}
}
