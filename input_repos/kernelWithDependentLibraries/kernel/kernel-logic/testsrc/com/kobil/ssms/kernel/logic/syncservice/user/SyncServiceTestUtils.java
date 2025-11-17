package com.kobil.ssms.kernel.logic.syncservice.user;

import java.io.FileInputStream;
import java.security.cert.X509Certificate;

import javax.security.auth.x500.X500Principal;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.KeystoreType;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.util.CertificateHelper;

public class SyncServiceTestUtils {

	private final static boolean BLOCKED = false;
	private final static String EMAIL = "test@kobil.de";
	private final static byte[] PRIVATE_KEY = new byte[] { 1, 2, 3, 4 };
	private final static String KEY_TYPE = KeystoreType.PKCS12.name();
	private final static String STATE = CertificateStates.PRODUCED.name();
	private final static String NAME = "testName";
	private final static byte[] PASSWORD = new byte[] { 6, 5, 4, 3, 2, 1 };
	
	private static final String PROFILE_ROOT = CertificateProfiles.X509_ROOT.name();
	private static final String PROFILE_CA = CertificateProfiles.X509_CA.name();

	
	private static KernelX509Certificate createKernelX509FromX509(X509Certificate x509, String profile)
			throws Exception {
		KernelX509Certificate entity = new KernelX509Certificate();
		KernelX509CertificatePK id = new KernelX509CertificatePK(x509.getIssuerX500Principal().getName(
				X500Principal.RFC2253), String.format("%032d", x509.getSerialNumber()));
		entity.setId(id);
		entity.setCert(x509.getEncoded());
		entity.setSubjectDN(x509.getSubjectX500Principal().getName(X500Principal.RFC2253));
		entity.setNotBefore(x509.getNotBefore());
		entity.setNotAfter(x509.getNotAfter());
		entity.setProfile(profile);

		setKernelX509Defaults(entity);

		return entity;
	}

	private static void setKernelX509Defaults(KernelX509Certificate kernelX509) {
		kernelX509.setBlocked(BLOCKED);
		kernelX509.setEmail(EMAIL);
		kernelX509.setPrivateKey(PRIVATE_KEY);
		kernelX509.setPrivateKeyType(KEY_TYPE);
		kernelX509.setState(STATE);
		kernelX509.setName(NAME);
		kernelX509.setPassword(PASSWORD);
	}


	public static KernelX509Certificate createKobilRootCert() throws Exception {

		X509Certificate rootX509_SHA2 = CertificateHelper.createX509Certificate(new FileInputStream(
				"testdata/syncService/kobil-root-ca.crt"));

		return createKernelX509FromX509(rootX509_SHA2, PROFILE_ROOT);
	}

	
	public static KernelX509Certificate createSSMSTestInstallationCACert() throws Exception {
		X509Certificate ssmsCaX509_SHA2 = CertificateHelper.createX509Certificate(new FileInputStream(
				"testdata/syncService/ssms-test-ca.crt"));

		return createKernelX509FromX509(ssmsCaX509_SHA2, PROFILE_CA);

	}
}
