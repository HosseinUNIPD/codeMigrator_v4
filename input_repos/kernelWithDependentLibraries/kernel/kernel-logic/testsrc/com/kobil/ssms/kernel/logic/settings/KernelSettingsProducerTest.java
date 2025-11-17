package com.kobil.ssms.kernel.logic.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.tracing.exporter.TraceExporterType;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link KernelSettingsProducer}.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class KernelSettingsProducerTest {

	private static final String VALIDATE_LOG_LEVEL = "validateLogLevel";
	private static final String VALIDATE_TRACE_EXPORTER = "validateTraceExporter";
	private static final String VALIDATE_TRACE_SAMPLER = "validateTraceSampler";
	private static final String VERIFY = "verify";
	private static final String VALIDATE_REST_SERVICES_CREDENTIALS = "validateRestServicesCredentials";
	private static final String VALIDATE_ADDRESS_BOOK_SERVERS = "validateAdressBookServers";
	private static final String VALIDATE_TRACE_EXPORTER_URL = "validateTraceExporterUrl";

	@Test
	public void verify_TimeZoneIsNull() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setServerTimeZone(null);

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VERIFY, new Object[] {kernelSettings},  new Class[] { KernelSettingsTenant.class } );
	}

	@Test
	public void verify_TimeZoneIsEmpty() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setServerTimeZone("");

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VERIFY, new Object[] {kernelSettings},  new Class[] { KernelSettingsTenant.class } );
	}

	@Test
	public void verify_TimeZoneIsNotValid() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String invalidTimeZone = "invalidTimeZone";
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setServerTimeZone(invalidTimeZone);

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VERIFY, new Object[] {kernelSettings},  new Class[] { KernelSettingsTenant.class } );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid Time Zone: invalidTimeZone", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void verify_TimeZoneIsValid() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();


		String validTimeZone = "Europe/Berlin";
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setServerTimeZone(validTimeZone);

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VERIFY, new Object[] {kernelSettings},  new Class[] { KernelSettingsTenant.class } );
	}

	@Test
	public void validateTraceSampler_SamplerIsNull() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceSampler = null;
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_SAMPLER, new Object[] {traceSampler}, new Class[] {String.class} );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace sampler: null", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceSampler_SamplerIsEmpty() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceSampler = "";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_SAMPLER, traceSampler );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace sampler: ", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceSampler_SamplerIsBlank() throws Exception {

		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceSampler = " ";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_SAMPLER, traceSampler );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace sampler:  ", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceSampler_SamplerIsUnknown() throws Exception {

		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceSampler = "Unknown";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_SAMPLER, traceSampler );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace sampler: Unknown", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceSampler_SamplerIsLowerCase() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceSampler = "always";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_SAMPLER, traceSampler );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace sampler: always", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceSampler_success() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		List<String> knownLevels = Arrays.asList("Never", "Always", "Probabilistic");

		for (String traceSampler : knownLevels) {
			// nothing should happen, when an allowed item is passed
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_SAMPLER, traceSampler );
		}
	}

	@Test
	public void validateTraceExporter_ExporterIsNull() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporter = null;
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER, new Object[] {traceExporter} , new Class[] {String.class} );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace exporter: null", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporter_ExporterIsEmpty() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporter = "";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER, traceExporter );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace exporter: ", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporter_ExporterIsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporter = " ";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER, traceExporter );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace exporter:  ", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporter_ExporterIsUnknown() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporter = "Unknown";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER, traceExporter );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace exporter: Unknown", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporter_ExporterIsLowerCase() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporter = "zipkin";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER, traceExporter );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid trace exporter: zipkin", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporter_success() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		List<String> knownExporters = Arrays.asList("None", "Jaeger", "Zipkin", "OpenCensus Service");

		for (String traceExporter : knownExporters) {
			// nothing should happen, when an allowed item is passed
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER, traceExporter );
		}
	}

	@Test
	public void validateLogLevel_LevelIsNull() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String logLevel = null;
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_LOG_LEVEL,new Object[] { logLevel }, new Class[] {String.class} );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("Invalid log level: null", "Invalid log level: null", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateLogLevel_LevelIsEmpty() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String logLevel = "";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_LOG_LEVEL, logLevel );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid log level: ", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateLogLevel_LevelIsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String logLevel = " ";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_LOG_LEVEL, logLevel );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid log level:  ", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateLogLevel_LevelIsUnknown() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String logLevel = "Unknown";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_LOG_LEVEL, logLevel );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid log level: Unknown", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateLogLevel_LevelIsLowerCase() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String logLevel = "trace";
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_LOG_LEVEL, logLevel );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid log level: trace", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateLogLevel_success() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		List<String> knownLevels = Arrays.asList("WARN", "INFO", "DEBUG", "TRACE");

		for (String logLevel : knownLevels) {
			// nothing should happen, when an allowed item is passed
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_LOG_LEVEL, logLevel );
		}
	}

	@Test
	public void validateRestServicesCredentials_UserAndPasswordAreNotSet1() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String restUser = null;
		String restPwd = "";
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setUsernameForRESTServices(restUser);
		kernelSettings.setPasswordForRESTServices(restPwd);

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_REST_SERVICES_CREDENTIALS, new Object[] {kernelSettings}, new Class[] { KernelSettingsTenant.class } );
	}

	@Test
	public void validateRestServicesCredentials_UserAndPasswordAreNotSet2() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String restUser = "";
		String restPwd = null;
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setUsernameForRESTServices(restUser);
		kernelSettings.setPasswordForRESTServices(restPwd);

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_REST_SERVICES_CREDENTIALS, new Object[] {kernelSettings}, new Class[] { KernelSettingsTenant.class } );
	}

	@Test
	public void validateRestServicesCredentials_UserNotSet() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();


		String restUser = "";
		String restPwd = "pwd";
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setUsernameForRESTServices(restUser);
		kernelSettings.setPasswordForRESTServices(restPwd);

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_REST_SERVICES_CREDENTIALS, new Object[] {kernelSettings}, new Class[] { KernelSettingsTenant.class } );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid REST credentials. Either both, 'Username For REST Services' and 'Password For REST Services' have to be set, or none of them.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateRestServicesCredentials_PasswordAreNotSet() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String restUser = "user";
		String restPwd = null;
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setUsernameForRESTServices(restUser);
		kernelSettings.setPasswordForRESTServices(restPwd);

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_REST_SERVICES_CREDENTIALS, new Object[] {kernelSettings}, new Class[] { KernelSettingsTenant.class } );
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid REST credentials. Either both, 'Username For REST Services' and 'Password For REST Services' have to be set, or none of them.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateRestServicesCredentials_UserAndPasswordAreSet() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String restUser = "user";
		String restPwd = "pwd";
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setUsernameForRESTServices(restUser);
		kernelSettings.setPasswordForRESTServices(restPwd);

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_REST_SERVICES_CREDENTIALS, new Object[] {kernelSettings}, new Class[] { KernelSettingsTenant.class } );
	}

	@Test
	public void validateAdressBookServers_UrlsAdressBookServersIsNull() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = null;

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, new Object[] {urlsAddressBookServers}, new Class[] { String.class } );
	}

	@Test
	public void validateAdressBookServers_UrlsAdressBookServersIsEmpty() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "";

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
	}

	@Test
	public void validateAdressBookServers_TooManyServers() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "one,two,three";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid address book setting. At most 2 addresses are allowed: one,two,three", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateAdressBookServers_AddressContainsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "with blank";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid address book setting. Addresses must not contain blanks. Please remove any blanks from [with blank].", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateAdressBookServers_AddressNotHttp() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "notHttp";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid address book setting. Addresses have to start with http:// or https://. notHttp", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateAdressBookServers_AddressTooShortHttp() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "http://";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid address book setting. Address missing after protocoll. http://", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateAdressBookServers_AddressTooShortHttps() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();


		String urlsAddressBookServers = "https://";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid address book setting. Address missing after protocoll. https://", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateAdressBookServers_AddressWithBackslash() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		Method method = ReflectionUtils.makeMethodVisible(settingsProducer.getClass(), VALIDATE_ADDRESS_BOOK_SERVERS, new Class[] { String.class });

		String urlsAddressBookServers = "http://abc.com\\";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Invalid address book setting. Backslash not allowed. http://abc.com\\", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateAdressBookServers_success1() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "http://google.com";

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
	}

	@Test
	public void validateAdressBookServers_success2() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String urlsAddressBookServers = "http://google.com,https://kobil.com";

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_ADDRESS_BOOK_SERVERS, urlsAddressBookServers);
	}

	@Test
	public void validateTraceExporterUrl_noExporterConfiguredButExporterUrlIsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = " ";
		
		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.NONE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "No trace exporter is configured. No trace exporter url is allowed.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_noExporterConfiguredButExporterUrl()
			throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "https://kobil.com";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.NONE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "No trace exporter is configured. No trace exporter url is allowed.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_noExporterConfiguredAndExporterUrlIsEmpty() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "";
		
		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.NONE.getDisplayName(), traceExporterUrl);
	}

	@Test
	public void validateTraceExporterUrl_exporterConfiguredButExporterUrlIsNull()
			throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = null;

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, 
					new Object[] {TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl}, 
					new Class[] { String.class, String.class });
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Trace exporter url is missing.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_exporterConfiguredButExporterUrlIsEmpty()
			throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);			
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message", "Trace exporter url is missing.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_urlContainsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "http://with blank.de";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter setting. Addresses must not contain blanks. Please remove any blanks from [http://with blank.de].",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_urlNotHttp() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "notHttp://kobil.com";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter setting. Addresses have to start with http:// or https://. notHttp://kobil.com",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_urlTooShortHttp() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "http://";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter setting. Address missing after protocoll. http://",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_urlTooShortHttps() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "https://";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter setting. Address missing after protocoll. https://",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_urlWithBackslash() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "http://kobil.com\\";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter setting. Backslash not allowed. http://kobil.com\\",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_success()
			throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "https://kobil.com";

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.JAEGER.getDisplayName(), traceExporterUrl);
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_success() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname:1234";

		// nothing should happen
		ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
		
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_NoColon() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname_1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname_1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_OnlyHostname() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_hostnameIsMissing() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = ":1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [:1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_hostnameIsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = " :1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [ :1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_hostnameStartsWithBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = " hostname:1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [ hostname:1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_hostnameEndsWithBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname :1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname :1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portIsMissing() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname:";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname:]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portIsBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname: ";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname: ]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portStartsWithBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname: 1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname: 1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portEndsWithBlank() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname:1234 ";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname:1234 ]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portIsNotNumber() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname:port";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname:port]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portNumberIsNegative() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname:-1";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname:-1]. Port number out of range.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_portNumberIsTooLarge() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname:65536";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname:65536]. Port number out of range.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_hostnameContainsColon() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "host:name:1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [host:name:1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void validateTraceExporterUrl_OpenCensus_DoubleColon() throws Exception {
		KernelSettingsProducer settingsProducer = new KernelSettingsProducer();

		String traceExporterUrl = "hostname::1234";

		try {
			ReflectionUtils.invokeMethod(settingsProducer, VALIDATE_TRACE_EXPORTER_URL, TraceExporterType.OPENCENSUS_SERVICE.getDisplayName(), traceExporterUrl);
			fail("Exception expected.");
		} catch (Exception e) {
			if (e.getCause() != null && e.getCause() instanceof InvocationTargetException) {
				InvocationTargetException ite = (InvocationTargetException) e.getCause();
				SettingsException settingsException = (SettingsException) ite.getTargetException();
				assertEquals("wrong message",
						"Invalid trace exporter url [hostname::1234]. Open Census Service must have the following format: 'hostname:port'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}
}
