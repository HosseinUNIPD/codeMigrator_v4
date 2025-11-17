package com.kobil.ssms.kernel.logic.logic.settings;

import java.lang.reflect.Proxy;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.TimeZone;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.xml.bind.JAXBException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceSamplerType;
import com.kobil.ssms.kernel.logic.logic.tracing.exporter.TraceExporterType;
import com.kobil.ssms.kernel.logic.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.logic.validators.AllowedIpAddressValidator;

/**
 * @author Emanuel Galea
 */
@ApplicationScoped
public class KernelSettingsProducer extends ParentSettingsProducer {
	private static final String KERNEL_SETTINGS_KEY = "kernel.settings";
	private static final String KERNEL_SETTINGS_TENANT_KEY = "kernel.settings.TENANT";

	private static final String JVM_PROXY_HOST_SECURE_PROPERTY = "https.proxyHost";
	private static final String JVM_PROXY_PORT_SECURE_PROPERTY = "https.proxyPort";
	private static final String JVM_PROXY_HOST_PROPERTY = "http.proxyHost";
	private static final String JVM_PROXY_PORT_PROPERTY = "http.proxyPort";
	private static final String JVM_PROPERTY_NON_PROXY_HOSTS = "http.nonProxyHosts";

	private static final long serialVersionUID = -2395267188885264656L;

	protected static final Logger logger = LogManager.getLogger(KernelSettingsProducer.class);

	@Inject
	private @Any Event<KernelSettings> settingsEvents;
	
	@Inject
	private MasterTenant masterTenant;
	
	static final Class<?>[] SETTINGS_INTERFACES = {KernelSettingsTenantInterface.class, KernelSettingsMasterInterface.class, KernelSettings.class};
	
	@Produces
	@RequestScoped
	@Named("kernelSettings")
	public KernelSettings produceKernelSettings() {
		return wrapSettings((KernelSettingsTenant) getModuleSettings());
	}

	private KernelSettings wrapSettings(KernelSettingsTenant settings) {
		if (settings instanceof KernelSettingsMaster) {
			return (KernelSettingsMaster) settings;
		}

		return enhanceTenantSettings(settings,
				(KernelSettingsMaster) retrieveSettingsForTenantId(masterTenant.getKsTenantId()));
	}

	static KernelSettings enhanceTenantSettings(KernelSettingsTenant tenantSettings,
			KernelSettingsMaster masterSettings) {
		KernelSettingsProxy proxyHandler = new KernelSettingsProxy(tenantSettings, masterSettings);

		return (KernelSettings) Proxy.newProxyInstance(tenantSettings.getClass().getClassLoader(), SETTINGS_INTERFACES,
				proxyHandler);
	}

	@Override
	public boolean writeConfig(ModuleSettings moduleSettings, boolean triggerUpdate)
			throws JAXBException, SettingsException, LogicLayerException {

		LogicLayerException exception = null;
		boolean success = false;

		KernelSettingsTenant kernelSettingsTenant;
		if (moduleSettings instanceof KernelSettings) {
			kernelSettingsTenant = ((KernelSettings) moduleSettings).unwrap();
		} else {
			kernelSettingsTenant = (KernelSettingsTenant) moduleSettings;
		}
		verify(kernelSettingsTenant);
		
		validateRestServicesCredentials(kernelSettingsTenant);
		if (kernelSettingsTenant instanceof KernelSettingsMaster) {
			KernelSettingsMaster masterSettings = (KernelSettingsMaster) kernelSettingsTenant;
			validateLogLevel(masterSettings.getLogLevel());
			validateAdressBookServers(masterSettings.getUrlsAddressBookServers());
			validateTraceExporter(masterSettings.getTraceExporter());
			validateTraceSampler(masterSettings.getTraceSampler());
			validateTraceExporterUrl(masterSettings.getTraceExporter(), masterSettings.getTraceExporterUrl());
		}

		try {
			success = super.writeConfig(kernelSettingsTenant, triggerUpdate);
		} catch (LogicLayerException e) {
			exception = e;
		}

		refreshSettings();
		settingsEvents.fire(wrapSettings((KernelSettingsTenant)super.getModuleSettings()));

		if (exception != null) {
			throw exception;
		}

		return success;
	}

	@Override
	public void updateSettings() throws SettingsException {
		readConfig();
		refreshSettings();
		settingsEvents.fire(wrapSettings((KernelSettingsTenant)super.getModuleSettings()));
	}
	
	@Override
	protected void readConfig(EntityManager em) {
		super.readConfig(em);
		refreshSettings();
	}

