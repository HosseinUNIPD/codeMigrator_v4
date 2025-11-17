package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Arrays;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.internalpki.x509.KeyStoreCreator;
import com.kobil.ssms.kernel.logic.internalpki.x509.SignerKeyPairInfoObject;
import com.kobil.ssms.kernel.logic.internalpki.x509.X509CertificateCreator;
import com.kobil.ssms.test.UnitTestUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.Name;
import iaik.asn1.structures.RDN;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.x509.X509Certificate;

/**
 * 
 * @author manuel
 * @author Christian Valentin
 *
 */
public class PKIUtilsTest {
	
	private static final String TEST_CN = "testCN";
	private static final String TEST_UID = "testUID";
	private static final String TEST_OU = "testOU";
	private static final String TEST_ORG = "testORG";
	private static final String TEST_COUNTRY = "DE";
	
	private PKCS12 p12;
	private KeyPair kp; 
	java.security.cert.X509Certificate referenceCert;

	@BeforeClass
	public static void ensureIaikIsInstalled() {
		UnitTestUtils.ensureIaikIsInstalled();
	}
	
	@Before
	public void setup() throws Exception {
		Name name = new Name();
		name.addRDN(new RDN(ObjectID.commonName, "TestCN"));
		kp = Utils.createRSAKeyPair(1024);
		p12 = KeyStoreCreator.createPKCS12(kp.getPrivate(), X509CertificateCreator.createRootCertificate(name, kp), "123456");
		
		try (InputStream inStream = new FileInputStream(
				"testdata/x509CertificateLogicCertificates/ssms-superadmin.crt")) {
			referenceCert = (java.security.cert.X509Certificate) CertificateFactory.getInstance("X.509")
					.generateCertificate(inStream);
		}
	}

