package com.kobil.ssms.kernel.presentation.jsf;

import com.kobil.ssms.kernel.logic.permission.UserSession;

/**
 * Interface for all modules (gui components)
 *
 * @author Simon Kulessa
 * @author Manuel Hartl / FlexSecure GmbH
 */
public interface JSFModule {

	/**
	 * determines ordering of module views.
	 * @return ordering number 
	 */
    int getPosition();
	
    /**
     * @return localized name of the module to be displayed
     */
    String getDisplayName();

    /**
     * @return name of the module
     */
    String getModuleName();
    
    /**
     * used by JSF: index.jsp 
     * @return navigation string
     */
    String navigateTo();
    
    /**
     * check if current {@link UserSession} contains required permission to see the view.
     * @return {@code true}, if permissions are present, otherwise {@code false} 
     */
    boolean isViewPermission();
    
    /**
     * checks if a given user exists in the scope of the module. 
     * @param userId to check
     * @return {@code true}, if the user exists in the scope of the module, otherwise {@code false} 
     */
	boolean isUserExist(String userId);
}
