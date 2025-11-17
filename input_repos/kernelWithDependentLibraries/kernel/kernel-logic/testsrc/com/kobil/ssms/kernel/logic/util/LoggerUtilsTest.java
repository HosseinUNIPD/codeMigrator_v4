package com.kobil.ssms.kernel.logic.util;

import org.apache.log4j.MDC;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.UnitTestUtils;

import static org.junit.Assert.*;

public class LoggerUtilsTest {

	private KernelSettingsMaster kernelSettingsMaster;

	@BeforeClass
	public static void setupClass() {
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();
	}

	@Before
	public void setup() {
		// always reset to default.
		kernelSettingsMaster = new KernelSettingsMaster();
	}

	@Test
	public void testSetMgtMdc_MGT() {
		LoggerUtils.setMGT();
		assertEquals(SsmsNodeType.MGT, LoggerUtils.getContextNodeType());
	}

	@Test
	public void testSetMgtMdc_SVC() {
		LoggerUtils.setSVC();
		assertEquals(SsmsNodeType.SVC, LoggerUtils.getContextNodeType());
	}
	
	@Test
	public void testSetMdcNodeType_null() {
		LoggerUtils.setMdcNodeType(null);
		assertNull(MDC.get(LoggerUtils.MDC_NODE_TYPE));
	}

	@Test
	public void testGetContextNodeType_notSet() {
		MDC.remove(LoggerUtils.MDC_NODE_TYPE);
		assertNull(LoggerUtils.getContextNodeType());
	}

	@Test
	public void testGetContextNodeType_UnknownType() {
		MDC.put(LoggerUtils.MDC_NODE_TYPE, "SomeUnknownNode");
		assertNull(LoggerUtils.getContextNodeType());
	}

	@Test
	public void testPutSessionContext() {
		LoggerUtils.putSessionContext("TestSessionId");
		assertEquals("[SID:TestSessionId]", MDC.get(LoggerUtils.MDC_SESSIONID));
	}

	@Test
	public void testPutTenantInfo() {
		LoggerUtils.setMdcTenantInfo("tenantInfo");
		assertEquals("[T:tenantInfo]", MDC.get(LoggerUtils.MDC_TENANT_INFO));
	}

	@Test
	public void testRemoveSessionContext() {
		LoggerUtils.putSessionContext("ToBeRemovedSessionId");
		LoggerUtils.removeSessionContext();
		assertNull(MDC.get(LoggerUtils.MDC_SESSIONID));
	}

	@Test
	public void testInitLog4j_defaultSettings() {
		SettingsProducer.setSvcRunning(true);

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertTrue(logger.isInfoEnabled());
		assertFalse(logger.isDebugEnabled());
		assertFalse(logger.isTraceEnabled());
	}

	@Test
	public void testInitLog4j_traceLevel() {
		SettingsProducer.setSvcRunning(true);
		kernelSettingsMaster.setLogLevel("TRACE");

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertTrue(logger.isInfoEnabled());
		assertTrue(logger.isDebugEnabled());
		assertTrue(logger.isTraceEnabled());
	}
	
	@Test
	public void testInitLog4j_AdditionalAllTraceLevel() {
		SettingsProducer.setSvcRunning(true);
		kernelSettingsMaster.setLogLevel("TRACE");
		kernelSettingsMaster.setAdditionalLoggers("all");

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertTrue(logger.isInfoEnabled());
		assertTrue(logger.isDebugEnabled());
		assertTrue(logger.isTraceEnabled());
		
		Logger rootLogger = LogManager.getRootLogger();
		assertTrue(rootLogger.isInfoEnabled());
		assertTrue(rootLogger.isDebugEnabled());
		assertTrue(rootLogger.isTraceEnabled());
	}
	
	@Test
	public void testInitLog4j_AdditionalUnknownTraceLevel() {
		SettingsProducer.setSvcRunning(true);
		kernelSettingsMaster.setLogLevel("TRACE");
		kernelSettingsMaster.setAdditionalLoggers("SomeFancyLogger");

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertTrue(logger.isInfoEnabled());
		assertTrue(logger.isDebugEnabled());
		assertTrue(logger.isTraceEnabled());
		
		Logger someLogger = LogManager.getLogger("SomeFancyLogger");
		assertTrue(someLogger.isInfoEnabled());
		assertTrue(someLogger.isDebugEnabled());
		assertTrue(someLogger.isTraceEnabled());
	}
	
