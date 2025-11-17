package com.kobil.ssms.kernel.logic.logic.util;

import java.nio.charset.StandardCharsets;

/**
 * 
 * @author Christian Valentin
 *
 */
public class PassphraseInputProcessor {

	public static final String MASTERTRANSPORTKEY_PASSWORD_DIALOG_DISPLAY_TEXT = "Enter master transport key pass phrase (server ca key password): ";
	public static final String KEYSTORE_PASSWORD_DIALOG_DISPLAY_TEXT = "Enter the password for the keystore (superadmin private key (pkcs12) password): ";
	
	public char[] getPassPhrase(String passPhraseDialogDisplayText) {
		return ConsoleUtils.readPassPhraseFromConsole(passPhraseDialogDisplayText);
	}

	public static byte[] passPhraseToUTF8EncodedBinary(char[] passPhrase) {
			// FIXME: convert to binary without intermediate string object 
			return new String(passPhrase).getBytes(StandardCharsets.UTF_8);
		
	}

	public static char[] binaryToUTF8EncodedPassPhrase(byte[] binary) {
			// FIXME: convert binary to char without intermediate string object 
			return new String(binary, StandardCharsets.UTF_8).toCharArray();
		
	}
}