package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.INTEGER;
import iaik.security.provider.IAIK;
import iaik.security.rsa.RSAPublicKey;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;

import junit.framework.TestCase;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 */
public class CVCertificateTest extends TestCase {

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}
	
	private static final File cvcReferenceFile = new File("testdata/cvcertificates/cvcertificate/cvcertificate_RSA_2048.crt");
	
	private static final String car = "200909211719281259532416";
	
	private static final String chr = "200909211719281251322623";
	
	private static final byte cpi = 1;
	
	public void setUp(){
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
	}
	
	/**
	 * 
	 * creates a set of data containing root cv certificate, ca cv certificate and one ee cv cert.
	 * @throws NoSuchAlgorithmException
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws CodingException
	 */
	public void testTestDataCreation() throws NoSuchAlgorithmException, FileNotFoundException, IOException, CodingException {
		ASN.register(CVSignature.private_type, CVSignature.class);
		CertificateBody body = new CertificateBody();

		INTEGER version = new INTEGER(0);
		
		CertificateProfileIdentifier cpi = new CertificateProfileIdentifier();
		cpi.setValue(CVCertificateTest.cpi);
		
		CertificateAuthorityReference car = new CertificateAuthorityReference();
		car.setValue(CVCertificateTest.car);

		CertificateHolderReference chr = new CertificateHolderReference();
		chr.setValue(CVCertificateTest.chr);

		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);
		KeyPair kp = kpg.generateKeyPair();

		RSAPublicKey pub = (RSAPublicKey) kp.getPublic();

		BigInteger mod = pub.getModulus();
		BigInteger pubExp = pub.getPublicExponent();

		CVRSAPublicKey cvPub = new CVRSAPublicKey();
		cvPub.setModulus(mod);
		cvPub.setPublicExponent(pubExp);

		ASN1Object[] bodyObjects = { version, cpi, car, cvPub, chr };

		body.setValue(bodyObjects);
		
		CVCertificate cvc = new CVCertificate();

		CVSignature signature = (CVSignature) DerCoder
				.decode(new FileInputStream(
						"testdata/cvcertificates/cvsignature/cvSig_RSA_2048.der"));

		cvc.setCertificateBody(body);
		cvc.setSignature(signature);
	}

	/**
	 * Tests the creation of the CVCertificate by setters and the encoding afterwards.
	 */
	public void testEncoding() throws FileNotFoundException, IOException,
			CodingException {

		CVCertificate cvc = new CVCertificate();

		CertificateBody body = (CertificateBody) DerCoder
				.decode(new FileInputStream("testdata/cvcertificates/certificatebody/cvbody.der"));

		CVSignature signature = (CVSignature) DerCoder
				.decode(new FileInputStream(
						"testdata/cvcertificates/cvsignature/cvSig_RSA_2048.der"));

		cvc.setCertificateBody(body);
		cvc.setSignature(signature);

		DerCoder.encodeTo(cvc, new ByteArrayOutputStream());
	}
	
	/**
	 * tests the creation of a CVCertificate by decoding
	 * reference data and checks the reference contents afterwards.
	 * @throws IOException
	 * @throws CodingException
	 */
	public void testStreamBasedGeneration() throws IOException, CodingException{
		ASN.register(CVCertificate.private_type, CVCertificate.class);

		FileInputStream fis = new FileInputStream(cvcReferenceFile);
		CVCertificate cvc = new CVCertificate(fis);
		
		assertEquals(car, cvc.getCARValue());
		assertEquals(chr, cvc.getCHRValue());
		assertEquals(cpi, cvc.getCPIValue());
	}
	
	public void testDecoding() throws FileNotFoundException, IOException,
			CodingException {
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		File file = new File(
				"testdata/cvcertificates/cvcertificate/test-ssms-ca.cvcrt");
		CVCertificate cvCertificate = new CVCertificate(new FileInputStream(
				file));
		assertNotNull(cvCertificate);
	}
}
