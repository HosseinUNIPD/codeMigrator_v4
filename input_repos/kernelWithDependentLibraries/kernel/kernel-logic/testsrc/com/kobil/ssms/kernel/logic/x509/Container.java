package com.kobil.ssms.kernel.logic.x509;

import java.security.cert.X509Certificate;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;

import iaik.pkcs.pkcs12.PKCS12;

public class Container {

	private KernelX509Certificate kernelX509Certificate;
	private PKCS12 p12;
	private X509Certificate x509Certificate;

	public Container(KernelX509Certificate kernelX509Certificate, PKCS12 p12, X509Certificate x509Certificate) {
		this.kernelX509Certificate = kernelX509Certificate;
		this.p12 = p12;
		this.x509Certificate = x509Certificate;
	}

	public KernelX509Certificate getKernelX509Certificate() {
		return kernelX509Certificate;
	}

	public PKCS12 getP12() {
		return p12;
	}

	public X509Certificate getX509Certificate() {
		return x509Certificate;
	}

}
