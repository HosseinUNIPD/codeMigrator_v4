/**
 * 
 */
package com.kobil.ssms.kernel.presentation.jsf;

import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean.ModulePage;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.presentation.jsf.portalServices.PortalServicesBean;
import com.kobil.ssms.kernel.presentation.jsf.roles.RoleCertificateCreatorBean;
import com.kobil.ssms.kernel.presentation.jsf.settings.AutoSettingsBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.Map;

/**
 * @author Lucas Satabin
 * @author Roman Trenda
 * 
 */
@Named("ssmsNavigationBean")
@SessionScoped
public class KernelNavigationBean implements Serializable {

	private static final long serialVersionUID = 1L;
	
	public static final String KERNEL_PAGE = "kernelPage";

	@Inject
	LocaleBean localeService;
	
	@Inject
	UserSession userSession;
	
	@Inject
	AutoSettingsBean autoSettingsBean;
	
	@Inject
	PortalServicesBean portalServicesBean;

	public static enum Pages implements ModulePage {
		info("info", "application.menu.info"), 
		accessManagement("accessManagement", "application.menu.accessManagementView"), 
		tenants("tenants", "application.menu.tenants"),
		eventRequests("eventRequests", "application.menu.requests"),
		users("users", "application.menu.users"), 
		portalServicesManagement("portalServicesManagement", "application.menu.portalServicesView"), 
		licenceManagement("licenceManagement", "application.menu.licenceManagementView"),
		kernelAuditing("kernelAuditing", "application.menu.kernelAuditingManagementView"),
		monitoring("monitoring", "application.menu.monitoring.view"),
		autoSettings("autoSettings", "application.menu.settings.view"),
		storagePeriod("storagePeriod", "application.menu.storagePeriodView"),
		advancedSettings("advancedSettings", "application.menu.settings.view"),
		dbTextResources("dbTextResources", "application.menu.dbtextresources.view"),
		advancedSearch("advancedSearch", ""),
		iamSettings("iamSettings","application.menu.iamSettingsView");

		private String titleKey;
		private String page;

		Pages(String page, String title) {
			this.page = page;
			this.titleKey = title;
		}

		@Override
		public String getTitleKey() {
			return titleKey;
		}
	}

	private Pages selectedPage = Pages.info;

	/**
	 * Switches to the node management view.
	 * 
	 * @return navigation string for reload menu link 
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_NODE_VIEW)
	public String goNodeManagement() {
		selectedPage = Pages.info;
		return AbstractNavigationBean.LINK_RELOAD;
	}
		

	/**
	 * Switches to the certificates view.
	 * 
	 * @return navigation string for reload menu link 
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ACCESS_MANAGEMENT_VIEW)
	public String goAccessManagementMenu() {
		selectedPage = Pages.accessManagement;
		return AbstractNavigationBean.LINK_RELOAD;
	}

	
	/**
	 * Switches to the users view.
	 * 
	 * @return navigation string for reload menu link 
	 */
	@CheckPermission(value = KernelPermissions.S_KERNEL_USER_VIEW)
	public String goUsers() {
		selectedPage = Pages.users;
		return AbstractNavigationBean.LINK_RELOAD;
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_VIEW)
	public String goTenants() {
		selectedPage = Pages.tenants;
		return AbstractNavigationBean.LINK_RELOAD;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_VIEW)
	public String goEventRequests() {
		selectedPage = Pages.eventRequests;
		return AbstractNavigationBean.LINK_RELOAD;
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_PORTAL_SERVICES_VIEW)
	public String goPortalServices() {
		selectedPage = Pages.portalServicesManagement;

		portalServicesBean.action_reload();
		return AbstractNavigationBean.LINK_RELOAD;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_LICENCE_VIEW)
	public String goLicenceManagement() {
		selectedPage = Pages.licenceManagement;
		return AbstractNavigationBean.LINK_RELOAD;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_SYSTEMINFO)
	public String goInfo() {
		selectedPage = Pages.info;
		// empties the pageFlowsScope values
		RoleCertificateCreatorBean.cleanPageFlow();

		return AbstractNavigationBean.LINK_RELOAD;
	}

	@CheckPermission(value = KernelPermissions.S_KERNEL_AUDITING_VIEW)
	public String goAuditingManagement() {
		selectedPage = Pages.kernelAuditing;
		return AbstractNavigationBean.LINK_RELOAD;
	}

	/**
	 * Switches to the monitoring view.
	 * 
	 * @return navigation string for reload menu link 
	 */
	@CheckPermission(value = KernelPermissions.S_KERNEL_MONITORING_VIEW)
	public String goMonitoring() {
		selectedPage = Pages.monitoring;
		return AbstractNavigationBean.LINK_RELOAD;
	}
	
	/**
	 * @return navigation string for IAM settings view
	 */
	@CheckPermission(value = KernelPermissions.S_KERNEL_IAM_SETTINGS_VIEW)
	public String goIamSettings() {
		setSelectedPage(Pages.iamSettings);

		autoSettingsBean.setSettingsObject(CDIUtils.getReference(IamSettingsProducer.class));
				
		return AbstractNavigationBean.LINK_RELOAD;		
	}

	/**
	 * @return navigation string for Storage Period view
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_STORAGE_PERIOD_VIEW)
	public String goStoragePeriod() {
		selectedPage = Pages.storagePeriod;
		return AbstractNavigationBean.LINK_RELOAD;
	}


	public String getTitle() {
		return SSMSMessages.getMessage(selectedPage.getTitleKey(), localeService.getLocale());
	}

	public String getSelectedPage() {
		return selectedPage.page;
	}
	
	public Pages getSelectedPageObject() {
		return selectedPage;
	}
	
	/**
	 * @return navigation string for settings view
	 */

	public String goSettingsView() {
		if (userSession.isUserinRole(KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW) == false) {
			return AbstractNavigationBean.LINK_RELOAD;
		}
		
		setSelectedPage(Pages.autoSettings);

		// TODO: ML should be possible to inject here
			autoSettingsBean.setSettingsObject(CDIUtils.getReference(KernelSettingsProducer.class));
		return AbstractNavigationBean.LINK_RELOAD;
	}

	/**
	 * @return navigation string for advanced settings view
	 */
	public String goAdvancedSettingsView() {
		if (userSession.isUserinRole(KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW) == false) {
			return AbstractNavigationBean.LINK_RELOAD;
		}
		
		setSelectedPage(Pages.advancedSettings);

		autoSettingsBean.setSettingsObject(CDIUtils.getReference(KernelSettingsProducer.class));
		
		return AbstractNavigationBean.LINK_RELOAD;
	}
	
	private void setSelectedPage(Pages page) {
		selectedPage = page;
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		sessionMap.put(KERNEL_PAGE, selectedPage);
	}
}