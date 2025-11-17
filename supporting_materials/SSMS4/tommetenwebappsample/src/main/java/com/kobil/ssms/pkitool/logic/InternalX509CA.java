package com.kobil.ssms.pkitool.logic;

import java.net.InetAddress;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.util.List;

import jakarta.validation.constraints.NotNull;

import com.kobil.ssms.kernel.logic.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.KeyStoreCreator;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.SignerKeyPairInfoObject;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.X509CertificateCreator;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;

import iaik.asn1.CodingException;
import iaik.asn1.structures.AlgorithmID;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.utils.RFC2253NameParserException;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;

/**
 * Class contains functions to create X509 certificates with all needed certificate profiles.
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 */
public class InternalX509CA {

	/**
	 * Creates a PKCS#12 Object containing the RSA private key 
	 * and the root certificate with the corresponding public key. 
	 * 
	 * @param cn common name of the subjectDN
	 * @param org organization of the subjectDN
	 * @param country country of the subjectDN
	 * @param keyPass  pass phrase to protect the
	 * @return PKCS#12
	 * @throws CodingException
	 * @throws CertificateException
	 * @throws NoSuchAlgorithmException
	 * @throws X509ExtensionException
	 * @throws InvalidKeyException
	 * @throws PKCSException
	 */
	public static PKCS12 getRoot(String cn, String org,
			String country, String keyPass) throws InvalidKeyException,
			X509ExtensionException, NoSuchAlgorithmException,
			CertificateException, CodingException, PKCSException {

		KeyPair keyPair = Utils.createRSAKeyPair(2048);
		X509Certificate rootCertificate = X509CertificateCreator
				.createRootCertificate(PKIUtils.createNameObject(cn, org, country),
						keyPair);

		return KeyStoreCreator.createPKCS12(keyPair.getPrivate(), rootCertificate, keyPass);
	}

	/**
	 * Creates a PKCS#12 Object containing the RSA private key 
	 * and the CA certificate with the corresponding public key.
	 * @param cn common name of the subjectDN
	 * @param org organization of the subjectDN
	 * @param country of the subjectDN
	 * @param keyPass pass phrase to protect the created certificate and private key
	 * @param signer P12 key store contains the signers private key and certificate
	 * @param signerKeyPassphrase  pass phrase to access the signers key and certificate (from the p12)
	 * @return PKCS12
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws PKCSException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static PKCS12 getCA(String cn, String org,
			String country, String keyPass, PKCS12 signer,
			String signerKeyPassphrase) throws NoSuchAlgorithmException,
			InvalidKeyException, X509ExtensionException, CertificateException,
			CodingException, PKCSException, RFC2253NameParserException, LogicLayerException {

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer,
				signerKeyPassphrase);

		X509Certificate caCertificate = X509CertificateCreator
				.createCACertificate(PKIUtils.createNameObject(cn, org, country),
						signerObject.getSignerCertificate(), PKIUtils
								.generateSerialNumberFromTimeStampAndRandom(),
						keyPair.getPublic(), PKIUtils.SHA1_WITH_RSA, signerObject
								.getSignerPrivateKey());
		
		return  KeyStoreCreator.createPKCS12(keyPair.getPrivate(), caCertificate, keyPass);
	}

	/**
	 * Creates a PKCS#12 Object containing the RSA private key 
	 * and the SSL server certificate with the corresponding public key. 
	 * The SSL certificate contains the server IP address as subject alternative name. 
	 * 
	 * @param cn common name of the subjectDN
	 * @param org organization of the subjectDN
	 * @param country country of the subjectDN
	 * @param dNSNames list of additional DNS names to be put to subject alternative name extension (must not be null, but can be empty)
	 * @param iPAddresses list of encoded IP address of the server (must not be null, but can be empty)
	 * @param keyPass pass phrase to protect the created certificate and private key
	 * @param signer P12 key store contains the signers private key and certificate
	 * @param signerKeyPassphrase, pass phrase to access the signers key and certificate (from the p12)
	 * @return PKCS12
	 * @throws NoSuchAlgorithmException
	 * @throws PKCSException
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static PKCS12 getServerSSL(String cn, String org, String country, @NotNull List<String> dNSNames,
			@NotNull List<InetAddress> iPAddresses, String keyPass, PKCS12 signer, String signerKeyPassphrase)
			throws NoSuchAlgorithmException, PKCSException, InvalidKeyException, X509ExtensionException,
			CertificateException, CodingException, RFC2253NameParserException, LogicLayerException {

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer,
				signerKeyPassphrase);

		X509Certificate sslServerCertificate = X509CertificateCreator
				.createSSLServerCertificate(PKIUtils.createNameObject(cn, org, country), dNSNames,
						iPAddresses, signerObject.getSignerCertificate(), PKIUtils
								.generateSerialNumberFromTimeStampAndRandom(),
						keyPair.getPublic(), PKIUtils.SHA256_WITH_RSA, signerObject
								.getSignerPrivateKey());

		return KeyStoreCreator.createPKCS12(keyPair.getPrivate(), sslServerCertificate, keyPass);
	}

	/**
	 * Creates an ServerSSL X.509 certificate for the provided subjectDN. 
	 * The SSL certificate contains the server IP address as subject alternative name. 
	 * 
	 * @param cn
	 * 			Common name of the subjectDN
	 * @param org
	 * 			Organization of the subjectDN
	 * @param country
	 * 			Country of the subjectDN
	 * @param dNSnames
	 * 			List of DNS names to be included in the certificate (must not be null, but can be empty)
	 * @param iPAddresses
	 * 			List of IP addresses to be included in the certificate (must not be null, but can be empty)
	 * @param signer
	 * 			P12 key store contains the signers private key and certificate
	 * @param signerKeyPassphrase
	 * 			Pass phrase to access the signers key and certificate (from the p12)
	 * @param signAlgorithmId
	 * 			The algorithm id for the signer algorithm used to sign the certificate
	 * @param publicKey
	 * 			The public key of the request pkcs10
	 * 
	 * @return X509Certificate SSL server certificate
	 *
	 * @throws PKCSException
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 */
	public static X509Certificate createServerSSL(String cn, String org, String country, List<String> dNSnames,
			List<InetAddress> iPAddresses, PKCS12 signer, String signerKeyPassphrase, AlgorithmID signAlgorithmId,
			PublicKey publicKey) throws PKCSException, InvalidKeyException, X509ExtensionException,
			NoSuchAlgorithmException, CertificateException, CodingException, RFC2253NameParserException, LogicLayerException {

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer, signerKeyPassphrase);

