package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

/**
 * 
 * The class is used to contain full details for advanced settings.
 * 
 * <br>See a description of all parameters in the respective setter methods.
 * 
 * @author Emil Seytveliev
 *
 */
public class AdvancedSettingDto implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String moduleId;
	private String settingName;
	private String value;
	
	public AdvancedSettingDto(String moduleId, String settingName, String value) {
		this.moduleId = moduleId;
		this.settingName = settingName;
		this.value = value;
	}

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

	public String getValue() {
		return value;
	}

	/**
	 * This is the String representation of advanced settings values.
	 * 
	 */
	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return "AdvancedSettingDto [moduleId=" + moduleId + ", settingName=" + settingName + "]";
	}
}
