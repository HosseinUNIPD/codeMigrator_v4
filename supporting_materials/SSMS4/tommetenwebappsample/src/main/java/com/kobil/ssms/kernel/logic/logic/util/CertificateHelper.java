package com.kobil.ssms.kernel.logic.logic.util;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import javax.security.auth.x500.X500Principal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.utils.ValidationUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.Name;

/**
 * 
 * @author Emanuel Galea
 * 
 */
public class CertificateHelper {

	public static final String OID_AUTHORITYKEYIDENTIFIER = "2.5.29.35";

	public static final String OID_SUBJECTKEYIDENTIFIER = "2.5.29.14";

	public static final boolean DEFAULT_CERTIFICATE_LOCK_STATE = false;

	private static final Logger logger = LogManager.getLogger(CertificateHelper.class);
	
	private CertificateHelper() {
		// prevent instantiation
	}

	public static X509Certificate createX509Certificate(byte[] derEncodedCert) throws CertificateException {

		ValidationUtils.validateNotNull(derEncodedCert, "certificate must not be null");

		CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
		ByteArrayInputStream byteArrayInputStream = null;
		try {
			byteArrayInputStream = new ByteArrayInputStream(derEncodedCert);
			return (X509Certificate) certificateFactory.generateCertificate(byteArrayInputStream);
		} finally {
			StreamUtils.close(byteArrayInputStream);
		}
	}

	public static X509Certificate createX509Certificate(InputStream derEncodedCert) throws CertificateException {

		ValidationUtils.validateNotNull(derEncodedCert, "certificate must not be null");

		CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
		ByteArrayInputStream byteArrayInputStream = null;
		try {
			return (X509Certificate) certificateFactory.generateCertificate(derEncodedCert);
		} finally {
			StreamUtils.close(byteArrayInputStream);
		}
	}

	/**
	 * Generates a string used for log messages to identify a certificate.
	 * 
	 * @param certificate
	 *            where the issuerDN and the serial number are taken from
	 * @return string contains issuerDN and serial number of certificate
	 *         referenced by @param certificate
	 */
	public static String getCertificateIdentifierForLogMessage(X509Certificate certificate) {

		ValidationUtils.validateNotNull(certificate, "certificate must not be null");

		StringBuilder certNameForLogMessages = new StringBuilder();
		certNameForLogMessages.append("IssuerDN: ");
		certNameForLogMessages.append(certificate.getIssuerX500Principal().getName(X500Principal.RFC2253));
		certNameForLogMessages.append(", certificate serial number: ");
		certNameForLogMessages.append(certificate.getSerialNumber());
		certNameForLogMessages.append('\n');
		return certNameForLogMessages.toString();
	}

	public static javax.security.cert.X509Certificate convertToJavaxX509Certificate(Certificate certificate) {
		try {
			byte[] encoded = certificate.getEncoded();
			return javax.security.cert.X509Certificate.getInstance(encoded);
		} catch (java.security.cert.CertificateEncodingException | javax.security.cert.CertificateException e) {
		}
		return null;
	}

	/* 
	 * use the RDN with the wanted oid on the certificates instead
	 */
	public static String getRd(String dn, String name) {
		LdapName ldapDN;
		try {
			ldapDN = new LdapName(dn);
		} catch (InvalidNameException e) {
			logger.warn("Invalid DN: " + dn, e);
			return null;
		}
		for (Rdn rdn : ldapDN.getRdns()) {
			if (rdn.getType().equalsIgnoreCase(name)) {
				return (String) rdn.getValue();
			}
		}
		return null;
	}
	
	/**
	 * Extract common name from a given X500Principal. If this fails, null is
	 * returned.
	 * 
	 * @param x500Principal
	 *            reference to principle to parse; must not be null.
	 * @return common name as String
	 */
	public static String extractCommonNameFrom(X500Principal x500Principal) {

		assert x500Principal != null : "must not be null";

		try {
			String[] rdNs = new Name(x500Principal.getEncoded()).getRDNs(ObjectID.commonName);
			return (rdNs != null && rdNs.length > 0) ? rdNs[0] : null;

		} catch (CodingException e) {
			return null;
		}
	}

	/**
	 * Extract common name from a given subject DN name . If its null, null is
	 * returned.
	 * 
	 * @param String
	 *            subjctDN to parse; must not be null.
	 * @return common name as String
	 */
	public static String extractCommonNameFrom(String subjectDN) {
		assert subjectDN != null : "must not be null";

		X500Principal princ = new X500Principal(subjectDN);
		return extractCommonNameFrom(princ);
	}
}
