package com.kobil.ssms.codec;

import java.io.FileInputStream;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;
import com.kobil.ssms.kernel.logic.codec.Utils;

import iaik.asn1.ASN;
import iaik.security.provider.IAIK;
import iaik.x509.X509Certificate;
import junit.framework.TestCase;

/**
 * Class tests different functions from the Utils class.
 * @author Christian Valentin, FlexSecure GmbH
 *
 */
public class UtilsTest extends TestCase {

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}

	public void setUp() {
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
	}

	public void testCreateRSAKeyPair() throws NoSuchAlgorithmException, InvalidKeySpecException {

		try {
			Utils.createRSAKeyPair(-1);
			fail("Illegal argument exception expected.");
		} catch(IllegalArgumentException e) {
			//expected case
		}

		KeyPair kp = Utils.createRSAKeyPair(1024);
		assertNotNull(kp);
		assertEquals("RSA", kp.getPublic().getAlgorithm());
		assertEquals("RSA", kp.getPrivate().getAlgorithm());

		KeyFactory fact = KeyFactory.getInstance("RSA");
		RSAPublicKeySpec pub = fact.getKeySpec(kp.getPublic(),
				RSAPublicKeySpec.class);
		assertEquals(1024, pub.getModulus().bitLength());

		kp = Utils.createRSAKeyPair(2048);
		assertNotNull(kp);
		assertEquals("RSA", kp.getPublic().getAlgorithm());
		assertEquals("RSA", kp.getPrivate().getAlgorithm());

		fact = KeyFactory.getInstance("RSA");
		pub = fact.getKeySpec(kp.getPublic(),
				RSAPublicKeySpec.class);
		assertEquals(2048, pub.getModulus().bitLength());
	}

	public void testCreateJCAPublicKeyFromCVCertificate() throws Exception {

		ASN.register(CVCertificate.private_type, CVCertificate.class);

		try {
			Utils.createJCAPublicKeyFromCVCertificate(null);
			fail("Illegal argument exception expected.");
		} catch(IllegalArgumentException e) {
			//expected case
		}

		CVCertificate cvCert = new CVCertificate(new FileInputStream("testdata/reference_signerdata/cvcertificate_RSA_2048.crt"));

		PublicKey pubKey = Utils.createJCAPublicKeyFromCVCertificate(cvCert);

		KeyFactory fact = KeyFactory.getInstance("RSA");
		RSAPublicKeySpec pub = fact.getKeySpec(pubKey,
				RSAPublicKeySpec.class);
		assertEquals(new BigInteger("a60dd119714aeec6255df8d5c8ee43220e4f0732cc5615bc85850653e010baf962649d1f57003293af797d66f11be0256e9e8cfe1c27335cf3c1b6723bfa78523f64cc2feccba6b6a970ced2986e6d900e1cf0560e0ac193316c5ce86f29ebee37a01c516c4ec3bb69cb45ebaee05948ba79e40cef09dbfa547b87a16f265b278e0fd911f9da6580fcc91a206cd460d1cc1402d4f6ee37613bec717e632e7451e50ced8ff537f75d80b45dcea8c1a085011aa18f9492f2d8dd02f3c038b0fc9b80ac1e7402c4224ba2ce5039c64c051962012adf76807939b8afb97e071a949e025293a437c2c31fca6058976e7d5731e37d5b49ad7cc2e9516b573eba602e23", 16), pub.getModulus());

	}
	
	public void testCreateJCAPublicKeyFromCVRSAPublicKey() throws Exception {
		
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		
		try {
			Utils.createJCAPublicKeyFromCVRSAPublicKey(null);
			fail("Illegal argument exception expected.");
		} catch(IllegalArgumentException e) {
			//expected case
		}
		
		CVCertificate cvCert = new CVCertificate(new FileInputStream("testdata/reference_signerdata/cvcertificate_RSA_2048.crt"));

		PublicKey pubKey = Utils.createJCAPublicKeyFromCVRSAPublicKey(cvCert.getCertificateBody().getPublicKey());

		KeyFactory fact = KeyFactory.getInstance("RSA");
		RSAPublicKeySpec pub = fact.getKeySpec(pubKey,
				RSAPublicKeySpec.class);
		assertEquals(new BigInteger("a60dd119714aeec6255df8d5c8ee43220e4f0732cc5615bc85850653e010baf962649d1f57003293af797d66f11be0256e9e8cfe1c27335cf3c1b6723bfa78523f64cc2feccba6b6a970ced2986e6d900e1cf0560e0ac193316c5ce86f29ebee37a01c516c4ec3bb69cb45ebaee05948ba79e40cef09dbfa547b87a16f265b278e0fd911f9da6580fcc91a206cd460d1cc1402d4f6ee37613bec717e632e7451e50ced8ff537f75d80b45dcea8c1a085011aa18f9492f2d8dd02f3c038b0fc9b80ac1e7402c4224ba2ce5039c64c051962012adf76807939b8afb97e071a949e025293a437c2c31fca6058976e7d5731e37d5b49ad7cc2e9516b573eba602e23", 16), pub.getModulus());
	}
	
	public void testGenerateRSAPublicKeyFromDEREncoding() throws Exception {
		
		//test invalid argument
		try {
			Utils.generateRSAPublicKeyFromDEREncoding(null);
			fail("Illegal argument exception expected.");
		} catch(IllegalArgumentException e) {
			//expected case
		}
		
		//test invalid argument
		try {
			Utils.generateRSAPublicKeyFromDEREncoding(new byte[0]);
			fail("Illegal argument exception expected.");
		} catch(IllegalArgumentException e) {
			//expected case
		}
		
		//test valid
		PublicKey pubKey = new X509Certificate(new FileInputStream("testdata/x509CertificateLogicCertificates/ssms-superadmin.crt")).getPublicKey();
		
		assertEquals(pubKey, Utils.generateRSAPublicKeyFromDEREncoding(pubKey.getEncoded()));	
	}
	
	public void testCreateCVCertificateDataObject() {
		
	}
}
