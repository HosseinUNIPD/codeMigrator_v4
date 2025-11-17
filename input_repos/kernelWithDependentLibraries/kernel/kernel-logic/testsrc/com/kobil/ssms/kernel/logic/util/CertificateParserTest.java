package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.internalpki.x509.X509CertificateCreator;
import com.kobil.ssms.test.UnitTestUtils;

import iaik.asn1.ObjectID;
import iaik.asn1.structures.Name;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;
import iaik.x509.X509Extensions;
import iaik.x509.extensions.BasicConstraints;
import iaik.x509.extensions.KeyUsage;


public class CertificateParserTest {

	@BeforeClass
	public static void setUpClass() throws IOException {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void testExtractCommonNameFrom_SuperAdmin() throws IOException, CertificateException, InvalidKeyException,
			X509ExtensionException, NoSuchAlgorithmException {

		X509Certificate certFromFunction = PKIUtils
				.loadX509CertificateFromFile(new File("testdata/certificatemanagement/ssms-superadmin.crt"));
		String DmName = CertificateHelper.extractCommonNameFrom(certFromFunction.getSubjectX500Principal());
		assertEquals("SSMS Super Admin", DmName);
		assertNotNull(DmName);
	}
	
	@Test
	public void testExtractCommonNameFrom_GeneratedCertiifcate() throws IOException,
			CertificateException, InvalidKeyException, X509ExtensionException,
			NoSuchAlgorithmException {

		Name issuerDN = createName("Test Issuer", "Kobil SSMS", "DE"); 
		Name subjectDN_SSL_Client = createName("Test Subject 1 SSL Server", "Kobil SSMS", "DE");

		X509Certificate cert = createSomeTestCertificate(issuerDN, subjectDN_SSL_Client);
		
		String cnName = CertificateHelper.extractCommonNameFrom(cert
				.getSubjectX500Principal());
		assertEquals("name should match", "Test Subject 1 SSL Server", cnName);

	}

	private X509Certificate createSomeTestCertificate(Name issuerDN, Name subjectDN_SSL_Client)
			throws X509ExtensionException, NoSuchAlgorithmException, InvalidKeyException, CertificateException {
		X509Extensions extensions = new X509Extensions();
		BasicConstraints bc = new BasicConstraints(true, 1);
		bc.setCritical(true);
		extensions.addExtension(bc);
		KeyUsage ku = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign);
		ku.setCritical(true);
		extensions.addExtension(ku);
		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		date.add(Calendar.MONTH, 36);

		KeyPairGenerator kpg;
		kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);
		KeyPair signerKey = kpg.generateKeyPair();

		KeyPair tbsKey = kpg.generateKeyPair();

		X509Certificate cert = X509CertificateCreator.createCertificate(
				subjectDN_SSL_Client, issuerDN, BigInteger.ONE, tbsKey.getPublic(),
				extensions, PKIUtils.SHA1_WITH_RSA, signerKey.getPrivate(), new Date(),
				date.getTime());
		return cert;
	}

	private Name createName(String cn, String org, String country) {
		Name name = new Name();
		name.addRDN(ObjectID.country, country);
		name.addRDN(ObjectID.organization, org);
		name.addRDN(ObjectID.commonName, cn);
		
		return name;
	}

	@Test
	public void testExtractCommonNameFrom() {
		String cnName = CertificateHelper.extractCommonNameFrom("CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE");
		assertEquals("SSMS Super Admin", cnName);
		assertNotNull(cnName);
	}
	
	@Test
	public void testExtract_emptyCN() {
		String cnName1 = CertificateHelper.extractCommonNameFrom("CN=,UID=XMeeZ1PBe5,O=Internal testing,C=DE");
		assertEquals("", cnName1);
		assertNotNull(cnName1);
	}
	
	@Test
	public void testExtract_noCN() {
		 String dmName2= CertificateHelper.extractCommonNameFrom("UID=XMeeZ1PBe5,O=Internal testing,C=DE");
		 assertNull(dmName2);
	}
	
	@Test
	public void testExtract_emptyDN() {
		 String dmName3= CertificateHelper.extractCommonNameFrom("");
		 assertNull(dmName3);
	}
	
	@Test
	public void testExtract_Umlauts() {
		 String name4 = CertificateHelper.extractCommonNameFrom("CN=äöüßÄÖÜName,O=KOBIL,C=DE" );
		 assertEquals("äöüßÄÖÜName",name4);
	}
}