	@Test
	public void extractPrivateKeyFromP12_p12Null() throws Exception {
		try {
			PKIUtils.extractPrivateKeyFromP12(null, "123456");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(PKIUtils.P12_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void extractPrivateKeyFromP12_passPhraseNull() throws Exception {
		try {
			PKIUtils.extractPrivateKeyFromP12(p12, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(PKIUtils.PASS_PHRASE_MUST_NOT_BE_NULL_OR_EMPTY, e.getMessage());
		}
	}
	
	@Test
	public void extractPrivateKeyFromP12_wrongPassPhrase() throws Exception {
		try {
			assertEquals(kp.getPrivate(), PKIUtils.extractPrivateKeyFromP12(p12, "1"));
			fail("PKCSException expected.");
		} catch (PKCSException e) {
			assertTrue("Error should denote that encryption was not possible.", e.getMessage().startsWith("Unable to decrypt PrivateKey!"));
		}
	}

	@Test
	public void extractPrivateKeyFromP12() throws Exception {
		try {
			assertEquals(kp.getPrivate(), PKIUtils.extractPrivateKeyFromP12(p12, "123456"));
		} catch (IOException e) {
			fail("Unexpected exception " + e);
		}
	}
	
	@Test
	public void loadX509CertificateFromFile() throws CertificateException, IOException {
		X509Certificate certFromFunction = PKIUtils.loadX509CertificateFromFile(new File("testdata/x509CertificateLogicCertificates/ssms-superadmin.crt"));
		assertEquals(true, Arrays.equals(referenceCert.getEncoded(), certFromFunction.getEncoded()));
	}
	
	@Test
	public void loadX509CertificateFromFile_invlidCertificate() throws CertificateException, IOException {
		try {
			PKIUtils.loadX509CertificateFromFile(new File("testdata/x509CertificateLogicCertificates/ssms-superadmin.p12"));
			fail("Exceptione expected.");
		} catch(CertificateException e) {
			assertTrue("Error should denote that there was an error decoding the certificate.", e.getMessage().startsWith("Certificate format error"));
		}

	}
	
	@Test
	public void loadX509CertificateFromFile_fileDoesNotExist() throws CertificateException, IOException {
		try {
			PKIUtils.loadX509CertificateFromFile(new File("testdata/x509CertificateLogicCertificates/dont_exist.crt"));
			fail("Exceptione expected.");
		} catch (FileNotFoundException e) {
			assertTrue("Error should denote which certificate file was affected.",
					e.getMessage().contains("dont_exist.crt"));
		}
	}
	
	@Test
	public void loadX509CertificateFromFile_fileIsNull() throws CertificateException, IOException {
		try {
			PKIUtils.loadX509CertificateFromFile(null);
			fail("Exceptione expected.");
		} catch(NullPointerException e) {
			assertEquals("File path must be provided.", e.getMessage());
		}
	}

	@Test
	public void createNameObject_CNisNull() throws CodingException {
		try {
			PKIUtils.createNameObject(null, "testOrgUnit", "testorg", "DE");
			fail("Exception expected.");
		} catch(NullPointerException e) {
			assertEquals("cn must not be null.", e.getMessage());
		}
	}

	@Test
	public void createNameObject_OrgIsNull() throws CodingException {
		try {
			PKIUtils.createNameObject("testcn", "testOrgUnit", null, "DE");
			fail("Exception expected.");
		} catch(NullPointerException e) {
			assertEquals("org must not be null.", e.getMessage());
		}
	}
	
	@Test
	public void createNameObject_CountryNull() {
		try {
			PKIUtils.createNameObject("testcn", "testOrgUnit", "testorg", null);
			fail("Exception expected.");
		} catch(CodingException e) {
			assertEquals("Missing ISO 3166 country-Code, country may not be null.", e.getMessage());
		}
	}
	
	@Test
	public void createNameObject_CNtooLong() {
		try {
			PKIUtils.createNameObject("testcn", "testOrgUnit", "testorg", "DEDE");
			fail("Exception expected.");
		} catch(CodingException e) {
			assertEquals("Invalid ISO 3166 country-Code, only 2 character codes allowed: DEDE.", e.getMessage());
		}	
	}
	
	@Test
	public void createNameObject_CountryWithNoLanguage() throws CodingException {
		assertEquals("AT", PKIUtils.createNameObject("testcn", "testOrgUnit", "testorg", "AT").getRDN(ObjectID.country));
	}
	
	@Test
	public void createNameObject_OptionalOrgUnitNull() throws CodingException {
		Name name = PKIUtils.createNameObject("testcn", null, "testorg", "DE");

		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertNull(name.getRDN(ObjectID.organizationalUnit));
		assertEquals("testorg", name.getRDN(ObjectID.organization));
		assertEquals("DE", name.getRDN(ObjectID.country));
	}
	
	@Test
	public void createNameObject_CountryToUpper() throws CodingException {
		Name name = PKIUtils.createNameObject("testcn", "testOrgUnit", "testorg", "de");
		
		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertEquals("testOrgUnit", name.getRDN(ObjectID.organizationalUnit));
		assertEquals("DE", name.getRDN(ObjectID.country));
		assertEquals("testorg", name.getRDN(ObjectID.organization));
	}
	
	@Test
	public void createNameObject() throws CodingException {
		Name name = PKIUtils.createNameObject("testcn", "testOrgUnit", "testorg", "DE");
		
		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertEquals("testOrgUnit", name.getRDN(ObjectID.organizationalUnit));
		assertEquals("DE", name.getRDN(ObjectID.country));
		assertEquals("testorg", name.getRDN(ObjectID.organization));			
	}
	
	@Test
	public void createNameObjectExplicitEncoding_CountryNull() {
		try {
			PKIUtils.createNameObject(PKIUtils.ASN1_STRING_TYPE_UTF8, "testcn", "testOrgUnit", "testorg", null, true);
			fail("Exception expected.");
		} catch(CodingException e) {
			assertEquals("Missing ISO 3166 country-Code, country may not be null", e.getMessage());
		}		
	}
	
	@Test
	public void createNameObjectExplicitEncoding_CountryInvalid() {
		try {
			PKIUtils.createNameObject(PKIUtils.ASN1_STRING_TYPE_UTF8, "testcn", "testOrgUnit", "testorg", "INVALIDCOUNTRY", true);
			fail("Exception expected.");
		} catch(CodingException e) {
			assertEquals("Invalid ISO 3166 country-Code, only 2 character codes allowed: INVALIDCOUNTRY", e.getMessage());
		}		
	}
	
	@Test
	public void createNameObjectExplicitEncoding_NoStringType() throws CodingException {
		try {
			PKIUtils.createNameObject(null, "testcn", "testOrgUnit", "testorg", "DE", true);
			fail("Exception expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("ASN1StringTypeString must not be null", e.getMessage());
		}
	}
	
	@Test
	public void createNameObjectExplicitEncoding_UnknownStringType() {
		try {
			PKIUtils.createNameObject("UNKNOWN", "testcn", "testOrgUnit", "testorg", "DE", true);
		} catch(CodingException e) {
			assertEquals("Unsupported ASN1 String encoding for Name RDNs UNKNOWN", e.getMessage());
		}
	}
	
	@Test
	public void createNameObjectExplicitEncoding_UTF8() throws CodingException {
		Name name = PKIUtils.createNameObject(PKIUtils.ASN1_STRING_TYPE_UTF8, "testcn", "testOrgUnit", "testorg", "DE", true);
		
		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertEquals("testOrgUnit", name.getRDN(ObjectID.organizationalUnit));
		assertEquals("DE", name.getRDN(ObjectID.country));
		assertEquals("testorg", name.getRDN(ObjectID.organization));					
	}
	
	@Test
	public void createNameObjectExplicitEncoding_PRINTABLE() throws CodingException {
		Name name = PKIUtils.createNameObject("PRINTABLE", "testcn", "testOrgUnit", "testorg", "DE", true);
		
		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertEquals("testOrgUnit", name.getRDN(ObjectID.organizationalUnit));
		assertEquals("DE", name.getRDN(ObjectID.country));
		assertEquals("testorg", name.getRDN(ObjectID.organization));					
	}
	
	@Test
	public void createNameObjectNoOrgUnit_CNisNull() throws CodingException {
		try {
			PKIUtils.createNameObject(null, "testorg", "DE");
			fail("Exception expetected.");
		} catch(NullPointerException e) {
			assertEquals("cn must not be null.", e.getMessage());
		}
	}
	
	@Test
	public void createNameObjectNoOrgUnit_OrgIsNull() throws CodingException {
		try {
			PKIUtils.createNameObject("testcn", null, "DE");
			fail("Exception expected.");
		} catch(NullPointerException e) {
			assertEquals("org must not be null.", e.getMessage());
		}
	}
	
	@Test
	public void createNameObjectNoOrgUnit_CountryIsNull() throws CodingException {
		try {
			PKIUtils.createNameObject("testcn", "testorg", null);
			fail("Exception expected.");
		} catch(CodingException e) {
			assertEquals("Missing ISO 3166 country-Code, country may not be null.", e.getMessage());
		}
	}
	
	@Test
	public void createNameObjectNoOrgUnit_CountryTooLong() throws CodingException {
		
		try {
			PKIUtils.createNameObject("testcn", "testorg", "DEDE");
			fail("Exception expected.");
		} catch(CodingException e) {
			assertEquals("Invalid ISO 3166 country-Code, only 2 character codes allowed: DEDE.", e.getMessage());
		}			
	}
	
	@Test
	public void createNameObjectNoOrgUnit_CountryToUpper() throws CodingException {
		Name name = PKIUtils.createNameObject("testcn", "testorg", "de");
		
		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertEquals("DE", name.getRDN(ObjectID.country));
		assertEquals("testorg", name.getRDN(ObjectID.organization));
	}
	
	@Test
	public void createNameObjectNoOrgUnit() throws CodingException {
		Name name = PKIUtils.createNameObject("testcn", "testorg", "DE");

		assertEquals("testcn", name.getRDN(ObjectID.commonName));
		assertNull("Organizational Unit must not be set", name.getRDN(ObjectID.organizationalUnit));
		assertEquals("DE", name.getRDN(ObjectID.country));
		assertEquals("testorg", name.getRDN(ObjectID.organization));
	}
	
	@Test
	public void extractSignerKeyData_keyStoreNull() throws FileNotFoundException, IOException, PKCSException {
		try {
			PKIUtils.extractSignerKeyData(null, "123456");
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals(PKIUtils.SIGNER_KEY_STORE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}
	
	@Test
	public void extractSignerKeyData_PassPhraseNull() throws FileNotFoundException, IOException, PKCSException {
		try {
			PKIUtils.extractSignerKeyData(p12, null);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals(PKIUtils.PASS_PHRASE_MUST_NOT_BE_NULL_OR_EMPTY, e.getMessage());
		}
	}
	
	@Test
	public void extractSignerKeyData() throws FileNotFoundException, IOException, PKCSException {
		PKCS12 p12 = new PKCS12(new FileInputStream("testdata/pkcs12/test-ssms-root-ca.p12"));
		X509Certificate certFromP12 = PKIUtils.loadCertificateFromPKCS12File(new File("testdata/pkcs12/test-ssms-root-ca.p12"), "123456".toCharArray());
		SignerKeyPairInfoObject skpio = PKIUtils.extractSignerKeyData(p12, "123456");

		assertNotNull(skpio);
		assertEquals(certFromP12, skpio.getSignerCertificate());
	}
	
	@Test
	public void testNameObjectBuilder_nullCN() throws CodingException {
		try {
			new PKIUtils.NameObjectBuilder(null, TEST_ORG, TEST_COUNTRY);
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("CN must not be null.", e.getMessage());
		}
	}

	@Test
	public void testNameObjectBuilder_nullOrg() {
		try {
			new PKIUtils.NameObjectBuilder(TEST_CN, null, TEST_COUNTRY);
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("Org must not be null.", e.getMessage());
		}
	}
	
	@Test
	public void testNameObjectBuilder_nullCountry() {
		try {
			new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, null);
			fail("Exception expected.");
		} catch (NullPointerException e) {
			assertEquals("Country must not be null.", e.getMessage());
		}
	}

	@Test
	public void testNameObjectBuilder_invalidCountryTooShort() {
		try {
			new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, "D").build();
			fail("Exception expected.");
		} catch (CodingException e) {
			assertEquals("Invalid ISO 3166 country-Code, only 2 character codes allowed: D", e.getMessage());
		}
	}

	@Test
	public void testNameObjectBuilder_invalidCountryTooLong() {
		try {
			new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, "DEU").build();
			fail("Exception expected.");
		} catch (CodingException e) {
			assertEquals("Invalid ISO 3166 country-Code, only 2 character codes allowed: DEU", e.getMessage());
		}
	}

	@Test
	public void testNameObjectBuilder_lowerCaseCountry() throws CodingException {
		Name name = new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, TEST_COUNTRY.toLowerCase()).build();
		assertEquals(TEST_CN, name.getRDN(ObjectID.commonName));
		assertNotNull(name.getRDN(ObjectID.userid));
		assertNull(name.getRDN(ObjectID.organizationalUnit));
		assertEquals(TEST_ORG, name.getRDN(ObjectID.organization));
		assertEquals(TEST_COUNTRY, name.getRDN(ObjectID.country));
	}
	
	@Test
	public void testNameObjectBuilder_omitUID() throws CodingException {
		Name name = new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, TEST_COUNTRY).omitUid(true).build();
		assertEquals(TEST_CN, name.getRDN(ObjectID.commonName));
		assertNull(name.getRDN(ObjectID.userid));
		assertNull(name.getRDN(ObjectID.organizationalUnit));
		assertEquals(TEST_ORG, name.getRDN(ObjectID.organization));
		assertEquals(TEST_COUNTRY, name.getRDN(ObjectID.country));
	}
	
	@Test
	public void testNameObjectBuilder_omitUIDWhileSet() throws CodingException {
		Name name = new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, TEST_COUNTRY).omitUid(true).addUid(TEST_UID).build();
		assertEquals(TEST_CN, name.getRDN(ObjectID.commonName));
		assertNull(name.getRDN(ObjectID.userid));
		assertNull(name.getRDN(ObjectID.organizationalUnit));
		assertEquals(TEST_ORG, name.getRDN(ObjectID.organization));
		assertEquals(TEST_COUNTRY, name.getRDN(ObjectID.country));
	}
	
	@Test
	public void testNameObjectBuilder_explicitUID() throws CodingException {
		Name name = new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, TEST_COUNTRY).addUid(TEST_UID).build();
		assertEquals(TEST_CN, name.getRDN(ObjectID.commonName));
		assertEquals(TEST_UID, name.getRDN(ObjectID.userid));
		assertNull(name.getRDN(ObjectID.organizationalUnit));
		assertEquals(TEST_ORG, name.getRDN(ObjectID.organization));
		assertEquals(TEST_COUNTRY, name.getRDN(ObjectID.country));
	}
	
