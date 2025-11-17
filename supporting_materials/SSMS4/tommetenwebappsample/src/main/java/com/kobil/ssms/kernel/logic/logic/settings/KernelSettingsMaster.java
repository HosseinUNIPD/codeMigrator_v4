package com.kobil.ssms.kernel.logic.logic.settings;

import java.util.Map;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;

import org.apache.commons.lang.StringUtils;


@XmlType
@XmlRootElement(name = "kernelSettings")
public class KernelSettingsMaster extends KernelSettingsTenant implements KernelSettings {

	private static final long serialVersionUID = -813313124832972313L;

	private transient Map<String, String> specialVariablesMap;

	@Kgui(help = "Log level of the server information to be stored in the server log file(s). (Default: INFO)", choose = { "WARN", "INFO", "DEBUG", "TRACE" })
	String logLevel = "INFO";
	
	@Kgui(help = "Fill in this input field only if advised by the Support-Team. Separate items by ';'. (Default: empty)", style = "width: 200px")
	String additionalLoggers = "";

	@Kgui(help = "If this node is configured as Registration Node, it will open this TCP port to manage cluster memberships. Other nodes will register themselves via this port. If the configured port is already occupied by another application, SSMS will try to open the next higher port number. (Default: 12001)")
	@DecimalMin(value = "1", message = "Cannot be less than 1")
	@DecimalMax(value = "65535", message = "Max value is 65535")
	int clusterRegistrationPort = 12001;

	@Kgui(help = "Cluster nodes will use this port to communicate. (Default: 7600)")
	@DecimalMin(value = "1", message = "Cannot be less than 1")
	@DecimalMax(value = "65535", message = "Max value is 65535")
	int clusterCommunicationPort = 7600;

	@Kgui(help = "Port of the ActiveMQ Server. (Default: 15000)")
	@DecimalMin(value = "1", message = "Cannot be less than 1")
	@DecimalMax(value = "65535", message = "Max value is 65535")
	int activeMQServerPort = 15000;
	
	@Kgui(help = "This is the cluster name for all nodes. (Default: KOBIL_SSMS_CLUSTER)", style = "width: 200px")
	@NotNull
	String clusterName = "KOBIL_SSMS_CLUSTER";

	@Kgui(help = "Cluster response timeout in milliseconds. (Default: 5000)")
	@DecimalMin(value = "100", message = "Cannot be less than 100")
	@DecimalMax(value = "100000", message = "Max value is 100000")
	int clusterResponseTimeout = 5000;

