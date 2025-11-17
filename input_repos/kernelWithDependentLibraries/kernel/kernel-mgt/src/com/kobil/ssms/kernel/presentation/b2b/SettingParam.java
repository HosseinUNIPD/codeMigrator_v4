package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

import javax.xml.bind.annotation.XmlElement;

/**
 * Class that is used to keep details of advanced settings.
 *  
 * <br>See a description of all parameters in the respective setter methods.
 *  
 * @author emil.seytveliev
 *
 */
public class SettingParam implements Serializable {

	private static final long serialVersionUID = 5113383867884079836L;

	private String moduleId;
	private String settingName;

	public SettingParam() {

	}

	public SettingParam(String moduleId, String settingName) {
		this.moduleId = moduleId;
		this.settingName = settingName;
	}

	@XmlElement(required = true)
	public String getModuleId() {
		return moduleId;
	}

	/**
	 * This is the module ID
	 * 
	 * Available module IDs:<br>
	 * <li> kernel - Advanced Settings in Administration menu
	 * <li> system - Advanced Settings in System-Configuration menu (Only for master tenant)
	 *               a sub-tenant cannot use this module ID.
	 * <li> pam - Password authentication module
	 * <li> secovid - SecOVID module
	 * <li> asm - App security management
	 * <li> som - SecOPTIC module
	 * 
	 */
	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}
	
	@XmlElement(required = true)
	public String getSettingName() {
		return settingName;
	}

	/**
	 * This is the variable name of the advanced setting of the module.
	 * The String is the exact name as seen in the Advanced-Settings GUI.
	 * 
	 */
	public void setSettingName(String settingName) {
		this.settingName = settingName;
	}

	@Override
	public String toString() {
		return "SettingParam [moduleId=" + moduleId + ", settingName=" + settingName + "]";
	}	
}
