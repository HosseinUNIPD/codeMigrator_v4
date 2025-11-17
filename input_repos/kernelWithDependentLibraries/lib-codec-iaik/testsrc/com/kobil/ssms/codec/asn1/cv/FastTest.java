package com.kobil.ssms.codec.asn1.cv;

import static org.junit.Assert.fail;

import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;

import org.junit.Before;
import org.junit.Test;

import iaik.security.provider.IAIK;

public class FastTest {

	@Before
	public void setupClass() {
		Provider iaik = new IAIK();
		if (Security.getProvider(iaik.getName()) == null) {
			Security.insertProviderAt(iaik, 2);
		}
	}

	@Test
	public void testUsingIAIKKeyPair() throws NoSuchAlgorithmException, InvalidKeyException, NoSuchProviderException {
		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA", "IAIK");
		KeyPair kp = kpg.generateKeyPair();

		CertificateBody body = new CertificateBody();
		body.setCertificateProfileIdentifier(new CertificateProfileIdentifier((byte) 1));
		body.setCertificateAuthorityReference(new CertificateAuthorityReference("car"));
		body.setCHR(new CertificateHolderReference("chr"));

		body.setPublicKey(new CVRSAPublicKey(kp.getPublic()));
	}

	@Test
	public void testSunRSAKeyPair() throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException {
		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA", "SunRsaSign");
		KeyPair kp = kpg.generateKeyPair();

		CertificateBody body = new CertificateBody();
		body.setCertificateProfileIdentifier(new CertificateProfileIdentifier((byte) 1));
		body.setCertificateAuthorityReference(new CertificateAuthorityReference("car"));
		body.setCHR(new CertificateHolderReference("chr"));

		body.setPublicKey(new CVRSAPublicKey(kp.getPublic()));
	}

	@Test
	public void testDSAKeyPair() throws NoSuchAlgorithmException, InvalidKeyException {
		try {
			KeyPairGenerator kpg = KeyPairGenerator.getInstance("DSA");
			KeyPair kp = kpg.generateKeyPair();

			CertificateBody body = new CertificateBody();
			body.setCertificateProfileIdentifier(new CertificateProfileIdentifier((byte) 1));
			body.setCertificateAuthorityReference(new CertificateAuthorityReference("car"));
			body.setCHR(new CertificateHolderReference("chr"));

			body.setPublicKey(new CVRSAPublicKey(kp.getPublic()));
			fail("Must throw InvalidKeyException when not using RSA.");
		} catch (InvalidKeyException ike) {
			// expected result.
		}
	}
}
