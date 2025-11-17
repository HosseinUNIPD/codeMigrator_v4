package com.kobil.ssms.kernel.logic.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Properties;

import javax.xml.bind.JAXBException;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.config.ConfigParameter;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

import static org.junit.Assert.*;

/**
 * This class contains test cases for {@link CalculateConfigValue};
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public class CalculateConfigValueTest {

	private static final File SSMS_HOME = new File("testdata/scalabilityFactor/");

	private static int SCABILITY_FACTOR = 4;

	private CalculateConfigValue calculateConfigValue;

	@Before
	public void setup() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		calculateConfigValue = new CalculateConfigValue();
	}

	@Test
	public void getConfigurationValue_fromFile() throws JAXBException, IOException, NoSuchMethodException,
			SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {

		/**
		 * Set a correct SSMS home directory.
		 * In this case the logic does find the properties file, which holds the maximum configuration values.
		 * The maximum configuration values are coming from the properties file.
		 */
		Properties maxConfigValuesProperties = (Properties) 
				ReflectionUtils.invokeMethod(calculateConfigValue, "reload", new File(SSMS_HOME.getAbsolutePath()));
		assertNotNull("Properties file " + SSMS_HOME.getAbsoluteFile() + "\\" + CalculateConfigValue.MAX_CONFIG_VALUES
				+ " does not exist!", maxConfigValuesProperties);

		double expectedValue = Math.round((Double.parseDouble(maxConfigValuesProperties
				.getProperty(ConfigParameter.TOMCAT_MAX_THREADS.getKey())) / 100) * SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue,
				calculateConfigValue.getConfigurationValue(ConfigParameter.TOMCAT_MAX_THREADS, SCABILITY_FACTOR));

		expectedValue = Math.round((Double.parseDouble(maxConfigValuesProperties
				.getProperty(ConfigParameter.TOMCAT_MAX_ACCEPT_COUNT.getKey())) / 100) * SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue,
				calculateConfigValue.getConfigurationValue(ConfigParameter.TOMCAT_MAX_ACCEPT_COUNT, SCABILITY_FACTOR));

	}

	@Test
	public void getConfigurationValue_fromDefault() throws FileNotFoundException, JAXBException, NoSuchMethodException,
			SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {

		/**
		 * Set an invalid SSMS home directory.
		 * In this case the logic does not find the properties file, which holds the maximum configuration values.
		 * The maximum configuration values are coming from {@link ConfigParameter}.
		 */
		File invalid_SSMS_HOME = new File("invalid_SSMS_home_directory");

		Properties maxConfigValuesProperties = (Properties) 
				ReflectionUtils.invokeMethod(calculateConfigValue, "reload", new File(invalid_SSMS_HOME.getAbsolutePath()));
		assertNull("Properties file " + invalid_SSMS_HOME.getAbsoluteFile() + "\\"
				+ CalculateConfigValue.MAX_CONFIG_VALUES + " must not exist for the current test!",
				maxConfigValuesProperties);

		double expectedValue = Math.round(((double) ConfigParameter.TOMCAT_MAX_THREADS.getScalabilityDefault() / 100)
				* SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue,
				calculateConfigValue.getConfigurationValue(ConfigParameter.TOMCAT_MAX_THREADS, SCABILITY_FACTOR));

		expectedValue = Math.round(((double) ConfigParameter.TOMCAT_MAX_ACCEPT_COUNT.getScalabilityDefault() / 100)
				* SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue,
				calculateConfigValue.getConfigurationValue(ConfigParameter.TOMCAT_MAX_ACCEPT_COUNT, SCABILITY_FACTOR));

		expectedValue = Math.round(((double) ConfigParameter.JGROUP_MAX_THREAD_POOL_SIZE.getScalabilityDefault() / 100)
				* SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue, calculateConfigValue.getConfigurationValue(
				ConfigParameter.JGROUP_MAX_THREAD_POOL_SIZE, SCABILITY_FACTOR));

		expectedValue = Math.round(((double) ConfigParameter.KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE
				.getScalabilityDefault() / 100) * SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue, calculateConfigValue.getConfigurationValue(
				ConfigParameter.KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE, SCABILITY_FACTOR));

	}

	@Test
	public void getConfigurationValue_valueMissingInFile() throws IOException, JAXBException, NoSuchMethodException,
			SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {

		/**
		 * Set a correct SSMS home directory.
		 * In this case the logic does find the properties file, which holds the maximum configuration values.
		 * The maximum configuration values are coming from the properties file.
		 * 
		 * ATTENTION: 
		 * In this test case the properties file could be found but the expected property does not exist.
		 * In this case the maximum configuration values are coming from {@link ConfigParameter}.
		 */
		Properties maxConfigValuesProperties = (Properties) 
				ReflectionUtils.invokeMethod(calculateConfigValue, "reload", new File(SSMS_HOME.getAbsolutePath()));
		assertNotNull("Properties file " + SSMS_HOME.getAbsoluteFile() + "\\" + CalculateConfigValue.MAX_CONFIG_VALUES
				+ " does not exist!", maxConfigValuesProperties);

		double expectedValue = Math.round(((double) ConfigParameter.KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE
				.getScalabilityDefault() / 100) * SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue, calculateConfigValue.getConfigurationValue(
				ConfigParameter.KERNEL_TASK_EXECUTOR_MAX_THREAD_POOL_SIZE, SCABILITY_FACTOR));

	}

	@Test
	public void getConfigurationValue_valueInvalidInFile() throws NoSuchMethodException, SecurityException,
			IllegalAccessException, IllegalArgumentException, InvocationTargetException {

		/**
		 * Set a correct SSMS home directory.
		 * In this case the logic does find the properties file, which holds the maximum configuration values.
		 * The maximum configuration values are coming from the properties file.
		 * 
		 * ATTENTION: 
		 * In this test case the properties file could be found but the expected property is configured with an invalid value.
		 * In this case the maximum configuration values are coming from {@link ConfigParameter}.
		 */

		Properties maxConfigValuesProperties = (Properties)
			ReflectionUtils.invokeMethod(calculateConfigValue, "reload", new File(SSMS_HOME.getAbsolutePath()));
		assertNotNull("Properties file " + SSMS_HOME.getAbsoluteFile() + "\\" + CalculateConfigValue.MAX_CONFIG_VALUES
				+ " does not exist!", maxConfigValuesProperties);

		double expectedValue = Math
				.round(((double) ConfigParameter.JGROUP_MAX_THREAD_POOL_SIZE.getScalabilityDefault() / 100)
						* SCABILITY_FACTOR * 10);
		assertEquals((int) expectedValue, calculateConfigValue.getConfigurationValue(
				ConfigParameter.JGROUP_MAX_THREAD_POOL_SIZE, SCABILITY_FACTOR));

	}

}
