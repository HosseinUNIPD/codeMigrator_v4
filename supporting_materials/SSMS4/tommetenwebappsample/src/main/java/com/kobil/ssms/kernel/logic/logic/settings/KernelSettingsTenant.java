

package com.kobil.ssms.kernel.logic.logic.settings;

import java.util.TimeZone;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * @author Emanuel Galea
 */
@XmlType
@XmlRootElement(name = "kernelSettingsTenant")
public class KernelSettingsTenant extends StatusSettings implements ModuleSettings, KernelSettingsTenantInterface {

	private static final long serialVersionUID = 1L;
	
	protected static final String DEF_TEXT_FIELD_WIDTH = "width: 350px";	
	
	@Kgui(help = "Default displayed rows per page. (Default: 25)")
	@DecimalMin(value = "10", message = "Cannot be less than 10")
	@DecimalMax(value = "1000", message = "Max value is 1000")
	int rowsPerPage = 25;
	
	@Kgui(help = "Global table maximum rows restriction. (Default: 4000)")
	@DecimalMin(value = "500", message = "Cannot be less than 500")
	int tableMaximumLength = 4000;

	@Kgui(help = "If field is empty, SSMS takes system default time zone")
	String serverTimeZone = TimeZone.getDefault().getID();

	@Kgui(ignore = true)
	String rolesEmailAddressPattern = "[a-zA-Z0-9.\\-!#$%&'*+/=?^_`{|}~]+@[a-zA-Z0-9.\\-!#$%&'*+/=?^_`{|}~]+\\.[a-zA-Z]{2,4}";
	
	@Kgui(help = "If set, SSMS allows to change the User-ID. (Default: unchecked)")
	boolean allowToChangeUserID = false;

	@Kgui(help = "Maximum users in one Auto Group. (Default: 5000)")
	@DecimalMin(value = "10", message = "Cannot be less than 10")
	@DecimalMax(value = "100000", message = "Max value is 100000")
	int maximumUsersInAutoGroup = 5000;
	
	@Kgui(help = "This is the REST-API Session inactivity timeout in seconds. (Default: 300)")
	@DecimalMin(value = "10", message = "Cannot be less than 10")
	@DecimalMax(value = "100000", message = "Max value is 100000")
	int restSessionDefaultTimeout = 60 * 5; // default 5 minutes
	
	@Kgui(help = "This is the title displayed in the top banner. (Default: Smart Security Management Server)")
	String bannerText = "Smart Security Management Server";
	
	@Kgui(help = "This is the color (in hex color syntax) used for the banner Text. (Default: #27529C)")
	String bannerColor = "#27529C";
	
	@Kgui(help = "Basic-Authentication credentials for REST-Services. (Default: empty)", style = "width: 200px")
	String usernameForRESTServices = null;
	
	@Kgui(help = "Basic-Authentication credentials for REST-Services. (Default: empty)", style = "width: 200px", password=true)
	String passwordForRESTServices = null;
	
	@Kgui(help = "Operator can login with operator name and password. (Default: checked)")
	boolean enableOperatorCredentialAuthentication = true;

	@Kgui(help = "The SSL session ID is checked in addition to the ID of the current HTTP session. (Default: unchecked)")
	boolean enableSSL_SessionVerification = false;
	
	@Kgui(help = "Client inactivity timeout in seconds. After not interacting with the application for this time period, your browser will actively log you out, this also discards the current HTTP session. After this time period + one minute elapsed without a request, SSMS will discard the current HTTP session. (Default: 15 minutes (900 seconds), Range [60..5400] seconds).")
	@DecimalMin(value = "60", message = "Cannot be less than 60 seconds (1 minute)")
	@DecimalMax(value = "5400", message = "Cannot be more than 5400 seconds (90 minutes)")
	int clientInactivityTimeout = 900;

	@Kgui(help = "The SOAP session (management only) will be automatically discarded after this inactivity timeout (in minutes). (Default 10)")
	@DecimalMin(value = "1", message = "Cannot be less than 1")
	@DecimalMax(value = "1000", message = "Max value is 1000")
	int soapSessionInactivityTimeout = 10; // default 10 minutes
	
	@Kgui(help = "If flag is activated, Auditing data will be placed to distributing  tracing. (Default: unchecked)")
	boolean traceAuditing = false;	
	