	private void refreshSettings() {
		ModuleSettings moduleSettings = getModuleSettings();

		if (moduleSettings instanceof KernelSettingsMaster) {
			KernelSettingsMaster masterSettings = (KernelSettingsMaster)moduleSettings;
			LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, masterSettings);
			setHttpProxyHost(masterSettings);
			updateSpecialVariables(masterSettings);
		}
	}

	private void setHttpProxyHost(KernelSettingsMaster kernelSettings) {
		if (kernelSettings.getHttpProxyHost().trim().isEmpty()) {
			System.clearProperty(JVM_PROXY_HOST_PROPERTY);
			System.clearProperty(JVM_PROXY_PORT_PROPERTY);
			System.clearProperty(JVM_PROXY_HOST_SECURE_PROPERTY);
			System.clearProperty(JVM_PROXY_PORT_SECURE_PROPERTY);
			System.clearProperty(JVM_PROPERTY_NON_PROXY_HOSTS);
		} else {
			System.setProperty(JVM_PROXY_HOST_PROPERTY, kernelSettings.getHttpProxyHost());
			System.setProperty(JVM_PROXY_PORT_PROPERTY, Integer.toString(kernelSettings.getHttpProxyPort()));
			System.setProperty(JVM_PROXY_HOST_SECURE_PROPERTY, kernelSettings.getHttpProxyHost());
			System.setProperty(JVM_PROXY_PORT_SECURE_PROPERTY, Integer.toString(kernelSettings.getHttpProxyPort()));
			System.setProperty(JVM_PROPERTY_NON_PROXY_HOSTS, kernelSettings.getHttpNonProxyHosts());
		}
	}

	private void verify(KernelSettingsTenant kernelSettings) throws SettingsException {
		String timeZone = kernelSettings.getServerTimeZone();
		if (timeZone == null || timeZone.isEmpty()) {
			return; // take default
		}

		StringBuilder sb = new StringBuilder(12000);
		for (String sysTimeZone : TimeZone.getAvailableIDs()) {
			if (timeZone.equals(sysTimeZone)) {
				return;
			}
			sb.append(sysTimeZone).append(", ");
		}

		logger.error("Time zone '" + timeZone + "' not contained in the available time zones " + sb.toString());

		throw new SettingsException("Invalid Time Zone: " + timeZone);
	}

	/**
	 * updates special variables map of {@link KernelSettings} property specialVariablesMap to keep the special variable key value pairs
	 * It trims the values. The special variables property of KernelSettings must be given in format 'key=value;key2=value2'.
	 * In case something is malformed a warning is written to the log file
	 *  
	 * @param masterSettings
	 */
	private void updateSpecialVariables(KernelSettingsMaster masterSettings) {
		
		String[] properties = masterSettings.getSpecialVariables().split(Constants.SEP_SEMI);
		HashMap<String, String> map = new HashMap<>(properties.length);
		masterSettings.setSpecialVariablesMap(map);
		for (String property : properties) {
			String[] keyValuePair = property.split(Constants.SEP_EQU);
			if (keyValuePair != null && keyValuePair.length == 2 && keyValuePair[0] != null
					&& keyValuePair[0].trim().isEmpty() == false && keyValuePair[1].trim().isEmpty() == false) {
				String kVPK= keyValuePair[0].trim();
				String kVPV= keyValuePair[1].trim();
				map.put(kVPK, kVPV);
				if(logger.isDebugEnabled()){
					logger.debug(()->String.format("Providing special variable key '%s' with value '%s'.", kVPK, kVPV));
				}
			} else {
				if(masterSettings.getSpecialVariables().isEmpty() == false){
					logger.warn("Advanced Settings property 'Special Variables' contains malformed setting. Please verify format "+
							"'key=value;key2=value2'. Value contained: [" + masterSettings.getSpecialVariables() + "]");
				}
			}
		}
	}
	
	private void validateLogLevel(String logLevel) throws SettingsException {
		if ("WARN".equals(logLevel) == false && "INFO".equals(logLevel) == false && "DEBUG".equals(logLevel) == false
				&& "TRACE".equals(logLevel) == false) {
			throw new SettingsException("Invalid log level: " + logLevel);
		}
	}

	/**
	 * Validates REST services credentials.
	 * 
	 * @param kernelSettings
	 * 
	 * @throws SettingsException
	 */
	private void validateRestServicesCredentials(KernelSettingsTenant kernelSettings) throws SettingsException {
		String restUser = kernelSettings.getUsernameForRESTServices();
		String restPwd = kernelSettings.getPasswordForRESTServices();
		
		boolean isRestUserSet = (restUser == null || restUser.isEmpty());
		boolean isRestPwdSet = (restPwd == null || restPwd.isEmpty());
		
		if (isRestUserSet != isRestPwdSet) {
			throw new SettingsException("Invalid REST credentials. Either both, 'Username For REST Services' and 'Password For REST Services' have to be set, or none of them.");			
		}
	}
	
	/**
	 * Validates secure messenger address book server configuration. (Just some basic checks, does not check for all
	 * possible invalid settings.) 
	 * 
	 * @param urlsAddressBookServers
	 * @throws SettingsException
	 */
	private void validateAdressBookServers(final String urlsAddressBookServers) throws SettingsException {
		// no validation if address book is not configured
		if (urlsAddressBookServers == null || urlsAddressBookServers.isEmpty()) {
			return;
		}

		String[] adressBooks = urlsAddressBookServers.split(",");

		if (adressBooks.length > 2) {
			throw new SettingsException(
					"Invalid address book setting. At most 2 addresses are allowed: " + urlsAddressBookServers);
		}

		for (String adressBook : adressBooks) {
			validateUrl(adressBook, "address book");
		}
	}
	
	@Override
	protected String getModuleId() {
		return KernelModuleControl.ID;
	}
	
	@Override
	protected String getKey() {
		if (tenantCtx.isCurrentTenantMaster()) {
			return KERNEL_SETTINGS_KEY;
		} else {
			return KERNEL_SETTINGS_TENANT_KEY;
		}
	}

	@Override
	protected Class<?>[] getJaxbClasses() {
		if (tenantCtx.isCurrentTenantMaster()) {
			return new Class<?>[] { KernelSettingsMaster.class };
		} else {
			return new Class<?>[] { KernelSettingsTenant.class };
		}
	}

	@Override
	protected ModuleSettings createFreshSettings() {
		if (tenantCtx.isCurrentTenantMaster()) {
			return new KernelSettingsMaster();
		}
		return new KernelSettingsTenant();
	}
	
	private void validateTraceExporter(String traceExporter) throws SettingsException {
		if (TraceExporterType.NONE.getDisplayName().equals(traceExporter) == false
				&& TraceExporterType.JAEGER.getDisplayName().equals(traceExporter) == false
				&& TraceExporterType.ZIPKIN.getDisplayName().equals(traceExporter) == false
				&& TraceExporterType.OPENCENSUS_SERVICE.getDisplayName().equals(traceExporter) == false) {
			throw new SettingsException("Invalid trace exporter: " + traceExporter);
		}
	}

	private void validateTraceSampler(String traceSampler) throws SettingsException {
		if (TraceSamplerType.NEVER.getDisplayName().equals(traceSampler) == false
				&& TraceSamplerType.ALWAYS.getDisplayName().equals(traceSampler) == false
				&& TraceSamplerType.PROBABILISTIC.getDisplayName().equals(traceSampler) == false) {
			throw new SettingsException("Invalid trace sampler: " + traceSampler);
		}
	}

	private void validateTraceExporterUrl(String traceExporter, String traceExporterUrl) throws SettingsException {
		if (TraceExporterType.NONE.getDisplayName().equals(traceExporter)) {
			if (traceExporterUrl != null && traceExporterUrl.isEmpty() == false) {
				throw new SettingsException("No trace exporter is configured. No trace exporter url is allowed.");
			}
		} else {
			if (traceExporterUrl == null || traceExporterUrl.isEmpty()) {
				throw new SettingsException("Trace exporter url is missing.");
			}
			
			if (TraceExporterType.OPENCENSUS_SERVICE.getDisplayName().equals(traceExporter)) {
				validateOpenCensusService(traceExporterUrl);
			} else {
				validateUrl(traceExporterUrl, "trace exporter");
			}
		}
	}
	
	private void validateOpenCensusService(String traceExporterUrl) throws SettingsException {
		try {
			int colonPosition = traceExporterUrl.indexOf(":");
			if (colonPosition == -1) {
				throw new SettingsException("Invalid trace exporter url [" + traceExporterUrl
						+ "]. Open Census Service must have the following format: 'hostname:port'.");
			}

			String hostname = traceExporterUrl.substring(0, colonPosition);
			if (hostname.isEmpty()) {
				throw new SettingsException("Invalid trace exporter url [" + traceExporterUrl
						+ "]. Open Census Service must have the following format: 'hostname:port'.");
			}

			if (hostname.indexOf(" ") != -1) {
				throw new SettingsException("Invalid trace exporter url [" + traceExporterUrl
						+ "]. Open Census Service must have the following format: 'hostname:port'.");
			}

			String port = traceExporterUrl.substring(colonPosition + 1);
			if (port.isEmpty()) {
				throw new SettingsException("Invalid trace exporter url [" + traceExporterUrl
						+ "]. Open Census Service must have the following format: 'hostname:port'.");
			}

			int portNumber = Integer.parseInt(port);
			if (portNumber < 1 || portNumber > 65535) {
				throw new SettingsException(
						"Invalid trace exporter url [" + traceExporterUrl + "]. Port number out of range.");
			}
		} catch (RuntimeException e) {
			throw new SettingsException("Invalid trace exporter url [" + traceExporterUrl
					+ "]. Open Census Service must have the following format: 'hostname:port'.");
		}
	}

	private void validateUrl(String url, String settingName) throws SettingsException {
		if (url.indexOf(" ") != -1) {
			throw new SettingsException("Invalid " + settingName
					+ " setting. Addresses must not contain blanks. Please remove any blanks from [" + url + "].");
		}

		if (url.startsWith("http://") == false && url.startsWith("https://") == false) {
			throw new SettingsException(
					"Invalid " + settingName + " setting. Addresses have to start with http:// or https://. " + url);
		}

		if ((url.startsWith("http://") && url.length() < 8) || url.length() < 9) {
			throw new SettingsException("Invalid " + settingName + " setting. Address missing after protocoll. " + url);
		}

		if ((url.contains("\\"))) {
			throw new SettingsException("Invalid " + settingName + " setting. Backslash not allowed. " + url);
		}

		try {
			new URL(url);
		} catch (MalformedURLException e) {
			throw new SettingsException("Invalid " + settingName + " URL: " + url);
		}
	}
}
