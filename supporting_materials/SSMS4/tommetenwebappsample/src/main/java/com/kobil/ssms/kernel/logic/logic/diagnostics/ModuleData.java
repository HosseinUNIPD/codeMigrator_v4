package com.kobil.ssms.kernel.logic.logic.diagnostics;

import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;

/**
 * 
 * @author Roman Trenda
 *
 */
@XmlType
@XmlRootElement (name ="moduleData")
public class ModuleData implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	// has to be set in module specific diagnostic methods 
	private String extraData;
	
	// has to be filled in module specific diagnostic methods if a module has advanced settings
	private byte[] settings;
	
	/**
	 * @return the someData
	 */
	public String getSomeData() {
		return extraData;
	}

	/**
	 * @param someData the someData to set
	 */
	public void setSomeData(String someData) {
		this.extraData = someData;
	}

	/**
	 * @return the settings
	 */
	@XmlTransient
	public byte[] getSettings() {
		return settings;
	}

	/**
	 * @param settings the settings to set
	 */
	public void setSettings(byte[] settings) {
		this.settings = settings;
	}
}