	@Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "Filter for audit actions (separated by |) that shall be ignored (means: those actions are not stored in database). Format: 'ACTION|ACTION|...'. E.g. 'SSMSLOGIN|SSMSLOGIN_SOAP'. Default: empty")
	String auditFilter = "";

	@Kgui(help = "If flag is activated, the cleaner job will remove the data which exceed the storage period. (Default: unchecked)")
	boolean enableStoragePeriodCleanerJob = false;

	@Kgui(help = "Specify the time (hour of the day) at which the cleaner job will run. The cleaner job will remove the data which exceed the storage period. This setting is only valid if 'Enable Storage Period Cleaner Job' is enabled. (Default: 22 o'clock)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	@DecimalMax(value = "23", message = "Cannot be more than 23")
	int startHourForStoragePeriodCleanerJob = 22;

	@Kgui(help = "Storage period (in years), after which the relevant data are removed. This setting is only valid if 'Enable Storage Period Cleaner Job' is enabled. ATTENTION: Decreasing this value can lead to a huge amount of data to be removed. This can lead to a long running job. (Default: 8)")
	@DecimalMin(value = "2", message = "Cannot be less than 2")
	@DecimalMax(value = "99", message = "Cannot be more than 99")
	int storagePeriod = 8;


	@Kgui(help = "Relevant data are removed in batches with this size. 0 means, that the system's batch size is used. Because this value has impact to the overall performance of the SSMS, ask KOBIL support before you set another value than default. (Default: 0)")
	@DecimalMin(value = "0", message = "Cannot be less than 0")
	@DecimalMax(value = "4000", message = "Cannot be more than 4000")
	int storagePeriodCleanerBatchSize = 0;
		
	@Override
	public boolean isEnableOperatorCredentialAuthentication() {
		return enableOperatorCredentialAuthentication;
	}

	@Override
	public void setEnableOperatorCredentialAuthentication(boolean enableOperatorCredentialAuthentication) {
		this.enableOperatorCredentialAuthentication = enableOperatorCredentialAuthentication;
	}

	@Override
	public int getSoapSessionInactivityTimeout() {
		return soapSessionInactivityTimeout;
	}

	@Override
	public void setSoapSessionInactivityTimeout(int soapSessionInactivityTimeout) {
		this.soapSessionInactivityTimeout = soapSessionInactivityTimeout;
	}

	@Override
	public int getTableMaximumLength() {
		return tableMaximumLength;
	}

	@Override
	public void setTableMaximumLength(int tableMaximumLength) {
		this.tableMaximumLength = tableMaximumLength;
	}

	@Override
	public String getRolesEmailAddressPattern() {
		return rolesEmailAddressPattern;
	}

	@Override
	public void setRolesEmailAddressPattern(String rolesEmailAddressPattern) {
		this.rolesEmailAddressPattern = rolesEmailAddressPattern;
	}

	@Override
	public String getServerTimeZone() {
		return serverTimeZone;
	}

	@Override
	public void setServerTimeZone(String serverTimeZone) {
		this.serverTimeZone = serverTimeZone;
	}

	@Override
	public int getRowsPerPage() {
		return rowsPerPage;
	}

	@Override
	public void setRowsPerPage(int rowsPerPage) {
		this.rowsPerPage = rowsPerPage;
	}

	@Override
	public int getMaximumUsersInAutoGroup() {
		return maximumUsersInAutoGroup;
	}

	@Override
	public void setMaximumUsersInAutoGroup(int maximumUsersInAutoGroup) {
		this.maximumUsersInAutoGroup = maximumUsersInAutoGroup;
	}

	@Override
	public String getBannerText() {
		return bannerText;
	}

	@Override
	public void setBannerText(String bannerText) {
		this.bannerText = bannerText;
	}

	@Override
	public String getBannerColor() {
		return bannerColor;
	}

	@Override
	public void setBannerColor(String bannerColor) {
		this.bannerColor = bannerColor;
	}

	@Override
	public boolean isAllowToChangeUserID() {
		return allowToChangeUserID;
	}

	@Override
	public void setAllowToChangeUserID(boolean allowToChangeUserID) {
		this.allowToChangeUserID = allowToChangeUserID;
	}

	@Override
	public int getRestSessionDefaultTimeout() {
		return restSessionDefaultTimeout;
	}

	@Override
	public void setRestSessionDefaultTimeout(int restSessionDefaultTimeout) {
		this.restSessionDefaultTimeout = restSessionDefaultTimeout;
	}

	@Override
	public boolean isEnableSSL_SessionVerification() {
		return enableSSL_SessionVerification;
	}

	@Override
	public void setEnableSSL_SessionVerification(boolean enableSSL_SessionVerification) {
		this.enableSSL_SessionVerification = enableSSL_SessionVerification;
	}

	@Override
	public int getClientInactivityTimeout() {
		return clientInactivityTimeout; 
	}

	@Override
	public void setClientInactivityTimeout(int clientInactivityTimeout) {
		this.clientInactivityTimeout = clientInactivityTimeout;
	}

	@Override
	public String getUsernameForRESTServices() {
		return usernameForRESTServices;
	}

	@Override
	public void setUsernameForRESTServices(String usernameForRESTServices) {
		this.usernameForRESTServices = usernameForRESTServices;
	}

	@Override
	public String getPasswordForRESTServices() {
		return passwordForRESTServices;
	}

	@Override
	public void setPasswordForRESTServices(String passwordForRESTServices) {
		this.passwordForRESTServices = passwordForRESTServices;
	}
	
	@Override
	public boolean isTraceAuditing() {
		return traceAuditing;
	}

	@Override
	public void setTraceAuditing(boolean traceAuditing) {
		this.traceAuditing = traceAuditing;
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	@Override
	public String getAuditFilter() {
		return auditFilter;
	}

	@Override
	public void setAuditFilter(String auditFilter) {
		this.auditFilter = auditFilter;
	}

	@Override
	public boolean isEnableStoragePeriodCleanerJob() {
		return enableStoragePeriodCleanerJob;
	}

	@Override
	public void setEnableStoragePeriodCleanerJob(boolean enableStoragePeriodCleanerJob) {
		this.enableStoragePeriodCleanerJob = enableStoragePeriodCleanerJob;
	}

	@Override
	public int getStartHourForStoragePeriodCleanerJob() {
		return startHourForStoragePeriodCleanerJob;
	}

	@Override
	public void setStartHourForStoragePeriodCleanerJob(int startHourForStoragePeriodCleanerJob) {
		this.startHourForStoragePeriodCleanerJob = startHourForStoragePeriodCleanerJob;
	}

	@Override
	public int getStoragePeriod() {
		return storagePeriod;
	}

	@Override
	public void setStoragePeriod(int storagePeriod) {
		this.storagePeriod = storagePeriod;
	}

	@Override
	public int getStoragePeriodCleanerBatchSize() {
		return storagePeriodCleanerBatchSize;
	}

	@Override
	public void setStoragePeriodCleanerBatchSize(int storagePeriodCleanerBatchSize) {
		this.storagePeriodCleanerBatchSize = storagePeriodCleanerBatchSize;
	}
}
