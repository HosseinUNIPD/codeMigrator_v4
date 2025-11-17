package com.kobil.ssms.kernel.logic.licencing;

import junit.framework.TestCase;

/**
 * 
 * @author Christian Valentin
 *
 */
public class RestrictionInfoObjectTest extends TestCase{

	
	public void testObjectCreation() {
		
		RestrictionInfoObject rio = new RestrictionInfoObject("assignedTokens", "100");
		
		assertEquals("assignedTokens", rio.getRestrictionName());
		
		assertEquals("100", rio.getRestrictionValue());
	}
}
