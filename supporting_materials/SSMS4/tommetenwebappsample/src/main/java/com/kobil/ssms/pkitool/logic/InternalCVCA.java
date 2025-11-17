package com.kobil.ssms.pkitool.logic;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.codec.asn1.cv.CVKeyContainerTypes;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;
import com.kobil.ssms.kernel.logic.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.logic.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.structures.AlgorithmID;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;

/**
 * 
 * @author Christian Valentin, Kobil Group
 * 
 * This class contains functions to create all certificates of
 * a CVCertificate chain except link certificates.
 *
 */
public class InternalCVCA {

	private final static Logger logger = LogManager.getLogger(InternalCVCA.class);
	
	static {
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);
	}
	
	/**
	 * Creates a CVCertificateDataObject containing all informations
	 * of the root CV certificate and its key pair.
	 * 
	 * @param PKCS12 signer, PKCS#12 KeyStore containing the key pair for the signature.
	 * @param String signerKeyPassphrase, pass phrase to open the PKCS#12 KeyStore
	 * @return CVCertificateDataObject
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws PKCSException
	 * @throws IllegalArgumentException
	 * @throws SignatureException
	 */
	public static KernelCvcertificate getRoot(PKCS12 signer, String signerKeyPassphrase)
			throws NoSuchAlgorithmException, InvalidKeyException, CertificateException,
			CodingException, PKCSException, IllegalArgumentException, SignatureException {
		
		String rootName = PKIUtils.generateSerialNumberFromTimeStampAndRandom().toString();
		PKCS12 sigKey = signer;
		sigKey.decrypt(signerKeyPassphrase.toCharArray());
		
		KeyPair signerKeyPair = new KeyPair(sigKey.getCertificateBags()[0].getCertificate().getPublicKey(), sigKey.getKeyBags()[0].getPrivateKey());
		return createCVCertificate(rootName, rootName, CVCertificateProfiles.CV_ROOT, signerKeyPair, signerKeyPair, signerKeyPassphrase);
	}

	/**
	 * Creates a CVCertificateDataObject containing all informations
	 * of the CA CV certificate and its key pair.
	 * The CA key pair is created in this function and put into the result object.
	 * 
	 * @param String keyPass, pass phrase for the key store containing the produced CA key pair
	 * @param CVCertificateDataObject, signer PKCS#12 KeyStore containing the key pair for the signature.
	 * @return CVCertificateDataObject
	 * @throws SignatureException 
	 * @throws NoSuchAlgorithmException 
	 * @throws InvalidKeyException 
	 * @throws CodingException
	 * @throws PKCSException
	 * @throws IllegalArgumentException
	 * @throws GeneralSecurityException
	 * @throws IOException 
	 */
	public static KernelCvcertificate getCA(String keyPass,
			KernelCvcertificate signer, String privateKeyPassPhrase) 
					throws GeneralSecurityException, 
					       IllegalArgumentException,
					       CodingException, 
					       IOException {

		KeyPair caKeyPair = Utils.createRSAKeyPair(2048);
		return createCVCertificate(signer.getChr(), PKIUtils
				.generateSerialNumberFromTimeStampAndRandom().toString(),
				CVCertificateProfiles.CV_CA,
				CVUtils.generateKeyPairFromCVCertificateDataObject(signer,
						privateKeyPassPhrase), caKeyPair, keyPass);
	}

	/**
	 * Creates a CVCertificateDataObject containing a ProfileSigner cv certificate.
	 * @param String keyPass, pass phrase for the key store containing the produced CA key pair
	 * @param CVCertificateDataObject, signer PKCS#12 KeyStore containing the key pair for the signature.
	 * @return CVCertificateDataObject
	 * @throws IOException 
	 * @throws InternalPKIException
	 */
	public static KernelCvcertificate getRecoveryKey(String keyPass,
			KernelCvcertificate signer, String privateKeyPassPhrase)
			throws CodingException, PKCSException, IllegalArgumentException, GeneralSecurityException, IOException {

		KeyPair caKeyPair = Utils.createRSAKeyPair(2048);
		return createCVCertificate(signer.getChr(), PKIUtils
				.generateSerialNumberFromTimeStampAndRandom().toString(),
				CVCertificateProfiles.CV_RECOVERY_KEY,
				CVUtils.generateKeyPairFromCVCertificateDataObject(signer,
						privateKeyPassPhrase), caKeyPair, keyPass);
	}

	public static KernelCvcertificate getProfileSigner(String keyPass, 
			KernelCvcertificate issuer, String profileSignerPass) 
			throws CodingException, PKCSException, IllegalArgumentException, SignatureException, GeneralSecurityException, IOException {
		
		KeyPair profileSignerKeyPair = Utils.createRSAKeyPair(2048);
		return createCVCertificate(issuer.getChr(), PKIUtils.generateSerialNumberFromTimeStampAndRandom().toString(), 
				CVCertificateProfiles.CV_PROFILE_SIGNER, CVUtils.generateKeyPairFromCVCertificateDataObject(issuer, keyPass), 
				profileSignerKeyPair, profileSignerPass);
	}		
	
	/**
	 * Creates a CVCertificateDataObject object with the given values of car, chr, profile and tbs key pair as public key.
	 * The key used for the signature is taken from @param signerKeyPair.
	 * 
	 * @param String carVal, value for the CAR attribute of the certificate
	 * @param String chrVal, value for the CHR attribute of the certificate
	 * @param CVCertificateProfiles profile, value for the CPI attribute of the certificate
	 * @param KeyPair signerKeyPair, contains the private key to sign the certificate
	 * @param KeyPair tbsKeyPair, contains the public key to be signed
	 * @param String tbsKeyPass, password to access the tbs key store
	 * @return CVCertificateDataObject
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws IllegalArgumentException
	 * @throws SignatureException
	 * @throws CodingException
	 */
	public static KernelCvcertificate createCVCertificate(String carVal, String chrVal, 
						CVCertificateProfiles profile, KeyPair signerKeyPair, KeyPair tbsKeyPair, 
						String tbsKeyPass) throws NoSuchAlgorithmException, InvalidKeyException, 
						IllegalArgumentException, SignatureException, CodingException{
		
		logger.info("creating profile signer " + chrVal + " signed by "
				+ carVal);
		
		KernelCvcertificate result = new KernelCvcertificate();
		CVCertificate cvCert = new CVCertificate();
		
		CertificateBody body = new CertificateBody();
		body.setCertificateProfileIdentifier(new CertificateProfileIdentifier((byte) profile.getValue()));
		body.setCertificateAuthorityReference(new CertificateAuthorityReference(carVal));
		body.setPublicKey(new CVRSAPublicKey(tbsKeyPair.getPublic()));
		body.setCHR(new CertificateHolderReference(chrVal));

		CVSignature sig = new CVSignature();
		
		sig.setSignatureValue(signCVCertificateBody(body, signerKeyPair.getPrivate()));
		
		cvCert.setCertificateBody(body);
		cvCert.setSignature(sig);
		
		result.setCar(carVal);
		result.setChr(chrVal);
		result.setCert(cvCert.getEncoded());
		
		EncryptedPrivateKeyInfo epki = new EncryptedPrivateKeyInfo(tbsKeyPair.getPrivate());
		epki.encrypt(tbsKeyPass.toCharArray(), (AlgorithmID)AlgorithmID.pbeWithSHAAnd3_KeyTripleDES_CBC.clone(), null);
		
		result.setPrivateKey(epki.getEncoded());
		result.setProfile((short)profile.getValue());
		result.setCed(new Date()); // TODO: verify if this date has to be set or not - check with the spec
		result.setPrivateKeyType(CVKeyContainerTypes.PKCS8_ENCRYPTED.name());
		return result;
	}
	
	/**
	 * Creates a CVCertificate with the given values of car, chr, profile and tbs public key.
	 * The key used for the signature is taken from @param signerKey.
	 * 
	 * @param carVal
	 * @param chrVal
	 * @param profile
	 * @param signerKey
	 * @param tbsKey
	 * @return CVCertificate
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws IllegalArgumentException
	 * @throws SignatureException
	 * @throws CodingException
	 */
	public static CVCertificate createCVCertificate(String carVal, String chrVal, 
						CVCertificateProfiles profile, PrivateKey signerKey, PublicKey tbsKey) throws NoSuchAlgorithmException, InvalidKeyException, 
						IllegalArgumentException, SignatureException, CodingException{
	
		CVCertificate cvCert = new CVCertificate();
		
		CertificateBody body = new CertificateBody();
		body.setCertificateProfileIdentifier(new CertificateProfileIdentifier((byte) profile.getValue()));
		body.setCertificateAuthorityReference(new CertificateAuthorityReference(carVal));
		body.setPublicKey(new CVRSAPublicKey(tbsKey));
		body.setCHR(new CertificateHolderReference(chrVal));
		
		CVSignature sig = new CVSignature();
		
		sig.setSignatureValue(signCVCertificateBody(body, signerKey));
		
		cvCert.setCertificateBody(body);
		cvCert.setSignature(sig);

		return cvCert;
	}
	
	/**
	 * Signs the certificate body (tbs) with the private key given in @param  signerKey
	 * @param CertificateBody body, contains the tbs data
	 * @param PrivateKey signerKey, key to sign the data
	 * @return byte[] the signed tbs data
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws SignatureException
	 */
	private static byte[] signCVCertificateBody(CertificateBody body, PrivateKey signerKey) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException{
		
		Signature sigEng = Signature.getInstance("Sha256WithRSA");
		sigEng.initSign(signerKey);
		sigEng.update(body.getEncoded());
		return sigEng.sign();
	}
}
