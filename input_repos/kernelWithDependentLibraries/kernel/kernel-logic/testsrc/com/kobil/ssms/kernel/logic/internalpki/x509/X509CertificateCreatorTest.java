package com.kobil.ssms.kernel.logic.internalpki.x509;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.UnknownHostException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Set;

import javax.naming.InvalidNameException;

import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.util.CertificateTestUtils;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.tests.TestCaseOperationSystem;
import com.kobil.utils.FileUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.UTF8String;
import iaik.asn1.structures.AlgorithmID;
import iaik.asn1.structures.GeneralName;
import iaik.asn1.structures.GeneralNames;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs10.CertificateRequest;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.utils.RFC2253NameParserException;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;
import iaik.x509.X509Extensions;
import iaik.x509.extensions.AuthorityKeyIdentifier;
import iaik.x509.extensions.BasicConstraints;
import iaik.x509.extensions.ExtendedKeyUsage;
import iaik.x509.extensions.KeyUsage;
import iaik.x509.extensions.SubjectAltName;
import iaik.x509.extensions.SubjectKeyIdentifier;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * @author Markus Alberstadt / KOBIL
 *
 */
public class X509CertificateCreatorTest extends TestCaseOperationSystem {

	private KeyPair signerKey;
	private KeyPair tbsKey;
	private int bitLength;
	private int validityInMonths;
	private X509Extensions extensions;
	
	private static Name issuerDN;
	private static Name subjectDN_CA;
	private static Name subjectDN_SSL_Server;
	private static Name subjectDN_SSL_Client;
	private static BigInteger certSerial;
	private static AlgorithmID sigAlg;
	private static AlgorithmID sigAlgSHA256;
	
	private PKCS12 testSsmsCA;
	private byte[] caPass;
	private KeySubjectInfo caInfo;
	private byte[] dns_CN_DER;
	private byte[] iPv4_CN_DER;
	private CertificateRequest pkcs10Dns;
	private CertificateRequest pkcs10Ip;

	@BeforeClass
	public static void setupClass() {
		UnitTestUtils.ensureIaikIsInstalled();
		
		issuerDN = new Name();
		issuerDN.addRDN(ObjectID.country, "DE");
		issuerDN.addRDN(ObjectID.organization, new UTF8String("Kobil SSMS"));
		issuerDN.addRDN(ObjectID.commonName, new UTF8String("Test Issuer"));

		subjectDN_SSL_Server = new Name();
		subjectDN_SSL_Server = new Name();
		subjectDN_SSL_Server.addRDN(ObjectID.country, "DE");
		subjectDN_SSL_Server.addRDN(ObjectID.organization, new UTF8String("Kobil SSMS"));
		subjectDN_SSL_Server.addRDN(ObjectID.commonName, new UTF8String("Test Subject 1 SSL Server"));
		
		subjectDN_SSL_Client = new Name();
		subjectDN_SSL_Client = new Name();
		subjectDN_SSL_Client.addRDN(ObjectID.country, "DE");
		subjectDN_SSL_Client.addRDN(ObjectID.organization, new UTF8String("Kobil SSMS"));
		subjectDN_SSL_Client.addRDN(ObjectID.commonName, new UTF8String("Test Subject 1 SSL Server"));
		
		subjectDN_CA = new Name();
		subjectDN_CA = new Name();
		subjectDN_CA.addRDN(ObjectID.country, "DE");
		subjectDN_CA.addRDN(ObjectID.organization, new UTF8String("Kobil SSMS"));
		subjectDN_CA.addRDN(ObjectID.commonName, new UTF8String("Test Subject CA"));
		
		
		certSerial = new BigInteger("10", 10);
		sigAlg = PKIUtils.SHA1_WITH_RSA;
		sigAlgSHA256 = PKIUtils.SHA256_WITH_RSA;
	}

	@Before
	public void setUp() throws IOException, InvalidNameException, PKCSException{

		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();

		try {
			LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, new KernelSettingsMaster());
		} catch (Exception e) {
			fail(e.getMessage());
		}

		bitLength = 2048;
		validityInMonths = 12;
		extensions = new X509Extensions();
		
		KeyPairGenerator kpg;
		try {
			kpg = KeyPairGenerator.getInstance("RSA");
			kpg.initialize(bitLength);
			signerKey = kpg.generateKeyPair();
			
			tbsKey = kpg.generateKeyPair();
			
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			fail();
		} 

		testSsmsCA = new PKCS12(new FileInputStream(new File("./testdata/pkcs12/test-ssms-ca.p12")));
		caPass = "123456".getBytes();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(testSsmsCA, new String(caPass));

