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
public class CertificateAuthorityReferenceTest extends TestCase {

	/**
	 * reference value for CAR as set in the reference test data
	 */
	private String carValue = "200909231102475153221824";

	/**
	 * reference test data file
	 */
	private File referenceCARFile;

	/**
	 * contains the der encoded car structure read from reference data file
	 */
	private byte[] derEncodedCAR;
	

	/**
	 * loading reference data
	 */
	public void setUp() {

		FileInputStream fis = null;
		
		referenceCARFile = new File(
				"testdata/cvcertificates/certificateauthorityreference/car.der");

		try {
			fis = new FileInputStream(referenceCARFile);
		} catch (FileNotFoundException e) {
			fail(e.getMessage());
		}

		derEncodedCAR = new byte[(int) referenceCARFile.length()];
		try {
			fis.read(derEncodedCAR);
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

		CertificateAuthorityReference car = new CertificateAuthorityReference();
		car.setCARValue("200909231102475153221824");
		assertEquals(carValue, car.getCARValue());
		assertEquals(carValue, (String)car.getValue());
		
		assertTrue(Arrays.equals(derEncodedCAR, car.getEncoded()));
	}
	
	/**
	 * tests the constructor based creation and compares it against the reference data 
	 * holding the same information/value. Additionally the encoding
	 * of the testdata is tested.
	 */
	public void testConstructorBasedCreationAndEncoding(){
		
		CertificateAuthorityReference car = new CertificateAuthorityReference("200909231102475153221824");
		assertEquals(carValue, car.getCARValue());
		assertEquals(carValue, (String)car.getValue());
		
		assertTrue(Arrays.equals(derEncodedCAR, car.getEncoded()));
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
		ASN.register(CertificateAuthorityReference.private_type,
				CertificateAuthorityReference.class);

		FileInputStream fis = new FileInputStream(this.referenceCARFile);		
		
		CertificateAuthorityReference car = new CertificateAuthorityReference(fis);
		
		assertEquals(carValue, car.getCARValue());
		assertEquals(carValue, (String)car.getValue());
		
		assertTrue(Arrays.equals(derEncodedCAR, car.getEncoded()));
	}
}
