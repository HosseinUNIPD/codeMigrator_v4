package com.kobil.ssms.kernel.logic.logic.settings;

import jakarta.xml.bind.annotation.XmlTransient;

/**
 * File for internal statuses of settings
 *
 * @author Kostiantyn Shcheniatskyi
 */

public class StatusSettings {
	/**
	 * This parameter is set to true means that the settings are loaded by default due to an error when processing
	 */
	private boolean defaultLoaded;

	@XmlTransient
	public boolean isDefaultLoaded() {
		return defaultLoaded;
	}

	public void setDefaultLoaded(boolean defaultLoaded) {
		this.defaultLoaded = defaultLoaded;
	}
}