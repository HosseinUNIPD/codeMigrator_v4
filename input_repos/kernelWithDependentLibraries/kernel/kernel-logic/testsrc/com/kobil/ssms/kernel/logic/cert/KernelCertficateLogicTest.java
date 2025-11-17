package com.kobil.ssms.kernel.logic.cert;

import static com.kobil.ssms.kernel.logic.util.CertificateTestUtils.assertCorrectValidityEncoding;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.internalpki.x509.SignerKeyPairInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.FileUtils;

import iaik.pkcs.pkcs12.PKCS12;

public class KernelCertficateLogicTest {

	private static byte[] caPass;

	private static byte[] testData1_DER;
	private static byte[] testData1_PEM;
	private static byte[] testData1_B64;
	private static byte[] iPv4_CN_DER;
	private static byte[] requestInvalidSignature_PEM;
	private static byte[] requestInvalidNoSubjectCN_DER;
	private static byte[] requestInvalidNoPKCS10;
	
	private static KeySubjectInfo caInfo;
	private static PKCS12 testSsmsCA;

	private KernelCertificateLogic kernelCertificateLogic;
	private KernelErrorCodes expectedCode;
	private static String expectedMessage;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		UnitTestUtils.ensureIaikIsInstalled();
		
		caPass = "123456".getBytes();

		testData1_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.der"));
		testData1_PEM = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.pem"));
		testData1_B64 = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.b64"));
		iPv4_CN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/iPv4_CN.der"));
		requestInvalidSignature_PEM = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/invalidSignature.pem"));
		requestInvalidNoSubjectCN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/noSubjectCN.der"));
		requestInvalidNoPKCS10 = "This is an invalid request".getBytes(StandardCharsets.UTF_8);

		testSsmsCA = new PKCS12(new FileInputStream(new File("./testdata/pkcs12/test-ssms-ca.p12")));
		
		expectedMessage = "testMessage_kernelCertificateLogic";

		// import ca signer with pass phrase "123456"
		caInfo = new KeySubjectInfo();
		caInfo.setKey(testSsmsCA);
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(testSsmsCA, new String(caPass));
		caInfo.setSubjectDN(signerObject.getSignerCertificate().getSubjectDN().getName());

	}

	@Before
	public void setUp() throws Exception {
		kernelCertificateLogic = new KernelCertificateLogic();
		kernelCertificateLogic.x509CertificateLogic = mock(X509CertificateLogic.class);
		when(kernelCertificateLogic.x509CertificateLogic.retrieveKeyAndSubjectDN(any(CertificateProfiles.class)))
				.thenReturn(caInfo);

	}

	@Test
	public void testCreateServerSSLCertificate_wrongUsage() throws Exception {
		try {
			kernelCertificateLogic.createServerSSLCertificate(null, caPass);
			fail("IllegalArgumentException expected: request null");
		} catch (IllegalArgumentException e) {
			assertEquals("The certificate request must not be null nor empty", e.getMessage());
		}

		try {
			kernelCertificateLogic.createServerSSLCertificate(new byte[0], caPass);
			fail("IllegalArgumentException expected: request empty");
		} catch (IllegalArgumentException e) {
			assertEquals("The certificate request must not be null nor empty", e.getMessage());
		}

		try {
			kernelCertificateLogic.createServerSSLCertificate(testData1_DER, null);
			fail("IllegalArgumentException expected: caPassword null");
		} catch (IllegalArgumentException e) {
			assertEquals("The CA password must not be null nor empty", e.getMessage());
		}

		try {
			kernelCertificateLogic.createServerSSLCertificate(testData1_DER, new byte[]{});
			fail("IllegalArgumentException expected: caPassword empty");
		} catch (IllegalArgumentException e) {
			assertEquals("The CA password must not be null nor empty", e.getMessage());
		}
	}

	@Test
	public void testCreateServerSSLCertificate_invalidRequest() throws Exception {

		try {
			kernelCertificateLogic.createServerSSLCertificate(requestInvalidNoPKCS10, caPass);
			fail("LogicLayerException expected: request invalid");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID, e.getErrorCode());
		}

		try {
			kernelCertificateLogic.createServerSSLCertificate(requestInvalidSignature_PEM, caPass);
			fail("LogicLayerException expected: request invalid signature");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE, e.getErrorCode());
		}
		
		try {
			kernelCertificateLogic.createServerSSLCertificate(requestInvalidNoSubjectCN_DER, caPass);
			fail("LogicLayerException expected: request invalid subject CN");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.INVALID_SUBJECT_CN, e.getErrorCode());
		}
	}

	@Test
	public void testCreateServerSSLCertificate_retrieveSSMSCAKeyFails() throws Exception {

		expectedCode = KernelErrorCodes.CERT_CREATION_FAILED;

		kernelCertificateLogic.x509CertificateLogic = mock(X509CertificateLogic.class);
		when(kernelCertificateLogic.x509CertificateLogic.retrieveKeyAndSubjectDN(any(CertificateProfiles.class)))
				.thenThrow(new LogicLayerInternalErrorException(expectedMessage));

		try {
			kernelCertificateLogic.createServerSSLCertificate(testData1_DER, caPass);
			fail("LogicLayerException expected: ssms ca key cannot be retrieved");
		} catch (LogicLayerException e) {
			assertEquals(expectedCode.name(), expectedCode, e.getErrorCode());
		}
	}

	@Test
	public void testCreateSvmCertificate_invalidPinCA() throws Exception {

		expectedCode = KernelErrorCodes.INVALID_PIN_FOR_CA;

		try {
			kernelCertificateLogic.createServerSSLCertificate(testData1_DER, "xyz".getBytes());
			fail("LogicLayerException expected: invalid ca pass");
		} catch (LogicLayerException e) {
			assertEquals(expectedCode.name(), expectedCode, e.getErrorCode());
		}
	}
	
	@Test
	public void testCreateSvmCertificate_positive() throws Exception {
		
		X509Certificate x509Certificate =  kernelCertificateLogic.createServerSSLCertificate(testData1_DER, caPass);
		assertNotNull(x509Certificate);
		byte[] encodedCert = x509Certificate.getEncoded();
		assertNotNull(encodedCert);
		assertCorrectValidityEncoding("Certificate validity must be correctly encoded for request "+testData1_DER, encodedCert);
		
		x509Certificate =  kernelCertificateLogic.createServerSSLCertificate(testData1_PEM, caPass);
		assertNotNull(x509Certificate);
		encodedCert = x509Certificate.getEncoded();
		assertNotNull(encodedCert);
		assertCorrectValidityEncoding("Certificate validity must be correctly encoded for request "+testData1_PEM, encodedCert);
		
		x509Certificate =  kernelCertificateLogic.createServerSSLCertificate(testData1_B64, caPass);
		assertNotNull(x509Certificate);
		encodedCert = x509Certificate.getEncoded();
		assertNotNull(encodedCert);
		assertCorrectValidityEncoding("Certificate validity must be correctly encoded for request "+testData1_B64, encodedCert);
		
		x509Certificate =  kernelCertificateLogic.createServerSSLCertificate(iPv4_CN_DER, caPass);
		assertNotNull(x509Certificate);
		encodedCert = x509Certificate.getEncoded();
		assertNotNull(encodedCert);

		assertCorrectValidityEncoding("Certificate validity must be correctly encoded for request "+iPv4_CN_DER, encodedCert);
	}
}
