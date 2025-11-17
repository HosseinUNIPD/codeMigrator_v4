package com.kobil.ssms.kernel.logic.logic.settings;

import java.util.Map;

/**
 * defines the members that are exclusive for the master tenant. This makes sure
 * that {@link KernelSettings} and {@link KernelSettingsMaster} are in sync with
 * respect to their interface.
 * 
 * @author Marcus Lippert
 * @since SSMS-MT
 */
public interface KernelSettingsMasterInterface {
	String getLogLevel();

	void setLogLevel(String logLevel);

	int getClusterRegistrationPort();

	void setClusterRegistrationPort(int clusterRegistrationPort);

	int getClusterCommunicationPort();

	void setClusterCommunicationPort(int clusterCommunicationPort);

	String getClusterName();

	void setClusterName(String clusterName);

	int getClusterResponseTimeout();

	void setClusterResponseTimeout(int clusterResponseTimeout);

	String getAdditionalLoggers();

	void setAdditionalLoggers(String additionalLoggers);

	String getHttpProxyHost();

	void setHttpProxyHost(String httpProxyHost);

	int getHttpProxyPort();

	void setHttpProxyPort(int httpProxyPort);

	int getClusterStartupRetryDelay();

	void setClusterStartupRetryDelay(int jGroupsStartupRetryDelay);

	int getMonitoringStatisticInterval();

	void setMonitoringStatisticInterval(int monitoringStatisticInterval);

	int getMonitoringHistory();

	void setMonitoringHistory(int monitoringHistory);

	String getSpecialVariable(String key);

	String getSpecialVariables();

	void setSpecialVariables(String specialVariables);

	Map<String, String> getSpecialVariablesMap();

	void setSpecialVariablesMap(Map<String, String> specialVariablesMap);

	int getDiagnosticsMaxFileSize();

	void setDiagnosticsMaxFileSize(int diagnosticsMaxLogSize);

	int getActiveMQServerPort();

	void setActiveMQServerPort(int activeMQServerPort);

	String getHttpNonProxyHosts();
	
	void setHttpNonProxyHosts(String httpNonProxyHost);
	
	String getTraceExporter();

	void setTraceExporter(String traceExporter);

	String getTraceSampler();

	void setTraceSampler(String traceSampler);

	String getTraceExporterUrl();

	void setTraceExporterUrl(String traceExporterUrl);
	
	double getProbability();

	void setProbability(double probability);
	
	public boolean isABSSyncEnable();

	public boolean isABSUrlConfigure();
	
	public int getTotalNumberOfAddressBookServers();

	public String getUrlsAddressBookServers();

	public void setUrlsAddressBookServers(String urlsAddressBookServers);

	//
	public boolean isAddressBookCertificateIgnore();

	public void setAddressBookCertificateIgnore(boolean addressBookCertificateIgnore);

	public int getAddressBookTaskHandlers();

	public void setAddressBookTaskHandlers(int addressBookTaskHandlers);

	public int getAddressBookTaskAcceptCount();

	public void setAddressBookTaskAcceptCount(int addressBookTaskAcceptCount);
	
	public int getAddressBookIdleConnectionTimeoutInPool();

	public void setAddressBookIdleConnectionTimeoutInPool(int addressBookIdleConnectionTimeoutInPool);
	
	public String getAddressBookUserName();

	public void setAddressBookUserName(String addressBookUserName);

	public String getAddressBookPassword();

	public void setAddressBookPassword(String addressBookPassword);

	public int getAddressBookTimeoutConnect();

	public void setAddressBookTimeoutConnect(int addressBookTimeoutConnect);

	public int getAddressBookTimeoutRead();

	public void setAddressBookTimeoutRead(int addressBookTimeoutRead);

	public int getAuditingsBufferSize();

	public void setAuditingsBufferSize(int auditingsBufferSize);

	public int getMaximumAuditingsToStoreAtOnce();

	public void setMaximumAuditingsToStoreAtOnce(int maximumAuditingsToStoreAtOnce);

	public int getAuditingsStorageTime();

	public void setAuditingsStorageTime(int auditingsStorageTime);

	public boolean isEnableStoragePeriodCleanerJob();

	public void setEnableStoragePeriodCleanerJob(boolean enableStoragePeriodCleanerJob);

	public int getStartHourForStoragePeriodCleanerJob();

	public void setStartHourForStoragePeriodCleanerJob(int startHourForStoragePeriodCleanerJob);

	public int getStoragePeriod();

	public void setStoragePeriod(int storagePeriod);

	public int getStoragePeriodCleanerBatchSize();

	public void setStoragePeriodCleanerBatchSize(int storagePeriodCleanerBatchSize);
}