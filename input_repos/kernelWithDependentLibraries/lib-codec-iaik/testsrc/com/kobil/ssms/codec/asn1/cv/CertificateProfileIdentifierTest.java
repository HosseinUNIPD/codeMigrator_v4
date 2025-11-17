package com.kobil.ssms.codec.asn1.cv;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;

import junit.framework.TestCase;

/**
 * Class for testing the CertificateProfileIdentifier TLV class.
 * 
 * Christian Valentin
 *
 */
public class CertificateProfileIdentifierTest extends TestCase {

	/**
	 * reference cpi value
	 */
	private byte cpiValueOK = 1;

	/**
	 * reference test data file
	 */
	private File referenceCPIFile;

	/**
	 * contains the der encoded car structure read from reference data file
	 */
	private byte[] derEncodedCPI;

	/**
	 * loading the reference structure from a reference file.
	 */
	public void setUp() {

		FileInputStream fis = null;

		referenceCPIFile = new File(
				"testdata/cvcertificates/certificateprofileidentifier/cpi.der");

		try {
			fis = new FileInputStream(referenceCPIFile);
		} catch (FileNotFoundException e) {
			fail(e.getMessage());
		}

		derEncodedCPI = new byte[(int) referenceCPIFile.length()];
		try {
			fis.read(derEncodedCPI);
		} catch (IOException e) {
			fail(e.getMessage());
		}
		try {
			fis.close();
		} catch (IOException e) {
			fail(e.getMessage());
		}
	}

	/**
	 * Tests the simple creation of an CPI object, setters, getters
	 * and the encoding. 
	 * @throws IOException
	 */
	public void testSimpleCration() throws IOException {

		CertificateProfileIdentifier cpi = new CertificateProfileIdentifier();
		cpi.setCPIValue(cpiValueOK);

		assertEquals(cpiValueOK, cpi.getCPIValue());
		assertEquals(cpiValueOK, ((Byte)cpi.getValue()).byteValue());
		
		assertTrue(Arrays.equals(derEncodedCPI, cpi.getEncoded()));
	}

	/**
	 * Tests the creation with a constructor setting the CPI value, 
	 * getters and the encoding.
	 */
	public void testConstructorBasedCreation() {

		CertificateProfileIdentifier cpi = new CertificateProfileIdentifier(
				cpiValueOK);

		assertEquals(cpiValueOK, cpi.getCPIValue());
		assertEquals(cpiValueOK, ((Byte)cpi.getValue()).byteValue());
		
		assertTrue(Arrays.equals(derEncodedCPI, cpi.getEncoded()));
	}
	
	/**
	 * Tests the creation of a CPI object by a constructor based on an 
	 * input stream (file), the getters, decoding and encoding. 
	 * @throws CodingException 
	 * @throws IOException 
	 * @throws FileNotFoundException 
	 */
	public void testStreamBasedCreationAndEncoding() throws FileNotFoundException, IOException, CodingException{
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		CertificateProfileIdentifier cpi = new CertificateProfileIdentifier(new FileInputStream(referenceCPIFile));

		
		assertEquals(cpiValueOK, cpi.getCPIValue());
		assertEquals(cpiValueOK, ((Byte)cpi.getValue()).byteValue());
		
		assertTrue(Arrays.equals(derEncodedCPI, cpi.getEncoded()));
	}
}
