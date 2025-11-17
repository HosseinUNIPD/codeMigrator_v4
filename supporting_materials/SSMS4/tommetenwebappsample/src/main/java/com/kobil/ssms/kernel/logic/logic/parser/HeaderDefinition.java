package com.kobil.ssms.kernel.logic.logic.parser;


/**
 * 
 * @author Simon Kulessa
 *
 */
public class HeaderDefinition {

	private int index;
	private boolean optional;

	public HeaderDefinition() {
	}

	public HeaderDefinition(boolean optional) {
		this.optional = optional;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	public int getIndex() {
		return this.index;
	}
	
	public boolean isOptional() {
		return optional;
	}
}
