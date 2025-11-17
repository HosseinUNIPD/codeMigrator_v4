package de.flexsecure.myfaces.trinidad.taglib.tags;

import org.junit.Test;

import junit.framework.TestCase;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class SeverityMessageBoxTest extends TestCase{

	
	@Test
	public void testSetting() {
		SeverityMessageBox box = new SeverityMessageBox();
		box.setColor("blue");
		assertEquals("blue", box.getColor());
	}
	
}
