package com.kobil.ssms.kernel.logic.logic.internalpki.x509;

import java.security.PrivateKey;

import iaik.x509.X509Certificate;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * container class to transport issuer informations
 * for certificate signature processes.
 * 
 */
public class SignerKeyPairInfoObject {

	/**
	 * private key member
	 */
	private PrivateKey signerPrivateKey;

	/**
	 * certificate object, contains also the public key.
	 */
	private X509Certificate signerCertificate;

	/**
	 * Constructor, setting the values of the object.
	 * @param privKey
	 * @param signerCert
	 */
	public SignerKeyPairInfoObject(PrivateKey privKey,
			X509Certificate signerCert) {
		this.signerPrivateKey = privKey;
		this.signerCertificate = signerCert;
	}

	/**
	 * 
	 * @return PrivateKey
	 */
	public PrivateKey getSignerPrivateKey() {
		return signerPrivateKey;
	}

	/**
	 * 
	 * @return X509Certificate
	 */
	public X509Certificate getSignerCertificate() {
		return signerCertificate;
	}
}
