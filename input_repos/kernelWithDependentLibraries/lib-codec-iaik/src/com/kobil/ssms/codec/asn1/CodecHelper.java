package com.kobil.ssms.codec.asn1;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class CodecHelper {

	public static byte[] concatByteArray(byte[] b1, byte[] b2) {
		assert b1 != null : "b1 is null";
		assert b2 != null : "b2 is null";
		byte[] result = new byte[b1.length + b2.length];
		System.arraycopy(b1, 0, result, 0, b1.length);
		System.arraycopy(b2, 0, result, b1.length, b2.length);
		return result;
	}
}
