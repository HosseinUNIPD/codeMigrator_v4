package com.kobil.ssms.kernel.logic.licencing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.junit.Test;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import iaik.x509.X509Certificate;

/**
 * 
 * This test class contains test cases for {@link LicenceUtils}.
 * 
 * @author Christian Valentin
 *
 */
public class LicenceUtilsTest {
	
	@Test
	public void licenceCheckSchemaSucessfully() {
		
		try {
			LicenceUtils.checkLicenceSchema(new FileInputStream("testdata/licencing/licence_6.xml"));
		} catch(Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
		
		for(int i = 9; i < 23; i++) {
			
			try {
				LicenceUtils.checkLicenceSchema(new FileInputStream("testdata/licencing/licence_" + i + ".xml"));
			} catch(Exception e) {
				e.printStackTrace();
				fail("Error at file: testdata/licencing/licence_" + i + ".xml" + e.getMessage());
			}
		}
	}
	
	@Test
	public void licenceCheckSchemaFailed() {
		
		try {
			LicenceUtils.checkLicenceSchema(new FileInputStream("testdata/licencing/licence_6_invalid_schema.xml"));
		} catch(Exception e) {
			assert(e != null);
			return;
		}
		fail("Exception expected.");
	}
	
	@Test
	public void licenceVerificationSuccessfully() throws Exception {
		
		X509Certificate licSigner = new X509Certificate(new FileInputStream("testdata/licencing/test-ssms-root-ca.crt"));
		File lic = new File("testdata/licencing/licence_6.xml");
	    InputStream is = new FileInputStream(lic);
		assertTrue(LicenceUtils.verifySignature(licSigner, is));
		
		for(int i = 9; i < 23; i++) {
			
			try {
				LicenceUtils.checkLicenceSchema(new FileInputStream("testdata/licencing/licence_" + i + ".xml"));
			} catch(Exception e) {
				e.printStackTrace();
				fail("Error at file: testdata/licencing/licence_" + i + ".xml" + e.getMessage());
			}
		}
	}
	
	@Test
	public void licenceVerificationFailedWrongPublicKey() throws Exception {
		
		X509Certificate licSigner = new X509Certificate(new FileInputStream("testdata/licencing/prod-ssms-root-ca.crt"));
		
		File lic = new File("testdata/licencing/licence_6.xml");
		InputStream is = new FileInputStream(lic);
		assertFalse(LicenceUtils.verifySignature(licSigner, is));
	}
	
	@Test
	public void licenceVerificationFailedInvalidSignature() throws Exception {
		
		X509Certificate licSigner = new X509Certificate(new FileInputStream("testdata/licencing/test-ssms-root-ca.crt"));
		
		File lic = new File("testdata/licencing/licence_invalidSignature.xml");
		InputStream is = new FileInputStream(lic);
		assertFalse(LicenceUtils.verifySignature(licSigner, is));
	}
	
	@Test
	public void createLicenceComponentsInfoObjects() throws FileNotFoundException, SAXException, IOException, ParserConfigurationException {
		
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();

		dbf.setNamespaceAware(true);

		Document document = dbf.newDocumentBuilder().parse(
				new FileInputStream("testdata/licencing/licence_6.xml"));
		
		List<LicenceComponent> componentInfoObjects = LicenceUtils.getComponentList(document);
		
		assertEquals(2, componentInfoObjects.size());
		
		assertEquals(1, componentInfoObjects.get(0).getRestrictions().length);
		
		RestrictionInfoObject ri = componentInfoObjects.get(0).getRestrictions()[0];
		
		assertEquals("assignedTokens", ri.getRestrictionName());
		assertEquals("100", ri.getRestrictionValue());
	}
}
