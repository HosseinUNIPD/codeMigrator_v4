package com.kobil.ssms.kernel.logic.logic.dbresources;

import java.util.Enumeration;
import java.util.Properties;
import java.util.ResourceBundle;

/**
 * Creates a ResourceBundle from Properties.
 * 
 * @author Roman Trenda
 *
 */
public class DbResourceBundle extends ResourceBundle {
	
	private Properties properties;

	public DbResourceBundle(Properties properties) {
		this.properties = properties;
	}

	@Override
	@SuppressWarnings("unchecked")
	public Enumeration<String> getKeys() {
		return (Enumeration<String>) properties.propertyNames();
	}

	@Override
	protected Object handleGetObject(String key) {
		return properties.getProperty(key);
	}
	
}
