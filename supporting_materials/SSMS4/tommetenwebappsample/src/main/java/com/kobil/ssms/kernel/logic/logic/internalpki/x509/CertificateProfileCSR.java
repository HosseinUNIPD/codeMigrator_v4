package com.kobil.ssms.kernel.logic.logic.internalpki.x509;

import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;

import iaik.x509.extensions.ExtendedKeyUsage;
import iaik.x509.extensions.KeyUsage;

/**
 * For AST, the expected certificate profiles depend on the
 * <br>- key usage and
 * <br>- extended key usage
 * <br>the certificate request contains.
 *
 * @author Simon Kulessa
 */
public enum CertificateProfileCSR {
	
	DEVICE_SIGNATURE(true, true, false, true, false), // DEV_SIGnature
	DEVICE_AUTHENTICATION(true, false, false, false, true), // DEV_AUThentication
	ENCRYPTION(false, false, true, true, false), // DEV_ENCryption

	SIGNATURE(true, true, false, true, false), // SIGnature
	AUTHENTICATION(true, false, false, false, true), // AUThentication
	SERVER_SSL;

	private boolean digitalSignature;
	private boolean nonRepudiation;
	private boolean keyEncipherment;
	private boolean emailProtection;
	private boolean clientAuth;
	
	private CertificateProfileCSR() {
		
	}
	
	private CertificateProfileCSR(boolean digitalSignature, boolean nonRepudiation, boolean keyEncipherment, boolean emailProtection, boolean clientAuth) {

		this.digitalSignature = digitalSignature;
		this.nonRepudiation = nonRepudiation;
		this.keyEncipherment = keyEncipherment;
		this.emailProtection = emailProtection;
		this.clientAuth = clientAuth;
	}

	public boolean isDigitalSignature() {
		return digitalSignature;
	}

	public boolean isNonRepudiation() {
		return nonRepudiation;
	}

	public boolean isKeyEncipherment() {
		return keyEncipherment;
	}

	public boolean isEmailProtection() {
		return emailProtection;
	}

	public boolean isClientAuth() {
		return clientAuth;
	}
	
	public static CertificateProfileCSR findProfile(boolean critical, boolean digitalSignature, boolean nonRepudiation, boolean keyEncipherment, boolean emailProtection, boolean clientAuth)
			throws LogicLayerException {
		
		if (critical == false) {
			throw new LogicLayerException(KernelErrorCodes.INVALID_CERTIFICATE_REQUEST_PROFILE, "Invalid keyUsage/extendedKeyUsage - extensions must be critical");
		}

		for (CertificateProfileCSR profile : CertificateProfileCSR.values()) {
			
			if (profile.isDigitalSignature() == digitalSignature
				&& profile.isNonRepudiation() == nonRepudiation
				&& profile.isKeyEncipherment() == keyEncipherment
				&& profile.isEmailProtection() == emailProtection
				&& profile.isClientAuth() == clientAuth) {

				return profile;
			}
		}

		throw new LogicLayerException(KernelErrorCodes.INVALID_CERTIFICATE_REQUEST_PROFILE, "Invalid keyUsage/extendedKeyUsage - no matching profile found");
	}

	public KeyUsage getKeyUsage() {

		int keyUsageValue = 0;
		if (this.isDigitalSignature()) {
			keyUsageValue = keyUsageValue | KeyUsage.digitalSignature;
		}
		if (this.isNonRepudiation()) {
			keyUsageValue = keyUsageValue | KeyUsage.nonRepudiation;
		}
		if (this.isKeyEncipherment()) {
			keyUsageValue = keyUsageValue | KeyUsage.keyEncipherment;
		}

		KeyUsage ku = new KeyUsage(keyUsageValue);
		ku.setCritical(true);
		return ku;
	}

	public ExtendedKeyUsage getExtendedKeyUsage() {

		ExtendedKeyUsage ext = new ExtendedKeyUsage();
		ext.setCritical(true);

		if (this.isClientAuth()) {
			ext.addKeyPurposeID(ExtendedKeyUsage.clientAuth);
		}
		if (this.isEmailProtection()) {
			ext.addKeyPurposeID(ExtendedKeyUsage.emailProtection);
		}

		return ext;
	}
}
