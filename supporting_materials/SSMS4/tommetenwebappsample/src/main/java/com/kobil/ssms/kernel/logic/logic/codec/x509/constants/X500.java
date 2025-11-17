package com.kobil.ssms.kernel.logic.logic.codec.x509.constants;

import javax.security.auth.x500.X500Principal;

/**
 * 
 * This class contains all constants about the ITU X.500 standards, also X.501 
 *  and X.509 .
 * @author Jens Zoerkler
 *
 */
public class X500 {

	/**
	 * The algorithm to transfrom from X.509.DN to String and back.
	 */
	public static final String DN_STRING_FORMAT = X500Principal.RFC2253;
	
}