	@Test
	public void testInitLog4j_AdditionalReportDebugLevel() {
		SettingsProducer.setSvcRunning(true);
		kernelSettingsMaster.setLogLevel("DEBUG");
		kernelSettingsMaster.setAdditionalLoggers("Reporting");

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertTrue(logger.isInfoEnabled());
		assertTrue(logger.isDebugEnabled());
		assertFalse(logger.isTraceEnabled());
		
		Logger reportingLogger = LogManager.getLogger("Reporting");
		assertTrue(reportingLogger.isInfoEnabled());
		assertTrue(reportingLogger.isDebugEnabled());
		assertFalse(reportingLogger.isTraceEnabled());
	}

	@Test(expected = IllegalArgumentException.class)
	public void adjustLogLevels_wrong_empty_level() throws IllegalArgumentException {
		kernelSettingsMaster.setLogLevel("");
		LoggerUtils.adjustLogLevels(kernelSettingsMaster);
	}

	@Test(expected = IllegalArgumentException.class)
	public void adjustLogLevels_wrong_level() throws IllegalArgumentException {
		kernelSettingsMaster.setLogLevel("TEST");
		LoggerUtils.adjustLogLevels(kernelSettingsMaster);
	}

	@Test
	public void adjustLogLevels_info_to_warn_level() throws IllegalArgumentException {
		SettingsProducer.setSvcRunning(true);
		kernelSettingsMaster.setLogLevel("INFO");
		String loggerName = "WarnLogger";
		kernelSettingsMaster.setAdditionalLoggers(loggerName);

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertFalse(logger.isTraceEnabled());
		assertFalse(logger.isDebugEnabled());
		assertTrue(logger.isInfoEnabled());
		assertTrue(logger.isWarnEnabled());
		assertTrue(logger.isErrorEnabled());
		assertTrue(logger.isFatalEnabled());

		kernelSettingsMaster.setLogLevel("WARN");
		LoggerUtils.adjustLogLevels(kernelSettingsMaster);

		Logger rootLogger = LogManager.getLogger(loggerName);
		assertFalse(rootLogger.isTraceEnabled());
		assertFalse(rootLogger.isDebugEnabled());
		assertFalse(rootLogger.isInfoEnabled());
		assertTrue(rootLogger.isWarnEnabled());
		assertTrue(rootLogger.isErrorEnabled());
		assertTrue(rootLogger.isFatalEnabled());
	}

	@Test
	public void adjustLogLevels_warn_to_error_level() throws IllegalArgumentException {
		SettingsProducer.setSvcRunning(true);
		kernelSettingsMaster.setLogLevel("WARN");
		String loggerName = "WarnLogger";
		kernelSettingsMaster.setAdditionalLoggers(loggerName);

		Logger logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettingsMaster);
		assertEquals(LoggerUtils.SSMS_LOGGER_BASE_NAME, logger.getName());
		assertFalse(logger.isTraceEnabled());
		assertFalse(logger.isDebugEnabled());
		assertFalse(logger.isInfoEnabled());
		assertTrue(logger.isWarnEnabled());
		assertTrue(logger.isErrorEnabled());
		assertTrue(logger.isFatalEnabled());

		kernelSettingsMaster.setLogLevel("ERROR");
		LoggerUtils.adjustLogLevels(kernelSettingsMaster);

		Logger rootLogger = LogManager.getLogger(loggerName);
		assertFalse(rootLogger.isTraceEnabled());
		assertFalse(rootLogger.isDebugEnabled());
		assertFalse(rootLogger.isInfoEnabled());
		assertFalse(rootLogger.isWarnEnabled());
		assertTrue(rootLogger.isErrorEnabled());
		assertTrue(rootLogger.isFatalEnabled());
	}
}
