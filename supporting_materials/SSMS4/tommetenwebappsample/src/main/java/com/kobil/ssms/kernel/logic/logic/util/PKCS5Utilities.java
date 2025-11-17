package com.kobil.ssms.kernel.logic.logic.util;

import java.util.Arrays;

/**
 * This class contains functions that help the handling with PKCS#5 functionality.
 * 
 * @author Christian Valentin, Kobil Group
 *
 */
public class PKCS5Utilities {
	
	private PKCS5Utilities() {
		//don't use constructor
	}

	/**
	 * Creates a salt value from the first @param saltLength bytes of the string @param message. 
	 * @param saltLength
	 * @param message
	 * @throws IllegalArgumentException if the parameters were wrong, like empty message, saltLength > message size.
	 */
	public static byte[] generateSalt(int saltLength, String message) throws IllegalArgumentException {
		
		if(message == null || message.length() <= 0){
			throw new IllegalArgumentException("Parameter message must not be null/empty.");
		}
		
		if(saltLength <= 0){
			throw new IllegalArgumentException("Parameter saltLength must be a positive number greater/equal one.");
		}
		
		if(message.length() <= saltLength){
			throw new IllegalArgumentException("Message to small for the saltLength value.");
		}
		
		return Arrays.copyOf(message.getBytes(), saltLength);
	}
}
