package com.kobil.ssms.codec.asn1.cv;

import static org.junit.Assert.assertTrue;
import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.security.provider.IAIK;
import iaik.security.rsa.RSAPublicKey;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

/**
 * Class tests the CVRSAPublicKey structure.
 * @author Christian Valentin
 *
 */
public class CVRSAPublicKeyTest {

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}
	
	/**
	 * reference data file
	 */
	private File referencePubKeyFile;
	
	/**
	 * DER encoded reference key taken from reference file
	 */
	private byte[] referencePubKeyEncoded;
	
	/**
	 * public exponent of the RSA public key extracted from the reference data
	 */
	private BigInteger publicExponent;
	
	/**
	 * public modulus of the RSA public key extracted from the reference data
	 */
	private BigInteger modulus;
	
	/**
	 * reference RSA public key exponent data file
	 */
	private File referencePublicExponentFile;
	
	/**
	 * reference RSA public key modulus data file
	 */
	private File referenceModulusFile;
	
	/**
	 * setup routine, loading all reference data and extracting all needed values (exponent, modulus)
	 * @throws Exception 
	 */
	@Before
	public void setUp() throws Exception{

		referencePubKeyFile = new File("testdata/cvcertificates/publickeys/rsa/2048bit/cv_rsa_2048_pubKey.der");
		int refFileLength =  (int)referencePubKeyFile.length();
		referencePubKeyEncoded = new byte[refFileLength];
		
		FileInputStream fis = new FileInputStream(referencePubKeyFile);
		fis.read(referencePubKeyEncoded);
		fis.close();
		
		referenceModulusFile = new File("testdata/cvcertificates/publickeys/rsa/2048bit/2048_modulus.bin");
		int modulusFileLength = (int)referenceModulusFile.length();
		byte[] b = new byte[modulusFileLength];
		
		fis = new FileInputStream(referenceModulusFile);
		fis.read(b);
		modulus = new BigInteger(1, b);
		fis.close();
		
		referencePublicExponentFile = new File("testdata/cvcertificates/publickeys/rsa/2048bit/2048_publicExponent.bin");
		int pubExpFileLength = (int)referencePublicExponentFile.length();
		b = new byte[pubExpFileLength];
		
		fis = new FileInputStream(referencePublicExponentFile);
		fis.read(b);
		publicExponent = new BigInteger(1, b);
		fis.close();
		
	}
	
	/**
	 * creating a new CVRSAPublicKey object with the reference data
	 * and testing the created object versus the reference values.
	 */
	@Test
	public void testSimpleCreation(){
		
		CVRSAPublicKey pubKey = new CVRSAPublicKey();
		
		pubKey.setModulus(modulus);
		pubKey.setPublicExponent(publicExponent);
		
		assertTrue(modulus.equals(pubKey.getModulus()));
		assertTrue(publicExponent.equals(pubKey.getPublicExponent()));
		
		assertTrue(Arrays.equals(referencePubKeyEncoded, pubKey.getEncoded()));
	}
	
	/**
	 * Tests the decoding of the DER encoded stream based reference data.
	 * After the decoding the encoding is tested versus the reference values.
	 * @throws CodingException 
	 * @throws IOException 
	 * 
	 */
	@Test
	public void testStreamBasedCreationAndEncoding() throws IOException, CodingException {
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		FileInputStream fis = new FileInputStream(referencePubKeyFile);
		
		CVRSAPublicKey pubKey = new CVRSAPublicKey(fis);
		assertTrue(modulus.equals(pubKey.getModulus()));
		assertTrue(publicExponent.equals(pubKey.getPublicExponent()));
		
		assertTrue(Arrays.equals(referencePubKeyEncoded, pubKey.getEncoded()));

	}
	
	/**
	 * ATTENTION: DO NOT delete this function even if marked as unused.
	 * the function is used for the creation of initial test data.
	 * @throws NoSuchAlgorithmException
	 * @throws IOException
	 */
	void createReferenceData() throws NoSuchAlgorithmException, IOException{

		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);
		KeyPair kp = kpg.generateKeyPair();

		RSAPublicKey pub = (RSAPublicKey)kp.getPublic();

		BigInteger mod = pub.getModulus();
		BigInteger pubExp = pub.getPublicExponent();
		
		// TODO: why ever? :)
		FileOutputStream fos = new FileOutputStream("cvc_rsa2048_publicExponent.bin");
		byte[] b = pubExp.toByteArray();
		
		if(b[0] == 0x00){
			fos.write(Arrays.copyOfRange(b, 1, b.length));
		} else {
			fos.write(b);
		}
		
		fos.flush();
		fos.close();
		
		fos = new FileOutputStream("cvc_rsa2048_modulus.bin");
		b = mod.toByteArray();
		
		if(b[0] == 0x00){
			fos.write(Arrays.copyOfRange(b, 1, b.length));
		} else {
			fos.write(b);
		}
		fos.flush();
		fos.close();
		
		CVRSAPublicKey cvPub = new CVRSAPublicKey();
		cvPub.setModulus(mod);
		cvPub.setPublicExponent(pubExp);
		
		fos = new FileOutputStream("cvc_rsa2048_pubKey.der");
		DerCoder.encodeTo(cvPub, fos);
		fos.flush();
		fos.close();
	}
}