	@Kgui(help = "Delay for the next startup in case cluster-communication fails to start. Value in seconds. (Default: 120)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int clusterStartupRetryDelay = 120;
	
	@Kgui(help = "This is the HTTP proxy host name/IP. Leave it empty if you are not using HTTP proxies. It will be used for all HTTP and HTTPS connections of SSMS, e.g. by ASM Push Notification. (Default: empty)")
	String HttpProxyHost = "";

	@Kgui(help = "This is the HTTP proxy port, in case you set the HTTP Proxy Host. (Default: 0)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	@DecimalMax(value = "65535", message = "Max value is 65535")
	int HttpProxyPort = 0;
	
	@Kgui(help = "Access to matching IP addresses or host names defined in this setting will bypass a configured http proxy for https and http protocol. The default value is \"localhost|127.*|[::1]\". You can use \"*\" as a wildcard for parts of the IP address or host name.")
	private String httpNonProxyHosts = "localhost|127.*|[::1]";

	@Kgui(help = "Interval in minutes. Monitoring-Statistic will gather periodically statistic information and save them in DB. Zero means disabled. (Default: 1)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int monitoringStatisticInterval = 1;

	@Kgui(help = "How long should monitoring-records be kept in database. Value in hours. (Default: 168 hours)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int monitoringHistory = 24*7;

	@Kgui(help = "Maximum file size when creating diagnostics (in MB). If a file is larger than this value, it will be truncated. (Default: 250)")
	@DecimalMin(value = "50", message = "Cannot be less than 50")
	@DecimalMax(value = "1000", message = "Max value is 1000")
	int diagnosticsMaxFileSize = 250;

	@Kgui(help = "Do NOT enter any values here if not instructed to do so by KOBIL. Entering values here, may lead to SSMS malfunctioning. Format: key=value;key2=value2 (ensure separator ';' and no blanks). (Default: empty)", style = "width: 200px")
	String specialVariables = "";
	
	@Kgui(help = "Export traces to chosen Trace Exporter (Default: None)", choose = { "None", "Jaeger", "Zipkin", "OpenCensus Service" })
	String traceExporter = "None";
	
	@Kgui(help = "Process/export trace span based on chosen sampling method (Default: Never)", choose = { "Never", "Always", "Probabilistic" })
	String traceSampler = "Never";
	
	@Kgui(help = "Format for Jaeger and Zipkin is: http(s)://hostname:port/. Format for OpenCensus Service is hostname:port. (Default: empty)")
	String traceExporterUrl = "";
	
	@Kgui(help = "Probability for probability based sampeling. E.g. With probability 0.1, approximately 1 in 10 traces will be sampled. (Default: 0.0)")
	@DecimalMin(value = "0", message = "Cannot be less than 0.0")
	@DecimalMax(value = "1", message = "Max value is 1.0")
	@Digits(fraction=1, integer=1, message="Maximum 1 digit is accepted as integer and fractional digit, E.g. 0.1, 0.5 or 1.0")
	double probability = 0.0d;
	
	@Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "Comma separated list (at most 2 items!) of URLs to Address Book servers. Format: 'http://<server>[:<port>][/<path>]'. E.g. 'http://server:1234/rest/v1'. (Default: empty)")
	String urlsAddressBookServers = "";

	@Kgui(help = "Address Book Server: If flag is activated, Address Book server's certificate is ignored. (Default: unchecked)")
	boolean addressBookCertificateIgnore = false;
	
	@Kgui(help = "Address Book Server: Maximum number of threads, which process communication to Address Book server. (Default: 10)")
	@DecimalMin(value = "1", message = "Cannot be less than 1")
	@DecimalMax(value = "99", message = "Max value is 99")
	int addressBookTaskHandlers = 10;
	
	@Kgui(help = "Maximum number of messages (to be sent to Address Book server), that are piled up when all message handlers (in SSMS) are in use. When the number is reached, any further message will not be sent to Address Book server, until message handlers get available again. Need to restart server for change on this get affected. (Default: 50000)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int addressBookTaskAcceptCount = 50000;
	
	@Kgui(help = "Address Book Server: Timespan in seconds indicates how long connection stays Idle in a Address Book Connection Pool (Default: 60)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int addressBookIdleConnectionTimeoutInPool = 60;

	@Kgui(style = "width: 200px", help = "The user name for Basic athentication of Address Book server. (Default: empty)")
	@Size(max = 128)
	String addressBookUserName = "";
	
	@Kgui(style = "width: 200px", help = "The password for Basic athentication of Address Book server. (Default: empty)", password=true)
	@Size(max = 128)
	String addressBookPassword = "";

	@Kgui(help = "Address Book Server: Timespan in seconds how long SSMS waits for establishing a connection to Address Book server. A timeout of zero is interpreted as an infinite timeout. (Default: 10)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	@DecimalMax(value = "99", message = "Max value is 99")
	@Digits(fraction = 0, integer = 2, message = "Maximum 2 digits")
	int addressBookTimeoutConnect = 10;

	@Kgui(help = "Address Book Server: Timespan in seconds how long SSMS waits for a response by Address Book server. A timeout of zero is interpreted as an infinite timeout. (Default: 10)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	@DecimalMax(value = "99", message = "Max value is 99")
	@Digits(fraction = 0, integer = 2, message = "Maximum 2 digits")
	int addressBookTimeoutRead = 10;
	
	@Kgui(help = "Defines how many auditing entries may be buffered before they are stored to the database. 0 = store immediately to database, no buffering. Default: 0")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int auditingsBufferSize = 0;

	@Kgui(help = "Defines how many auditing entries shall be buffered before they are stored to database. Default: 50")
	@DecimalMin(value = "1", message = "Cannot be less than 1")
	int maximumAuditingsToStoreAtOnce = 50;

	@Kgui(help = "The maximum time (in seconds) SSMS will collect the configured number of auditing entries before storing to database. Default: 60 secs")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	int auditingsStorageTime = 60;

//	@Kgui(help = "If flag is activated, the cleaner job will remove the data which exceed the storage period. (Default: unchecked)")
//	boolean enableStoragePeriodCleanerJob = false;
//
//	@Kgui(help = "Specify the time (hour of the day) at which the cleaner job will run. The cleaner job will remove the data which exceed the storage period. This setting is only valid if 'Enable Storage Period Cleaner Job' is enabled. (Default: 22 o'clock)")
//	@DecimalMin(value = "0", message = "Cannot be less than 0")
//	@DecimalMax(value = "23", message = "Cannot be more than 23")
//	int startHourForStoragePeriodCleanerJob = 22;
//
//	@Kgui(help = "Storage period (in years), after which the relevant data are removed. This setting is only valid if 'Enable Storage Period Cleaner Job' is enabled. ATTENTION: Decreasing this value can lead to a huge amount of data to be removed. This can lead to a long running job. (Default: 8)")
//	@DecimalMin(value = "2", message = "Cannot be less than 2")
//	@DecimalMax(value = "99", message = "Cannot be more than 99")
//	int storagePeriod = 8;
//
//
//	@Kgui(help = "Relevant data are removed in batches with this size. 0 means, that the system's batch size is used. Because this value has impact to the overall performance of the SSMS, ask KOBIL support before you set another value than default. (Default: 0)")
//	@DecimalMin(value = "0", message = "Cannot be less than 0")
//	@DecimalMax(value = "4000", message = "Cannot be more than 4000")
//	int storagePeriodCleanerBatchSize = 0;

	@Override
	public String getLogLevel() {
		return logLevel;
	}

	@Override
	public void setLogLevel(String logLevel) {
		this.logLevel = logLevel;
	}

	@Override
	public int getClusterRegistrationPort() {
		return clusterRegistrationPort;
	}

	@Override
	public void setClusterRegistrationPort(int clusterRegistrationPort) {
		this.clusterRegistrationPort = clusterRegistrationPort;
	}

	@Override
	public int getClusterCommunicationPort() {
		return clusterCommunicationPort;
	}

	@Override
	public void setClusterCommunicationPort(int clusterCommunicationPort) {
		this.clusterCommunicationPort = clusterCommunicationPort;
	}

	@Override
	public String getClusterName() {
		return clusterName;
	}

	@Override
	public void setClusterName(String clusterName) {
		this.clusterName = clusterName;
	}

	@Override
	public int getClusterResponseTimeout() {
		return clusterResponseTimeout;
	}

	@Override
	public void setClusterResponseTimeout(int clusterResponseTimeout) {
		this.clusterResponseTimeout = clusterResponseTimeout;
	}

	@Override
	public String getAdditionalLoggers() {
		return additionalLoggers;
	}

	@Override
	public void setAdditionalLoggers(String additionalLoggers) {
		this.additionalLoggers = additionalLoggers;
	}

	@Override
	public String getHttpProxyHost() {
		return HttpProxyHost;
	}

	@Override
	public void setHttpProxyHost(String httpProxyHost) {
		HttpProxyHost = httpProxyHost;
	}

	@Override
	public int getHttpProxyPort() {
		return HttpProxyPort;
	}

	@Override
	public void setHttpProxyPort(int httpProxyPort) {
		HttpProxyPort = httpProxyPort;
	}

	@Override
	public int getClusterStartupRetryDelay() {
		return clusterStartupRetryDelay;
	}

	@Override
	public void setClusterStartupRetryDelay(int jGroupsStartupRetryDelay) {
		this.clusterStartupRetryDelay = jGroupsStartupRetryDelay;
	}

	@Override
	public int getMonitoringStatisticInterval() {
		return monitoringStatisticInterval;
	}

	@Override
	public void setMonitoringStatisticInterval(int monitoringStatisticInterval) {
		this.monitoringStatisticInterval = monitoringStatisticInterval;
	}

	@Override
	public int getMonitoringHistory() {
		return monitoringHistory;
	}

	@Override
	public void setMonitoringHistory(int monitoringHistory) {
		this.monitoringHistory = monitoringHistory;
	}

	@Override
	public String getSpecialVariable(String key) {
		if (specialVariablesMap == null) {
			return null;
		}
		return specialVariablesMap.get(key);
	}

	@Override
	public String getSpecialVariables() {
		return specialVariables;
	}

	@Override
	public void setSpecialVariables(String specialVariables) {
		this.specialVariables = specialVariables;
	}

	@XmlTransient
	@Override
	public Map<String, String> getSpecialVariablesMap() {
		return specialVariablesMap;
	}

	@Override
	public void setSpecialVariablesMap(Map<String, String> specialVariablesMap) {
		this.specialVariablesMap = specialVariablesMap;
	}

	@Override
	public int getDiagnosticsMaxFileSize() {
		return diagnosticsMaxFileSize;
	}

	@Override
	public void setDiagnosticsMaxFileSize(int diagnosticsMaxLogSize) {
		this.diagnosticsMaxFileSize = diagnosticsMaxLogSize;
	}

	@Override
	public int getActiveMQServerPort() {
		return activeMQServerPort;
	}

	@Override
	public void setActiveMQServerPort(int activeMQServerPort) {
		this.activeMQServerPort = activeMQServerPort;
	}

	@Override
	public String getHttpNonProxyHosts() {
		return httpNonProxyHosts;
	}

	@Override
	public void setHttpNonProxyHosts(String httpNonProxyHosts) {
		this.httpNonProxyHosts = httpNonProxyHosts;
	}

	@Override
	public String getTraceExporter() {
		return traceExporter;
	}

	@Override
	public void setTraceExporter(String traceExporter) {
		this.traceExporter = traceExporter;
	}

	@Override
	public String getTraceSampler() {
		return traceSampler;
	}

	@Override
	public void setTraceSampler(String traceSampler) {
		this.traceSampler = traceSampler;
	}

	@Override
	public String getTraceExporterUrl() {
		return traceExporterUrl;
	}

	@Override
	public void setTraceExporterUrl(String traceExporterUrl) {
		this.traceExporterUrl = traceExporterUrl;
	}
	
	@Override
	public double getProbability() {
		return probability;
	}

	@Override
	public void setProbability(double probability) {
		this.probability = probability;
	}
	
	@Override
	public boolean isABSSyncEnable() {
		return isABSUrlConfigure();
	}

	@Override
	public boolean isABSUrlConfigure() {
		return StringUtils.isNotEmpty(urlsAddressBookServers);
	}
	
	@Override
	public int getTotalNumberOfAddressBookServers() {
		if (this.urlsAddressBookServers == null || this.urlsAddressBookServers.isEmpty()) {
			return 0;
		} else {
			return this.urlsAddressBookServers.split(",").length;
		}
	}

	@Override
	public String getUrlsAddressBookServers() {
		return urlsAddressBookServers;
	}

	@Override
	public void setUrlsAddressBookServers(String urlsAddressBookServers) {
		this.urlsAddressBookServers = urlsAddressBookServers;
	}

	@Override
	public boolean isAddressBookCertificateIgnore() {
		return addressBookCertificateIgnore;
	}

	@Override
	public void setAddressBookCertificateIgnore(boolean addressBookCertificateIgnore) {
		this.addressBookCertificateIgnore = addressBookCertificateIgnore;
	}

	@Override
	public int getAddressBookTaskHandlers() {
		return addressBookTaskHandlers;
	}

	@Override
	public void setAddressBookTaskHandlers(int addressBookTaskHandlers) {
		this.addressBookTaskHandlers = addressBookTaskHandlers;
	}

	@Override
	public int getAddressBookTaskAcceptCount() {
		return addressBookTaskAcceptCount;
	}

	@Override
	public void setAddressBookTaskAcceptCount(int addressBookTaskAcceptCount) {
		this.addressBookTaskAcceptCount = addressBookTaskAcceptCount;
	}
	
	@Override
	public int getAddressBookIdleConnectionTimeoutInPool() {
		return addressBookIdleConnectionTimeoutInPool;
	}

	@Override
	public void setAddressBookIdleConnectionTimeoutInPool(int addressBookIdleConnectionTimeoutInPool) {
		this.addressBookIdleConnectionTimeoutInPool = addressBookIdleConnectionTimeoutInPool;
	}

	@Override
	public String getAddressBookUserName() {
		return addressBookUserName;
	}

	@Override
	public void setAddressBookUserName(String addressBookUserName) {
		this.addressBookUserName = addressBookUserName;
	}

	@Override
	public String getAddressBookPassword() {
		return addressBookPassword;
	}

	@Override
	public void setAddressBookPassword(String addressBookPassword) {
		this.addressBookPassword = addressBookPassword;
	}

	@Override
	public int getAddressBookTimeoutConnect() {
		return addressBookTimeoutConnect;
	}

	@Override
	public void setAddressBookTimeoutConnect(int addressBookTimeoutConnect) {
		this.addressBookTimeoutConnect = addressBookTimeoutConnect;
	}

	@Override
	public int getAddressBookTimeoutRead() {
		return addressBookTimeoutRead;
	}

	@Override
	public void setAddressBookTimeoutRead(int addressBookTimeoutRead) {
		this.addressBookTimeoutRead = addressBookTimeoutRead;
	}
	
	@Override
	public int getAuditingsBufferSize() {
		return auditingsBufferSize;
	}

	@Override
	public void setAuditingsBufferSize(int auditingsBufferSize) {
		this.auditingsBufferSize = auditingsBufferSize;
	}

	@Override
	public int getMaximumAuditingsToStoreAtOnce() {
		return maximumAuditingsToStoreAtOnce;
	}

	@Override
	public void setMaximumAuditingsToStoreAtOnce(int maximumAuditingsToStoreAtOnce) {
		this.maximumAuditingsToStoreAtOnce = maximumAuditingsToStoreAtOnce;
	}

	@Override
	public int getAuditingsStorageTime() {
		return auditingsStorageTime;
	}

	@Override
	public void setAuditingsStorageTime(int auditingsStorageTime) {
		this.auditingsStorageTime = auditingsStorageTime;
	}

//	@Override
//	public boolean isEnableStoragePeriodCleanerJob() {
//		return enableStoragePeriodCleanerJob;
//	}
//
//	@Override
//	public void setEnableStoragePeriodCleanerJob(boolean enableStoragePeriodCleanerJob) {
//		this.enableStoragePeriodCleanerJob = enableStoragePeriodCleanerJob;
//	}
//
//	@Override
//	public int getStartHourForStoragePeriodCleanerJob() {
//		return startHourForStoragePeriodCleanerJob;
//	}
//
//	@Override
//	public void setStartHourForStoragePeriodCleanerJob(int startHourForStoragePeriodCleanerJob) {
//		this.startHourForStoragePeriodCleanerJob = startHourForStoragePeriodCleanerJob;
//	}
//
//	@Override
//	public int getStoragePeriod() {
//		return storagePeriod;
//	}
//
//	@Override
//	public void setStoragePeriod(int storagePeriod) {
//		this.storagePeriod = storagePeriod;
//	}
//
//	@Override
//	public int getStoragePeriodCleanerBatchSize() {
//		return storagePeriodCleanerBatchSize;
//	}
//
//	@Override
//	public void setStoragePeriodCleanerBatchSize(int storagePeriodCleanerBatchSize) {
//		this.storagePeriodCleanerBatchSize = storagePeriodCleanerBatchSize;
//	}

	/**
	 * Proxy implementation of {@link KernelSettings} would return the real object;
	 * we can return {@code this}.
	 */
	@Override
	public KernelSettingsTenant unwrap() {
		return this;
	}
}
