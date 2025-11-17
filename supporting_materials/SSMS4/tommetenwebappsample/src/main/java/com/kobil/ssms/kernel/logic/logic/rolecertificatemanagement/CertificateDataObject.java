package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.cert.X509Certificate;

import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;

import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.CertificateBag;
import iaik.pkcs.pkcs12.PKCS12;

/**
 * 
 * @author Simon Kulessa
 */
public class CertificateDataObject extends CertificateInfoObject {

	private static final long serialVersionUID = 1L;

	private String cn;
	private String keyPass;
	private String signerKeyPass;
	private X509Certificate certificate;
	private PKCS12 signerKey;
	private KeyContainerTypes signerKeyType;


	public static CertificateDataObject addTo(final CertificateDataObject certificateData, final PKCS12 p12, 
			                                  final char[] keypass, final CertificateProfiles profile)
										throws PKCSException {
		p12.decrypt(keypass);
		
		// Get cert data ... if the p12 is already decrypted
		CertificateBag[] certBags = p12.getCertificateBags();
		if (certBags.length != 1) {
			throw new IllegalArgumentException("the p12 contained an invalid number of certificates: " + certBags.length);
		}
		
		X509Certificate cert = certBags[0].getCertificate();

		// Add cert data
		certificateData.setCertificate(cert);
		certificateData.setProfile(profile);
		
		certificateData.setCertSN(cert.getSerialNumber());
		certificateData.setIssuerDN(cert.getIssuerX500Principal());
		certificateData.setSubjectDN(cert.getSubjectX500Principal());
		
		certificateData.setNotAfter(cert.getNotAfter());
		certificateData.setNotBefore(cert.getNotBefore());
		
		certificateData.setSignerKey(p12);
		certificateData.setSignerKeyType(KeyContainerTypes.PKCS12);
		
		return certificateData;
	}

	public static CertificateDataObject convertTo(final PKCS12 p12, final char[] keypass, final CertificateProfiles profile) throws PKCSException {
		return CertificateDataObject.addTo(new CertificateDataObject(), p12, keypass, profile);
	}

	public X509Certificate getCertificate() {
		return certificate;
	}

	public String getCn() {
		return cn;
	}

	public String getKeyPass() {
		return keyPass;
	}

	public PKCS12 getSignerKey() throws PKCSException {

		if (signerKey == null) {
			return null;
		}

		InputStream is = null;
		try {
			is = new ByteArrayInputStream(DerCoder.encode(signerKey.toASN1Object()));
			return new PKCS12(is);
		} catch (IOException e) {
			throw new PKCSException(e.getMessage());
        } finally {
			StreamUtils.close(is);
        }
	}

	public byte[] getSignerKeyAsByteArray() throws PKCSException {

		if (signerKey == null) {
			return null;
		}

		try {
			return DerCoder.encode(signerKey.toASN1Object());
		} catch (PKCSException e) {
			throw new PKCSException(e.getMessage());
		}
	}

	public String getSignerKeyPass() {
		return signerKeyPass;
	}

	public KeyContainerTypes getSignerKeyType() {
		return signerKeyType;
	}

	public void setCertificate(final X509Certificate certificate) {
		this.certificate = certificate;
	}

	public void setCn(final String cn) {
		this.cn = cn;
	}

	public void setKeyPass(final String keyPass) {
		this.keyPass = keyPass;
	}

	public void setSignerKey(final PKCS12 signerKey) {
		this.signerKey = signerKey;
	}

	public void setSignerKeyPass(final String signerKeyPass) {
		this.signerKeyPass = signerKeyPass;
	}

	public void setSignerKeyType(final KeyContainerTypes signerKeyType) {
		this.signerKeyType = signerKeyType;
	}

	public String toString() {

		StringBuilder builder = new StringBuilder();
		builder.append("<");
		builder.append(super.toString());
		builder.append(",");
		builder.append("cn=" + cn);
		builder.append(",");
		builder.append("SignerKey.set=" + (signerKey != null));
		builder.append(",");
		builder.append("SignerKeyPass.set=" + (signerKeyPass != null));
		builder.append(",");
		builder.append("SignerKeyType=" + signerKeyType);
		builder.append(",");
		builder.append("Certificate.set=" + (certificate != null));
		builder.append(">");

		return builder.toString();
	}
}
