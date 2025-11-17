package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import iaik.asn1.ASN;
import iaik.asn1.ASN1Object;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.SEQUENCE;

/**
 * Helper class for verifying certificate content. 
 * 
 * @author Marcus Lippert
 */
public class CertificateTestUtils {
	private static final String MESSAGE_FORMAT = "%s Item %s ";

	private CertificateTestUtils() {
		// avoid illegal instantiation
	}

	/** 
	 * Helper that converts {@link Date} objects to {@link ZonedDateTime}, assuming 
	 * that the date was created in the system default timezone.
	 * 
	 * @param date
	 * @return
	 */
	public static final ZonedDateTime dateToDefaultZonedDateTime(Date date) {
		return ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
	}

	/**
	 * Verifies that validity of a certificate is correct and correctly encoded. This includes omitting fractional seconds, 
	 * when verifying. 
	 * 
	 * @param expectedNotBefore ZonedDateTime so that it can safely be converted to GMT+0
	 * @param expectedNotAfter ZonedDateTime so that it can safely be converted to GMT+0
	 * @param encodedCertificate binary DER representation of the certificate 
	 * @throws CodingException in case the encoding is wrong
	 */
	public static final void assertCorrectValidity(String message, ZonedDateTime expectedNotBefore, ZonedDateTime expectedNotAfter,
			byte[] encodedCertificate) throws CodingException {
		SEQUENCE validity = unwrapValiditySequence(encodedCertificate);

		assertDateIsCorrect(String.format(MESSAGE_FORMAT, message, "notBefore"), expectedNotBefore,
				validity.getComponentAt(0));
		assertDateIsCorrect(String.format(MESSAGE_FORMAT, message, "notAfter"), expectedNotAfter,
				validity.getComponentAt(1));
	}

	/**
	 * parses certificate and returns the SEQUENCE representing the validity period
	 * @param encodedCertificate
	 * @return SEQUENCE representing the validity period
	 * @throws CodingException
	 */
	private static SEQUENCE unwrapValiditySequence(byte[] encodedCertificate) throws CodingException {
		SEQUENCE aCert = (SEQUENCE)DerCoder.decode(encodedCertificate);
		SEQUENCE tbs = (SEQUENCE)aCert.getComponentAt(0);
		ASN tbsFirstEntryType  = tbs.getComponentAt(0).getAsnType();
		
		int posValidity;
		if (tbsFirstEntryType.getTagClass() == ASN.CONTEXT_SPECIFIC && tbsFirstEntryType.getTag() == 0) {
			// we have version explicitly encoded, so one more to skip
			posValidity = 4;
		} else {
			posValidity = 3;
		}
		
		SEQUENCE validity = (SEQUENCE)tbs.getComponentAt(posValidity);
		return validity;
	}
	
	public static final void assertCorrectValidityEncoding(String message, byte[] encodedCertificate) throws CodingException {
		SEQUENCE validity = unwrapValiditySequence(encodedCertificate);
		
		assertDateIsCorrectlyEncoded(String.format(MESSAGE_FORMAT, message, "notBefore"),
				validity.getComponentAt(0));
		assertDateIsCorrectlyEncoded(String.format(MESSAGE_FORMAT, message, "notAfter"),
				validity.getComponentAt(1));

	}

	/**
	 * check one date component has correct value and is correctly encoded.
	 * 
	 * @param message
	 * @param expectedDate
	 * @param comp
	 */
	private static final void assertDateIsCorrect(String message, ZonedDateTime expectedDate, ASN1Object comp) {
		DateTimeFormatter utcFormat = DateTimeFormatter.ofPattern("yyMMddHHmmssX");
		DateTimeFormatter generalizedTimeFormat = DateTimeFormatter.ofPattern("yyyyMMddHHmmssX");
		if (ASN.UTCTime.equals(comp.getAsnType())) {
			assertFalse(message + " UTCtime must not contain fractional seconds.",
					((String) comp.getValue()).contains("."));
			assertEquals("notBefore must have correct value.",
					expectedDate.withZoneSameInstant(ZoneOffset.UTC).format(utcFormat), comp.getValue());
		} else if (ASN.GeneralizedTime.equals(comp.getAsnType())) {
			assertFalse(message + " GeneralizedTime must not contain fractional seconds.",
					((String) comp.getValue()).contains("."));
			assertEquals("notBefore must have correct value.",
					expectedDate.withZoneSameInstant(ZoneOffset.UTC).format(generalizedTimeFormat),
					comp.getValue());
		} else {
			fail(message + " must be UTCTime or GeneralizedTime");
		}
	}
	
	/**
	 * check one date component has correct value and is correctly encoded.
	 * 
	 * @param message
	 * @param expectedDate
	 * @param comp
	 */
	private static final void assertDateIsCorrectlyEncoded(String message, ASN1Object comp) {
		if (ASN.UTCTime.equals(comp.getAsnType())) {
			assertFalse(message + " UTCtime must not contain fractional seconds.",
					((String) comp.getValue()).contains("."));
		} else if (ASN.GeneralizedTime.equals(comp.getAsnType())) {
			assertFalse(message + " GeneralizedTime must not contain fractional seconds.",
					((String) comp.getValue()).contains("."));
		} else {
			fail(message + " must be UTCTime or GeneralizedTime");
		}
	}
}
