package com.kobil.ssms.kernel.logic.user;

import com.kobil.ssms.kernel.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.veto.VetoState;

import junit.framework.TestCase;

/**
 * 
 * @author Christian Valentin
 *
 */
public class DeletionRequierementTest extends TestCase {

	private static final String MESSAGE = "User had mID device(s) assigned, device(s) deleted.";

	public void testCreation() {

		VetoRequirement<VetoState> cut = new VetoRequirement<VetoState>(VetoState.PERMITTED, MESSAGE, MESSAGE);

		assertEquals(VetoState.PERMITTED, cut.getType());
		assertEquals(MESSAGE, cut.getMessage());
	}

	public void testConstructionWithIllegalStateArgument() {

		boolean illegalArgExcpetionCaught = false;

		try {
			new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, null, null);
		} catch (IllegalArgumentException e) {
			//expected case
			illegalArgExcpetionCaught = true;
		} catch(Throwable t) {
			fail("Unexpected exception caught " + t.getMessage());
		}

		if(!illegalArgExcpetionCaught) {
			fail("Expected exception not caught.");
		}
		
		try {
			new VetoRequirement<VetoState>(VetoState.PROHIBITED, null, null);
		} catch (IllegalArgumentException e) {
			//expected case
			illegalArgExcpetionCaught = true;
		} catch(Throwable t) {
			fail("Unexpected exception caught " + t.getMessage());
		}

		if(!illegalArgExcpetionCaught) {
			fail("Expected exception not caught.");
		}
	}
	
	public void testConstructionWithIllegalArgumentMix() {

		boolean illegalArgExcpetionCaught = false;

		try {
			new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT, null, null);
		} catch (IllegalArgumentException e) {
			//expected case
			illegalArgExcpetionCaught = true;
		} catch(Throwable t) {
			fail("Unexpected exception caught " + t.getMessage());
		}

		if(!illegalArgExcpetionCaught) {
			fail("Expected exception not caught.");
		}
		
		try {
			new VetoRequirement<VetoState>(VetoState.PROHIBITED, null, null);
		} catch (IllegalArgumentException e) {
			//expected case
			illegalArgExcpetionCaught = true;
		} catch(Throwable t) {
			fail("Unexpected exception caught " + t.getMessage());
		}

		if(!illegalArgExcpetionCaught) {
			fail("Expected exception not caught.");
		}
	}
}
