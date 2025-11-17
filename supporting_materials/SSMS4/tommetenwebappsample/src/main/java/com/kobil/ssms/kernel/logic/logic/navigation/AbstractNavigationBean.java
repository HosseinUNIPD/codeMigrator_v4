package com.kobil.ssms.kernel.logic.logic.navigation;

import java.io.Serializable;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public abstract class AbstractNavigationBean implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String LINK_RELOAD = "menuLink";
	
	public interface ModulePage {
		String getTitleKey();  
	}
	
}
