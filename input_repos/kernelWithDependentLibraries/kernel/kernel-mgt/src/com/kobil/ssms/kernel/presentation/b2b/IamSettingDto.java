package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

/**
 * 
 * The class is used to contain full details for IAM settings.
 * 
 * <br>See a description of all parameters in the respective setter methods.
 * 
 * @author Roman Trenda
 *
 */
public class IamSettingDto implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String settingName;
	private String value;
	
	public IamSettingDto(String settingName, String value) {
		this.settingName = settingName;
		this.value = value;
	}

	public String getSettingName() {
		return settingName;
	}

	/**
	 * This is the variable name of the IAM setting.
	 * The String is the exact name as seen in the IAM settings GUI.
	 * 
	 */
	public void setSettingName(String settingName) {
		this.settingName = settingName;
	}

	public String getValue() {
		return value;
	}

	/**
	 * This is the String representation of IAM settings values.
	 * 
	 */
	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return "IamSettingDto [settingName=" + settingName + "]";
	}
}
