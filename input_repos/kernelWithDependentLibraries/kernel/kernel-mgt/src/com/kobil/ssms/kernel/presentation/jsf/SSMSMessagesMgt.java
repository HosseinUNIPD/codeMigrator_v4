package com.kobil.ssms.kernel.presentation.jsf;

import java.util.Enumeration;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import javax.faces.context.FacesContext;


/**
 * 
 * This class allows to get an localized string using the key. If key is not found the it returns the key
 * 
 * @author Emanuel Galea
 * 
 */
public class SSMSMessagesMgt extends ResourceBundle {

//	private static Logger logger = Logger.getLogger(SSMSMessagesMgt.class);

	public static final String MESSAGE_NO_PERMISSION = "message.no.permission";
	public static final String MESSAGE_LICENCE_CHECK_FAILED = "message.licence.check.error";
	
	public SSMSMessagesMgt() {
        setParent(getBundle("com.kobil.ssms.kernel.resources.SSMSMessages", FacesContext.getCurrentInstance().getViewRoot().getLocale()));
    }

	 @Override
	 public Enumeration<String> getKeys() {
	        return parent.getKeys();
	 }

	  @Override
	 protected Object handleGetObject(String key) {
		  try {
			  return parent.getObject(key);
		  } catch (MissingResourceException exp) {
			  return key;
		  }
	 }
}
