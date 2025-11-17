package com.kobil.ssms.kernel.logic.logic.codec;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;

import iaik.security.rsa.RSAPublicKey;

/**
 * This class contains various helper functions needed in the package.
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 */
// We might want to move these methods to PKIUtils?
public class Utils {
	
	/**
	 * Creates an RSA key pair with the bit length @param bitlength. 
	 * @param bitLength - has to be greater/equal than 512 
	 * @return KeyPair
	 * @throws NoSuchAlgorithmException
	 */
	public static KeyPair createRSAKeyPair(int bitLength)
			throws NoSuchAlgorithmException {

		if(bitLength < 512) {
			throw new IllegalArgumentException("Bitlength to small, must be >= 512");
		}
		KeyPairGenerator kpg;
		kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(bitLength);
		return kpg.generateKeyPair();
	}
	
	/**
	 * 
	 * @param cvCert
	 * @return public key
	 * @throws InvalidKeySpecException
	 * @throws NoSuchAlgorithmException
	 */
	public static PublicKey createJCAPublicKeyFromCVCertificate(CVCertificate cvCert) throws GeneralSecurityException {
		
		if(cvCert == null) {
			throw new IllegalArgumentException("Parameter cvCert must not be null");
		}
		return createJCAPublicKeyFromCVRSAPublicKey(cvCert.getCertificateBody().getPublicKey());
	}
	
	/**
	 * 
	 * @param cvPublicKey
	 * @return public key
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeySpecException
	 */
	public static PublicKey createJCAPublicKeyFromCVRSAPublicKey(CVRSAPublicKey cvPublicKey) throws GeneralSecurityException {
		
		if(cvPublicKey == null) {
			throw new IllegalArgumentException("Parameter cvPublicKey must not be null");
		}
		RSAPublicKeySpec keySpec = new RSAPublicKeySpec(cvPublicKey.getModulus(), cvPublicKey.getPublicExponent());
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPublicKey)keyFactory.generatePublic(keySpec);
	}

	/**
	 * 
	 * @param derEncodedRSAPublicKey
	 * @return public key
	 * @throws InvalidKeySpecException
	 * @throws NoSuchAlgorithmException
	 */
	public static PublicKey generateRSAPublicKeyFromDEREncoding(
			byte[] derEncodedRSAPublicKey) throws GeneralSecurityException {

		if(derEncodedRSAPublicKey == null || derEncodedRSAPublicKey.length < 1) {
			throw new IllegalArgumentException("Parameter derEncodedRSAPublicKey must not be null/empty.");
		}
		
		X509EncodedKeySpec keySpec = null;
		keySpec = new X509EncodedKeySpec(derEncodedRSAPublicKey);
		return KeyFactory.getInstance("RSA").generatePublic(keySpec);
	}
}