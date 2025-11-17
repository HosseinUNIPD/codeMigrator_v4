package com.kobil.ssms.kernel.logic.logic.settings;

public interface KernelSettingsTenantInterface {
	public boolean isEnableOperatorCredentialAuthentication();

	public void setEnableOperatorCredentialAuthentication(boolean enableOperatorCredentialAuthentication);

	public int getSoapSessionInactivityTimeout();

	public void setSoapSessionInactivityTimeout(int soapSessionInactivityTimeout);

	public int getTableMaximumLength();

	public void setTableMaximumLength(int tableMaximumLength);

	public String getRolesEmailAddressPattern();

	public void setRolesEmailAddressPattern(String rolesEmailAddressPattern);

	public String getServerTimeZone();

	public void setServerTimeZone(String serverTimeZone);

	public int getRowsPerPage();

	public void setRowsPerPage(int rowsPerPage);

	public int getMaximumUsersInAutoGroup();

	public void setMaximumUsersInAutoGroup(int maximumUsersInAutoGroup);

	public String getBannerText();

	public void setBannerText(String bannerText);

	public String getBannerColor();

	public void setBannerColor(String bannerColor);

	public boolean isAllowToChangeUserID();

	public void setAllowToChangeUserID(boolean allowToChangeUserID);

	public int getRestSessionDefaultTimeout();

	public void setRestSessionDefaultTimeout(int restSessionDefaultTimeout);

	public boolean isEnableSSL_SessionVerification();

	public void setEnableSSL_SessionVerification(boolean enableSSL_SessionVerification);

	public int getClientInactivityTimeout();

	public void setClientInactivityTimeout(int clientInactivityTimeout);

	public String getUsernameForRESTServices();

	public void setUsernameForRESTServices(String usernameForRESTServices);

	public String getPasswordForRESTServices();

	public void setPasswordForRESTServices(String passwordForRESTServices);
	
	public boolean isTraceAuditing();

	public void setTraceAuditing(boolean traceAuditing);
	
	public String getAuditFilter();

	public void setAuditFilter(String auditFilter);

	public boolean isEnableStoragePeriodCleanerJob();

	public void setEnableStoragePeriodCleanerJob(boolean enableStoragePeriodCleanerJob);

	public int getStartHourForStoragePeriodCleanerJob();

	public void setStartHourForStoragePeriodCleanerJob(int startHourForStoragePeriodCleanerJob);

	public int getStoragePeriod();

	public void setStoragePeriod(int storagePeriod);

	public int getStoragePeriodCleanerBatchSize();

	public void setStoragePeriodCleanerBatchSize(int storagePeriodCleanerBatchSize);
}
