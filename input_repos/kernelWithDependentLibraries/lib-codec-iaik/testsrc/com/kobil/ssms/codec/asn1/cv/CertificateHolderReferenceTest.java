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
 * 
 * @author Christian Valentin, FlexSecure GmbH
 *
 */
public class CertificateHolderReferenceTest extends TestCase {

	/**
	 * reference value for CAR as set in the reference test data
	 */
	private String chrValue = "200909231102475153221824";

	/**
	 * reference test data file
	 */
	private File referenceCHRFile;

	/**
	 * contains the der encoded car structure read from reference data file
	 */
	private byte[] derEncodedCHR;
	

	/**
	 * loads the reference structure from reference file.
	 */
	public void setUp() {

		FileInputStream fis = null;
		
		referenceCHRFile = new File(
				"testdata/cvcertificates/certificateholderreference/chr.der");

		try {
			fis = new FileInputStream(referenceCHRFile);
		} catch (FileNotFoundException e) {
			fail(e.getMessage());
		}

		derEncodedCHR = new byte[(int) referenceCHRFile.length()];
		try {
			fis.read(derEncodedCHR);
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
	 * tests the simple creation and compares it against the reference data 
	 * holding the same information/value. Additionally the encoding
	 * of the testdata is tested.
	 */
	public void testSimpleCreationAndEncoding() {

		CertificateHolderReference chr = new CertificateHolderReference();
		chr.setCHRValue("200909231102475153221824");
		assertEquals(chrValue, chr.getCHRValue());
		assertEquals(chrValue, (String)chr.getValue());
		
		assertTrue(Arrays.equals(derEncodedCHR, chr.getEncoded()));
	}
	
	/**
	 * tests the constructor based creation and compares it against the reference data 
	 * holding the same information/value. Additionally the encoding
	 * of the testdata is tested.
	 */
	public void testConstructorBasedCreationAndEncoding(){
		
		CertificateHolderReference chr = new CertificateHolderReference("200909231102475153221824");
		assertEquals(chrValue, chr.getCHRValue());
		assertEquals(chrValue, (String)chr.getValue());
		
		assertTrue(Arrays.equals(derEncodedCHR, chr.getEncoded()));
	}
	
	/**
	 * tests the creation of the CAR object based on
	 * the decoded reference data read from a stream.
	 * after the decode test the encoding is tested
	 * and compared to the original. 
	 * @throws CodingException 
	 * @throws IOException 
	 */
	public void testStreamBasedCreationAndEncoding() throws IOException, CodingException{
		ASN.register(CertificateHolderReference.private_type,
				CertificateHolderReference.class);
		FileInputStream fis = new FileInputStream(this.referenceCHRFile);		
		
		CertificateHolderReference chr = new CertificateHolderReference(fis);
		
		assertEquals(chrValue, chr.getCHRValue());
		assertEquals(chrValue, (String)chr.getValue());
		
		assertTrue(Arrays.equals(derEncodedCHR, chr.getEncoded()));
	}
}
