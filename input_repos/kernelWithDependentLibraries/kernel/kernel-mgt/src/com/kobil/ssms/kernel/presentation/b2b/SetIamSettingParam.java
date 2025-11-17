package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

import javax.xml.bind.annotation.XmlElement;

/**
 * This class contains full details for an IAM setting.
 * 
 * <br>See a description of all parameters in the respective setter methods.
 * 
 * @author roman.trenda
 *
 */
public class SetIamSettingParam implements Serializable {

	private static final long serialVersionUID = 3632791987204822158L;

	private String settingName;
	private String value;

	public SetIamSettingParam() {

	}

	@XmlElement(required = true)
	public String getSettingName() {
		return settingName;
	}

	/**
	 * This is the variable name of the IAM setting.
	 */
	public void setSettingName(String settingName) {
		this.settingName = settingName;
	}

	@XmlElement(required = true)
	public String getValue() {
		return value;
	}

	/**
	 * This is the String representation of the variable.
	 * To set a boolean value, set this string to 'true'. Any other value will set the value to false.
	 * 
	 */
	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return "SetIamSettingParam [settingName=" + settingName + "]";
	}
}