		// import ca signer with pass phrase "123456"
		caInfo = new KeySubjectInfo();
		caInfo.setKey(testSsmsCA);
		caInfo.setSubjectDN(signerObject.getSignerCertificate().getSubjectDN().getName());

		dns_CN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.der"));
		iPv4_CN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/iPv4_CN.der"));

		pkcs10Dns = new CertificateRequest(dns_CN_DER);
		pkcs10Ip = new CertificateRequest(iPv4_CN_DER);
	}
	
	@Test
	public void testRootCertificateCreation() throws Exception {
		
		bitLength = 2048;
		validityInMonths = 36;
		extensions = new X509Extensions();
		
		
		tbsKey = signerKey;
			
		extensions.addExtension(new SubjectKeyIdentifier(tbsKey.getPublic()));
		extensions.addExtension(new AuthorityKeyIdentifier(new SubjectKeyIdentifier(signerKey.getPublic()).get()));
			
		BasicConstraints bc = new BasicConstraints(true,1);
		bc.setCritical(true);
		extensions.addExtension(bc);
			
		KeyUsage ku = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign);
		ku.setCritical(true);
		extensions.addExtension(ku);
			
		GregorianCalendar date = (GregorianCalendar)Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		X509Certificate cert = X509CertificateCreator.createCertificate(issuerDN, issuerDN, BigInteger.ONE, tbsKey.getPublic(), extensions, sigAlg, signerKey.getPrivate(), new Date(), date.getTime());
		
		assertEquals(BigInteger.ONE, cert.getSerialNumber());
		assertEquals(issuerDN, new Name(cert.getSubjectX500Principal().getEncoded()));
		assertEquals(issuerDN, new Name(cert.getIssuerX500Principal().getEncoded()));
		assertEquals(4, cert.countExtensions());
	}
	
	@Test
	public void testCACertificateCreation() throws Exception {
		
		bitLength = 2048;
		validityInMonths = 36;
		extensions = new X509Extensions();
		
		BigInteger caCertSN = new BigInteger("2", 10);
		

		extensions.addExtension(new SubjectKeyIdentifier(tbsKey.getPublic()));
		extensions.addExtension(new AuthorityKeyIdentifier(new SubjectKeyIdentifier(signerKey.getPublic()).get()));
			
		BasicConstraints bc = new BasicConstraints(true,1);
		bc.setCritical(true);
		extensions.addExtension(bc);
			
		KeyUsage ku = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign);
		ku.setCritical(true);
		extensions.addExtension(ku);
			
		GregorianCalendar date = (GregorianCalendar)Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		X509Certificate cert = X509CertificateCreator.createCertificate(subjectDN_CA, issuerDN, caCertSN, tbsKey.getPublic(), extensions, sigAlg, signerKey.getPrivate(), new Date(), date.getTime());
		
		assertEquals(new BigInteger("2", 10), cert.getSerialNumber());
		assertEquals(subjectDN_CA, new Name(cert.getSubjectX500Principal().getEncoded()));
		assertEquals(issuerDN, new Name(cert.getIssuerX500Principal().getEncoded()));
		assertEquals(4, cert.countExtensions());
		
	}
	
	@Test
	public void testSSLClientCreation() throws Exception{

		SubjectKeyIdentifier skie = new SubjectKeyIdentifier(tbsKey.getPublic());
		extensions.addExtension(skie);
		extensions.addExtension(new AuthorityKeyIdentifier(new SubjectKeyIdentifier(signerKey.getPublic()).get()));
			
		GregorianCalendar date = (GregorianCalendar)Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		X509Certificate cert = X509CertificateCreator.createCertificate(subjectDN_SSL_Client, issuerDN, certSerial, tbsKey.getPublic(), extensions, sigAlgSHA256, signerKey.getPrivate(), new Date(), date.getTime());
		
		assertEquals(certSerial, cert.getSerialNumber());
		assertEquals(subjectDN_SSL_Client, new Name(cert.getSubjectX500Principal().getEncoded()));
		assertEquals(issuerDN, new Name(cert.getIssuerX500Principal().getEncoded()));
		assertEquals(2, cert.countExtensions());
	
	}
	
	@Test
	public void testSSLClientCSRCreation_InvalidRequest() throws Exception{

		CertificateRequest request = readCertificateRequest("./testdata/csr/ExtKeyUsageWrongPlace.bin");
		assertTrue(request.verify());

		// Create SubjectDN
		Name asmCaSubjectDN = new Name(subjectDN_CA.getEncoded());

		Name subjectDN = new Name();
		subjectDN.addRDN(ObjectID.country, asmCaSubjectDN.getRDN(ObjectID.country));
		subjectDN.addRDN(ObjectID.organization, asmCaSubjectDN.getRDN(ObjectID.organization));

		subjectDN.addRDN(ObjectID.userid, "uid");
		subjectDN.addRDN(ObjectID.commonName, "userLoginId");

		// Create SubjectAlternativeName Extension
		Name altName = new Name();
		altName.addRDN(X509CertificateCreator.OID_APP_NAME, new UTF8String("test-AppName"));
		altName.addRDN(X509CertificateCreator.OID_DEVICE_ID, new UTF8String("test-1"));

		GeneralName generalName = new GeneralName(GeneralName.otherName, altName.toASN1Object());
		GeneralNames generalNames = new GeneralNames();
		generalNames.addName(generalName);
		
		SubjectAltName subjectAlternativeName = new SubjectAltName(generalNames);
		
		BigInteger certificateSerial = new BigInteger("42");

		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		java.security.cert.X509Certificate asmCa = (java.security.cert.X509Certificate) cf
				.generateCertificate(new FileInputStream(
						"testdata/csr/test-ssms-ca.crt"));
		
		try {
			X509CertificateCreator.createSSLClientCertificateFromCSR(
					request, asmCa,
					certificateSerial, sigAlgSHA256,
					signerKey.getPrivate(), subjectDN, subjectAlternativeName);
			
			fail();
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.INVALID_CERTIFICATE_REQUEST_PROFILE, e.getErrorCode());
		}
	}

	@Test
	public void testCreateSSLClientCertificateFromCSR_subjectDnEqualsIssuerDN() throws Exception {
		CertificateRequest request = readCertificateRequest("./testdata/csr/testData1.der");
		assertTrue(request.verify());

		// Create SubjectAlternativeName Extension
		String appName = "test-AppName";
		int deviceId = 1;
		Name altName = new Name();
		altName.addRDN(X509CertificateCreator.OID_APP_NAME, new UTF8String(appName));
		altName.addRDN(X509CertificateCreator.OID_DEVICE_ID, new UTF8String(Integer.toString(deviceId)));

		GeneralName generalName = new GeneralName(GeneralName.directoryName, altName);
		GeneralNames generalNames = new GeneralNames();
		generalNames.addName(generalName);

		SubjectAltName subjectAlternativeName = new SubjectAltName(generalNames);

		BigInteger certificateSerial = new BigInteger("42");

		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		java.security.cert.X509Certificate asmCa = (java.security.cert.X509Certificate) cf
				.generateCertificate(new FileInputStream("testdata/csr/test-ssms-ca.crt"));

		Name subjectDnEqualsIssuerDN = new Name(asmCa.getSubjectX500Principal().getEncoded());

		try {
			X509CertificateCreator.createSSLClientCertificateFromCSR(request, asmCa, certificateSerial, sigAlgSHA256,
					signerKey.getPrivate(), subjectDnEqualsIssuerDN, subjectAlternativeName);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERT_CREATION_FAILED, e.getErrorCode());
			assertEquals(
					"Failed to create certificate, subject DN [" + subjectDnEqualsIssuerDN.getRFC2253String()
							+ "] and issuer DN [" + subjectDnEqualsIssuerDN.getRFC2253String() + "] must not be equal!",
					e.getMessage());
		}
	}

	@Test
	public void testSSLClientCSRCreation_ValidRequest_Type1() throws Exception{

		CertificateRequest request = readCertificateRequest("./testdata/csr/testData1.der");
		assertTrue(request.verify());

		String userId = "uid";
		String internalUserId = "userLoginId";
		String appName = "test-AppName";
		int deviceId = 1;
		
		// Create SubjectDN (reverse order)
		Name asmCaSubjectDN = new Name(subjectDN_CA.getEncoded());
		
		String country = asmCaSubjectDN.getRDN(ObjectID.country);
		String org = asmCaSubjectDN.getRDN(ObjectID.organization);
		
		Name subjectDN = new Name();
		subjectDN.addRDN(ObjectID.country, new UTF8String(country));
		subjectDN.addRDN(ObjectID.organization, new UTF8String(org));
		subjectDN.addRDN(ObjectID.userid, new UTF8String(userId));
		subjectDN.addRDN(ObjectID.commonName, new UTF8String(internalUserId));

		// Create SubjectAlternativeName Extension
		Name altName = new Name();		
		altName.addRDN(X509CertificateCreator.OID_APP_NAME, new UTF8String(appName));
		altName.addRDN(X509CertificateCreator.OID_DEVICE_ID, new UTF8String(Integer.toString(deviceId)));

		GeneralName generalName = new GeneralName(GeneralName.directoryName, altName);		
		GeneralNames generalNames = new GeneralNames();
		generalNames.addName(generalName);
		
		SubjectAltName subjectAlternativeName = new SubjectAltName(generalNames);
		
		BigInteger certificateSerial = new BigInteger("42");

		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		java.security.cert.X509Certificate asmCa = (java.security.cert.X509Certificate) cf
				.generateCertificate(new FileInputStream(
						"testdata/csr/test-ssms-ca.crt"));

		CertificateContainer container = X509CertificateCreator.createSSLClientCertificateFromCSR(
				request, asmCa,
				certificateSerial, sigAlgSHA256,
				signerKey.getPrivate(), subjectDN, subjectAlternativeName);

		X509Certificate cert = (X509Certificate) container.getX509Certificate();

		// test subjectDN
		Name resultSubjectDN = new Name(cert.getSubjectX500Principal().getEncoded());
		assertEquals(country, resultSubjectDN.getRDN(ObjectID.country));
		assertEquals(org, resultSubjectDN.getRDN(ObjectID.organization));
		assertEquals(userId, resultSubjectDN.getRDN(ObjectID.userid));
		assertEquals(internalUserId, resultSubjectDN.getRDN(ObjectID.commonName));

		// test subject alt name
		SubjectAltName resultSubjectAltName = (SubjectAltName) cert.getExtension(SubjectAltName.oid);
		GeneralName[] resultGeneralName = resultSubjectAltName.getGeneralNames().getNames(GeneralName.directoryName);
		assertEquals(1, resultGeneralName.length);

		Name resultAltName = (Name) resultGeneralName[0].getName();
		assertEquals(appName, resultAltName.getRDN(X509CertificateCreator.OID_APP_NAME));
		assertEquals(Integer.toString(deviceId), resultAltName.getRDN(X509CertificateCreator.OID_DEVICE_ID));

		// Check keyUsages
		boolean[] keyUsage = cert.getKeyUsage();
		assertTrue(keyUsage[0]);   // KeyUsage.digitalSignature (1)
		assertTrue(keyUsage[1]);   // KeyUsage.nonRepudiation   (2)
		assertFalse(keyUsage[2]);  // KeyUsage.keyEncipherment  (4)
		assertFalse(keyUsage[3]);  // KeyUsage.dataEncipherment (8)
		assertFalse(keyUsage[4]);  // KeyUsage.keyAgreement     (16)
		assertFalse(keyUsage[5]);  // KeyUsage.keyCertSign      (32)
		assertFalse(keyUsage[6]);  // KeyUsage.cRLSign          (64)
		assertFalse(keyUsage[7]);  // KeyUsage.encipherOnly     (128)
		assertFalse(keyUsage[8]);  // KeyUsage.decipherOnly     (256)

		Set<String> extSet = new HashSet<String>(cert.getExtendedKeyUsage());
		assertEquals(1, extSet.size());
		assertTrue(extSet.contains(ExtendedKeyUsage.emailProtection.getID()));
	}
	
	@Test
	public void testSSLClientCSRCreation_ValidRequest_Type2() throws Exception{

		CertificateRequest request = readCertificateRequest("./testdata/csr/testData2.der");
		assertTrue(request.verify());

		String userId = "uid";
		String internalUserId = "userLoginId";
		String appName = "test-AppName";
		int deviceId = 1;
		
		// Create SubjectDN (reverse order)
		Name asmCaSubjectDN = new Name(subjectDN_CA.getEncoded());
		
		String country = asmCaSubjectDN.getRDN(ObjectID.country);
		String org = asmCaSubjectDN.getRDN(ObjectID.organization);
		
		Name subjectDN = new Name();
		subjectDN.addRDN(ObjectID.country, new UTF8String(country));
		subjectDN.addRDN(ObjectID.organization, new UTF8String(org));
		subjectDN.addRDN(ObjectID.userid, new UTF8String(userId));
		subjectDN.addRDN(ObjectID.commonName, new UTF8String(internalUserId));

		// Create SubjectAlternativeName Extension
		Name altName = new Name();		
		altName.addRDN(X509CertificateCreator.OID_APP_NAME, new UTF8String(appName));
		altName.addRDN(X509CertificateCreator.OID_DEVICE_ID, new UTF8String(Integer.toString(deviceId)));

		GeneralName generalName = new GeneralName(GeneralName.directoryName, altName);		
		GeneralNames generalNames = new GeneralNames();
		generalNames.addName(generalName);
		
		SubjectAltName subjectAlternativeName = new SubjectAltName(generalNames);
		
		BigInteger certificateSerial = new BigInteger("42");

		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		java.security.cert.X509Certificate asmCa = (java.security.cert.X509Certificate) cf
				.generateCertificate(new FileInputStream(
						"testdata/csr/test-ssms-ca.crt"));

		CertificateContainer container = X509CertificateCreator.createSSLClientCertificateFromCSR(
				request, asmCa,
				certificateSerial, sigAlgSHA256,
				signerKey.getPrivate(), subjectDN, subjectAlternativeName);

		X509Certificate cert = (X509Certificate) container.getX509Certificate();

		// test subjectDN
		Name resultSubjectDN = new Name(cert.getSubjectX500Principal().getEncoded());
		assertEquals(country, resultSubjectDN.getRDN(ObjectID.country));
		assertEquals(org, resultSubjectDN.getRDN(ObjectID.organization));
		assertEquals(userId, resultSubjectDN.getRDN(ObjectID.userid));
		assertEquals(internalUserId, resultSubjectDN.getRDN(ObjectID.commonName));

		// test subject alt name
		SubjectAltName resultSubjectAltName = (SubjectAltName) cert.getExtension(SubjectAltName.oid);
		GeneralName[] resultGeneralName = resultSubjectAltName.getGeneralNames().getNames(GeneralName.directoryName);
		assertEquals(1, resultGeneralName.length);

		Name resultAltName = (Name) resultGeneralName[0].getName();
		assertEquals(appName, resultAltName.getRDN(X509CertificateCreator.OID_APP_NAME));
		assertEquals(Integer.toString(deviceId), resultAltName.getRDN(X509CertificateCreator.OID_DEVICE_ID));

		// Check keyUsages
		boolean[] keyUsage = cert.getKeyUsage();
		assertTrue(keyUsage[0]);   // KeyUsage.digitalSignature (1)
		assertFalse(keyUsage[1]);  // KeyUsage.nonRepudiation   (2)
		assertFalse(keyUsage[2]);  // KeyUsage.keyEncipherment  (4)
		assertFalse(keyUsage[3]);  // KeyUsage.dataEncipherment (8)
		assertFalse(keyUsage[4]);  // KeyUsage.keyAgreement     (16)
		assertFalse(keyUsage[5]);  // KeyUsage.keyCertSign      (32)
		assertFalse(keyUsage[6]);  // KeyUsage.cRLSign          (64)
		assertFalse(keyUsage[7]);  // KeyUsage.encipherOnly     (128)
		assertFalse(keyUsage[8]);  // KeyUsage.decipherOnly     (256)

		Set<String> extSet = new HashSet<String>(cert.getExtendedKeyUsage());
		assertEquals(1, extSet.size());
		assertTrue(extSet.contains(ExtendedKeyUsage.clientAuth.getID()));
	}
	
	@Test
	public void testSSLClientCSRCreation_ValidRequest_Type3() throws Exception{

		CertificateRequest request = readCertificateRequest("./testdata/csr/testData3.der");
		assertTrue(request.verify());

		String userId = "uid";
		String userLoginId = "userLoginId";
		String appName = "test-AppName";
		int deviceId = 1;
		
		// Create SubjectDN (reverse order)
		Name asmCaSubjectDN = new Name(subjectDN_CA.getEncoded());
		
		String country = asmCaSubjectDN.getRDN(ObjectID.country);
		String org = asmCaSubjectDN.getRDN(ObjectID.organization);
		
		Name subjectDN = new Name();
		subjectDN.addRDN(ObjectID.country, new UTF8String(country));
		subjectDN.addRDN(ObjectID.organization, new UTF8String(org));
		subjectDN.addRDN(ObjectID.userid, new UTF8String(userId));
		subjectDN.addRDN(ObjectID.commonName, new UTF8String(userLoginId));

		// Create SubjectAlternativeName Extension
		Name altName = new Name();		
		altName.addRDN(X509CertificateCreator.OID_APP_NAME, new UTF8String(appName));
		altName.addRDN(X509CertificateCreator.OID_DEVICE_ID, new UTF8String(Integer.toString(deviceId)));

		GeneralName generalName = new GeneralName(GeneralName.directoryName, altName);		
		GeneralNames generalNames = new GeneralNames();
		generalNames.addName(generalName);
		
		SubjectAltName subjectAlternativeName = new SubjectAltName(generalNames);
		
		BigInteger certificateSerial = new BigInteger("42");

		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		java.security.cert.X509Certificate asmCa = (java.security.cert.X509Certificate) cf
				.generateCertificate(new FileInputStream(
						"testdata/csr/test-ssms-ca.crt"));

		CertificateContainer container = X509CertificateCreator.createSSLClientCertificateFromCSR(
					request, asmCa,
					certificateSerial, sigAlgSHA256,
					signerKey.getPrivate(), subjectDN, subjectAlternativeName);

		X509Certificate cert = (X509Certificate) container.getX509Certificate();

		// test subjectDN
		Name resultSubjectDN = new Name(cert.getSubjectX500Principal().getEncoded());
		assertEquals(country, resultSubjectDN.getRDN(ObjectID.country));
		assertEquals(org, resultSubjectDN.getRDN(ObjectID.organization));
		assertEquals(userId, resultSubjectDN.getRDN(ObjectID.userid));
		assertEquals(userLoginId, resultSubjectDN.getRDN(ObjectID.commonName));

		// test subject alt name
		SubjectAltName resultSubjectAltName = (SubjectAltName) cert.getExtension(SubjectAltName.oid);
		assertNull(resultSubjectAltName);

		// Check keyUsages
		boolean[] keyUsage = cert.getKeyUsage();
		assertFalse(keyUsage[0]);   // KeyUsage.digitalSignature (1)
		assertFalse(keyUsage[1]);   // KeyUsage.nonRepudiation   (2)
		assertTrue(keyUsage[2]);    // KeyUsage.keyEncipherment  (4)
		assertFalse(keyUsage[3]);   // KeyUsage.dataEncipherment (8)
		assertFalse(keyUsage[4]);   // KeyUsage.keyAgreement     (16)
		assertFalse(keyUsage[5]);   // KeyUsage.keyCertSign      (32)
		assertFalse(keyUsage[6]);   // KeyUsage.cRLSign          (64)
		assertFalse(keyUsage[7]);   // KeyUsage.encipherOnly     (128)
		assertFalse(keyUsage[8]);   // KeyUsage.decipherOnly     (256)

		Set<String> extSet = new HashSet<String>(cert.getExtendedKeyUsage());
		assertEquals(1, extSet.size());
		assertTrue(extSet.contains(ExtendedKeyUsage.emailProtection.getID()));
	}

	@Test
	public void testCreateSSLServerCertificate_forDns_successfully()
			throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
			CodingException, RFC2253NameParserException, LogicLayerException, PKCSException {
		PKCS12 signer = caInfo.getKey();
		String subjectCN = pkcs10Dns.getSubject().getRDN(ObjectID.commonName);
		String caOrg = caInfo.getOrg();
		String caCountry = caInfo.getCountry();

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		X509Certificate cert = X509CertificateCreator.createSSLServerCertificate(
				PKIUtils.createNameObject(subjectCN, caOrg, caCountry), subjectCN, signerObject.getSignerCertificate(),
				PKIUtils.generateSerialNumberFromTimeStampAndRandom(), pkcs10Dns.getPublicKey(), sigAlgSHA256,
				signerObject.getSignerPrivateKey());

		assertNotNull("Certificate must not be null.", cert);
		byte[] encodedCert = cert.getEncoded();
		assertNotNull("Encoded certificate must not be null.", encodedCert);
		CertificateTestUtils.assertCorrectValidityEncoding(
				"Certificate validity must be correctly encoded for request dns_CN_DER", encodedCert);
	}

	@Test
	public void testCreateSSLServerCertificate_forDns_subjectDnEqualsIssuerDN()
			throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
			CodingException, RFC2253NameParserException, PKCSException {
		PKCS12 signer = caInfo.getKey();
		String subjectCN = pkcs10Dns.getSubject().getRDN(ObjectID.commonName);

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		Name subjectDnEqualsIssuerDN = new Name(
				signerObject.getSignerCertificate().getSubjectX500Principal().getEncoded());

		try {
			X509CertificateCreator.createSSLServerCertificate(subjectDnEqualsIssuerDN, subjectCN,
					signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
					pkcs10Dns.getPublicKey(), sigAlgSHA256, signerObject.getSignerPrivateKey());
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERT_CREATION_FAILED, e.getErrorCode());
			assertEquals(
					"Failed to create certificate, subject DN [" + subjectDnEqualsIssuerDN.getRFC2253String()
							+ "] and issuer DN [" + subjectDnEqualsIssuerDN.getRFC2253String() + "] must not be equal!",
					e.getMessage());
		}
	}

	@Test
	public void testCreateSSLServerCertificate_forIp_successfully()
			throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
			CodingException, RFC2253NameParserException, LogicLayerException, PKCSException {
		PKCS12 signer = caInfo.getKey();
		String subjectCN = pkcs10Ip.getSubject().getRDN(ObjectID.commonName);
		String caOrg = caInfo.getOrg();
		String caCountry = caInfo.getCountry();

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		X509Certificate cert = X509CertificateCreator.createSSLServerCertificate(
				PKIUtils.createNameObject(subjectCN, caOrg, caCountry), subjectCN,
				signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
				pkcs10Ip.getPublicKey(), sigAlgSHA256, signerObject.getSignerPrivateKey());

		assertNotNull("Certificate must not be null.", cert);
		byte[] encodedCert = cert.getEncoded();
		assertNotNull("Encoded certificate must not be null.", encodedCert);
		CertificateTestUtils.assertCorrectValidityEncoding(
				"Certificate validity must be correctly encoded for request iPv4_CN_DER", encodedCert);
	}

	@Test
	public void testCreateSSLServerCertificate_forIp_subjectDnEqualsIssuerDN()
			throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
			CodingException, RFC2253NameParserException, PKCSException {
		PKCS12 signer = caInfo.getKey();
		String subjectCN = pkcs10Ip.getSubject().getRDN(ObjectID.commonName);

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		Name subjectDnEqualsIssuerDN = new Name(
				signerObject.getSignerCertificate().getSubjectX500Principal().getEncoded());

		try {
			X509CertificateCreator.createSSLServerCertificate(subjectDnEqualsIssuerDN, subjectCN,
					signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
					pkcs10Ip.getPublicKey(), sigAlgSHA256, signerObject.getSignerPrivateKey());
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERT_CREATION_FAILED, e.getErrorCode());
			assertEquals(
					"Failed to create certificate, subject DN [" + subjectDnEqualsIssuerDN.getRFC2253String()
							+ "] and issuer DN [" + subjectDnEqualsIssuerDN.getRFC2253String() + "] must not be equal!",
					e.getMessage());
		}
	}

	@Test
	public void testCreateSSLClientCertificate_successfully()
			throws CodingException, PKCSException, NoSuchAlgorithmException, InvalidKeyException,
			X509ExtensionException, CertificateException, LogicLayerException, RFC2253NameParserException {
		String cn = "superadmin";
		String org = "KOBIL SYSTEMS";
		String country = "DE";
		Name subjectDN = PKIUtils.createNameObject(cn, org, country);

		PKCS12 signer = caInfo.getKey();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		X509Certificate cert = X509CertificateCreator.createSSLClientCertificate(subjectDN,
				signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
				keyPair.getPublic(), sigAlgSHA256, signerObject.getSignerPrivateKey());

		assertNotNull("Certificate must not be null.", cert);
		byte[] encodedCert = cert.getEncoded();
		assertNotNull("Encoded certificate must not be null.", encodedCert);
		CertificateTestUtils.assertCorrectValidityEncoding("Certificate validity must be correctly encoded.",
				encodedCert);
	}

	@Test
	public void testCreateSSLClientCertificate_subjectDnEqualsIssuerDN()
			throws CodingException, PKCSException, NoSuchAlgorithmException, InvalidKeyException,
			X509ExtensionException, CertificateException, RFC2253NameParserException {
		PKCS12 signer = caInfo.getKey();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		Name subjectDnEqualsIssuerDN = new Name(
				signerObject.getSignerCertificate().getSubjectX500Principal().getEncoded());

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		try {
			X509CertificateCreator.createSSLClientCertificate(subjectDnEqualsIssuerDN,
					signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
					keyPair.getPublic(), sigAlgSHA256, signerObject.getSignerPrivateKey());
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERT_CREATION_FAILED, e.getErrorCode());
			assertEquals(
					"Failed to create certificate, subject DN [" + subjectDnEqualsIssuerDN.getRFC2253String()
							+ "] and issuer DN [" + subjectDnEqualsIssuerDN.getRFC2253String() + "] must not be equal!",
					e.getMessage());
		}
	}
	
	@Test
	public void testCreateClientCertificateByProfile_successfully() throws CertificateException,
			InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CodingException,
			RFC2253NameParserException, LogicLayerException, PKCSException {
		CertificateProfileCSR profile = CertificateProfileCSR.AUTHENTICATION;

		String cn = "superadmin";
		String org = "KOBIL SYSTEMS";
		String country = "DE";
		Name subjectDN = PKIUtils.createNameObject(cn, org, country);

		PKCS12 signer = caInfo.getKey();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		X509Certificate cert = X509CertificateCreator.createClientCertificateByProfile(profile, pkcs10Ip.getPublicKey(),
				PKIUtils.generateSerialNumberFromTimeStampAndRandom(), signerObject.getSignerPrivateKey(),
				signerObject.getSignerCertificate(), sigAlgSHA256, subjectDN);

		assertNotNull("Certificate must not be null.", cert);
		byte[] encodedCert = cert.getEncoded();
		assertNotNull("Encoded certificate must not be null.", encodedCert);
		CertificateTestUtils.assertCorrectValidityEncoding("Certificate validity must be correctly encoded.",
				encodedCert);
	}

	@Test
	public void testCreateClientCertificateByProfile_subjectDnEqualsIssuerDN()
			throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
			CodingException, RFC2253NameParserException, PKCSException, UnknownHostException {
		CertificateProfileCSR profile = CertificateProfileCSR.AUTHENTICATION;

		PKCS12 signer = caInfo.getKey();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		Name subjectDnEqualsIssuerDN = new Name(
				signerObject.getSignerCertificate().getSubjectX500Principal().getEncoded());

		try {
			X509CertificateCreator.createClientCertificateByProfile(profile, pkcs10Ip.getPublicKey(),
					PKIUtils.generateSerialNumberFromTimeStampAndRandom(), signerObject.getSignerPrivateKey(),
					signerObject.getSignerCertificate(), sigAlgSHA256, subjectDnEqualsIssuerDN);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERT_CREATION_FAILED, e.getErrorCode());
			assertEquals(
					"Failed to create certificate, subject DN [" + subjectDnEqualsIssuerDN.getRFC2253String()
							+ "] and issuer DN [" + subjectDnEqualsIssuerDN.getRFC2253String() + "] must not be equal!",
					e.getMessage());
		}
	}

	@Test
	public void testCreateCardScriptSignerCertificate_successfully()
			throws CodingException, PKCSException, NoSuchAlgorithmException, InvalidKeyException,
			X509ExtensionException, CertificateException, LogicLayerException, RFC2253NameParserException {
		String cn = "superadmin";
		String org = "KOBIL SYSTEMS";
		String country = "DE";
		Name subjectDN = PKIUtils.createNameObject(cn, org, country);

		PKCS12 signer = caInfo.getKey();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		X509Certificate cert = X509CertificateCreator.createCardScriptSignerCertificate(subjectDN,
				signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
				keyPair.getPublic(), sigAlgSHA256, signerObject.getSignerPrivateKey());

		assertNotNull("Certificate must not be null.", cert);
		byte[] encodedCert = cert.getEncoded();
		assertNotNull("Encoded certificate must not be null.", encodedCert);
		CertificateTestUtils.assertCorrectValidityEncoding("Certificate validity must be correctly encoded.",
				encodedCert);
	}

	@Test
	public void testCreateCardScriptSignerCertificate_subjectDnEqualsIssuerDN()
			throws PKCSException, CodingException, NoSuchAlgorithmException, InvalidKeyException,
			X509ExtensionException, CertificateException, RFC2253NameParserException {
		PKCS12 signer = caInfo.getKey();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, new String(caPass));

		Name subjectDnEqualsIssuerDN = new Name(
				signerObject.getSignerCertificate().getSubjectX500Principal().getEncoded());

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		try {
			X509CertificateCreator.createCardScriptSignerCertificate(subjectDnEqualsIssuerDN,
					signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
					keyPair.getPublic(), sigAlgSHA256, signerObject.getSignerPrivateKey());
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERT_CREATION_FAILED, e.getErrorCode());
			assertEquals(
					"Failed to create certificate, subject DN [" + subjectDnEqualsIssuerDN.getRFC2253String()
							+ "] and issuer DN [" + subjectDnEqualsIssuerDN.getRFC2253String() + "] must not be equal!",
					e.getMessage());
		}
	}

	private CertificateRequest readCertificateRequest(String path) throws Exception {
		File file = new File(path);
		assertTrue(file.exists());
		
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file);
			
			byte[] b = new byte[1000];
			ByteArrayOutputStream stream = new ByteArrayOutputStream();
			
			while (fis.available() > 0) {
				fis.read(b);
				stream.write(b);
			}

			return new CertificateRequest(stream.toByteArray());

		} finally {
			if (fis != null) {
				fis.close();
			}
		}
	}
}
