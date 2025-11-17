package com.kobil.ssms.kernel.presentation.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;

import com.kobil.ssms.kernel.entity.*;
import com.kobil.ssms.kernel.logic.codec.tlv.TagRegistry;
import com.kobil.ssms.kernel.logic.filter.FilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.FilterRegistry;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.presentation.jsf.settings.AutoSettingsBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * Contains information and methods for the ssms module.
 * 
 * @author Simon Kulessa
 * @author Manuel Hartl / FlexSecure GmbH
 */
@ApplicationScoped
public class KernelJSFModule implements JSFModule {

	@Inject
	LocaleBean localeService;
	
	@Inject
	UserSession userSession;
	
	@Inject
	private AutoSettingsBean autoSettingsBean;
	
	@Inject
	private KernelNavigationBean kernelNavigationBean;

	@Inject
	private KernelSettingsProducer kernelSettingsProducer;

	@Inject
	private IamSettingsProducer iamSettingsProducer;
	
	@Override
	public boolean isUserExist(String userId) {
		return true;
	}	

	public String getModuleName() {
		return KernelModuleControl.ID;
	}

	@Override
	public String getDisplayName() {
		return SSMSMessages.getMessage("navigation.global." + getModuleName(), localeService.getLocale());
	}

	@Override
	public String navigateTo() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		sessionMap.put("selectedModule", getModuleName());
		
		if(kernelNavigationBean.getSelectedPageObject() == KernelNavigationBean.Pages.autoSettings) {
			autoSettingsBean.setSettingsObject(kernelSettingsProducer);
		} else if (kernelNavigationBean.getSelectedPageObject() == KernelNavigationBean.Pages.iamSettings) {
			autoSettingsBean.setSettingsObject(iamSettingsProducer);
		}

