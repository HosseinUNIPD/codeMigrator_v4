package com.kobil.ssms.kernel.logic.logic.internalpki.x509;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;

import com.kobil.ssms.kernel.logic.logic.util.PassphraseInputProcessor;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;

import iaik.asn1.DerCoder;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.AlgorithmID;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs12.CertificateBag;
import iaik.pkcs.pkcs12.KeyBag;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;
import iaik.x509.V3Extension;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionInitException;
import iaik.x509.extensions.SubjectKeyIdentifier;

/**
 * Class contains functions to create various key store objects.
 * @author Christian Valentin, FlexSecure GmbH
 * @author Roman Trenda
 *
 */
public class KeyStoreCreator {
	
	private KeyStoreCreator() {
		// prevent wrong instantiation
	}

	/**
	 * Creates a PKCS#12 key store
	 * @param privateKey private key that will be saved in the p12 key store
	 * @param certificate certificate with the corresponding public key, will be saved in the p12 key store. 
	 * @param password transport pass phrase to protect the key store data.
	 * @return PKCS12
	 * @throws PKCSException 
	 */
	public static PKCS12 createPKCS12(PrivateKey privateKey, X509Certificate certificate, String password) throws PKCSException {
		
		 // since SubjectKeyIdentifier is included use it as keyId
		byte[] keyId;
		try {
			V3Extension ext = certificate.getExtension(SubjectKeyIdentifier.oid);
			if (ext == null) {
				throw new PKCSException("Unable to retrieve SubjectKeyIdentifier extension");
			}

			keyId = ((SubjectKeyIdentifier) ext).get();
		} catch (X509ExtensionInitException e) {
			throw new PKCSException("Error creating keyID for PFX structure "+e.getMessage());
		}

		// create key bag
		String friendlyName = ((Name)certificate.getSubjectDN()).getRDN(ObjectID.commonName);
		KeyBag[] keyBag = {new KeyBag(privateKey, friendlyName, keyId)};
		CertificateBag[] certBag = {new CertificateBag(certificate, friendlyName, keyId)};
		PKCS12 result = new PKCS12(keyBag, certBag, false);
		
		char[] pwdChars = PassphraseInputProcessor.binaryToUTF8EncodedPassPhrase(password.getBytes());

		result.encrypt(pwdChars);		
		
		//this additional encoding/decoding has to be done
		//else a decrypt on the result object fails, what is a strange behaviour for a p12

		InputStream is = null;
		try {
			is = new ByteArrayInputStream(DerCoder.encode(result.toASN1Object()));
			return new PKCS12(is);
		} catch(IOException e){
			throw new PKCSException("Error encoding/decoding the PKCS12 object " + e.getMessage());
		} finally {
			StreamUtils.close(is);
		}
	}
	
	/**
	 * Changes the PKCS12 password by creating a new PKCS12.
	 * 
	 * @param p12			 	the PKCS12
	 * @param oldPassword 		the old password 
	 * @param newPassword 		the new password
	 * 
	 * @return PKCS12
	 * 
	 * @throws PKCSException 
	 */
	public static PKCS12 changePKCS12Password(final PKCS12 p12, final String oldPassword, final String newPassword) throws PKCSException{

		char[] pwdChars = PassphraseInputProcessor.binaryToUTF8EncodedPassPhrase(oldPassword.getBytes());

		p12.decrypt(pwdChars);

        CertificateBag[] certBags = p12.getCertificateBags();
        if (certBags.length != 1) {
            throw new IllegalArgumentException(
                    "the p12 contained an invalid number of certificates: " + certBags.length);
        }

        X509Certificate x509Cert = certBags[0].getCertificate();

        KeyBag[] keyBags = p12.getKeyBags();
        if (keyBags.length != 1) {
            throw new IllegalArgumentException(
                    "the p12 contained an invalid number of key: " + keyBags.length);
        }

        PrivateKey privateKey = keyBags[0].getPrivateKey();
        
        try {
			return createPKCS12(privateKey, x509Cert, newPassword);
		} catch (PKCSException e) {
			throw new PKCSException("Exception while creating the new PKCS12:" + e.getMessage());
		}
	}
	
	/**
	 * Changes the PKCS12 password by creating a new PKCS12.
	 * 
	 * @param p12Bytes 			the PKCS12 as byte array
	 * @param oldPassword 		the old password 
	 * @param newPassword 		the new password
	 * 
	 * @return PKCS12
	 * 
	 * @throws PKCSException 
	 */
	public static PKCS12 changePKCS12Password(final byte[] p12Bytes, final String oldPassword, final String newPassword) throws PKCSException{
    	if (p12Bytes == null) {
    		throw new RuntimeException("p12 is null");	
    	}

    	InputStream is = new ByteArrayInputStream(p12Bytes);
        PKCS12 p12;
		try {
			p12 = new PKCS12(is);
		} catch (PKCSParsingException e) {
			throw new PKCSException("Could not parse ols PKCS12:" + e.toString());
		} catch (IOException e) {
			throw new PKCSException("Exception while reading the PKCS12:" + e.toString());
		}
		
		return changePKCS12Password(p12, oldPassword, newPassword);
	}

	/**
	 * Creates an encrypted PKCS#8 Private Key Info
	 * @param privateKey
	 * @param passPhrase
	 * @return EncryptedPrivateKeyInfo encrypted with @param passPhrase. 
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 */
	public static EncryptedPrivateKeyInfo generatePKCS8PassphraseEncrypted(PrivateKey privateKey, String passPhrase) throws NoSuchAlgorithmException, InvalidKeyException {
		
		EncryptedPrivateKeyInfo encPrivKeyInfo = new EncryptedPrivateKeyInfo(privateKey);
		encPrivKeyInfo.encrypt(passPhrase.toCharArray(), (AlgorithmID)AlgorithmID.pbeWithSHAAnd3_KeyTripleDES_CBC.clone(), null);
		
		//this additional encoding/decoding has to be done
		//else a decrypt on the result object fails, what is a strange behaviour for a p8
		return new EncryptedPrivateKeyInfo(DerCoder.encode(encPrivKeyInfo.toASN1Object()));
	}

}
