package com.kobil.ssms.kernel.logic.logic.internalpki.x509;

import java.math.BigInteger;
import java.net.InetAddress;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotNull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;
import com.kobil.utils.ValidationUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.AlgorithmID;
import iaik.asn1.structures.GeneralName;
import iaik.asn1.structures.GeneralNames;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs10.CertificateRequest;
import iaik.pkcs.pkcs9.ExtensionRequest;
import iaik.utils.RFC2253NameParserException;
import iaik.x509.V3Extension;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;
import iaik.x509.X509Extensions;
import iaik.x509.extensions.AuthorityKeyIdentifier;
import iaik.x509.extensions.BasicConstraints;
import iaik.x509.extensions.ExtendedKeyUsage;
import iaik.x509.extensions.KeyUsage;
import iaik.x509.extensions.SubjectAltName;
import iaik.x509.extensions.SubjectKeyIdentifier;

/**
 * Class contains methods to create certificate with various certificate
 * profiles.
 * 
 * @author Christian Valentin, FlexSecure GmbH
 * 
 */
public class X509CertificateCreator {

	private static Logger logger = LogManager.getLogger(X509CertificateCreator.class);
	
	public static final ObjectID OID_APP_NAME = new ObjectID("1.3.6.1.4.1.14481.11.1", "App Name", "AID");
	public static final ObjectID OID_DEVICE_ID = new ObjectID("1.3.6.1.4.1.14481.11.2", "Device ID", "DID");
	
	private X509CertificateCreator() {
		// prevent illegal instantiation
	}

	/**
	 * Creates an X509Certificate
	 * 
	 * @param subjectDN
	 *            the subjectDN of the created certificate
	 * @param issuerDN
	 *            the issuerDN of the created certificate
	 * @param certificateSerial
	 *            serial number of the created certificate
	 * @param certificatePubKey
	 *            the public key of the created certificate
	 * @param certificateExtensions
	 *            a collection of X509Certificate extensions of the created
	 *            certificate
	 * @param signerAlgorithm
	 *            the signature algorithm used to sign the certificate
	 * @param signerKey
	 *            the signer key used to create the certificate signature
	 * @param notBefore
	 *            begin of the certificates validity
	 * @param notAfter
	 *            end of the certificates validity
	 * @return X509Certificate
	 * @throws X509ExtensionException
	 * @throws InvalidKeyException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 */
	@SuppressWarnings({ "unchecked" })
	public static X509Certificate createCertificate(Name subjectDN, Name issuerDN, BigInteger certificateSerial,
			PublicKey certificatePubKey, X509Extensions certificateExtensions, AlgorithmID signerAlgorithm,
			PrivateKey signerKey, Date notBefore, Date notAfter)
					throws X509ExtensionException, InvalidKeyException, NoSuchAlgorithmException, CertificateException {

		iaik.x509.X509Certificate result = new iaik.x509.X509Certificate();

		result.setIssuerDN(issuerDN);
		result.setSubjectDN(subjectDN);
		result.setSerialNumber(certificateSerial);
		result.setValidNotBefore(new Date((notBefore.getTime() / 1000) * 1000));
		result.setValidNotAfter(new Date((notAfter.getTime() / 1000) * 1000));
		result.setPublicKey(certificatePubKey);

		if (certificateExtensions != null) {
			Enumeration<V3Extension> extensions = certificateExtensions.listExtensions();

			while (extensions.hasMoreElements()) {
				result.addExtension(extensions.nextElement());
			}
		}

		result.sign(signerAlgorithm, signerKey);
		return result;
	}

