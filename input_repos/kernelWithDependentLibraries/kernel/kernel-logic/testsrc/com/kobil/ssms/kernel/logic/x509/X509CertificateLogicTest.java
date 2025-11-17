package com.kobil.ssms.kernel.logic.x509;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.math.BigInteger;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;

/**
 * 
 * This class contains test cases for the X509CertificateLogic.
 * 
 * @author Markus Alberstadt / Joachim Frank
 * 
 */
public class X509CertificateLogicTest {
	
	private static final String issuerDN = "issuer";
	private static final String certSerial = "1";
	private static final BigInteger bigInteger = new BigInteger("1");

	private X509CertificateLogic x509CertificateLogic = new X509CertificateLogic();

	@Test
	public void retrieveKeyAndSubjectDN_wrongUsage() {

		try {
			x509CertificateLogic.retrieveKeyAndSubjectDN(null);
			fail("Exception expected.");
		} catch (LogicLayerInternalErrorException e) {
			assertEquals("Cannot retrieve key and subjectDN for X509 certificate, profile is null.", e.getMessage());
		}
	}

	@Test
	public void isKernelX509CertificateAvailable_IssuerDnIsNull() {
		try {
			x509CertificateLogic.getKernelX509Certificate(null, certSerial);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "issuerDN must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void isKernelX509CertificateAvailable_IssuerDnIsEmpty() {
		try {
			x509CertificateLogic.getKernelX509Certificate("", certSerial);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "issuerDN must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void isKernelX509CertificateAvailable_CertSerialIsNull() {

		try {
			x509CertificateLogic.getKernelX509Certificate(issuerDN, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "certSerial must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void isKernelX509CertificateAvailable_CertSerialIsEmpty() {

		try {
			x509CertificateLogic.getKernelX509Certificate(issuerDN, "");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "certSerial must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void getX509Certificate_IssuerDnIsNull() {

		try {
			x509CertificateLogic.getX509Certificate(null, bigInteger);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Parameters must not be null", e.getMessage());
		}
	}

	@Test
	public void getX509Certificate_BigIntegerIsNull() {

		try {
			x509CertificateLogic.getX509Certificate(issuerDN, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Parameters must not be null", e.getMessage());
		}
	}

	@Test
	public void retrieveKernelX509Certificate_ProfileIsNull() throws Exception {

		try {
			x509CertificateLogic.retrieveKernelX509Certificate(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "profile must not be null", e.getMessage());
		}
	}

	@Test
	public void getKernelX509Certificates_ProfileIsNull() throws Exception {

		try {
			x509CertificateLogic.getKernelX509Certificates(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "profile must not be null", e.getMessage());
		}
	}

	@Test
	public void isCertificateAvailable_ProfileIsNull() throws Exception {

		try {
			x509CertificateLogic.isCertificateAvailable(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "profile must not be null", e.getMessage());
		}
	}

	@Test
	public void retrieveCertificate_ProfileIsNull() throws Exception {

		try {
			x509CertificateLogic.retrieveCertificate(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "profile must not be null", e.getMessage());
		}
	}
}