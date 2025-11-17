package com.kobil.ssms.kernel.logic.startup;

import com.kobil.ssms.kernel.logic.logic.exception.ConfigurationException;

/**
 * classes that implement this interface want to execute some functions when
 * ssms is starting up
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public interface CheckedOnStartup {

	void startupCheck(String nodeId) throws ConfigurationException;

}
