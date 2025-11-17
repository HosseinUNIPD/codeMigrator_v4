package com.kobil.ssms.kernel.logic.logic.util;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.ExemptionMechanism;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class JCEUtils {

	private final static Logger logger = LogManager.getLogger(JCEUtils.class);

	private final static boolean unlimited;

	static {
		unlimited = checkCrypto();
	}

	/**
	 * partly copied from OWASP-ESAPI
	 * 
	 * @return
	 */
	public static boolean checkCrypto() {
		KeyGenerator keyGen;
		try {
			keyGen = KeyGenerator.getInstance("AES");
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
		try {
			keyGen.init(256); // Max sym key size is 128 unless unlimited
								// strength jurisdiction policy files installed.
			SecretKey skey = keyGen.generateKey();
			byte[] raw = skey.getEncoded();
			SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
			Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");

			// This usually will throw InvalidKeyException unless the
			// unlimited jurisdiction policy files are installed. However,
			// it can succeed even if it's not a provider chooses to use
			// an exemption mechanism such as key escrow, key recovery, or
			// key weakening for this cipher instead.
			cipher.init(Cipher.ENCRYPT_MODE, skeySpec);

			// Try the encryption on dummy string to make sure it works.
			// Not using padding so # bytes must be multiple of AES cipher
			// block size which is 16 bytes. Also, OK not to use UTF-8 here.
			byte[] encrypted = cipher.doFinal("1234567890123456".getBytes());
			assert encrypted != null : "Encryption of test string failed!";
			ExemptionMechanism em = cipher.getExemptionMechanism();
			if (em != null) {
				return false;
			}
			return true;
		} catch (InvalidKeyException e) {
			logger.debug(e.getMessage(), e);
		} catch (IllegalBlockSizeException e) {
			logger.debug(e.getMessage(), e);
		} catch (BadPaddingException e) {
			logger.debug(e.getMessage(), e);
		} catch (NoSuchAlgorithmException e) {
			logger.debug(e.getMessage(), e);
		} catch (NoSuchPaddingException e) {
			logger.debug(e.getMessage(), e);
		}
		return false;
	}

	public static boolean isUnlimitedPolicy() {
		return unlimited;
	}

}
