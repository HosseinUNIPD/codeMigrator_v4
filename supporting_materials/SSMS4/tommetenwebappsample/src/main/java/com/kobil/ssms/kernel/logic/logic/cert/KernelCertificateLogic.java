package com.kobil.ssms.kernel.logic.logic.cert;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.GeneralSecurityException;
import java.security.SignatureException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collections;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.CertificateProfileCSR;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.logic.validators.AllowedIpAddressValidator;
import com.kobil.ssms.kernel.logic.logic.x509.X509CertificateLogic;
import com.kobil.ssms.pkitool.logic.InternalX509CA;
import com.kobil.utils.ValidationUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.AlgorithmID;
import iaik.pkcs.PKCSException;
import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs10.CertificateRequest;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.utils.RFC2253NameParserException;

/**
 * 
 * @author Tarana Desai
 *
 */
public class KernelCertificateLogic {
	
	private static final String ERROR_CREATING_SERVER_SSL = "Error creating ServerSSL certificate for subject=[%s, %s, %s]: %s";

	private static final Logger logger = LogManager.getLogger(KernelCertificateLogic.class);
	
	@Inject
	X509CertificateLogic x509CertificateLogic;

	/**
	 * Creates an {@linkplain X509Certificate} based on PKCS#10 request data.
	 * If profile equals {@linkplain CertificateProfileCSR#SERVER_SSL}, also the CA pass phrase must be provided.
	 * 
	 * @param certificateRequest 
	 * 			The CSR(pkcs10) containing data for which a Server SSL certificate will be created. It must be Base64 encoded and must have SubjectDN with minimum one Common Name (SubjectCN) and a Public Key.
	 * 			Currently we are ignoring attributes from CSR.
	 * @param ssmsCAPassphrase
	 * 		SSMS CA pass phrase - needed when creating a server SSL certificate
	 * 
	 * @return
	 * 	the created {@linkplain X509Certificate}
	 * 
	 * @throws LogicLayerException
	 * 	<li>{@linkplain KernelErrorCodes#CERTIFICATE_SIGNING_REQUEST_INVALID} if the request is not properly encoded
	 * 	<li>{@linkplain KernelErrorCodes#CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE} if the request has an invalid signature
	 * 	<li>{@linkplain KernelErrorCodes#INVALID_SUBJECT_CN} if SubjectCN is null or empty in CSR
	 * 	<li>{@linkplain KernelErrorCodes#INVALID_PIN_FOR_CA} if CA password is incorrect (only relevant for server SSL profile)
	 * 	<li>{@linkplain KernelErrorCodes#CERT_CREATION_FAILED} if an error during certificate creation occurs
	 * 	<li>{@linkplain KernelErrorCodes#INTERNAL_SERVER_ERROR} if an internal error occurs
	 */
	@Transactional
	public X509Certificate createServerSSLCertificate(@NotNull byte[] certificateRequest,
			@NotNull byte[] ssmsCAPassphrase) throws LogicLayerException {

		ValidationUtils.validateNonEmptyArray(certificateRequest, "The certificate request must not be null nor empty");
		ValidationUtils.validateNonEmptyArray(ssmsCAPassphrase, "The CA password must not be null nor empty");

		CertificateRequest pkcs10 = parseAndVerifyRequest(certificateRequest);

		String subjectCN = pkcs10.getSubject().getRDN(ObjectID.commonName);
		logger.info("subjectCN=" + subjectCN);

		if (subjectCN == null || subjectCN.trim().isEmpty()) {
			throw new LogicLayerException(KernelErrorCodes.INVALID_SUBJECT_CN,
					"subjectCN in certificate request is invalid");
		}
		
		logger.info("Retrieving X509 CA.");
		KeySubjectInfo caInfo = null;
		String caCountry = "<unset>";
		String caOrg = "<unset>";

		try {
			caInfo = x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA);
			PKCS12 signer = caInfo.getKey();
			caCountry = caInfo.getCountry();
			caOrg = caInfo.getOrg();
			AlgorithmID signAlgorithmId = PKIUtils.SHA256_WITH_RSA;

			// if Ipv4 address
			if (AllowedIpAddressValidator.validateIpAddress(subjectCN) == false) {
				return InternalX509CA.createServerSSL(subjectCN, caOrg, caCountry, Arrays.asList(subjectCN),
						Collections.emptyList(), signer, new String(ssmsCAPassphrase), signAlgorithmId,
						pkcs10.getPublicKey());
			}

			// otherwise we consider it as a host name (TODO: Ipv6 should be supported at
			// some point of time)
			try {
				InetAddress address = InetAddress.getByName(subjectCN);
				logger.info("address=" + address.toString());
				return InternalX509CA.createServerSSL(subjectCN, caOrg, caCountry, Collections.emptyList(),
						Arrays.asList(address), signer, new String(ssmsCAPassphrase), signAlgorithmId,
						pkcs10.getPublicKey());
			} catch (UnknownHostException e) {
				throw new LogicLayerException(KernelErrorCodes.INVALID_IP_ADDRESS,
						"Conversion of hostAddress (" + subjectCN + ") into an ipAddress failed: " + e.getMessage(), e);
			}
		} catch (PKCSException e) {
			if (e.getMessage().contains("decrypt") || e.getMessage().contains("BadPaddingException")) {
				throw new LogicLayerException(KernelErrorCodes.INVALID_PIN_FOR_CA,
						"CA password invalid: " + e.getMessage(), e);
			}
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					String.format(ERROR_CREATING_SERVER_SSL, caCountry, caOrg, subjectCN, e.getMessage()), e);

		} catch (GeneralSecurityException | CodingException | RFC2253NameParserException e) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					String.format(ERROR_CREATING_SERVER_SSL, caCountry, caOrg, subjectCN, e.getMessage()), e);

		} catch (LogicLayerInternalErrorException e) {
			throw new LogicLayerException(KernelErrorCodes.CERT_CREATION_FAILED,
					"Error retrieving the X509 CA: " + e.getMessage(), e);
		}

	}

	/**
	 * parses encoded request and verifies it's (self-signed) signature.
	 * @param certificateRequest DER encoded Certificate Signing Request (CSR)
	 * @return CertificateRequest object representing the signing request.
	 * @throws LogicLayerException
	 * 			{@link KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID} in case the request could not be parsed or verified
	 * 			{@link KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE} if signature verification failed
	 */
	private @NotNull CertificateRequest parseAndVerifyRequest(@NotNull byte[] certificateRequest)
			throws LogicLayerException {

		CertificateRequest request = null;
		try {
			request = new CertificateRequest(certificateRequest);
			if (request.verify() == false) {
				throw new LogicLayerException(KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID,
						"Invalid certification request signature");
			}
		} catch (PKCSParsingException e) {
			throw new LogicLayerException(KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID,
					"Error decoding the certification request", e);
		} catch (SignatureException e) {
			throw new LogicLayerException(KernelErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE,
					"Error verifying certification request signature", e);
		}

		return request;
	}
}
