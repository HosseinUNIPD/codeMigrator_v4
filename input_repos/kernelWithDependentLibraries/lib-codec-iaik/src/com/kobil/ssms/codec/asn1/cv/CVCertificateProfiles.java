package com.kobil.ssms.codec.asn1.cv;

import java.util.NoSuchElementException;

/**
 * This enumeration class defines the profiles a cv certificate can have. 
 * 
 * @author Christian Valentin
 *
 */
public enum CVCertificateProfiles {
	
	CV_ROOT(0), 
	CV_CA(1),
	CV_PROFILE_SIGNER(2),
	CV_RECOVERY_KEY(3),
	CV_CARD_SCRIPT_SIGNER(4),
	CV_ASM_CA(5);

	private int value;

	private CVCertificateProfiles(final int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}

	public static CVCertificateProfiles parse(final int value) throws NoSuchElementException {

		if (value == CV_ROOT.getValue()) {
			return CV_ROOT;
		} else if (value == CV_CA.getValue()) {
			return CV_CA;
		} else if (value == CV_RECOVERY_KEY.getValue()) {
			return CV_RECOVERY_KEY;
		} else if (value == CV_PROFILE_SIGNER.getValue()) {
			return CV_PROFILE_SIGNER;
		} else if (value == CV_ASM_CA.getValue()) {
			return CV_ASM_CA;
		}

		throw new NoSuchElementException("Unknown value: " + value);
	}	
}
