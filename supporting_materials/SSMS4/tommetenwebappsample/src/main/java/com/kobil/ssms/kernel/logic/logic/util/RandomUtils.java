package com.kobil.ssms.kernel.logic.logic.util;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class RandomUtils {

	private static Logger logger = LogManager.getLogger(RandomUtils.class);
	
	private static SecureRandom random = null;

	static {
		try {
			random = SecureRandom.getInstance("SHA1PRNG");
		} catch (NoSuchAlgorithmException e) {
			logger.error("Creating secure random FAILED due to:" + e.getMessage(), e);
		}
	}
	
	/**
	 * Array that covers all alpha numeric characters allowed by IA5.
	 */
	private static final char[] ALPHA_NUMERIC_ALPHABET = {'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q',
			'R','S','T','U','V','W','X','Y','Z','a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r',
			's','t','u','v','w','x','y','z','0','1','2','3','4','5','6','7','8','9'};
	
	/**
	 * Array that covers all alpha numeric lower case characters
	 */
	private static final char[] ALPHA_LOWERCASE_NUMERIC_ALPHABET = {'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r',
			's','t','u','v','w','x','y','z','0','1','2','3','4','5','6','7','8','9'};
	
	/**
	 * Array that covers all alpha numeric characters allowed by IA5 and special  chars +-=_‘“*%&/\()^~@#€$£?!,;.: and ß and space.
	 */
	private static final char[] ALPHA_NUMERIC_ALPHABET_SPECIALCHARS = {'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q',
			'R','S','T','U','V','W','X','Y','Z','ß', 'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r',
			's','t','u','v','w','x','y','z','0','1','2','3','4','5','6','7','8','9','+','-','=','_','\'','"','*','%','&','/','\\','(',')',
			'^','~','@','#','€','$','£','?','!',',',';','.',':',' '};	

	private static final String LOWER_CASE_CHARS = "abcdefghijklmnopqrstuvwxyz";
	
	private static final String UPER_CASE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

	private static final String NUMERIC_CHARS = "0123456789";

	private static final String SPECIAL_CHARS = "+-=_'\"*%&/\\()^~@#€$£?!,;.: ";

	public static final String generateRandomSessionID() {
		String allowedChars = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
		int max = allowedChars.length();
		StringBuilder builder = new StringBuilder();

		for (int i = 0; i < 32; i++) {
			int value = random.nextInt(max);
			builder.append(allowedChars.charAt(value));
		}

		return builder.toString();
	}

	/**
	 * creates a random number [1-9]([0-9])+ with @param digits digits 
	 * 
	 * @return int random number 
	 */
	public static int generateRandomNumber(int digits) {

		return Integer.parseInt(generateRandomNumberAsString(digits));
	}

	/**
	 * Create a random byte array using the algorithm "SHA1PRNG".
	 * 
	 * @param length
	 *            Length of the random byte array.
	 * @return random challenge
	 * @throws NoSuchAlgorithmException
	 */
	public static byte[] getRandom(int length)  {
		byte[] bytes = new byte[length];
		random.nextBytes(bytes);
		return bytes;
	}

	public static String generateRandomNumberAsString(int digits) {
		StringBuilder buff = new StringBuilder();

		if (digits <= 0) {
			return "0";
		}

		buff.append(random.nextInt(9) + 1);

		for (int i = 1; i < digits; i++) {
			buff.append(random.nextInt(10));
		}

		return buff.toString();
	}

	/**
	 * creates a random number string ([0-9])+ with @param digits characters
	 * 
	 * @return String random number string
	 */
	public static String generateRandomNumberString(int digits) {
	
		StringBuilder buff = new StringBuilder();
	
		for (int i = 0; i < digits; i++) {
			buff.append(random.nextInt(10));
		}
	
		return buff.toString();
	}

	/**
	 * Creates a string containing SUBJECTDN_SERIALNUMBER_LENGTH alpha numerical characters. 
	 * @return String
	 */
	public static String generateRandomAlphaNumericString(int length){
		
		assert(length > 0);

		StringBuilder buff = new StringBuilder();
		for(int i = 0; i < length; i++){
			buff.append(RandomUtils.ALPHA_NUMERIC_ALPHABET[random.nextInt(RandomUtils.ALPHA_NUMERIC_ALPHABET.length)]);
		}
		return buff.toString();
	}
	
	/**
	 * Creates a string containing a char array containing a randomly created password with alpha lowercase & numerical characters. 
	 * @return String
	 */
	public static String generateRandomAlphaLowercaseNumericString(int length){
		
		assert(length > 0);
		
		StringBuilder buff = new StringBuilder("");
		for(int i = 0; i < length; i++){
			buff.append(RandomUtils.ALPHA_LOWERCASE_NUMERIC_ALPHABET[random.nextInt(RandomUtils.ALPHA_LOWERCASE_NUMERIC_ALPHABET.length)]);
		}
		return buff.toString();
	}

	/**
	 * Creates a char array containing  a char array containing a randomly created password with alpha & numerical characters. 
	 * @return char[]
	 */
	public static char[] generateRandomAlphaNumericCharArray(int length){
		
		assert(length > 0);
		
		char[] buff = new char[length];
		for(int i = 0; i < length; i++){
			buff[i] = RandomUtils.ALPHA_NUMERIC_ALPHABET[random.nextInt(RandomUtils.ALPHA_NUMERIC_ALPHABET.length)];
		}
		return buff;
	}

	/**
	 * Generates a char array containing a randomly created password using th char set given by passwordGenerationPattern
	 * @param length - int - length of password char array to create
	 * @param passwordGenerationPattern - String - a set of chars used as generation pool for password chars like "abcdefgh12345$%&/()=.,", no regular expression allowed
	 * @return char [] random password
	 * @throws AssertionError when length<=0, passwordGenerationPattern is null or empty
	 */
	public static char[] generateRandomByPasswordGenerationPattern(int length, String passwordGenerationPattern){
		
		assert(length > 0);
		assert(passwordGenerationPattern != null);
		assert(passwordGenerationPattern.isEmpty() == false);

		char[] pswdGenCharSet = passwordGenerationPattern.toCharArray();
		char[] buff = new char[length];
		for(int i = 0; i < length; i++){
			buff[i] = pswdGenCharSet[random.nextInt(pswdGenCharSet.length)];
		}
		return buff;
	}

	/**
	 * simple password generator for extended alphanumeric character set including ß and special characters 
	 * "+-=_‘“*%&/\\()^~@#€$£?!,;.: ". It is not rules based. Generates a password of random length [minLengthOfPswd, MaxLengthOfPassword]
	 * @param minlengthOfPswd - minimum length of password to be generated (> 4)
	 * @param maxlengthOfPswd - maximum length of password to be generated
	 * @return
	 */
	public static final String generateRandomPasswordExtAlphaNumeric(int minlengthOfPswd, int maxlengthOfPswd) throws IllegalArgumentException {
		// parameter validation
		if (minlengthOfPswd < 1) {
			throw new IllegalArgumentException("Illegal minimum length of password to be created. Length must be greater than 0.");
		}
		if (maxlengthOfPswd < 1 || minlengthOfPswd > maxlengthOfPswd) {
			throw new IllegalArgumentException("Illegal maximum length of password to be created. Length must be greater than 0 or must be greater than minimum length.");
		}
		char[] allowedChars = ALPHA_NUMERIC_ALPHABET_SPECIALCHARS;
		// "0123456789abcdefghijklmnopqrstuvwxyzßABCDEFGHIJKLMNOPQRSTUVWXYZ+-=_‘“*%&/\\()^~@#€$£?!,;.: ";
		int max = allowedChars.length;
		
		// generate the random length by keep the minimum and maximum length in mind. generates a password of length [minLength, MaxLength]
		// source: http://stackoverflow.com/questions/363681/generating-random-numbers-in-a-range-with-java
		int pswdlength = minlengthOfPswd + (int)(Math.random() * ((maxlengthOfPswd - minlengthOfPswd)+1));
		char[] password = new char[pswdlength];
		Random rand = new Random(System.nanoTime());
	    for (int i = 0; i < pswdlength; i++) {
	        password[i] = allowedChars[rand.nextInt(max)];
	    }

	    return new String(password);
	}
	
	/**
	 * generates a password by using char set group rules to which the password should match.
	 * @param minlengthOfPswd - int - minimum length of the password to create. must be greater than 0.
	 * @param maxlengthOfPswd - int - maximum length of the password to create. Must be great or equal to mimlengthOfPswd, must be greater than 0.
	 * 
	 * @param minLCaseChars   - int - minimum count of lower case chars to be contained in the password, set 0 if password should not contain lower case chars. "&szlig;" is NOT contained as well as Umlaute.
	 * @param minUCaseChars   - int - minimum count of upper case chars to be contained in the password, set 0 if password should not contain upper case chars. "&szlig;" is NOT contained as well as Umlaute.(requirement by Migros Bank).
	 * @param minNumChars     - int - minimum count of numeric chars to be contained in the password, set 0 if password should not contain numeric chars.
	 * @param minSpecialChars - int - minimum count of special chars to be contained in the password, set 0 if password should not contain special chars. Currently "+-=_'"*%&/\\()^~@#€$£?!,;.:" and space are contained.
	 * 
	 * <br><b>if the last 4 parameter (minimum counter of char groups) are all together set to 0 the password will be created using all char groups.</b><br>
	 * 
	 * @param useDefSpecialCharGroup - boolean - when true the default special char group of password generation will be used and may be extended by following parameter specialChars when defined
	 *                                           when false only the specialChars parameter char array will be used
	 * @param specialChars - String - <b>square bracket</b> (!!) surrounded String of custom chars to be used to append to the special char String - may be null if not used. Can be defined regexp like (i.e. [abcd1234"§$§%] or [a-z12345])
	 * @return String - not encrypted password of defined length [mimimumLength, maximumLemgth] containing chars of defined char groups according to its parameters minLCaseChars, minUcaseChars, minNumChars & minSpecialChars.
	 * @throws IllegalArgumentException with special message according to the parameter validation
	 */
	public static final String generateRandomAlphaNumericPasswordByRules(int minlengthOfPswd, int maxlengthOfPswd, int minLCaseChars, int minUCaseChars, int minNumChars, int minSpecialChars, boolean useDefSpecialCharGroup, String specialChars)  throws IllegalArgumentException {
		// generate the random length by keep the minimum and maximum length in mind. generates a password of length [minLength, MaxLength]
		// source: http://stackoverflow.com/questions/363681/generating-random-numbers-in-a-range-with-java
		// parameter validation
		String specialCharGroup = SPECIAL_CHARS;			
		if (minlengthOfPswd < 1) {
			throw new IllegalArgumentException("Illegal minimum length of password to be created. Length must be greater than 0.");
		}
		if (maxlengthOfPswd < 1 || minlengthOfPswd > maxlengthOfPswd) {
			throw new IllegalArgumentException("Illegal maximum length of password to be created. Length must be greater than 0 or must be greater than minimum length.");
		}
		if (minLCaseChars < 0 || minUCaseChars < 0 || minNumChars < 0 || minSpecialChars < 0) {
			throw new IllegalArgumentException("Illegal minimum length of alpha numeric charset to be used for password defined. No negative values allowed.");
		}
	
		if (minSpecialChars > 0) {
			if (useDefSpecialCharGroup == false && (specialChars == null || specialChars.isEmpty())) {
				throw new IllegalArgumentException("Incorrect parameter definition. You choose to use specail char group by setting MinSpecialChars set > 0, use default special chars set false but no special char array given.");
			}
			if(specialChars != null && !specialChars.isEmpty()) {
				if (specialChars.startsWith("[") == false && specialChars.endsWith("]") == false) {
					throw new IllegalArgumentException("Incorrect parameter definition. Parameter specialChars is not surrounded by squre brackets.");
				}
				// specialChars are defined regexp like. Analyze it and set appropriate char group counters which to use for password generation
				if (specialChars.contains("a-z")) {
					minLCaseChars ++;
					specialChars = specialChars.replace("a-z", "");
				}
				if(specialChars.contains("A-Z")){
					minUCaseChars ++;
					specialChars = specialChars.replace("A-Z", "");
				}
				if(specialChars.contains("0-9")){
					minNumChars ++;
					specialChars = specialChars.replace("0-9", "");
				}
				if(specialChars.contains("[]")){
					minSpecialChars = 0;
					specialChars = "";
				}
			}
			if (minSpecialChars > 0) {
				// still some special Chars contained
				if (useDefSpecialCharGroup) {
					// prepare special char list
					// use default special char group and extend it with the parameter specialChars. Cut square brackets.
					specialCharGroup = specialCharGroup.concat((specialChars == null)?"":specialChars.substring(1, specialChars.length()-1));
				} else {
					// do not use the default special char groups. Use only the parameter specialChars. Cut square brackets.
					// no logger of char groups to be delivered logger.debug("Using specialChars parameter source value -->"+specialChars+"<-- for password generation");
					specialCharGroup = specialChars.substring(1, specialChars.length()-1);
				}
				// no logger of char groups to be delivered logger.debug("Using SpecialChars concated value -->"+specialCharGroup+"<-- for password generation");
			}
		}
		
		int requiredChars = minLCaseChars + minUCaseChars + minNumChars + minSpecialChars;
		if (requiredChars > maxlengthOfPswd) {
			throw new IllegalArgumentException("Incorrect sum of minimum alpha numeric charset parameter. Sum required chars of char groups is greater than maximum password length.");
		}		
		
		final String lcase = "lcase";
		final String ucase = "ucase";
		final String num = "num";
		final String spec = "spec"; 
		Map<String, Integer> charGroupsUsed = new HashMap<String, Integer>();
        charGroupsUsed.put(lcase, minLCaseChars);
        charGroupsUsed.put(ucase, minUCaseChars);
        charGroupsUsed.put(num, minNumChars);
        charGroupsUsed.put(spec, minSpecialChars);

        boolean completelyRandomly = false;
        if (requiredChars == 0) {
        	// completely randomly password can be generated - use all char groups
        	completelyRandomly = true;
        }
        // how long the password needs to be
        if(requiredChars > minlengthOfPswd && requiredChars <= maxlengthOfPswd) {
        	// min length should be minimum of length of requiredChars
        	minlengthOfPswd = requiredChars;
        }
		int pswdlength = minlengthOfPswd + (int)(Math.random() * ((maxlengthOfPswd - minlengthOfPswd)+1));
		char[] password = new char[pswdlength];

		// create a randomizer
		// Random rand = new Random(System.nanoTime());
		for(int i = 0; i < password.length; i++) {
			// generate password out of all 4 rules
			StringBuilder selectableChars = new StringBuilder();
			if (requiredChars < (password.length - i)){
				// all required char groups have been included or no rchar groups are required. Now fill it up with something else randomly
				if (completelyRandomly) {
					// use any char group to create the password - no char groups are required
					selectableChars.append(specialCharGroup);
					selectableChars.append(LOWER_CASE_CHARS);
					selectableChars.append(UPER_CASE_CHARS);
					selectableChars.append(NUMERIC_CHARS);
				
				} else {
					// add only those which are supposed to be at least minimally to be contained. Means if minSpecialChars is 0 do not use SpecialChars to fill password. 
					// Use only those char groups which are at least >0 defined.
					selectableChars.append(minLCaseChars==0?"":LOWER_CASE_CHARS);
					selectableChars.append(minUCaseChars==0?"":UPER_CASE_CHARS);
					selectableChars.append(minNumChars==0?"":NUMERIC_CHARS);
					selectableChars.append(minSpecialChars==0?"":specialCharGroup);
				}
			} else {
				// first choose from one of the char groups which are required
				Iterator<Entry<String, Integer>> iterCharGroups = charGroupsUsed.entrySet().iterator();
				while(iterCharGroups.hasNext()) {
					Entry<String, Integer> charGroup = iterCharGroups.next();
					if(charGroup.getValue() > 0) {
						// add the list which is needed
						if (charGroup.getKey().equals(lcase)) {
							selectableChars.append(LOWER_CASE_CHARS);
						} else if (charGroup.getKey().equals(ucase)) {
							selectableChars.append(UPER_CASE_CHARS);
						} else if (charGroup.getKey().equals(num)) {
							selectableChars.append(NUMERIC_CHARS);
						} else if (charGroup.getKey().equals(spec)) {
							selectableChars.append(specialCharGroup);
						}
					}
				}
			}
			// generate one password char out of the list of selectable char groups
			char nextChar = selectableChars.toString().toCharArray()[random.nextInt(selectableChars.length())];
			password[i] = nextChar;
			// which rule has been fulfilled ?
			if(LOWER_CASE_CHARS.contains(String.valueOf(nextChar))) {
				charGroupsUsed.put(lcase, charGroupsUsed.get(lcase).intValue() -1);
				if(charGroupsUsed.get(lcase).intValue() >= 0) {
					requiredChars--;
				}
			} else if (UPER_CASE_CHARS.contains(String.valueOf(nextChar))) {
				charGroupsUsed.put(ucase, charGroupsUsed.get(ucase).intValue() -1);
				if(charGroupsUsed.get(ucase).intValue() >= 0) {
					requiredChars--;
				}
			} else if (NUMERIC_CHARS.contains(String.valueOf(nextChar))) {
				charGroupsUsed.put(num, charGroupsUsed.get(num).intValue() -1);
				if(charGroupsUsed.get(num).intValue() >= 0) {
					requiredChars--;
				}
			} else if (specialCharGroup.contains(String.valueOf(nextChar))) {
				charGroupsUsed.put(spec, charGroupsUsed.get(spec).intValue() -1);
				if(charGroupsUsed.get(spec).intValue() >= 0) {
					requiredChars--;
				}
			}
		} // end for password (i)
	    return new String(password);
	}
	
	public static boolean generateRandomBoolean() {
		return random.nextBoolean();
	}
	
	public static final char[] getValid(final String regex, final int lastchar) {
	    char[] potential = new char[lastchar]; // 32768 is not huge....
	    int size = 0;
	    final Pattern pattern = Pattern.compile(regex);
	    for (int c = 0; c <= lastchar; c++) {
	        if (pattern.matcher(String.valueOf((char)c)).matches()) {
	            potential[size++] = (char)c;
	        }
	    }
	    return Arrays.copyOf(potential, size);
	}	
}
