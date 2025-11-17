package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.security.NoSuchAlgorithmException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;

import org.junit.Test;

/**
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
public class RandomUtilsTest {

	/**
	 * Tests some random generation functions
	 */
	@Test
	public void testRandomGeneration() {
		assertTrue(RandomUtils.generateRandomNumber(5) < 100000);
		assertEquals(0, RandomUtils.generateRandomNumber(0));
		assertEquals(0, RandomUtils.generateRandomNumber(-2));

		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();

		StringBuffer buf = new StringBuffer("");

		buf.append(date.get(Calendar.YEAR));

		int tmp = date.get(Calendar.MONTH);

		if (tmp < 10) {
			buf.append(0);
		}
		buf.append(tmp);

		tmp = date.get(Calendar.DAY_OF_MONTH);
		if (tmp < 10) {
			buf.append(0);
		}
		buf.append(tmp);

		buf.append(date.get(Calendar.HOUR_OF_DAY));
		buf.append(date.get(Calendar.MINUTE));
		buf.append(date.get(Calendar.SECOND));
		buf.append(date.get(Calendar.MILLISECOND));
	}

	/**
	 * Tests the random number generation.
	 */
	@Test
	public void testGenerateRandomNumber() {

		for (int j = 0; j < 10000; j++) {
			int i = RandomUtils.generateRandomNumber(7);
			assertEquals(7, String.valueOf(i).length());
		}
	}

	/**
	 * Tests the random alpha numeric string generation.
	 */
	@Test
	public void testGenerateRandomAplhaNumericString() {

		Random random = new Random();

		int length = 10;
		for (int i = 0; i < 1000; i++) {

			String result = RandomUtils
					.generateRandomAlphaNumericString(length);
			assertNotNull(result);
			assertEquals(length, result.length());

			char[] chars = result.toCharArray();
			for (char c : chars) {
				assertTrue("Test character <" + c + ">",
						"abcdefghijklmnopqrstuvwxyzABCEDEFGHIJKLMNOPQRESTUVWXYZ1234567890"
								.contains(String.valueOf(c)));
			}

			length = random.nextInt(255) + 1;
		}
	}

	@Test
	public void testGenerate() {
		String pwd = RandomUtils.generateRandomNumberString(6);

		assertEquals(6, pwd.length());

		char[] chars = pwd.toCharArray();

		for (char c : chars) {
			assertTrue("1234567890".contains(String.valueOf(c)));
		}
	}
	
	@Test
	public void testGenerateRandPasswordExtAlphaNumRulesValidation() {
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(0, 0, 0, 0, 0, 0, false, null);
			fail("Test of IllegalArgumentException of mimium password length = 0 failed. Minimum length of password parameter equals 0 not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal minimum length of password to be created. Length must be greater than 0.", e.getMessage());
		}
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(1, 0, 0, 0, 0, 0, false, null);
			fail("Test of IllegalArgumentException of maximium password length less than minimum password length failed. Maximum length of password parameter was 0 which is not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal maximum length of password to be created. Length must be greater than 0 or must be greater than minimum length.", e.getMessage());
		}
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 1, 0, 0, 0, 0, false, null);
			fail("Test of IllegalArgumentException of maximium password length less than minimum password length failed. Max less than min not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal maximum length of password to be created. Length must be greater than 0 or must be greater than minimum length.", e.getMessage());
		}
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 2, -1, 0, 0, 0, false, null);
			fail("Test of IllegalArgumentException of minimum lower case chars groups is less than 0. Less than 0 not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal minimum length of alpha numeric charset to be used for password defined. No negative values allowed.", e.getMessage());
		}			
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 2, 0, -1, 0, 0, false, null);
			fail("Test of IllegalArgumentException of minimum upper case chars groups is less than 0. Less than 0 not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal minimum length of alpha numeric charset to be used for password defined. No negative values allowed.", e.getMessage());
		}			
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 2, 0, 0, -1, 0, false, null);
			fail("Test of IllegalArgumentException of minimum numeric case chars groups is less than 0. Less than 0 not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal minimum length of alpha numeric charset to be used for password defined. No negative values allowed.", e.getMessage());
		}			
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 2, 0, 0, 0, -1, false, null);
			fail("Test of IllegalArgumentException of minimum special case chars groups is less than 0. Less than 0 not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal minimum length of alpha numeric charset to be used for password defined. No negative values allowed.", e.getMessage());
		}			
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 6, 2, 1, 3, 1, false, null);
			fail("Test of IllegalArgumentException of sum of minimum char group sets is greater than maximum password length.");
		} catch (IllegalArgumentException e) {
			assertEquals("Incorrect parameter definition. You choose to use specail char group by setting MinSpecialChars set > 0, use default special chars set false but no special char array given.", e.getMessage());
		}	
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 5, 2, 1, 3, 0, false, null);
			fail("Test of IllegalArgumentException of sum of minimum char group sets is greater than maximum password length.");
		} catch (IllegalArgumentException e) {
			assertEquals("Incorrect sum of minimum alpha numeric charset parameter. Sum required chars of char groups is greater than maximum password length.", e.getMessage());
		}	
	}

	@Test
	public void testGenerateRandPasswordExtAlphaNumRules() {
		try {
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(6, 6, 0, 0, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 6 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 6);
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(6, 8, 0, 0, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be greater equals 6 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() >= 6);
			assertTrue("Invalid password length. Should be less equals than 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() <= 8);
			// try it several times as random test
			StringBuilder resultpwds = new StringBuilder();
			for (int i = 0; i <= 100; i++) {
				pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(6, 8, 0, 0, 0, 0, false, null);
				resultpwds.append("Password i="+String.valueOf(i)+": ->"+pwd+"<-, Password length: "+String.valueOf(pwd.length())+"; ");
				if ((i % 10) == 0) {
					resultpwds.append("\n");
				}
				assertTrue("Invalid password length. Should be greater equals 6 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() >= 6);
				assertTrue("Invalid password length. Should be less equals than 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() <= 8);
			}
			
			pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(128, 512, 0, 0, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be greater equals 128 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() >= 128);
			assertTrue("Invalid password length. Should be less equals than 512 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() <= 512);			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
	}
	

	@Test
	public void testGenerateRandPasswordExtAlphaNumRulesWithRules() {
		final String LCaseChars = "abcdefghijklmnopqrstuvwxyz";
		final String UCaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		final String NumericChars = "0123456789";
		String SpecialChars = "+-=_'\"*%&/\\()^~@#€$£?!,;.: ";		
		try {
			// lower case only
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(2, 2, 2, 0, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 2 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 2);
			assertTrue("Invalid password created. Other chars than lower case contained: ->"+pwd+"<-", pwd.matches("[a-z]{2}"));
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// lower case only
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(128, 128, 128, 0, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 128 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 128);
			assertTrue("Invalid password created. Other chars than lower case contained: ->"+pwd+"<-", pwd.matches("[a-z]{128}"));
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// half lower case - half numeric chars only
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(128, 128, 64, 0, 64, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 128 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 128);
			assertTrue("Invalid password created. Other chars than lower case contained: ->"+pwd+"<-", pwd.matches("[a-z0-9]{128}"));
			int countNumeric = 0;
			int countLcase = 0;
			for(char n : pwd.toCharArray())  {
				if (NumericChars.contains(String.valueOf(n))){
					countNumeric++;
					continue;
				}
				if (LCaseChars.contains(String.valueOf(n))) {
					countLcase++;
					continue;
				}
			}
			assertTrue("Not 64 numeric chars contained:" +String.valueOf(countNumeric), countNumeric == 64);
			assertTrue("Not 64 lower case chars contained:" +String.valueOf(countLcase), countLcase == 64);
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// half lower/half upper case only
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(128, 128, 64, 64, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 128 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 128);
			assertTrue("Invalid password created. Other chars than lower case contained: ->"+pwd+"<-", pwd.matches("[a-zA-Z]{128}"));
			int countNumeric = 0;			
			int countUcase = 0;
			int countLcase = 0;
			int countSpecial = 0;
			for(char n : pwd.toCharArray())  {
				if (UCaseChars.contains(String.valueOf(n))){
					countUcase++;
					continue;
				}
				if (LCaseChars.contains(String.valueOf(n))) {
					countLcase++;
					continue;
				}
				if (NumericChars.contains(String.valueOf(n))){
					countNumeric++;
					continue;
				}				
				if (SpecialChars.contains(String.valueOf(n))){
					countSpecial++;
					continue;
				}				
			}
			assertTrue("Not 64 upper case chars contained:" +String.valueOf(countUcase), countUcase == 64);
			assertTrue("Not 64 lower case chars contained:" +String.valueOf(countLcase), countLcase == 64);
			assertTrue("password contains numeric char but it should not: " +String.valueOf(countNumeric)+", pwd: "+pwd, countNumeric == 0);			
			assertTrue("password contains special char but it should not: " +String.valueOf(countSpecial)+", pwd: "+pwd, countSpecial == 0);			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// half lower/half upper case only and some nnumeric
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(128, 160, 64, 64, 32, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 160 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 160);
			assertTrue("Invalid password created. Other chars than lower case contained: ->"+pwd+"<-", pwd.matches("[a-zA-Z0-9]{160}"));
			int countNumeric = 0;			
			int countUcase = 0;
			int countLcase = 0;
			int countSpecial = 0;
			for(char n : pwd.toCharArray())  {
				if (UCaseChars.contains(String.valueOf(n))){
					countUcase++;
					continue;
				}
				if (LCaseChars.contains(String.valueOf(n))) {
					countLcase++;
					continue;
				}
				if (NumericChars.contains(String.valueOf(n))){
					countNumeric++;
					continue;
				}				
				if (SpecialChars.contains(String.valueOf(n))){
					countSpecial++;
					continue;
				}				
			}
			assertTrue("Not 64 upper case chars contained: " +String.valueOf(countUcase), countUcase == 64);
			assertTrue("Not 64 lower case chars contained: " +String.valueOf(countLcase), countLcase == 64);
			assertTrue("Not 32 numeric chars contained: " +String.valueOf(countNumeric), countNumeric == 32);
			assertTrue("password contains special char but it should not: " +String.valueOf(countSpecial)+", pwd: "+pwd, countSpecial == 0);			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// half lower/half upper case only and some numeric
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(128, 192, 64, 64, 32, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 160 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() >= 160);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("[a-zA-Z0-9]+"));
			int countNumeric = 0;			
			int countUcase = 0;
			int countLcase = 0;
			int countSpecial = 0;
			for(char n : pwd.toCharArray())  {
				if (UCaseChars.contains(String.valueOf(n))){
					countUcase++;
					continue;
				}
				if (LCaseChars.contains(String.valueOf(n))) {
					countLcase++;
					continue;
				}
				if (NumericChars.contains(String.valueOf(n))){
					countNumeric++;
					continue;
				}				
				if (SpecialChars.contains(String.valueOf(n))){
					countSpecial++;
					continue;
				}				
			}
			assertTrue("Less than 64 upper case chars contained: " +String.valueOf(countUcase), countUcase >= 64);
			assertTrue("Less than 64 lower case chars contained: " +String.valueOf(countLcase), countLcase >= 64);
			assertTrue("Less than 32 numeric chars contained: " +String.valueOf(countNumeric), countNumeric >= 32);
			assertTrue("password contains special char but it should not: " +String.valueOf(countSpecial)+", pwd: "+pwd, countSpecial == 0);
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// completely randomly
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(6, 6, 0, 0, 0, 0, false, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 6 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 6);
			// https://kred01.kobil.com/issues/23905#note-3
			// assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("[a-zA-Z0-9+-=_'\"*%&/\\()^~@#€$£?!,;.: ]{6}"));
			// the following regexp assumes that minimum 3 of 4 char groups have to be fulfilled
			// assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{6,16}$)?(^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{6,16}$)?(^(?=.*\\d)(?=.*[a-z])(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{6,16}$)?(^(?=.*\\d)(?=.*[A-Z])(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{6,16}$)?(^(?=.*[a-z])(?=.*[A-Z])(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{6,16}$)?"));
			// assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*[a-z])(?=.*[A-Z])(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{6,16}"));
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		
		try {
			// min 1 special char must be contained, others are randomly contained
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(6, 6, 0, 0, 0, 1, true, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 6 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 6);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{6,16}"));
			int countSpecial = 0;
			for(char n : pwd.toCharArray())  {
				if (SpecialChars.contains(String.valueOf(n))){
					countSpecial++;
					continue;
				}				
			}
			assertTrue("No special char contained: " +String.valueOf(countSpecial), countSpecial >= 1);			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// min 1 lower/ min 1 upper case / min 1 numeric / min 1 special char
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(6, 6, 1, 1, 1, 1, true, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 6 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 6);
			// the following regexp also identifies numeric chars .. how? Usually I need to have (?=.*\\d) 
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{6}"));
//			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("[a-zA-Z0-9+-=_'\"*%&/\\()^~@#€$£?!,;.: ]{6}"));
			int countNumeric = 0;			
			int countUcase = 0;
			int countLcase = 0;
			int countSpecial = 0;
			for(char n : pwd.toCharArray())  {
				if (UCaseChars.contains(String.valueOf(n))){
					countUcase++;
					continue;
				}
				if (LCaseChars.contains(String.valueOf(n))) {
					countLcase++;
					continue;
				}
				if (NumericChars.contains(String.valueOf(n))){
					countNumeric++;
					continue;
				}				
				if (SpecialChars.contains(String.valueOf(n))){
					countSpecial++;
					continue;
				}				
			}
			assertTrue("No upper case chars contained: " +String.valueOf(countUcase), countUcase >= 1);
			assertTrue("No lower case chars contained: " +String.valueOf(countLcase), countLcase >= 1);
			assertTrue("No numeric chars contained: " +String.valueOf(countNumeric), countNumeric >= 1);			
			assertTrue("No special chars contained: " +String.valueOf(countSpecial), countSpecial >= 1);			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}			
	}
	// TODO more tests to come for generateRandPasswordExtAlphaNumRules
	
	@Test
	public void testGenRandAlphaNumPasswordByRulesSpecialC(){
		String specCharAr = "[abcdefghijklmnopqrstuvwxyz0123456789]";
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, -1, false, null);
			fail("Test of IllegalArgumentException of minimum numeric case chars groups is less than 0. Less than 0 not allowed.");
		} catch (IllegalArgumentException e) {
			assertEquals("Illegal minimum length of alpha numeric charset to be used for password defined. No negative values allowed.", e.getMessage());
		}
		try {
			RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, false, null);
			fail("Test of IllegalArgumentException of special chars without use of default special chars and missing parameter specialArChars did not throw IllegalArgumentexception.");
		} catch (IllegalArgumentException e) {
			assertEquals("Incorrect parameter definition. You choose to use specail char group by setting MinSpecialChars set > 0, use default special chars set false but no special char array given.", e.getMessage());
		}
		try {
			// default special chars only
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, true, null);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 8);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*[+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{8}"));			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// default special chars and additional special chars
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, true, specCharAr);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 8);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*[abcdefghijklmnopqrstuvwxyz0123456789+-=_'\"*%&/\\()^~@#€$£?!,;.: ]).{8}"));			
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// lower case only
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, false, specCharAr);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 8);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*[abcdefghijklmnopqrstuvwxyz0123456789]).{8}"));
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with no minimum length of char groups and no extra special chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// regexp like speciaChar definition used
			specCharAr = "[a-z0-9]";
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, false, specCharAr);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 8);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*\\d)(?=.*[a-z]).{8}"));
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with specialChars regexp like defined using only lowercase and numeric chars failed: "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}		
		try {
			// regexp like speciaChar definition used
			specCharAr = "[a-z0-9$%&()]";
			String pwd = RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, false, specCharAr);
			assertTrue("Invalid password created. Create null.", pwd != null);
			assertTrue("Invalid password length. Should be 8 but is "+String.valueOf(pwd.length())+", pwd: -->"+pwd+"<--", pwd.length() == 8);
			assertTrue("Invalid password created. Contains chars which should not be contained: ->"+pwd+"<-", pwd.matches("(?=.*\\d)(?=.*[a-z])(?=.*[$%&()]).{8}"));
		} catch (IllegalArgumentException e) {
			fail("Test of password creation with specialChars regexp like defined using only lowercase, numeric chars failed and $%&(): "+ (e.getMessage()==null?"No error message":e.getMessage()));
		}
		try {
			// missing squre bracket in specialChars definition
			specCharAr = "a-z0-9$%&()";
			RandomUtils.generateRandomAlphaNumericPasswordByRules(8, 8, 0, 0, 0, 1, true, specCharAr);
			fail("Test of password creation with specialChars without surrounding square brackets does not throw IllegalArgumentException.");
		} catch (IllegalArgumentException e) {
			assertEquals("Incorrect parameter definition. Parameter specialChars is not surrounded by squre brackets.", e.getMessage());
		}
	}

	@Test
	public void getRandom_CorrectLength() throws NoSuchAlgorithmException {
		int expectedLength = 16;
		byte[] random = RandomUtils.getRandom(expectedLength);
		assertEquals("Length", expectedLength, random.length);
	}
}
