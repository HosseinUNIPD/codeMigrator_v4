package com.kobil.ssms.codec.asn1.cv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.security.provider.IAIK;
import iaik.security.rsa.RSAPublicKey;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.util.Arrays;

/**
 * 
 * @author Christian Valentin
 * 
 *         Class for testing the CVCertificateBody structure.
 * 
 */
public class CertificateBodyTest {

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}

	/**
	 * reference car value
	 */
	private String carVal;

	/**
	 * reference chr value
	 */
	private String chrVal;

	/**
	 * reference cpi value
	 */
	private byte cpiVal;

	/**
	 * reference cv body file
	 */
	private File cvBodyReferenceFile;

	/**
	 * reference cv public key file
	 */
	private File cvRSAPublicKeyReferenceFile;

	/**
	 * reference cv body file name
	 */
	private String cvBodyReferenceFilePath = "testdata/cvcertificates/certificatebody/cvbody.der";

	/**
	 * reference cv public key file name
	 */
	private String cvRSAPublicKeyReferenceFilePath = "testdata/cvcertificates/certificatebody/CVRSAPublicKey.der";

	/**
	 * loads the reference data files
	 */
	public void setUp() throws Exception {
		this.cvBodyReferenceFile = new File(this.cvBodyReferenceFilePath);

		this.cvRSAPublicKeyReferenceFile = new File(
				this.cvRSAPublicKeyReferenceFilePath);

		this.carVal = "Root45678901234567890123";

		this.cpiVal = 0x01;

		this.chrVal = "012345678901234567890123";

		/**
		 * only uncomment and execute if new reference data have to be produced
		 */
		// createReferenceDataCertificateBody();
	}

	/**
	 * ATTENTION: Do NOT delete this function even it is marked as unused. This
	 * function serves as a reference test data generator.
	 * 
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 */
	@SuppressWarnings("unused")
	private void createReferenceDataCertificateBody() throws IOException,
			NoSuchAlgorithmException {

		CertificateBody body = new CertificateBody();

		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);
		KeyPair kp = kpg.generateKeyPair();

		RSAPublicKey pub = (RSAPublicKey) kp.getPublic();

		BigInteger mod = pub.getModulus();
		BigInteger pubExp = pub.getPublicExponent();

		CVRSAPublicKey cvPub = new CVRSAPublicKey();
		cvPub.setModulus(mod);
		cvPub.setPublicExponent(pubExp);

		byte[] encodecCvPub = cvPub.getEncoded();
		assertNotNull(encodecCvPub);

		body.setCertificateVersion(0);

		body.setCertificateProfileIdentifier(this.cpiVal);

		body.setCertificateAuthorityReference(this.carVal);

		body.setPublicKey(cvPub);

		body.setCHR(this.chrVal);

		byte[] encoded = body.getEncoded();
		assertNotNull(encoded);
	}

	/**
	 * decodes the cv body from a file (tests decoding) encodes the cv body
	 * after the decoding and tests against the reference values.
	 * 
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws CodingException
	 * @throws ClassNotFoundException
	 */
	public void testEncodingAndDecoding() throws FileNotFoundException,
			IOException, CodingException, ClassNotFoundException {
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateProfileIdentifier.private_type,
				CertificateProfileIdentifier.class);
		ASN.register(CertificateAuthorityReference.private_type,
				CertificateAuthorityReference.class);
		ASN.register(CertificateHolderReference.private_type,
				CertificateHolderReference.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);

		CertificateBody cvBody = (CertificateBody) DerCoder
				.decode(new FileInputStream(this.cvBodyReferenceFile));

		byte[] bodyEnc = DerCoder.encode(cvBody);
		byte[] loadedBodyFromReference = new byte[bodyEnc.length];

		int encodedKeyLength = (int) this.cvRSAPublicKeyReferenceFile.length();
		byte[] encodedPublicKey = new byte[encodedKeyLength];

		FileInputStream fis = new FileInputStream(
				this.cvRSAPublicKeyReferenceFile);
		fis.read(encodedPublicKey);
		fis.close();

		fis = new FileInputStream(this.cvBodyReferenceFile);

		fis.read(loadedBodyFromReference);
		fis.close();

		assertTrue(Arrays.equals(bodyEnc, loadedBodyFromReference));
		assertTrue(Arrays.equals(encodedPublicKey, cvBody.getPublicKey()
				.getEncoded()));

		assertEquals(this.carVal, cvBody.getCertificateAuthorityReference()
				.getCARValue());
		assertEquals(this.chrVal, cvBody.getCertificateHolderReference()
				.getCHRValue());
		assertEquals(this.cpiVal, cvBody.getCertificateProfileIdentifier()
				.getCPIValue());
	}

	/**
	 * Tests the cv body constructor using a stream (file) based creation.
	 * 
	 * @throws IOException
	 * @throws CodingException
	 */
	public void testStreamBasedCreationAndEncoding() throws IOException,
			CodingException {
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		FileInputStream fis = new FileInputStream(cvBodyReferenceFile);
		CertificateBody cvBody = new CertificateBody(fis);
		fis.close();

		int encodedKeyLength = (int) this.cvRSAPublicKeyReferenceFile.length();
		byte[] encodedPublicKey = new byte[encodedKeyLength];

		fis = new FileInputStream(this.cvRSAPublicKeyReferenceFile);
		fis.read(encodedPublicKey);
		fis.close();

		assertTrue(Arrays.equals(encodedPublicKey, cvBody.getPublicKey()
				.getEncoded()));

		assertEquals(this.carVal, cvBody.getCertificateAuthorityReference()
				.getCARValue());
		assertEquals(this.chrVal, cvBody.getCertificateHolderReference()
				.getCHRValue());
		assertEquals(this.cpiVal, cvBody.getCertificateProfileIdentifier()
				.getCPIValue());
	}
}
