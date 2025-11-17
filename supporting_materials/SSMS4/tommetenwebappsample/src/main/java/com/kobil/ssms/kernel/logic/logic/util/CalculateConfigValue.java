package com.kobil.ssms.kernel.logic.logic.util;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

import jakarta.enterprise.context.ApplicationScoped;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.config.ConfigParameter;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;

/**
 * This class contains utility functions to calculate configuration values which are influenced by the scalability factor.
 * The maximum value for each configuration parameter is coming from a properties file. 
 * If the properties file does not exist or a parameter is missing the default values are coming from {@link ConfigParameter}.   
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
@ApplicationScoped
public class CalculateConfigValue {

	static final Logger logger = LogManager.getLogger(CalculateConfigValue.class);

	static final String MAX_CONFIG_VALUES = "maxConfigValues.properties";

	private Properties prop;

	public CalculateConfigValue() {
		prop = reload(SettingsProducer.getSsmsHome());
	}

	private Properties reload(final File ssmsHome) {

		File propertiesFile = new File(ssmsHome, "/" + MAX_CONFIG_VALUES);

		try {
			prop = PropertiesUtils.loadProp(propertiesFile);
			return prop;
		} catch (IOException e) {
			if (logger.isDebugEnabled()) {
				logger.debug("Failed to load file " + propertiesFile.getAbsolutePath() + ".", e);
			}
			// Nothing to do.
			/** If the file could not be load take the default values from {@link ConfigParameter}. **/
			return null;
		}

	}

	public int getConfigurationValue(final ConfigParameter configParameter, final int scalabilityFactor) {

		double maxConfigValue = calculateMaxConfigValue(configParameter);
		double roundedConfigurationValue = Math.round((maxConfigValue / 100) * scalabilityFactor * 10);

		return (roundedConfigurationValue < 1) ? 1 : (int) roundedConfigurationValue;

	}

	private int calculateMaxConfigValue(final ConfigParameter configParameter) {

		if (prop == null) {
			return configParameter.getScalabilityDefault();
		} else {
			String maxConfigValueString = prop.getProperty(configParameter.getKey());

			if (maxConfigValueString == null) {
				return configParameter.getScalabilityDefault();
			} else {
				int maxConfigValue;

				try {
					maxConfigValue = Integer.parseInt(maxConfigValueString);
				} catch (NumberFormatException e) {
					logger.warn("The configuration value for "
							+ configParameter.name()
							+ " is invalid configured. The current value "
							+ maxConfigValueString
							+ " does exceed the permitted range from 1 to MAX INT. The server will use the default maximum value ("
							+ configParameter.getScalabilityDefault() + ").");

					return configParameter.getScalabilityDefault();
				}

				if (maxConfigValue <= 0) {
					logger.warn("The configuration value for "
							+ configParameter.name()
							+ " is invalid configured. The current value "
							+ maxConfigValue
							+ " does exceed the permitted range from 1 to MAX INT. The server will use the default maximum value ("
							+ configParameter.getScalabilityDefault() + ").");

					return configParameter.getScalabilityDefault();
				}

				return maxConfigValue;
			}
		}
	}
}
