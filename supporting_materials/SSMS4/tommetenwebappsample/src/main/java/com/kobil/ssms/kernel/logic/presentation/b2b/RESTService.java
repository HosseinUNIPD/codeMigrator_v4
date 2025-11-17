package com.kobil.ssms.kernel.logic.presentation.b2b;

import java.io.Serializable;
import java.util.Map;

import com.kobil.ssms.kernel.logic.logic.http.RequestValue;
import com.kobil.ssms.kernel.logic.logic.http.ResponseValue;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleControl;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public interface RESTService extends Serializable {

	/**
	 * REST service-parameter
	 */
	String SERVICE = "service";

	ModuleControl getModule();
	
	String getName();
	
	void checkRequest(Map<String, RequestValue> args) throws ServiceException;
	
	ResponseValue processRequest(Map<String, RequestValue> args) throws ServiceException;
}
