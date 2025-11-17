package com.kobil.ssms.kernel.logic.logic.util;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.cert.CertificateException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import jakarta.validation.constraints.NotNull;

import com.kobil.ssms.kernel.logic.logic.dbresources.LocaleUtils;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.SignerKeyPairInfoObject;
import com.kobil.utils.ValidationUtils;

import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.ObjectID;
import iaik.asn1.PrintableString;
import iaik.asn1.UTF8String;
import iaik.asn1.structures.AlgorithmID;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.CertificateBag;
import iaik.pkcs.pkcs12.KeyBag;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.x509.X509Certificate;

/**
 * pki/asn1 utilities
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class PKIUtils {

	private static final String MISSING_ISO_3166_COUNTRY_CODE_COUNTRY_MAY_NOT_BE_NULL = "Missing ISO 3166 country-Code, country may not be null.";

	static final String SIGNER_KEY_STORE_MUST_NOT_BE_NULL = "signerKeyStore must not be null";

	static final String PASS_PHRASE_MUST_NOT_BE_NULL_OR_EMPTY = "passPhrase must not be null or empty";

	static final String P12_MUST_NOT_BE_NULL = "p12 must not be null";

	/**
	 * OID for the SHA1WithRSA signature algorithm
	 */
	public static final AlgorithmID SHA1_WITH_RSA = new AlgorithmID(
			"1.2.840.113549.1.1.5", "sha1WithRSAEncryption", "SHA/RSA");
	
	/**
	 * OID for the SHA256WithRSA signature algorithm
	 */
	public static final AlgorithmID SHA256_WITH_RSA = new AlgorithmID(
			"1.2.840.113549.1.1.11", "sha256WithRSAEncryption", "SHA256/RSA");
	/**
	 * allowed length of serial numbers used for DNs
	 */
	public static final int SUBJECTDN_SERIALNUMBER_LENGTH = 10;
	
	/**
	 * constant for the Printable String type
	 */
	private static final String ASN1_STRING_TYPE_PRINTABLE = "PRINTABLE";
	
	/**
	 * constant for the UTF8 String type
	 */
	public static final String ASN1_STRING_TYPE_UTF8 = "UTF8";
	
	
	/**
	 * Can be used for creating {@link Name} objects.<br>
	 * Attributes 'commonName', 'organization', and 'country' are mandatory. 
	 */
	public static class NameObjectBuilder {
		private final String cn;
		private final String org;
		private final String country;

		private String orgUnit = null;
		private String uid = null;
		private boolean omitUid = false;

		/**
		 * Sets mandatory parameters for name object 
		 * 
		 * @param cn	common name
		 * @param org	organization
		 * @param country	country code
		 */
		public NameObjectBuilder(@NotNull String cn, @NotNull String org, @NotNull String country) {
			Objects.requireNonNull(cn, "CN must not be null.");
			Objects.requireNonNull(org, "Org must not be null.");
			Objects.requireNonNull(country, "Country must not be null.");

			this.cn = cn;
			this.org = org;
			this.country = country;
		}

		public NameObjectBuilder addOrgUnit(final String orgUnit) {
			this.orgUnit = orgUnit;
			return this;
		}

		public NameObjectBuilder addUid(final String uid) {
			this.uid = uid;
			return this;
		}
		
		/**
		 * @param omitUid <br>
		 * If true, field 'uid' is not set. <br>
		 * If false, field 'uid' is set with
		 * <li>value as provided by method {@link #addUid(String)}, or
		 * <li>random value if no uid was provided
		 * <p>
		 * Default is false.
		 */
		public NameObjectBuilder omitUid(final boolean omitUid) {
			this.omitUid = omitUid;
			return this;
		}

		/**
		 * Creates ASN1 name object {@link Name} based on the given date that were set before.
		 * <p>
		 * Note that, if field 'uid' is marked as to be set (default), but no uid were set explicitly, a random value for that field is generated. 
		 * 
		 * @return
		 * 	ASN1 name object based on given data
		 * @throws CodingException
		 * 	if provided country code is not conform to ISO 3166 (2 character code)
		 */
		public Name build() throws CodingException {
			Name subjectDN = new Name();

			UTF8String commonName = new UTF8String(cn);
			UTF8String organization = new UTF8String(org);

			String tempCountry = country.toUpperCase();
			if (LocaleUtils.isValidCountryCode(tempCountry) == false) {
				throw new CodingException("Invalid ISO 3166 country-Code, only 2 character codes allowed: " + tempCountry);
			}

			PrintableString countryCode = new PrintableString(tempCountry);
			subjectDN.addRDN(ObjectID.country, countryCode);

			subjectDN.addRDN(ObjectID.organization, organization);

			if (orgUnit != null) {
				UTF8String organizationalUnit = new UTF8String(orgUnit);
				subjectDN.addRDN(ObjectID.organizationalUnit, organizationalUnit);
			}
			
			if (omitUid == false) {
				if (uid == null) {
					uid = RandomUtils.generateRandomAlphaNumericString(SUBJECTDN_SERIALNUMBER_LENGTH);
				}
				subjectDN.addRDN(ObjectID.userid, new UTF8String(uid));
			}

			subjectDN.addRDN(ObjectID.commonName, commonName);
			
			return subjectDN;
		}
	}
	
	/**
	 * creates a name object containing common name, organization and country
	 * code. cn and org. are encoded as UTF8 Strings, country code is coded as
	 * printable.
	 * 
	 * @param String cn, common name attribute
	 * @param String org, organization attribute
	 * @param String country, country code attribute
	 * @return Name
	 */
	public static Name createNameObject(String cn, String org, String country)
			throws CodingException {
	
		return createNameObject(cn, null, org, country);
	}

	/**
	 * creates a X501 Name object
	 * @param String cn, common name attribute
	 * @param String orgUnit, organizational unit attribute
	 * @param String org, organization attribute
	 * @param String country, country code attribute
	 * @return Name
	 * @throws CodingException
	 */
	public static Name createNameObject(String cn, String orgUnit, String org, String country) throws CodingException {
		Objects.requireNonNull(cn, "cn must not be null.");
		Objects.requireNonNull(org, "org must not be null.");

		Name subjectDN = new Name();
	
		UTF8String commonName = new UTF8String(cn);
		UTF8String organization = new UTF8String(org);
		if (country == null) {
            throw new CodingException(MISSING_ISO_3166_COUNTRY_CODE_COUNTRY_MAY_NOT_BE_NULL);
        }
		String tempCountry = country.toUpperCase();
        if (LocaleUtils.isValidCountryCode(tempCountry) == false) {
			throw new CodingException(
					"Invalid ISO 3166 country-Code, only 2 character codes allowed: " + tempCountry + ".");
        }

		PrintableString countryCode = new PrintableString(tempCountry);
		subjectDN.addRDN(ObjectID.country, countryCode);
		
		subjectDN.addRDN(ObjectID.organization, organization);
		
		if(orgUnit != null){
			UTF8String organizationalUnit = new UTF8String(orgUnit);
			subjectDN.addRDN(ObjectID.organizationalUnit, organizationalUnit);
		}
		
		subjectDN.addRDN(ObjectID.userid, new UTF8String(RandomUtils.generateRandomAlphaNumericString(SUBJECTDN_SERIALNUMBER_LENGTH)));
		
		subjectDN.addRDN(ObjectID.commonName, commonName);
	
		return subjectDN;
	}

	/**
	 * 
	 * @param ASN1StringTypeString
	 * @param cn
	 * @param orgUnit
	 * @param org
	 * @param country
	 * @return
	 * @throws CodingException
	 */
	public static Name createNameObject(String ASN1StringTypeString, String cn, String orgUnit, String org, String country) throws CodingException {
		
		return createNameObject(ASN1StringTypeString, cn, orgUnit, org, country, true);
	}
	
	public static Name createNameObject(String cn, String orgUnit, String org, String country, boolean setAutoUID) throws CodingException {
		// why  there is no null check for cn and org? Is this a valid option for returned Name object? In other methods they get validated for not being null
		if (country == null) {
            throw new CodingException("Missing ISO 3166 country-Code, country may not be null");
        }		
		UTF8String commonName = null;
		UTF8String organization = null;
	
		commonName = new UTF8String(cn);
		organization = new UTF8String(org);

		String tempCountry = country.toUpperCase();
        if (LocaleUtils.isValidCountryCode(tempCountry) == false) {
            throw new CodingException("Invalid ISO 3166 country-Code, only 2 character codes allowed: " + tempCountry);
        }
        
		PrintableString countryCode = new PrintableString(tempCountry);
		
		Name result = new Name();
		result.addRDN(ObjectID.country, countryCode);
		result.addRDN(ObjectID.organization, organization);
	
		if(orgUnit != null){
			UTF8String organizationalUnit = new UTF8String(orgUnit);
			result.addRDN(ObjectID.organizationalUnit, organizationalUnit);
		}
	
		if(setAutoUID) {
			result.addRDN(ObjectID.userid, new UTF8String(RandomUtils.generateRandomAlphaNumericString(SUBJECTDN_SERIALNUMBER_LENGTH)));
		}
	
		result.addRDN(ObjectID.commonName, commonName);
	
		return result;
	}
	
	// TODO: Since the valid ASN1StringTypeString parameter are constants, why not use an enum instead?
	/**
	 * 
	 * @param ASN1StringTypeString
	 * @param cn
	 * @param orgUnit
	 * @param org
	 * @param country - mandatory not null
	 * @param setAutoUID
	 * @return
	 * @throws CodingException in case country is null, ASN1StringTypeString is not supported
	 * <br> IllegaArgumentException - if parameter ASN1StringTypeString, cn, org are not null or empty
	 */
	public static Name createNameObject(String ASN1StringTypeString, String cn, String orgUnit, String org, String country, boolean setAutoUID) throws CodingException {

		ValidationUtils.validateNonEmptyString(ASN1StringTypeString, "ASN1StringTypeString must not be null");
		ValidationUtils.validateNonEmptyString(cn, "cn must not be null");
		ValidationUtils.validateNonEmptyString(org, "org must not be null");
		if (country == null) {
            throw new CodingException("Missing ISO 3166 country-Code, country may not be null");
        }		
		UTF8String commonName = null;
		UTF8String organization = null;
	
		if(PKIUtils.ASN1_STRING_TYPE_PRINTABLE.equalsIgnoreCase(ASN1StringTypeString)){
			commonName = new UTF8String(cn);
			organization = new UTF8String(org);
		} else if(PKIUtils.ASN1_STRING_TYPE_UTF8.equalsIgnoreCase(ASN1StringTypeString)){
			commonName = new UTF8String(cn);
			organization = new UTF8String(org);
		} else {
			throw new CodingException("Unsupported ASN1 String encoding for Name RDNs "+ASN1StringTypeString);
		}

		String tempCountry = country.toUpperCase();
        if (LocaleUtils.isValidCountryCode(tempCountry) == false) {
            throw new CodingException("Invalid ISO 3166 country-Code, only 2 character codes allowed: " + tempCountry);
        }

		PrintableString countryCode = new PrintableString(tempCountry);
		
		Name result = new Name();
		result.addRDN(ObjectID.country, countryCode);
		result.addRDN(ObjectID.organization, organization);
	
		if(orgUnit != null){
			UTF8String organizationalUnit = new UTF8String(orgUnit);
			result.addRDN(ObjectID.organizationalUnit, organizationalUnit);
		}
	
		if(setAutoUID) {
			result.addRDN(ObjectID.userid, new UTF8String(RandomUtils.generateRandomAlphaNumericString(PKIUtils.SUBJECTDN_SERIALNUMBER_LENGTH)));
		}
	
		result.addRDN(ObjectID.commonName, commonName);
	
		return result;
	}
	
	/**
	 * creates a X501 Name object with cn and orgUnit UTF8 encoded
	 * @param String cn, common name attribute
	 * @param String orgUnit, organizational unit attribute
	 * @param String org, organization attribute
	 * @param String country, country code attribute
	 * @return Name
	 * @throws CodingException
	 */
	public static Name createUTF8NameObject(String cn, String orgUnit, String org, String country) throws CodingException {
	
		return createNameObject(PKIUtils.ASN1_STRING_TYPE_UTF8, cn, null, org, country);
	}

	/**
	 * Creates a SignerKeyPairInfoObject containing certificates and key of the 
	 * PKCS#12.
	 * @param PKCS12 signerKeyStorem key store contains a private key and a certificate
	 * @param String passPhrase, phass phrase to access the p12 key store
	 * @return SignerKeyPairInfoObject
	 * @throws PKCSException
	 */
	public static SignerKeyPairInfoObject extractSignerKeyData(
			PKCS12 signerKeyStore, String passPhrase) throws PKCSException {

		ValidationUtils.validateNotNull(signerKeyStore, SIGNER_KEY_STORE_MUST_NOT_BE_NULL);
		ValidationUtils.validateNonEmptyString(passPhrase, PASS_PHRASE_MUST_NOT_BE_NULL_OR_EMPTY);

		//this has to be done cause the decryption of a p12 
		//alters the source object persistent !
		PKCS12 copyOfSigner = null;
		InputStream is = null;

		try {
			is = new ByteArrayInputStream(DerCoder.encode((signerKeyStore.toASN1Object())));
			copyOfSigner = new PKCS12(is);
		} catch (IOException e){
			throw new PKCSException("Could not decode signer p12" + e.getMessage());
	    } finally {
	    	StreamUtils.close(is);
	    }
		
		copyOfSigner.decrypt(passPhrase.toCharArray());
		return new SignerKeyPairInfoObject(copyOfSigner.getKeyBags()[0]
				.getPrivateKey(), copyOfSigner.getCertificateBags()[0]
				.getCertificate());
	}

	/**
	 * Creates a BigInteger consists out of a time stamp (YYMMDDhhmmssttt) and a 3 digit long random number)
	 * 
	 * @return BigInteger
	 */
	public static BigInteger generateSerialNumberFromTimeStampAndRandom() {
		StringBuilder builder = new StringBuilder();
		builder.append(generateCurrentTimeStampString());
		builder.append(RandomUtils.generateRandomNumberString(3));
		return new BigInteger(builder.toString());
	}	
	
	
	public static String generateCurrentTimeStampString() {
		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		StringBuilder builder = new StringBuilder();
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.YEAR) - 2000, 2));
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.MONTH) + 1, 2));
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.DAY_OF_MONTH), 2));
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.HOUR_OF_DAY), 2));
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.MINUTE), 2));
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.SECOND), 2));
		builder.append(StringUtils.addLeadingZeros(date.get(Calendar.MILLISECOND), 3));
		return builder.toString();
	}
	
	/**
	 * 
	 * @param path
	 * @return
	 * @throws IOException
	 * @throws CertificateException
	 */
	public static X509Certificate loadX509CertificateFromFile(File path) throws IOException, CertificateException {
		Objects.requireNonNull(path, "File path must be provided.");
		FileInputStream fis = null;
		X509Certificate cert = null;
		try {
			fis = new FileInputStream(path);
			cert = new X509Certificate(fis);
		} finally {
			StreamUtils.close(fis);
		}

		return cert;
	}

	public static X509Certificate loadCertificateFromPKCS12File(
			final File file, char[] password) throws IOException,
			PKCSException {
	
		InputStream is = null;
		try {
			is = new FileInputStream(file);
			PKCS12 p12 = new PKCS12(is);
			p12.decrypt(password);
			CertificateBag[] certBags = p12.getCertificateBags();
			X509Certificate cert = certBags[0].getCertificate();
	
			return cert;
		} finally {
			StreamUtils.close(is);
		}
	}
	
	/**
	 * Extracts the first found X509 certificate from P12
	 * The copy of the parameter @param p12 is done because
	 * the decrypt function alters the original object !
	 * 
	 * @param p12 (mandatory)
	 * @param password (mandatory)
	 * @return X509Certificate first X509 certificate found in p12's certificate bag.
	 * @throws IOException
	 * @throws PKCSException
	 */
	public static X509Certificate getCertificateFromPKCS12File(
			final PKCS12 p12, char[] password) throws IOException,
			PKCSException {
	
		if(p12 == null) {
			throw new IllegalArgumentException("Parameter for p12 must not be null.");
		}
		
		if(password == null) {
			throw new IllegalArgumentException("Parameter for password must not be null.");
		}
		
		InputStream is = null;
		try {
			is = new ByteArrayInputStream(DerCoder.encode(p12.toASN1Object()));
			PKCS12 tmpP12 = new PKCS12(is);
			tmpP12.decrypt(password);
			CertificateBag[] certBags = tmpP12.getCertificateBags();
			X509Certificate cert = certBags[0].getCertificate();
	
			return cert;
		} finally {
			StreamUtils.close(is);
		}
	}

	/**
	 * extracts the first private key found in the p12.
	 * @param p12 (not null)
	 * @param passPhrase (not null)
	 * @return PrivateKey from P12
	 * @throws PKCSException 
	 * @throws NoKeyFoundException 
	 * @throws ToManyKeysFoundException 
	 * @throws IOException 
	 */
	// FIXME: passPhrase should be a char[] instead 
	public static PrivateKey extractPrivateKeyFromP12(PKCS12 p12, String passPhrase) throws PKCSException, IOException{

		ValidationUtils.validateNotNull(p12, P12_MUST_NOT_BE_NULL);
		ValidationUtils.validateNonEmptyString(passPhrase, PASS_PHRASE_MUST_NOT_BE_NULL_OR_EMPTY);

		// this clone has to be done since the decrypt function changes the object state
		PKCS12 tmpP12 = new PKCS12(new ByteArrayInputStream(DerCoder.encode(p12.toASN1Object())));
		tmpP12.decrypt(passPhrase.toCharArray());
		
		KeyBag[] keys = tmpP12.getKeyBags();
		if (keys == null || keys.length <= 0) {
			throw new IOException("No key found in pkcs12.");
		}
		
		if (keys.length > 1) {
			throw new PKCSException("Too many keys found in p12. Expected 1, found " + keys.length);
		}
		
		return keys[0].getPrivateKey();
	}	
	
	/**
	 * Parses subject DN and returns a map containing information for each name attribute.
	 * <p>
	 * The enum {@link com.kobil.ssms.kernel.logic.util.PKIUtils.NameAttributeTypes} is used for keys.
	 * 
	 * @param subjectDN
	 * @return
	 * 	A map that contains key-value pairs for parsed RDN's. 
	 * @throws InvalidNameException
	 */
	public static Map<ObjectID, String> parseSubjectDN(String subjectDN) throws InvalidNameException {
		
		Map<ObjectID, String> map = new HashMap<ObjectID, String>(5);
		
		LdapName ln = null;
		ln = new LdapName(subjectDN);

		for (Rdn rdn : ln.getRdns()) {
			if (rdn.getType().equalsIgnoreCase(ObjectID.commonName.getShortName())) {
				map.put(ObjectID.commonName, (String) rdn.getValue());
			}
			if (rdn.getType().equalsIgnoreCase(ObjectID.userid.getShortName())) {
				map.put(ObjectID.userid, (String) rdn.getValue());
			}
			if (rdn.getType().equalsIgnoreCase(ObjectID.organizationalUnit.getShortName())) {
				map.put(ObjectID.organizationalUnit, (String) rdn.getValue());
			}
			if (rdn.getType().equalsIgnoreCase(ObjectID.organization.getShortName())) {
				map.put(ObjectID.organization, (String) rdn.getValue());
			}
			if (rdn.getType().equalsIgnoreCase(ObjectID.country.getShortName())) {
				map.put(ObjectID.country, (String) rdn.getValue());
			}
		}
		
		return map;
	}

}
	


