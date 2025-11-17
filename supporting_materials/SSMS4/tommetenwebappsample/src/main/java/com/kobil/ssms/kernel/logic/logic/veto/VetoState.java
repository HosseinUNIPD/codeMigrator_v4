package com.kobil.ssms.kernel.logic.logic.veto;

/**
 * 
 * @author Christian Valentin
 *
 */
public enum VetoState {

	PERMITTED,
	PERMITTED_WITH_COMMENT,
	PROHIBITED;
	
	public boolean isMoreImportantThan(VetoState other) {
		return compareTo(other) > 0;
	}
}
