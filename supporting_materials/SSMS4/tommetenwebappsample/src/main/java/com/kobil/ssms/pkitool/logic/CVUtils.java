package com.kobil.ssms.pkitool.logic;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.MoveTo;
import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.profiles.SignedObjectTLV;
import com.kobil.ssms.kernel.logic.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.utils.ValidationUtils;

import iaik.asn1.CodingException;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;
import iaik.security.rsa.RSAPublicKey;
import iaik.x509.PublicKeyInfo;

/**
 * 
 * @author Christian Valentin, Kobil Group
 * 
 * this class contains helper functions.
 *
 */
public class CVUtils {
	
	private final static Logger logger = LogManager.getLogger(CVUtils.class);
	
	/**
	 * number of random characters in a CVCertificates CHR
	 */
	private static final int CHR_RANDOM_LENGTH = 7;
	
	/**
	 * if true, the random part is the last part of the CHR, if false, its the part of the CHR.
	 */
	private static final boolean CHR_RANDOM_IS_SUFFIX = true;

	/**
	 * Creates a java.security.PublicKey Object with the values
	 * of @param key.
	 * @param CVRSAPublicKey key
	 * @return PublicKey
	 * @throws InvalidKeyException
	 */
	public static PublicKey getX509PublicKeyFromCVPublicKey(CVRSAPublicKey key) throws InvalidKeyException {
		
		ValidationUtils.validateNotNull(key, "key must not be null");
		
		RSAPublicKey rsaPub = new RSAPublicKey(key.getModulus(), key.getPublicExponent());
		return PublicKeyInfo.getPublicKey(rsaPub.toASN1Object());
	}
	
	public static PrivateKey getDecryptedPrivateKey(KernelCvcertificate cvCertificate, String privateKeyPassPhrase) throws GeneralSecurityException {
		
		ValidationUtils.validateNotNull(cvCertificate, "cvCertificate must not be null");
		
        EncryptedPrivateKeyInfo key = new EncryptedPrivateKeyInfo(cvCertificate.getPrivateKey());
        key.decrypt(privateKeyPassPhrase);			        
		return key.getPrivateKeyInfo();
	}
	
	// FIXME: privateKeyPassphrase should be passed as char[]
	public static KeyPair generateKeyPairFromCVCertificateDataObject(KernelCvcertificate kernelCVCertificate, String privateKeyPassphrase) throws NoSuchAlgorithmException, GeneralSecurityException, IOException, CodingException{
		
		ValidationUtils.validateNotNull(kernelCVCertificate, "kernelCVCertificate must not be null");
		ValidationUtils.validateNonEmptyString(privateKeyPassphrase, "privateKeyPassphrase must not be null or empty");
		ValidationUtils.validateNotNull(kernelCVCertificate.getCert(), "the certificate contained in kernelCVCertificate must not be null");

		logger.info("extracting private key from CAR:" + kernelCVCertificate.getCar() + " CHR:"
				+ kernelCVCertificate.getChr());
		PrivateKey signerPrivateKey = getDecryptedPrivateKey(kernelCVCertificate, privateKeyPassphrase);
		CVCertificate cvCertificate = createCVCertificate(kernelCVCertificate.getCert());
		return new KeyPair(CVUtils.getX509PublicKeyFromCVPublicKey(cvCertificate.getCertificateBody().getPublicKey()),signerPrivateKey);
	}
	
	@MoveTo(comment = "move to KernelCvcertificate entity")
	private static CVCertificate createCVCertificate(byte[] certByteArray) throws IOException, CodingException {
		InputStream is = null;
		
		try {
			is = new ByteArrayInputStream(certByteArray);
			return new CVCertificate(is);
		} finally {
			StreamUtils.close(is);
		}
	}

	/**
	 * Creates a 256 bit AES key and encodes it in Base64.
	 * @return String, the Base64 encoded 256 bit AES key.
	 * @throws NoSuchAlgorithmException, usually if none of the active providers supports AES 256
	 */
	public static String createBase64Encoded256BitAESKey() throws NoSuchAlgorithmException{
		
		KeyGenerator kg = KeyGenerator.getInstance("AES");
		kg.init(256);
		SecretKey key = kg.generateKey();
		return Base64.encode(key.getEncoded());
	}
	
	/**
	 * Extracts the random number part of a CVCertificates CHR.
	 * 
	 * @param cert
	 * @return
	 * @throws WrongArgumentException
	 */
	public static String extractRandomPartFromCVCertificateCHR(CVCertificate cert) throws WrongArgumentException {
		
		ValidationUtils.validateNotNull(cert, "cert must not be null");
		String chr = cert.getCHRValue();
		
		if(chr.length() < CHR_RANDOM_LENGTH) {
			throw new WrongArgumentException("CHR is to small to extract the random part with a length of "+CHR_RANDOM_LENGTH);
		}
		
		if(CHR_RANDOM_IS_SUFFIX) {
			return chr.substring(chr.length() - CHR_RANDOM_LENGTH, chr.length());
		} else {
			return chr.substring(0, CHR_RANDOM_LENGTH);
		}
	}
	
	/**
	 * 
	 * @param certificateToVerify
	 * @param verificationKey
	 * @throws SignatureException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws NoSuchAlgorithmException
	 */
	public static void verifyCVCertificate(CVCertificate certificateToVerify, PublicKey verificationKey) throws SignatureException, CodingException, InvalidKeyException, NoSuchAlgorithmException {
		
		ValidationUtils.validateNotNull(certificateToVerify, "certificateToVerify must not be null");
		ValidationUtils.validateNotNull(verificationKey, "verificationKey must not be null");
		
		byte[] signature = certificateToVerify.getSignature().getSignatureValue();
		Signature verEng = Signature.getInstance(SignedObjectTLV.DEFAULT_SIG_ALG);
		verEng.initVerify(verificationKey);
		verEng.update(certificateToVerify.getTBSData());
		verEng.verify(signature);
	}
}
