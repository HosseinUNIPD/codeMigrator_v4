package com.kobil.ssms.kernel.logic.logic.settings;

import java.io.Serializable;

/**
 * Interface for 'advanced setting' classes
 * 
 * @author Emanuel Galea
 */
public interface ModuleSettings extends Cloneable, Serializable {
	/**
	 * This parameter is set to true means that the settings are loaded by default due to an error when processing
	 */
	boolean isDefaultLoaded();

	void setDefaultLoaded(boolean defaultLoaded);

	Object clone() throws CloneNotSupportedException;
}