		return X509CertificateCreator.createSSLServerCertificate(PKIUtils.createNameObject(cn, org, country), dNSnames,
				iPAddresses, signerObject.getSignerCertificate(), PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
				publicKey, signAlgorithmId, signerObject.getSignerPrivateKey());
	}

	/**
	 * Creates a PKCS#12 Object containing the RSA private key 
	 * and the SSL client certificate with the corresponding public key.  
	 * @param String cn, common name of the subjectDN
	 * @param String org, organization of the subjectDN 
	 * @param String country, country of the subjectDN
	 * @param String otherName, other name contents that will be added to the subject alternative name extension
	 * @param String keyPass, pass phrase to protect the created certificate and private key
	 * @param PKCS12 signer, P12 key store contains the signers private key and certificate
	 * @param String signerKeyPassphrase, pass phrase to access the signers key and certificate (from the p12)
	 * @return PKCS12
	 * @throws NoSuchAlgorithmException
	 * @throws PKCSException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 */
	public static PKCS12 getSSLClient(String cn,
			String org, String country, String keyPass,
			PKCS12 signer, String signerKeyPassphrase)
			throws NoSuchAlgorithmException, PKCSException, CodingException,
			InvalidKeyException, X509ExtensionException, CertificateException, LogicLayerException,
			RFC2253NameParserException {

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		SignerKeyPairInfoObject signerObject =
			PKIUtils.extractSignerKeyData(signer, signerKeyPassphrase);

		X509Certificate sslClientCertificate = X509CertificateCreator
				.createSSLClientCertificate(
						PKIUtils.createNameObject(cn, org, country),
						signerObject.getSignerCertificate(),
						PKIUtils.generateSerialNumberFromTimeStampAndRandom(),
						keyPair.getPublic(),
						PKIUtils.SHA256_WITH_RSA,
						signerObject.getSignerPrivateKey());

		return KeyStoreCreator.createPKCS12(keyPair.getPrivate(), sslClientCertificate, keyPass);
	}
	
	
	public static PKCS12 getCardScriptSigner(String cn, String org,
			String country, String keyPass, PKCS12 signer,
			String signerKeyPassphrase) throws NoSuchAlgorithmException,
			InvalidKeyException, X509ExtensionException, CertificateException,
			CodingException, PKCSException, LogicLayerException, RFC2253NameParserException {

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer,
				signerKeyPassphrase);

		X509Certificate caCertificate = X509CertificateCreator
				.createCardScriptSignerCertificate(PKIUtils.createNameObject(cn, org, country),
						signerObject.getSignerCertificate(), PKIUtils
								.generateSerialNumberFromTimeStampAndRandom(),
						keyPair.getPublic(), PKIUtils.SHA1_WITH_RSA, signerObject
								.getSignerPrivateKey());
		
		return  KeyStoreCreator.createPKCS12(keyPair.getPrivate(), caCertificate, keyPass);
	}
}
