package com.kobil.ssms.kernel.logic.logic.modules;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class ModuleControlException extends Exception {

	private static final long serialVersionUID = 1L;

	public ModuleControlException(Throwable t) {
		super(t);
	}

	public ModuleControlException(String string) {
		super(string);
	}

}
