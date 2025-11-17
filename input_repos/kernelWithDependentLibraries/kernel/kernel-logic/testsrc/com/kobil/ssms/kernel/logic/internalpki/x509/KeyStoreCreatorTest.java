package com.kobil.ssms.kernel.logic.internalpki.x509;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.FileInputStream;
import java.security.PrivateKey;
import java.security.cert.CertificateEncodingException;

import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.tests.TestCaseOperationSystem;

import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.CertificateBag;
import iaik.pkcs.pkcs12.KeyBag;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.x509.X509Certificate;

/**
 * Tests the creation and usage of a PKCS12 key store.
 * @author Christian Valentin, FlexSecure GmbH
 * 
 */
public class KeyStoreCreatorTest extends TestCaseOperationSystem {

	/**
	 * pass phrase to access the PKCS12 key store.
	 */
	private String password = "123456";

	/**
	 * Private key that shall be protected in the PKCS12 key store.
	 */
	private PrivateKey privateKey;
	
	/**
	 * X509 certificate contains the corresponding public key and is stored in the PKCS12 key store.
	 */
	private X509Certificate certificate;

	@BeforeClass
	public static void setupClass() {
		UnitTestUtils.ensureIaikIsInstalled();
	}

	/**
	 * Load the reference file and extract the private key and certificate.
	 * @throws Exception 
	 */
	@Before
	public void setUp() throws Exception {
		
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();

		LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, new KernelSettingsMaster());

		try {
			/**
			 * File name of the reference PKCS12 key store.
			 */
			String testP12Path = "testdata/pkcs12/IPSec.7.p12";
			PKCS12 p12 = new PKCS12(new FileInputStream(testP12Path));

			// decrypt the PKCS#12 object
			try {
				p12.decrypt(password.toCharArray());
			} catch (PKCSException e) {
				fail(e.toString());
			}

			CertificateBag[] certBags = p12.getCertificateBags();

			certificate = certBags[0].getCertificate();

			KeyBag[] keyBags = p12.getKeyBags();

			privateKey = keyBags[0].getPrivateKey();
		} catch (Exception e) {
			fail(e.toString());
		}
	}

	/**
	 * Test the creation of a PKCS12 object and compare its contents versus the reference data.
	 * @throws PKCSException
	 * @throws CertificateEncodingException
	 */
	@Test
	public void testP12Creation() throws PKCSException, CertificateEncodingException {
		PKCS12 p12 = KeyStoreCreator.createPKCS12(privateKey, certificate, password);
		p12.decrypt(password.toCharArray());

		assertArrayEquals(certificate.getEncoded(), p12.getCertificateBags()[0].getCertificate().getEncoded());
		assertEquals(privateKey, p12.getKeyBags()[0].getPrivateKey());
	}
}