	@Test
	public void testNameObjectBuilder_NotOmitUID() throws CodingException {
		Name name = new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, TEST_COUNTRY).omitUid(false).build();
		assertEquals(TEST_CN, name.getRDN(ObjectID.commonName));
		assertNotNull(name.getRDN(ObjectID.userid));
		assertNull(name.getRDN(ObjectID.organizationalUnit));
		assertEquals(TEST_ORG, name.getRDN(ObjectID.organization));
		assertEquals(TEST_COUNTRY, name.getRDN(ObjectID.country));
	}
	
	@Test
	public void testNameObjectBuilder_OrgUnit() throws CodingException {
		Name name = new PKIUtils.NameObjectBuilder(TEST_CN, TEST_ORG, TEST_COUNTRY).addOrgUnit(TEST_OU).build();
		assertEquals(TEST_CN, name.getRDN(ObjectID.commonName));
		assertNotNull(TEST_UID, name.getRDN(ObjectID.userid));
		assertEquals(TEST_OU, name.getRDN(ObjectID.organizationalUnit));
		assertEquals(TEST_ORG, name.getRDN(ObjectID.organization));
		assertEquals(TEST_COUNTRY, name.getRDN(ObjectID.country));
	}

	@Test
	public void generateSerialNumberFromTimeStampAndRandom() {
		for (int j = 0; j < 10000; j++) {
			BigInteger i = PKIUtils.generateSerialNumberFromTimeStampAndRandom();
			assertEquals(18, i.toString().length());
		}
	}
}