	/**
	 * Creates an X509 root certificate
	 * 
	 * @param subjectDN
	 *            subject DN (and issuerDN since its a root certificate)
	 * @param signerKeyPair
	 *            contains the private key to sign the certificate (self
	 *            signature)
	 * @return X509 root certificate
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws CertificateException
	 */
	public static X509Certificate createRootCertificate(Name subjectDN, KeyPair signerKeyPair)
			throws X509ExtensionException, NoSuchAlgorithmException, CodingException, InvalidKeyException,
			CertificateException {

		int validityInMonths = 360;
		X509Extensions extensions = new X509Extensions();

		BigInteger certSerial = PKIUtils.generateSerialNumberFromTimeStampAndRandom();

		extensions.addExtension(new SubjectKeyIdentifier(signerKeyPair.getPublic()));
		extensions.addExtension(new AuthorityKeyIdentifier(new SubjectKeyIdentifier(signerKeyPair.getPublic()).get()));

		BasicConstraints bc = new BasicConstraints(true, 1);
		bc.setCritical(true);
		extensions.addExtension(bc);

		KeyUsage ku = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign);
		ku.setCritical(true);
		extensions.addExtension(ku);

		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		return X509CertificateCreator.createCertificate(subjectDN, subjectDN,
				certSerial, signerKeyPair.getPublic(), extensions,
				PKIUtils.SHA1_WITH_RSA, signerKeyPair.getPrivate(), new Date(), date.getTime());
	}

	/**
	 * Creates an X509 CA certificate
	 * 
	 * @param subjectDN
	 *          the subjectDN of the certificate
	 * @param issuerCertificate
	 * 			issuer certificate, the issuerDN is extracted from this
	 *          certificate
	 * @param certificateSerial
	 *          serial number of the certificate
	 * @param certificatePubKey
	 *          the public key of the certificate
	 * @param signerAlgorithm
	 *          the algorithm id for the signer algorithm used to sign the
	 *          certificate
	 * @param signerKey
	 *          key used to create the signature of the certificate
	 * @return X509 CA certificate
	 * @throws CodingException
	 * @throws NoSuchAlgorithmException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws InvalidKeyException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static X509Certificate createCACertificate(Name subjectDN, X509Certificate issuerCertificate,
			BigInteger certificateSerial, PublicKey certificatePubKey, AlgorithmID signerAlgorithm,
			PrivateKey signerKey) throws X509ExtensionException, NoSuchAlgorithmException, CodingException,
					InvalidKeyException, CertificateException, RFC2253NameParserException, LogicLayerException {

		return createCACertificate(subjectDN, issuerCertificate, certificateSerial, certificatePubKey, signerAlgorithm,
				signerKey, 0);
	}

	/**
	 * Creates an X509 CA certificate
	 * 
	 * @param subjectDN
	 * 			the subjectDN of the certificate
	 * @param issuerCertificate
	 * 			issuer certificate, the issuerDN is extracted from this
	 *          certificate
	 * @param certificateSerial
	 *          serial number of the certificate
	 * @param certificatePubKey
	 *          the public key of the certificate
	 * @param signerAlgorithm
	 *          the algorithm id for the signer algorithm used to sign the
	 *          certificate
	 * @param signerKey
	 *          key used to create the signature of the certificate
	 * @param pathLength
	 * 			maximum number of CA certificates that may follow this certificate in a certification path.
	 * 			A value of zero indicates that only an end-entity certificate may follow in the path.
	 * @return X509 CA certificate
	 * @throws CodingException
	 * @throws NoSuchAlgorithmException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws InvalidKeyException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static X509Certificate createCACertificate(Name subjectDN, X509Certificate issuerCertificate,
			BigInteger certificateSerial, PublicKey certificatePubKey, AlgorithmID signerAlgorithm,
			PrivateKey signerKey, Integer pathLength) throws X509ExtensionException, NoSuchAlgorithmException,
					CodingException, InvalidKeyException, CertificateException, RFC2253NameParserException, LogicLayerException {

		Name issuerDN = new Name(issuerCertificate.getSubjectX500Principal().getEncoded());
		if (subjectDN.getRFC2253String().equals(issuerDN.getRFC2253String())) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Failed to create certificate, subject DN [" + subjectDN + "] and issuer DN [" + issuerDN
							+ "] must not be equal!");
		}

		// 29 years
		int validityInMonths = 348;
		X509Extensions extensions = new X509Extensions();
		BigInteger certSerial = PKIUtils.generateSerialNumberFromTimeStampAndRandom();

		extensions.addExtension(new SubjectKeyIdentifier(certificatePubKey));
		extensions.addExtension(
				new AuthorityKeyIdentifier(new SubjectKeyIdentifier(issuerCertificate.getPublicKey()).get()));

		BasicConstraints bc;
		if (pathLength != null) {
			bc = new BasicConstraints(true, pathLength);
		} else {
			bc = new BasicConstraints(true);
		}

		bc.setCritical(true);
		extensions.addExtension(bc);

		KeyUsage ku = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign);
		ku.setCritical(true);
		extensions.addExtension(ku);

		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		return X509CertificateCreator.createCertificate(subjectDN,
				new Name(issuerCertificate.getSubjectX500Principal().getEncoded()), certSerial, certificatePubKey,
				extensions, signerAlgorithm, signerKey, new Date(), date.getTime());
	}

	/**
	 * Creates an X509 SSL server certificate
	 * 
	 * @param subjectDN
	 *          the subjectDN of the certificate
	 * @param dNSName
	 * 			DNS name of the SSL server
	 * @param issuerCertificate
	 * 			issuer certificate, the issuerDN is extracted from this
	 *          certificate
	 * @param certificateSerial
	 *          serial number of the certificate
	 * @param certificatePubKey
	 *          the public key of the certificate
	 * @param signerAlgorithm
	 *          the algorithm id for the signer algorithm used to sign the
	 *          certificate
	 * @param signerKey
	 *          key used to create the signature of the certificate
	 * @return X509 SSL server certificate
	 * @throws CodingException
	 * @throws NoSuchAlgorithmException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws InvalidKeyException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static X509Certificate createSSLServerCertificate(Name subjectDN, String dNSName,
			X509Certificate issuerCertificate, BigInteger certificateSerial, PublicKey certificatePubKey,
			AlgorithmID signerAlgorithm, PrivateKey signerKey) throws X509ExtensionException, NoSuchAlgorithmException,
			CodingException, InvalidKeyException, CertificateException, RFC2253NameParserException, LogicLayerException {

		SubjectAltName subAltName = new SubjectAltName();
		GeneralName gn = new GeneralName(GeneralName.dNSName, dNSName);

		subAltName.setGeneralNames(new GeneralNames(gn));

		return createSSLServerCertificate(subjectDN, subAltName, issuerCertificate, certificateSerial,
				certificatePubKey, signerAlgorithm, signerKey);
	}

	/**
	 * Creates an X509 SSL server certificate that has an IP address set in its
	 * subject alternative name extension. The issuerDN is taken from the issuer
	 * certificate.
	 * 
	 * @param subjectDN
	 *            the subjectDN of the certificate
	 * @param dNSNames
	 * 			  list of DNS names that shall be put to the certificate's subject
	 *  		  alternative name.
	 * @param iPAddresses
	 *            encoded IP address that will be inserted in the subject
	 *            alternative name certificate extension.
	 * @param issuerCertificate
	 *            issuer certificate, the issuerDN is extracted from this
	 *            certificate
	 * @param certificateSerial
	 *            serial number of the certificate
	 * @param certificatePubKey
	 *            the public key of the certificate
	 * @param signerAlgorithm
	 *            the algorithm id for the signer algorithm used to sign the
	 *            certificate
	 * @param signerKey
	 *            key used to create the signature of the certificate
	 * @return X509Certificate SSL server certificate
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws CertificateException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static X509Certificate createSSLServerCertificate(Name subjectDN, @NotNull List<String> dNSNames,
			@NotNull List<InetAddress> iPAddresses, X509Certificate issuerCertificate, BigInteger certificateSerial,
			PublicKey certificatePubKey, AlgorithmID signerAlgorithm, PrivateKey signerKey)
			throws X509ExtensionException, NoSuchAlgorithmException, CodingException, InvalidKeyException,
			CertificateException, RFC2253NameParserException, LogicLayerException {

		SubjectAltName subAltName = new SubjectAltName();
		GeneralNames generalNames = new GeneralNames();

		for (String dNSName : dNSNames) {
			GeneralName gn = new GeneralName(GeneralName.dNSName, dNSName);
			generalNames.addName(gn);
		}

		for (InetAddress iPAddress : iPAddresses) {
			GeneralName gn = new GeneralName(GeneralName.iPAddress, iPAddress.getAddress());
			generalNames.addName(gn);
		}

		if (generalNames.size()>0) {
			subAltName.setGeneralNames(generalNames);
		}

		return createSSLServerCertificate(subjectDN, subAltName, issuerCertificate, certificateSerial,
				certificatePubKey, signerAlgorithm, signerKey);
	}

	/**
	 * Creates an X509 SSL server certificate that contains a subject
	 * alternative name extension taken from the parameters.
	 * 
	 * @param subjectDN
	 *            the subjectDN of the certificate
	 * @param subAltNameExt
	 *            subject alternative name extension that will be set to the
	 *            certificate
	 * @param issuerCertificate
	 *            issuer certificate, the issuerDN is extracted from this
	 *            certificate
	 * @param certificateSerial
	 *            serial number of the certificate
	 * @param certificatePubKey
	 *            the public key of the certificate
	 * @param signerAlgorithm
	 *            the algorithm id for the signer algorithm used to sign the
	 *            certificate
	 * @param signerKey
	 *            key used to create the signature of the certificate
	 * @return X509 SSL server certificate
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws CertificateException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	private static X509Certificate createSSLServerCertificate(Name subjectDN, V3Extension subAltNameExt,
			X509Certificate issuerCertificate, BigInteger certificateSerial, PublicKey certificatePubKey,
			AlgorithmID signerAlgorithm, PrivateKey signerKey) throws X509ExtensionException, NoSuchAlgorithmException,
			CodingException, InvalidKeyException, CertificateException, RFC2253NameParserException, LogicLayerException {

		Name issuerDN = new Name(issuerCertificate.getSubjectX500Principal().getEncoded());
		if (subjectDN.getRFC2253String().equals(issuerDN.getRFC2253String())) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Failed to create certificate, subject DN [" + subjectDN + "] and issuer DN [" + issuerDN
							+ "] must not be equal!");
		}

		// 28 years
		int validityInMonths = 336;
		X509Extensions extensions = new X509Extensions();
		BigInteger certSerial = PKIUtils.generateSerialNumberFromTimeStampAndRandom();

		extensions.addExtension(new SubjectKeyIdentifier(certificatePubKey));
		extensions.addExtension(
				new AuthorityKeyIdentifier(new SubjectKeyIdentifier(issuerCertificate.getPublicKey()).get()));

		KeyUsage ku = new KeyUsage(KeyUsage.digitalSignature | KeyUsage.dataEncipherment | KeyUsage.keyAgreement
				| KeyUsage.keyEncipherment);
		ku.setCritical(true);
		extensions.addExtension(ku);

		ExtendedKeyUsage ext = new ExtendedKeyUsage();
		ext.addKeyPurposeID(ExtendedKeyUsage.serverAuth);
		extensions.addExtension(ext);

		extensions.addExtension(subAltNameExt);

		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		return X509CertificateCreator.createCertificate(subjectDN, issuerDN, certSerial, certificatePubKey, extensions,
				signerAlgorithm, signerKey, new Date(), date.getTime());
	}

	/**
	 * Creates an X509 SSL client certificate that is only used for SSMS
	 * internal operations.
	 * 
	 * @param subjectDN
	 *            the subjectDN of the certificate
	 * @param issuerCertificate
	 *            issuer certificate, the issuerDN is extracted from this
	 *            certificate
	 * @param certificateSerial
	 *            serial number of the certificate
	 * @param tbsPubKey
	 *            the public key of the certificate
	 * @param signatureAlgorithm
	 *            the algorithm id for the signer algorithm used to sign the
	 *            certificate
	 * @param signerKey
	 *            key used to create the signature of the certificate
	 * @return X509 SSL client certificate
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 *
	 * @deprecated	- remote console methods are going to be removed
	 */
	@Deprecated
	public static X509Certificate createSSLClientInternalCertificate(Name subjectDN, X509Certificate issuerCertificate,
			BigInteger certificateSerial, PublicKey tbsPubKey, AlgorithmID signatureAlgorithm, PrivateKey signerKey)
					throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
					CodingException, LogicLayerException, RFC2253NameParserException {

		return createSSLClientCertificate(subjectDN, issuerCertificate, certificateSerial, tbsPubKey,
				signatureAlgorithm, signerKey);
	}

	/**
	 * Creates an X509 SSL client certificate.
	 *
	 * @param subjectDN
	 *            the subjectDN of the certificate
	 * @param issuerCertificate
	 *            issuer certificate, the issuerDN is extracted from this
	 *            certificate
	 * @param certificateSerial
	 *            serial number of the certificate
	 * @param tbsPublicKey
	 *            the public key of the certificate
	 * @param signatureAlgorithm
	 *            the algorithm id for the signer algorithm used to sign the
	 *            certificate
	 * @param signerKey
	 *            key used to create the signature of the certificate
	 * 
	 * @return X509 SSL client certificate
	 * 
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 */
	public static X509Certificate createSSLClientCertificate(Name subjectDN, X509Certificate issuerCertificate,
			BigInteger certificateSerial, PublicKey tbsPublicKey, AlgorithmID signatureAlgorithm, PrivateKey signerKey)
					throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException, CertificateException,
					CodingException, LogicLayerException, RFC2253NameParserException {

		Calendar date = GregorianCalendar.getInstance();
		date.add(Calendar.YEAR, 30);

		return createSSLClientCertificate(subjectDN, null, new Date(), date.getTime(), issuerCertificate,
				certificateSerial, tbsPublicKey, signatureAlgorithm, signerKey);
	}

	/**
	 * Creates an X509 SSL client certificate.
	 *
	 * @param subjectDN
	 *            the subjectDN of the certificate
	 * @param issuerCertificate
	 *            issuer certificate, the issuerDN is extracted from this
	 *            certificate
	 * @param certificateSerial
	 *            serial number of the certificate
	 * @param tbsPublicKey
	 *            the public key of the certificate
	 * @param signatureAlgorithm
	 *            the algorithm id for the signer algorithm used to sign the
	 *            certificate
	 * @param signerKey
	 *            key used to create the signature of the certificate
	 * @param notBefore
	 *            the not before date
	 * @param notAfter
	 *            the not after date
	 * 
	 * @return X509 SSL client certificate
	 * 
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 */
	public static X509Certificate createSSLClientCertificate(Name subjectDN, X509Certificate issuerCertificate,
			BigInteger certificateSerial, PublicKey tbsPublicKey, AlgorithmID signatureAlgorithm, PrivateKey signerKey,
			Date notBefore, Date notAfter) throws InvalidKeyException, X509ExtensionException, NoSuchAlgorithmException,
			CertificateException, CodingException, LogicLayerException, RFC2253NameParserException {

		ValidationUtils.validateNotNull(subjectDN, "subjectDN must not be null");
		ValidationUtils.validateNotNull(issuerCertificate, "issuerCertificate must not be null");
		ValidationUtils.validateNotNull(certificateSerial, "certificateSerial must not be null");
		ValidationUtils.validateNotNull(tbsPublicKey, "tbsPublicKey must not be null");
		ValidationUtils.validateNotNull(signatureAlgorithm, "signatureAlgorithm must not be null");
		ValidationUtils.validateNotNull(signerKey, "signerKey must not be null");
		ValidationUtils.validateNotNull(notBefore, "notBefore must not be null");
		ValidationUtils.validateNotNull(notAfter, "notAfter must not be null");

		return createSSLClientCertificate(subjectDN, null, notBefore, notAfter, issuerCertificate, certificateSerial,
				tbsPublicKey, signatureAlgorithm, signerKey);
	}

	/**
	 * Creates an X509 SSL client certificate.
	 * 
	 * @param subjectDN
	 * 			the subjectDN of the certificate
	 * @param subAltNameExt
	 * 			prepared subject alternative extension that will be encoded at the certificate
	 * @param notBefore
	 *			begin of the certificates validity
	 * @param notAfter
	 * 			end of the certificates validity
	 * @param issuerCertificate
	 * 			issuer certificate, the issuerDN is extracted from this certificate
	 * @param certificateSerial
	 * 			serial number of the certificate
	 * @param certificatePubKey
	 * 			the public key of the certificate
	 * @param signerAlgorithm
	 * 			the algorithm id for the signer algorithm used to sign the certificate
	 * @param signerKey
	 * 			key used to create the signature of the certificate
	 *
	 * @return X509 SSL client certificate
	 *
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws CertificateException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	private static X509Certificate createSSLClientCertificate(Name subjectDN, V3Extension subAltNameExt, Date notBefore,
			Date notAfter, java.security.cert.X509Certificate issuerCertificate, BigInteger certificateSerial, PublicKey certificatePubKey,
			AlgorithmID signerAlgorithm, PrivateKey signerKey) throws X509ExtensionException, NoSuchAlgorithmException,
			CodingException, InvalidKeyException, CertificateException, LogicLayerException, RFC2253NameParserException {

		Name issuerDN = new Name(issuerCertificate.getSubjectX500Principal().getEncoded());
		if (subjectDN.getRFC2253String().equals(issuerDN.getRFC2253String())) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Failed to create certificate, subject DN [" + subjectDN + "] and issuer DN [" + issuerDN
							+ "] must not be equal!");
		}

		X509Extensions extensions = new X509Extensions();
		if (certificateSerial == null) { // GALEA: The parameter
											// certificateSerial was being
											// ignored
			certificateSerial = PKIUtils.generateSerialNumberFromTimeStampAndRandom();
		}

		extensions.addExtension(new SubjectKeyIdentifier(certificatePubKey));
		extensions.addExtension(
				new AuthorityKeyIdentifier(new SubjectKeyIdentifier(issuerCertificate.getPublicKey()).get()));

		KeyUsage ku = new KeyUsage(KeyUsage.digitalSignature | KeyUsage.dataEncipherment | KeyUsage.keyAgreement
				| KeyUsage.keyEncipherment);
		ku.setCritical(true);
		extensions.addExtension(ku);

		ExtendedKeyUsage ext = new ExtendedKeyUsage();
		ext.addKeyPurposeID(ExtendedKeyUsage.clientAuth);
		extensions.addExtension(ext);

		if (subAltNameExt != null) {
			extensions.addExtension(subAltNameExt);
		}

		return X509CertificateCreator.createCertificate(subjectDN,
				new Name(issuerCertificate.getSubjectX500Principal().getEncoded()), certificateSerial,
				certificatePubKey, extensions, signerAlgorithm, signerKey, notBefore, notAfter);
	}

	/**
	 * Creates an X509 SSL client certificate for an CSR request via AST
	 * 
	 * @param request						the certificate request
	 * @param asmCACertificate				the issuer certificate (asm ca)
	 * @param certificateSerial				the serialnumber of the certificate 
	 * @param signatureAlgorithm			the signature algorithm
	 * @param asmCAKey						the signer key
	 * @param subjectDN						the subjectDN of the certificate
	 * @param subjectAlternativeName		the subject alternative name of the certificate
	 *
	 * @return								the certificate generated from the request
	 *
	 * @throws CodingException 				in case the asmCa subject dn can not be parsed
	 * @throws PKCSException 				in case the extension of the certificate request can not be read
	 * @throws GeneralSecurityException		in case some unspecified error happens while trying to read or create the certificate
	 * @throws LogicLayerException          in case the certificate request's keyusages and extendedkeyusages do not match to the given profiles
	 *                                      in case subjectDN is equal to issuerDN
	 * @throws IllegalArgumentException		in case the parameters that were passed are invalid
	 * @throws RFC2253NameParserException   in case subjectDN or issuerDN cannot be parsed
	 */
	public static CertificateContainer createSSLClientCertificateFromCSR(
			CertificateRequest request,
			java.security.cert.X509Certificate asmCACertificate, 
			BigInteger certificateSerial,
			AlgorithmID signatureAlgorithm,
			PrivateKey asmCAKey,
			Name subjectDN,
			SubjectAltName subjectAlternativeName)
		throws GeneralSecurityException, PKCSException, CodingException, LogicLayerException, RFC2253NameParserException {

		ValidationUtils.validateNotNull(request, "request must not be null");
		ValidationUtils.validateNotNull(asmCACertificate, "asmCACertificate must not be null");
		ValidationUtils.validateNotNull(certificateSerial, "certificateSerial must not be null");
		ValidationUtils.validateNotNull(signatureAlgorithm, "signatureAlgorithm must not be null");
		ValidationUtils.validateNotNull(asmCAKey, "asmCAKey must not be null");
		ValidationUtils.validateNotNull(subjectDN, "subjectDN must not be null");
		ValidationUtils.validateNotNull(subjectAlternativeName, "subjectAlternativeName must not be null");

		Name issuerDN = new Name(asmCACertificate.getSubjectX500Principal().getEncoded());
		if (subjectDN.getRFC2253String().equals(issuerDN.getRFC2253String())) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Failed to create certificate, subject DN [" + subjectDN + "] and issuer DN [" + issuerDN
							+ "] must not be equal!");
		}

		boolean critical = false;
		boolean digitalSignature = false;
		boolean nonRepudiation = false;
		boolean keyEncipherment = false;
		boolean clientAuth = false;
		boolean emailProtection = false;

		ExtensionRequest extensionRequest = (ExtensionRequest)request.getAttributeValue(ExtensionRequest.oid);
		if (extensionRequest != null) {

			// Get the key usages
			KeyUsage keyUsage = (KeyUsage) extensionRequest.getExtension(KeyUsage.oid);
			if (keyUsage != null) {
				int binaryValue = keyUsage.get();
	
				critical = keyUsage.isCritical();
				digitalSignature = checkKeyUsage(binaryValue, KeyUsage.digitalSignature);
				nonRepudiation = checkKeyUsage(binaryValue, KeyUsage.nonRepudiation);
				keyEncipherment = checkKeyUsage(binaryValue, KeyUsage.keyEncipherment);
			} else {
				throw new LogicLayerException(KernelErrorCodes.INVALID_CERTIFICATE_REQUEST_PROFILE, "No keyUsage extension found");
			}

			// Get the extended key usages
			ExtendedKeyUsage extendedKeyUsage = (ExtendedKeyUsage) extensionRequest.getExtension(ExtendedKeyUsage.oid);
			if (extendedKeyUsage != null) {

				Set<ObjectID> oidSet = new HashSet<>();
				ObjectID[] oids = extendedKeyUsage.getKeyPurposeIDs();
				if (oids != null) {
					oidSet.addAll(Arrays.asList(oids));
				}
	
				critical &= extendedKeyUsage.isCritical(); 
				clientAuth = oidSet.contains(ExtendedKeyUsage.clientAuth);
				emailProtection = oidSet.contains(ExtendedKeyUsage.emailProtection);
			} else {
				throw new LogicLayerException(KernelErrorCodes.INVALID_CERTIFICATE_REQUEST_PROFILE, "No extendedKeyUsag extension found");
			}
		} else {
			throw new LogicLayerException(KernelErrorCodes.INVALID_CERTIFICATE_REQUEST_PROFILE, "The request does not contain an extension request found");
		}

		CertificateProfileCSR profile = CertificateProfileCSR.findProfile(critical, digitalSignature, nonRepudiation, keyEncipherment, emailProtection, clientAuth);
		logger.debug("The profile for the Certificate Signature Request has been identified as: " + profile.name());

		X509Extensions extensions = new X509Extensions();

		// Add the extensions
		if (profile == CertificateProfileCSR.DEVICE_SIGNATURE || profile == CertificateProfileCSR.DEVICE_AUTHENTICATION) {
			extensions.addExtension(subjectAlternativeName);
			if (logger.isDebugEnabled()) {
				logger.debug("subjectAlternativeName Extension added: " + subjectAlternativeName.toString());
			}
		}

		extensions.addExtension(profile.getKeyUsage());
		extensions.addExtension(profile.getExtendedKeyUsage());

		Calendar date = GregorianCalendar.getInstance();
		date.add(Calendar.YEAR, 30);

		CertificateContainer container = new CertificateContainer();
		container.setProfile(profile);
		container.setX509Certificate(X509CertificateCreator.createCertificate(subjectDN, issuerDN, certificateSerial,
				request.getPublicKey(), extensions, signatureAlgorithm, asmCAKey, new Date(), date.getTime())
		);
		
		return container;
	}

	/**
	 * Creates a certificate for the given parameters. Validity is defined to 30 years.
	 *
	 * @param profile
	 * 			to use
	 * @param publicKey
	 * 			to encode
	 * @param serialNo
	 * 			the certificate shall have
	 * @param asmCAKey
	 * 			the signing key
	 * @param asmCACertificate
	 * 			the signer's certificate
	 * @param signatureAlgorithm
	 * 			the signature algorithm to use
	 * @param subject
	 * 			the subjectDN
	 *
	 * @return X509 SSL client certificate.
	 *
	 * @throws X509ExtensionException
	 * @throws InvalidKeyException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws LogicLayerException
	 * @throws RFC2253NameParserException
	 */
	public static X509Certificate createClientCertificateByProfile(CertificateProfileCSR profile,
			PublicKey publicKey, BigInteger serialNo, PrivateKey asmCAKey,
			X509Certificate asmCACertificate, AlgorithmID signatureAlgorithm, Name subject) throws X509ExtensionException, InvalidKeyException,
			NoSuchAlgorithmException, CertificateException, CodingException, LogicLayerException, RFC2253NameParserException {

		Name issuerDN = new Name(asmCACertificate.getSubjectX500Principal().getEncoded());
		if (subject.getRFC2253String().equals(issuerDN.getRFC2253String())) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Failed to create certificate, subject DN [" + subject + "] and issuer DN [" + issuerDN
							+ "] must not be equal!");
		}

		X509Extensions extensions = new X509Extensions();

		extensions.addExtension(profile.getKeyUsage());
		extensions.addExtension(profile.getExtendedKeyUsage());

		Calendar notAfter = GregorianCalendar.getInstance();
		notAfter.add(Calendar.YEAR, 30);
		
		return X509CertificateCreator.createCertificate(subject, issuerDN, serialNo, publicKey, extensions,
				signatureAlgorithm, asmCAKey, new Date(), notAfter.getTime());
	}

	/**
	 * Checks whether the specified bit is set. 
	 *
	 * @param binaryValue		the key usage value as integer
	 * @param oid				the key usage flag
	 * @return
	 */
	private static boolean checkKeyUsage(int binaryValue, int oid) {
		return (binaryValue & oid) == oid;
	}

	/**
	 * This method is basically used for test issues.
	 * @deprecated This method is never called!
	 *
	 * @param subjectDN
	 *            subjectDN
	 * @param notBefore
	 *            start of certificate validity
	 * @param notAfter
	 *            end of certificate validity
	 * @param issuerCertificate
	 *            issuer certificate to extract the issuerDN
	 * @param certificateSerial
	 *            certificates serial number
	 * @param tbsPublicKey
	 *            certificates public key
	 * @param signatureAlgorithm
	 *            signature algorithm used for the certificates signature
	 * @param signerKey
	 *            private key used for the certificates signature
	 * @return X509Certificate
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws CodingException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 */
	@Deprecated
	static X509Certificate forTesting_createSSLClientCertificate(Name subjectDN, Date notBefore, Date notAfter,
			X509Certificate issuerCertificate, BigInteger certificateSerial, PublicKey tbsPublicKey,
			AlgorithmID signatureAlgorithm, PrivateKey signerKey) throws InvalidKeyException, X509ExtensionException,
					NoSuchAlgorithmException, CertificateException, CodingException, LogicLayerException, RFC2253NameParserException {

		return createSSLClientCertificate(subjectDN, null, notBefore, notAfter, issuerCertificate, certificateSerial,
				tbsPublicKey, signatureAlgorithm, signerKey);
	}

	public static X509Certificate createCardScriptSignerCertificate(Name subjectDN, X509Certificate issuerCertificate,
			BigInteger certificateSerial, PublicKey certificatePubKey, AlgorithmID signerAlgorithm,
			PrivateKey signerKey) throws X509ExtensionException, NoSuchAlgorithmException, CodingException,
					InvalidKeyException, CertificateException, LogicLayerException, RFC2253NameParserException {

		Name issuerDN = new Name(issuerCertificate.getSubjectX500Principal().getEncoded());
		if (subjectDN.getRFC2253String().equals(issuerDN.getRFC2253String())) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Failed to create certificate, subject DN [" + subjectDN + "] and issuer DN [" + issuerDN
							+ "] must not be equal!");
		}

		// 29 years
		int validityInMonths = 348;
		X509Extensions extensions = new X509Extensions();
		BigInteger certSerial = PKIUtils.generateSerialNumberFromTimeStampAndRandom();

		extensions.addExtension(new SubjectKeyIdentifier(certificatePubKey));
		extensions.addExtension(
				new AuthorityKeyIdentifier(new SubjectKeyIdentifier(issuerCertificate.getPublicKey()).get()));

		KeyUsage ku = new KeyUsage(KeyUsage.nonRepudiation | KeyUsage.digitalSignature);
		ku.setCritical(true);
		extensions.addExtension(ku);

		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);
		return X509CertificateCreator.createCertificate(subjectDN, issuerDN, certSerial, certificatePubKey, extensions,
				signerAlgorithm, signerKey, new Date(), date.getTime());
	}
}