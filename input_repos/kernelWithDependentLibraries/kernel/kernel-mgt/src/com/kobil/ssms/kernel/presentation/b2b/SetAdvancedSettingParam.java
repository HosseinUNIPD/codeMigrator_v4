package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

import javax.xml.bind.annotation.XmlElement;

/**
 * This class contains full details for an advanced setting.
 * 
 * <br>See a description of all parameters in the respective setter methods.
 * 
 * @author emil.seytveliev
 *
 */
public class SetAdvancedSettingParam implements Serializable {

	private static final long serialVersionUID = 3632791987204822158L;

	private SettingParam settingParam;
	private String value;

	public SetAdvancedSettingParam() {

	}

	@XmlElement(required = true)
	public SettingParam getSettingParam() {
		return settingParam;
	}

	/**
	 * {@link SettingParam} parameter that contains ModuleId and Advanced Setting's variable name.
	 * 
	 */
	public void setSettingParam(SettingParam settingParam) {
		this.settingParam = settingParam;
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
		return "SetAdvancedSettingParam [settingParam=" + settingParam + "]";
	}

}
