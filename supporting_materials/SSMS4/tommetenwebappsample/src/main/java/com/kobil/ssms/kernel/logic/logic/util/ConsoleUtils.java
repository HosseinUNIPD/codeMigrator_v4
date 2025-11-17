package com.kobil.ssms.kernel.logic.logic.util;

import java.io.Console;

/**
 * Contains functions concerning the java console interface.
 * Attention, can only be executed with a console like dos, unix shell ...
 * eclipse cannot (yet) emulate this.
 * 
 * @author Christian Valentin
 *
 */

class ConsoleUtils {
	
	static char[] readPassPhraseFromConsole(String dialogueText) {
		Console console = System.console();
		return console.readPassword(dialogueText);
	}
}
