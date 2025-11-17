/**
 * 
 */
package com.kobil.ssms.kernel.presentation.jsf;

import java.io.Serializable;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean.ModulePage;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.presentation.jsf.rolepermission.RolePermissionBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Roman Trenda
 * 
 */
@Named("roleNavigationBean")
@SessionScoped
public class RoleNavigationBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	LocaleBean localeService;

	@Inject
	UserSession userSession;

	@Inject
	transient ModuleManager moduleManager;
	
	@Inject
	transient RolePermissionBean rolePermissionBean;

	enum Pages implements ModulePage {
		certManagement("certManagement", "application.menu.certView"),
		roleManagement("rolesManagement", "application.menu.roleView"),
		rolePermissions("rolePermissions", "application.menu.rolePermissionView");

		private String titleKey;
		private String page;

		private Pages(String page, String title) {
			this.page = page;
			this.titleKey = title;
		}

		@Override
		public String getTitleKey() {
			return titleKey;
		}

	}

	private Pages selectedPage = Pages.certManagement;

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
	 * @return navigation string for certificates view
	 */
	public String goCertificates() {
		if (userSession.isUserinRole(KernelPermissions.SSMS_OPERATOR_VIEW) == false) {
			return AbstractNavigationBean.LINK_RELOAD;
		}

		selectedPage = Pages.certManagement;

		return AbstractNavigationBean.LINK_RELOAD;
	}
	
	/**
	 * @return navigation string for roles view
	 */
	public String goRoles() {
		if (userSession.isUserinRole(KernelPermissions.SSMS_ROLE_VIEW) == false) {
			return AbstractNavigationBean.LINK_RELOAD;
		}

		selectedPage = Pages.roleManagement;

		return AbstractNavigationBean.LINK_RELOAD;
	}
	
	/**
	 * @return
	 */
	public String goRolePermissions() {
		if (userSession.isUserinRole(KernelPermissions.SSMS_ROLEPERMISSION_VIEW) == false) {
			return AbstractNavigationBean.LINK_RELOAD;
		}

		selectedPage = Pages.rolePermissions;
		rolePermissionBean.action_clean(); // clean not saved state of role permissions data
		return AbstractNavigationBean.LINK_RELOAD;
	}
}