package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**Parser for the tag "lax.nl.java.option.additional" in file SSMS.lax. This parser only considers options "-D", "-X", "-XX:" and "-javaagent".
 * @author Joachim Frank
 *
 */
public class JvmOptionsParser {

	// for details see https://docs.oracle.com/javase/8/docs/technotes/tools/windows/java.html#CBBIJCHG 
	private static final int DEFAULT = 0;
	private static final int MINUS_D_KEY = 1;
	private static final int MINUS_D_VALUE = 2;
	private static final int MINUS_X = 3;
	private static final int MINUS_XX = 4;
	private static final int MINUS_JAVA_AGENT = 5;


	private Map<String,String> paramsMinusD = new HashMap<>();
	private List<String> paramsMinusX = new ArrayList<>();
	private List<String> paramsMinusXX = new ArrayList<>();
	private List<String> paramsMinusJavaAgent = new ArrayList<>();

	/**
	 * Parse the input and return a container class holding parsed JVM options of "-D", "-X", "-XX:" and "-javaagent". <br>
	 * 
	 * @param jvmOptions
	 * 			The values of tag "lax.nl.java.option.additional" in file SSMS.lax (options "-D", "-X", "-XX:" and "-javaagent").
	 * 
	 * @return A container class holding parsed JVM options (options "-D", "-X" "-XX:" and "-javaagent").
	 * 
	 * @throws Exception
	 */
	public JvmOptionsContainer parse(String jvmOptions) throws Exception {
		if (jvmOptions == null || jvmOptions.isEmpty() || jvmOptions.trim().isEmpty()) {
			throw new IllegalArgumentException("jvmOptions must not be null or empty.");
		}

		paramsMinusD.clear();
		paramsMinusX.clear();
		paramsMinusXX.clear();
		paramsMinusJavaAgent.clear();

		StringBuilder keyMinusD = new StringBuilder();
		StringBuilder valueMinusD = new StringBuilder();
		StringBuilder valMinus_X_XX = new StringBuilder();
		StringBuilder valMinusJavaAgent = new StringBuilder();
		
		int state = DEFAULT;
		boolean inQuotes = false;
		int pos = 0;
		while (pos < jvmOptions.length()) {
			char c = jvmOptions.charAt(pos);
			switch (c) {
			case '-':
				if (state == MINUS_D_KEY) {
					keyMinusD.append(c);
				}
				if (state == MINUS_D_VALUE) {
					valueMinusD.append(c);
				}
				if (state == MINUS_X) {
					valMinus_X_XX.append(c);
				}
				if (state == MINUS_XX) {
					valMinus_X_XX.append(c);
				}
				if (state == MINUS_JAVA_AGENT) {
					valMinusJavaAgent.append(c);
				}

				if ('D' == jvmOptions.charAt(pos+1)) {
					state = MINUS_D_KEY;
					pos++;
					break;
				}
				if ('X' == jvmOptions.charAt(pos+1)) {
					if ('X' == jvmOptions.charAt(pos+2) && ':' == jvmOptions.charAt(pos+3)) {
						state = MINUS_XX;
						pos = pos + 3;
					} else {
						state = MINUS_X;
						pos++;
					}
					break;
				}
				if ('j' == jvmOptions.charAt(pos+1)) {
					String param = jvmOptions.substring(pos+1, pos+10);
					if ("javaagent".equals(param) && ':' == jvmOptions.charAt(pos+10)) { 
						state = MINUS_JAVA_AGENT;
						pos += 10;
					}
					break;
				}

				break;
			case '=':
				if (state == MINUS_D_KEY) {
					state = MINUS_D_VALUE;
				}
				if (state == MINUS_X) {
					valMinus_X_XX.append(c);
				}
				if (state == MINUS_XX) {
					valMinus_X_XX.append(c);
				}
				if (state == MINUS_JAVA_AGENT) {
					valMinusJavaAgent.append(c);
				}
				break;
			case ' ':
				if (inQuotes) {
					if (state == MINUS_D_VALUE) {
						valueMinusD.append(c);
					}
					if (state == MINUS_X) {
						valMinus_X_XX.append(c);
					}
					if (state == MINUS_JAVA_AGENT) {
						valMinusJavaAgent.append(c);
					}
					break;
				}
				// new option starts
				writeData(keyMinusD.toString(), valueMinusD.toString(), valMinus_X_XX.toString(), valMinusJavaAgent.toString(), state);
				keyMinusD = new StringBuilder();
				valueMinusD = new StringBuilder();
				valMinus_X_XX = new StringBuilder();
				state = DEFAULT;
				break;
			case '"':
				if (state == MINUS_D_VALUE) {
					valueMinusD.append(c);
				}
				else if (state == MINUS_X) {
					valMinus_X_XX.append(c);
				}
				else if (state == MINUS_JAVA_AGENT) {
					valMinusJavaAgent.append(c);
				}
				inQuotes = !inQuotes;
				break;
			default:
				if (state == MINUS_D_KEY) {
					keyMinusD.append(c);
					break;
				}
				if (state == MINUS_D_VALUE) {
					valueMinusD.append(c);
					break;
				}
				if (state == MINUS_X) {
					valMinus_X_XX.append(c);
					break;
				}
				if (state == MINUS_XX) {
					valMinus_X_XX.append(c);
					break;
				}
				if (state == MINUS_JAVA_AGENT) {
					valMinusJavaAgent.append(c);
					break;
				}
				break;
			}
			
			pos++;
		}

		// we reached end of jvmOptions
		if (state == MINUS_D_VALUE || state == MINUS_X || state == MINUS_XX || state == MINUS_JAVA_AGENT) {
			writeData(keyMinusD.toString(), valueMinusD.toString(), valMinus_X_XX.toString(), valMinusJavaAgent.toString(), state);
		}

		JvmOptionsContainer jvmOptionsContainer = new JvmOptionsContainer(paramsMinusD, paramsMinusX, paramsMinusXX, paramsMinusJavaAgent);
		return jvmOptionsContainer;
	}

	private void writeData(String key, String value, String valMinus_X_XX, String valMinusJavaAgent, int state) throws Exception {
		if (state == MINUS_D_VALUE) {
			paramsMinusD.put(key, value);
		} else if (state == MINUS_X) {
			paramsMinusX.add(valMinus_X_XX);
		} else if (state == MINUS_XX) {
			paramsMinusXX.add(valMinus_X_XX);
		} else if (state == MINUS_JAVA_AGENT) {
			paramsMinusJavaAgent.add(valMinusJavaAgent);
		} else {
			// Ignore!
			// We are only interested in system properties that may have been added by the KOBIL installation program
			// (such as -D, -X and -XX:).
			// Parser must not fail in case of unexpected or invalid entries.
		}
	}
}