		return AbstractNavigationBean.LINK_RELOAD;
	}

	@Override
	public boolean isViewPermission() {
		return userSession.isUserinRole(KernelPermissions.KERNEL_VIEW);
	}

	@Override
	public int getPosition() {
		return 1;
	}
	
	// kernel role view advanced search filter
	public static final FilterColumnInfo KERNEL_ROLE_FILTER_ROLENAME = new JPAFilterColumnInfo(KernelRole_.role,
			FilterType.STRING);
	public static final FilterColumnInfo KERNEL_ROLE_FILTER_ACTIVE = new JPAFilterColumnInfo(KernelRole_.active,
			FilterType.BOOLEAN);	
	public static final FilterColumnInfo KERNEL_ROLE_FILTER_SYSTEM = new JPAFilterColumnInfo(KernelRole_.systemRole,
			FilterType.BOOLEAN);
	
	// Users
	public static final FilterColumnInfo USER_UID = new JPAFilterColumnInfo(KernelUser_.uid, FilterType.STRING);
	public static final FilterColumnInfo USER_LOGIN_ID = new JPAFilterColumnInfo(KernelUser_.userLoginId, FilterType.STRING);
	public static final FilterColumnInfo ROLE = new JPAFilterColumnInfo(KernelRole_.role, FilterType.STRING);

	// Tenants
	public static final FilterColumnInfo TENANT_ID = new JPAFilterColumnInfo(KernelTenant_.id, FilterType.UUID);
	public static final FilterColumnInfo TENANT_LOGIN_ID = new JPAFilterColumnInfo(KernelTenant_.tenantId, FilterType.STRING);
	public static final FilterColumnInfo TENANT_SHARED = new JPAFilterColumnInfo(KernelTenant_.shared, FilterType.BOOLEAN);
	public static final FilterColumnInfo TENANT_SUSPENDED = new JPAFilterColumnInfo(KernelTenant_.suspended, FilterType.BOOLEAN);
	public static final FilterColumnInfo TENANT_DEFAULT = new JPAFilterColumnInfo(KernelTenant_.defaultTenant, FilterType.BOOLEAN);
	public static final FilterColumnInfo TENANT_STATUS = new JPAFilterColumnInfo(KernelTenant_.status, FilterType.ENUM);

	// Requests
	public static final JPAFilterColumnInfo REQUEST_ID = new JPAFilterColumnInfo(KernelEventRequest_.id, FilterType.UUID);
	public static final JPAFilterColumnInfo REQUEST_TYPE = new JPAFilterColumnInfo(KernelEventRequest_.type, FilterType.ENUM);
	public static final JPAFilterColumnInfo REQUEST_STATUS = new JPAFilterColumnInfo(KernelEventRequest_.status, FilterType.ENUM);
	public static final JPAFilterColumnInfo REQUEST_CREATE_DATE = new JPAFilterColumnInfo(KernelEventRequest_.createDate, FilterType.DATE);
	public static final JPAFilterColumnInfo REQUEST_LAST_UPDATE = new JPAFilterColumnInfo(KernelEventRequest_.lastUpdate, FilterType.DATE);
	public static final JPAFilterColumnInfo REQUEST_OWNER = new JPAFilterColumnInfo(KernelX509Certificate_.name, FilterType.STRING);
	public static final JPAFilterColumnInfo REQUEST_OWNER_TENANT_ID = new JPAFilterColumnInfo(KernelTenant_.id, FilterType.UUID, KernelEventRequest_.ownerTenant);
	public static final JPAFilterColumnInfo REQUEST_OWNER_TENANT_LOGIN_ID = new JPAFilterColumnInfo(KernelTenant_.tenantId, FilterType.STRING, KernelEventRequest_.ownerTenant);
	public static final JPAFilterColumnInfo REQUEST_RECIPIENT_TENANT_ID = new JPAFilterColumnInfo(KernelTenant_.id, FilterType.UUID, KernelEventRequest_.recipient);
	public static final JPAFilterColumnInfo REQUEST_RECIPIENT_TENANT_LOGIN_ID = new JPAFilterColumnInfo(KernelTenant_.tenantId, FilterType.STRING, KernelEventRequest_.recipient);

	//Groups
	public static final FilterColumnInfo GROUP_FILTER_NAME = new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING);
	public static final FilterColumnInfo GROUP_FILTER_AUTO_GROUP = new JPAFilterColumnInfo(KernelGroup_.autoGroup, FilterType.BOOLEAN);
	
	// Auditing advanced filters
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_ACTION = new JPAFilterColumnInfo(KernelAuditing_.auditAction, FilterType.NUMERIC);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_SUBJECT = new JPAFilterColumnInfo(KernelAuditing_.auditSubject, FilterType.NUMERIC);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_MODULE = new JPAFilterColumnInfo(KernelAuditing_.auditModuleId, FilterType.STRING);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_OPERATOR = new JPAFilterColumnInfo(KernelAuditing_.auditOperatorName, FilterType.STRING);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_OPERATORROLE = new JPAFilterColumnInfo(KernelAuditing_.kernelRole, FilterType.NUMERIC);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_SUBJECTID = new JPAFilterColumnInfo(KernelAuditing_.auditSubjectId, FilterType.STRING);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_LOGDATE = new JPAFilterColumnInfo(KernelAuditing_.auditTimestamp, FilterType.DATE);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_OPERATORROLE_PRESENT = new JPAFilterColumnInfo(KernelAuditing_.kernelRole, FilterType.PRESENT);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_IPADDRESS = new JPAFilterColumnInfo(KernelAuditing_.ipAddress, FilterType.STRING);
	public static final FilterColumnInfo KERNEL_AUDITING_FILTER_IPADDRESS_PRESENT = new JPAFilterColumnInfo(KernelAuditing_.ipAddress, FilterType.PRESENT);
	
	// Monitoring
	public static final FilterColumnInfo KERNEL_MONITORING_FILTER_DATE = new JPAFilterColumnInfo(KernelMonitoring_.timestamp, FilterType.DATE);

	
	static {
		TagRegistry.registerTags();
		/**
		* register filter
		*/
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_ROLE, getRoleViewFilters());
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_USERS, getUsersViewFilters());
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_TENANTS, getTenantsViewFilters());
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_EVENT_REQUESTS, getRequestsViewFilters());
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_AUDITING, getAuditingViewFilters());
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_MONITORING, getMonitoringViewFilters());
		FilterRegistry.getInstance().register(KernelViewConstants.VIEW_GROUPS, getGroupFilters());

	}
	

	/**
	* Filters for the devices view of the pam module.
	*
	* @return list of filter information
	*/
	private static List<FilterColumnInfo> getRoleViewFilters() {
		return Arrays.asList(KERNEL_ROLE_FILTER_ROLENAME, KERNEL_ROLE_FILTER_ACTIVE, KERNEL_ROLE_FILTER_SYSTEM);
	}
	
	/**
	 * Filters for the users view of the kernel module.
	 * 
	 * @return list of filter information
	 */
	private static List<FilterColumnInfo> getUsersViewFilters() {
		return Arrays.asList(USER_UID, USER_LOGIN_ID, ROLE);
	}

	/**
	 * Filters for the tenants view of the kernel module.
	 *
	 * @return list of filter information
	 */
	private static List<FilterColumnInfo> getTenantsViewFilters() {
		List<FilterColumnInfo> filterDefinitions = new ArrayList<>();
		filterDefinitions.add(TENANT_ID);
		filterDefinitions.add(TENANT_LOGIN_ID);
		filterDefinitions.add(TENANT_SHARED);
		filterDefinitions.add(TENANT_SUSPENDED);
		filterDefinitions.add(TENANT_DEFAULT);
		filterDefinitions.add(TENANT_STATUS);
		return filterDefinitions;
	}

	/**
	 * Filters for the tenants view of the kernel module.
	 *
	 * @return list of filter information
	 */
	private static List<FilterColumnInfo> getRequestsViewFilters() {
		List<FilterColumnInfo> filterDefinitions = new ArrayList<>();
		filterDefinitions.add(REQUEST_ID);
		filterDefinitions.add(REQUEST_TYPE);
		filterDefinitions.add(REQUEST_STATUS);
		filterDefinitions.add(REQUEST_CREATE_DATE);
		filterDefinitions.add(REQUEST_LAST_UPDATE);
		filterDefinitions.add(REQUEST_OWNER);
		
		filterDefinitions.add(REQUEST_OWNER_TENANT_ID);
		filterDefinitions.add(REQUEST_OWNER_TENANT_LOGIN_ID);
		
		filterDefinitions.add(REQUEST_RECIPIENT_TENANT_ID);
		filterDefinitions.add(REQUEST_RECIPIENT_TENANT_LOGIN_ID);
		return filterDefinitions;
	}

	private static List<FilterColumnInfo> getGroupFilters() {
		List<FilterColumnInfo> filterDefinitions = new ArrayList<>();
		filterDefinitions.add(GROUP_FILTER_NAME);
		filterDefinitions.add(GROUP_FILTER_AUTO_GROUP);
		return filterDefinitions;
	}
	
	/**
	 * Filters for the auditing view of the kernel module.
	 * 
	 * @return list of filter information
	 */
	private static List<FilterColumnInfo> getAuditingViewFilters() {

		List<FilterColumnInfo> filterDefinitions = new ArrayList<>();
		filterDefinitions.add(KERNEL_AUDITING_FILTER_ACTION);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_SUBJECT);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_MODULE);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_OPERATOR);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_SUBJECTID);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_LOGDATE);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_OPERATORROLE);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_OPERATORROLE_PRESENT);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_IPADDRESS);
		filterDefinitions.add(KERNEL_AUDITING_FILTER_IPADDRESS_PRESENT);
		return filterDefinitions;
	}
	
	/**
	 * Filters for the auditing view of the kernel module.
	 * 
	 * @return list of filter information
	 */
	private static List<FilterColumnInfo> getMonitoringViewFilters() {

		List<FilterColumnInfo> filterDefinitions = new ArrayList<>();
		filterDefinitions.add(KERNEL_MONITORING_FILTER_DATE);
		return filterDefinitions;
	}	
}
