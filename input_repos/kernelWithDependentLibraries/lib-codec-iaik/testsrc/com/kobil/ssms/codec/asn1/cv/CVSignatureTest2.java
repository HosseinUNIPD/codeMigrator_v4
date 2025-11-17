package com.kobil.ssms.codec.asn1.cv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.security.provider.IAIK;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Arrays;

import org.junit.Test;

/**
 * Class for testing the CVSignature object.
 * 
 * @author Christian Valentin
 * 
 */
public class CVSignatureTest2 {

	/**
	 * data to be signed
	 */
	private final static byte[] tbsData = { (byte) 0x00, (byte) 0x01,
			(byte) 0xff, (byte) 0x66 };

	/**
	 * full length of a DER encoded CVSignature TLV for RSA 2048 signature
	 */
	private final static int RSA_2048_SIGNATURE_FULL_LENGTH = 261;

	/**
	 * Length of the DER encoded CVSignature data for RSA 2048 signature
	 */
	private final static int RSA_2048_SIGNATURE_DATA_LENGTH = 256;

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}

	/**
	 * Tests the generation and encoding of a SHA256RSA signature and compares
	 * the resulting TLV object versus some requirements.
	 * 
	 * @throws NoSuchAlgorithmException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidKeyException
	 * @throws SignatureException
	 * @throws SignatureException
	 * @throws IOException
	 */
	@Test
	public void testSha256WithRSA2048SignatureEncoding()
			throws NoSuchAlgorithmException, InvalidKeyException,
			SignatureException {

		KeyPairGenerator kpg;
		kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);

		KeyPair kp = kpg.generateKeyPair();

		Signature sigEng = Signature.getInstance("Sha256WithRSA");

		sigEng.initSign(kp.getPrivate());

		sigEng.update(tbsData);

		byte[] signature = sigEng.sign();

		CVSignature cvSig = new CVSignature();
		cvSig.setValue(signature);

		byte[] encodedCVSig = DerCoder.encode(cvSig);

		assertNotNull(encodedCVSig);

		assertEquals(RSA_2048_SIGNATURE_FULL_LENGTH, encodedCVSig.length);

		assertNotNull(cvSig.getValue());

		assertEquals(RSA_2048_SIGNATURE_DATA_LENGTH,
				((byte[]) cvSig.getValue()).length);
	}

	/**
	 * Tests the generation by decoding of a SHA256RSA signature.
	 * 
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws SignatureException
	 * @throws IOException
	 */
	@Test
	public void testSha256WithRSASignatureDecoding()
			throws FileNotFoundException, IOException, CodingException {
		CVSignature cvSig = (CVSignature) DerCoder.decode(new FileInputStream(
				"testdata/cvcertificates/cvsignature/cvSig_RSA_2048.der"));

		FileInputStream fis = null;
		DataInputStream dis = null;
		try {
			fis = new FileInputStream(
					"testdata/cvcertificates/cvsignature/cvSig_RSA_2048.der");
			dis = new DataInputStream(fis);
			byte[] sigOrg = new byte[261];
			dis.readFully(sigOrg);
			assertTrue(Arrays.equals(sigOrg, DerCoder.encode(cvSig)));
		} finally {
			// StreamUtils.close(dis);
			// StreamUtils.close(fis);
		}
	}
}
