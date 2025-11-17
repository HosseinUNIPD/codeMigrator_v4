package com.kobil.ssms.codec.asn1.cv;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.security.provider.IAIK;
import iaik.security.rsa.RSAPrivateKey;
import iaik.security.rsa.RSAPublicKey;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

/**
 * 
 * @author Christian Valentin
 * 
 */
public class CVSignatureTest {

	/**
	 * reference value for cv signature as set in the reference test data
	 */
	private byte[] sigValue;

	/**
	 * String to be signed
	 */
	private String tbsData = "200909231102475153221824";

	/**
	 * reference test data file
	 */
	private File referenceSigFile;

	/**
	 * reference raw signature file
	 */
	private File referenceRawSignatureFile;

	/**
	 * contains the der encoded cv signature structure read from reference data
	 * file
	 */
	private byte[] derEncodedSig;

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}

	/**
	 * loads the reference files and initializes reference values extracted from
	 * reference data.
	 */
	@Before
	public void setUp() {

		FileInputStream fis = null;

		referenceSigFile = new File(
				"testdata/cvcertificates/cvsignature/cvSig_RSA_2048.der");

		referenceRawSignatureFile = new File(
				"testdata/cvcertificates/cvsignature/cvSig_raw_RSA_2048.der");

		try {
			fis = new FileInputStream(referenceSigFile);
		} catch (FileNotFoundException e) {
			fail(e.getMessage());
		}

		derEncodedSig = new byte[(int) referenceSigFile.length()];
		try {
			fis.read(derEncodedSig);
		} catch (IOException e) {
			fail(e.getMessage());
		}
		try {
			fis.close();
		} catch (IOException e) {
			fail(e.getMessage());
		}

		try {
			fis = new FileInputStream(referenceRawSignatureFile);
		} catch (FileNotFoundException e) {
			fail(e.getMessage());
		}

		sigValue = new byte[(int) referenceRawSignatureFile.length()];

		try {
			fis.read(sigValue);
			fis.close();
		} catch (IOException e) {
			fail(e.getMessage());
		}
	}

	/**
	 * creates a CVSignature object and sets the reference data via setters,
	 * tests the getters.
	 * 
	 * @throws CodingException
	 * @throws IllegalArgumentException
	 */
	@Test
	public void testSimpleEncoding() throws IllegalArgumentException,
			CodingException {

		CVSignature cvs = new CVSignature();
		cvs.setSignatureValue(sigValue);

		assertTrue(Arrays.equals(sigValue, cvs.getSignatureValue()));
		assertTrue(Arrays.equals(sigValue, (byte[]) cvs.getValue()));

		assertTrue(Arrays.equals(derEncodedSig, cvs.getEncoded()));
	}

	/**
	 * creates a CVSignature object and sets the reference data via the
	 * constructor, tests the getters.
	 * 
	 * @throws CodingException
	 * @throws IllegalArgumentException
	 */
	@Test
	public void testConstructorBasedEncoding() throws IllegalArgumentException,
			CodingException {

		CVSignature cvs = new CVSignature(sigValue);

		assertTrue(Arrays.equals(sigValue, cvs.getSignatureValue()));
		assertTrue(Arrays.equals(sigValue, (byte[]) cvs.getValue()));

		assertTrue(Arrays.equals(derEncodedSig, cvs.getEncoded()));
	}

	/**
	 * Tests the decoding of a DER encoded reference structure into a
	 * CVSignature object. After the decoding the encoding of the created
	 * CVSignature object is tested.
	 * 
	 * @throws CodingException
	 * @throws IOException
	 */
	@Test
	public void testStreamBasedCreationAndEncoding() throws IOException,
			CodingException {
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateProfileIdentifier.private_type,
				CertificateProfileIdentifier.class);
		ASN.register(CertificateHolderReference.private_type,
				CertificateHolderReference.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateAuthorityReference.private_type,
				CertificateAuthorityReference.class);

		FileInputStream fis = new FileInputStream(this.referenceSigFile);

		CVSignature cvs = new CVSignature(fis);

		assertTrue(Arrays.equals(sigValue, cvs.getSignatureValue()));
		assertTrue(Arrays.equals(sigValue, (byte[]) cvs.getValue()));

		assertTrue(Arrays.equals(derEncodedSig, cvs.getEncoded()));
	}

	/**
	 * just execute once if you have no reference data ATTENTION: FOR JZ !!! DO
	 * NOT DELETE IT EVEN ITS YELLOW !! TODO: MH: WHY NOT DELETE THIS FUNCTION?
	 * PLEASE GIVE ARGUMENTS.
	 * 
	 * @throws NoSuchAlgorithmException
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws InvalidKeyException
	 * @throws SignatureException
	 * @throws CodingException
	 * @throws IllegalArgumentException
	 */
	void createReferenceData() throws NoSuchAlgorithmException,
			FileNotFoundException, IOException, InvalidKeyException,
			SignatureException, IllegalArgumentException, CodingException {

		Signature sigEng = null;

		sigEng = Signature.getInstance("RSA");

		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);
		KeyPair kp = kpg.generateKeyPair();

		RSAPublicKey rsaPublicKey = (RSAPublicKey) kp.getPublic();
		rsaPublicKey.writeTo(new FileOutputStream(
				"testdata/cvcertificates/cvsignature/signer_pubkey.der"));

		RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) kp.getPrivate();
		rsaPrivateKey.writeTo(new FileOutputStream(
				"testdata/cvcertificates/cvsignature/signer_privkey.der"));

		sigEng.initSign(kp.getPrivate());
		sigEng.update(tbsData.getBytes());
		byte[] result = sigEng.sign();

		FileOutputStream fos = new FileOutputStream(
				"testdata/cvcertificates/cvsignature/cvSig_raw_RSA_2048.der");
		fos.write(result);

		CVSignature cvSignature = new CVSignature(result);
		fos = new FileOutputStream(
				"testdata/cvcertificates/cvsignature/cvSig_RSA_2048.der");
		fos.write(DerCoder.encode(cvSignature));
		fos.flush();
		fos.close();
	}
}
