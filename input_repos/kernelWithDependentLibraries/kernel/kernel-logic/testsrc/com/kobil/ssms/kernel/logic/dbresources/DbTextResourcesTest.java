package com.kobil.ssms.kernel.logic.dbresources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.lang.reflect.InvocationTargetException;
import java.util.Properties;

import org.junit.Test;

import com.kobil.utils.ReflectionUtils;

/**
 * This test class contains test cases for {@link DbTextResources}.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class DbTextResourcesTest {

	private static final String KEY = "key1";
	private static final String KEY2 = "key2";

	private static final String VALUE = "äöü";
	private static final String VALUE2 = "Müllm\u00E4nner";

	private DbTextResources dbTextResources = new DbTextResources();

	@Test
	public void properties2Bytes_bytes2Properties_umlauts() throws IllegalAccessException, IllegalArgumentException,
			InvocationTargetException, NoSuchMethodException, SecurityException {

		Properties originalProperties = new Properties();
		originalProperties.setProperty(KEY, VALUE);
		originalProperties.setProperty(KEY2, VALUE2);

		byte[] bytes = (byte[]) ReflectionUtils.invokeMethod(dbTextResources, "properties2Bytes", originalProperties);

		Properties resultProperties = (Properties) ReflectionUtils.invokeMethod(dbTextResources, "bytes2Properties", bytes);
		
		assertNotNull(resultProperties);
		assertEquals(originalProperties.size(), resultProperties.size());
		assertEquals(originalProperties.getProperty(KEY), resultProperties.getProperty(KEY));
		assertEquals(VALUE, resultProperties.getProperty(KEY));
		assertEquals(originalProperties.getProperty(KEY2), resultProperties.getProperty(KEY2));
		assertEquals(VALUE2, resultProperties.getProperty(KEY2));
	}
}
