package com.kobil.ssms.kernel.logic.veto;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VetoStateTest {

	@Test
	public void isMoreImportantThan_Prohibited() {
		assertTrue(VetoState.PROHIBITED.isMoreImportantThan(VetoState.PERMITTED));
		assertTrue(VetoState.PROHIBITED.isMoreImportantThan(VetoState.PERMITTED_WITH_COMMENT));
		assertFalse(VetoState.PROHIBITED.isMoreImportantThan(VetoState.PROHIBITED));
	}

	@Test
	public void isMoreImportantThan_PermittedWithComment() {
		assertTrue(VetoState.PERMITTED_WITH_COMMENT.isMoreImportantThan(VetoState.PERMITTED));
		assertFalse(VetoState.PERMITTED_WITH_COMMENT.isMoreImportantThan(VetoState.PERMITTED_WITH_COMMENT));
		assertFalse(VetoState.PERMITTED_WITH_COMMENT.isMoreImportantThan(VetoState.PROHIBITED));
	}

	@Test
	public void isMoreImportantThan_Permitted() {
		assertFalse(VetoState.PERMITTED.isMoreImportantThan(VetoState.PERMITTED));
		assertFalse(VetoState.PERMITTED.isMoreImportantThan(VetoState.PERMITTED_WITH_COMMENT));
		assertFalse(VetoState.PERMITTED.isMoreImportantThan(VetoState.PROHIBITED));
	}
}
