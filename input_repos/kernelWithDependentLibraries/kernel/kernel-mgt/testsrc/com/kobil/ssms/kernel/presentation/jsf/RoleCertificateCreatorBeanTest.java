package com.kobil.ssms.kernel.presentation.jsf;

import com.kobil.ssms.kernel.logic.exception.ControllerException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;

import junit.framework.TestCase;

/**
 * 
 * @author Christian Valentin
 *
 */
public class RoleCertificateCreatorBeanTest extends TestCase {

	/**
	 * tests the check routine of the email pattern, using various wrong and right inputs.
	 * @throws ControllerException
	 */
	public void testEmailPatternCheck() throws ControllerException{		
		String emailPattern= "[a-zA-Z0-9.\\-!#$%&'*+/=?^_`{|}~\u00c4\u00e4\u00d6\u00f6\u00dc\u00fc\u00df]+@[a-zA-Z0-9.\\-!#$%&'*+/=?^_`{|}~\u00c4\u00e4\u00d6\u00f6\u00dc\u00fc\u00df]+\\.[a-zA-Z]{2,4}";
		assertTrue(RoleCertificateManager.checkStringForVaildEmailFormat(emailPattern, "a@b.cd")); //valid
		assertTrue(RoleCertificateManager.checkStringForVaildEmailFormat(emailPattern, "a-b.\u00c4\u00e4\u00d6\u00f6\u00dc\u00fc\u00df@b%6-&.cder")); //valid
		assertFalse(RoleCertificateManager.checkStringForVaildEmailFormat(emailPattern, "ab.cd")); //invalid
		assertFalse(RoleCertificateManager.checkStringForVaildEmailFormat(emailPattern, "ab@c2")); //invalid
		assertFalse(RoleCertificateManager.checkStringForVaildEmailFormat(emailPattern, "ab@c")); //invalid
	}
}
