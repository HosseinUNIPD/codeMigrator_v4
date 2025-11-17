/**
 * 
 */
package com.kobil.ssms.kernel.presentation.jsf;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean.ModulePage;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.presentation.jsf.settings.AutoSettingsBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Roman Trenda
 * 
 */
@Named("advancedSettingsNavigationBean")
@SessionScoped
public class AdvancedSettingsNavigationBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	LocaleBean localeService;

	@Inject
	UserSession userSession;

	@Inject
	AutoSettingsBean autoSettingsBean;

	@Inject
	transient ModuleManager moduleManager;

	static enum Pages implements ModulePage {
		autoSettings("autoSettings", "application.menu.settings.view"),
		dbTextResources("dbTextResources", "application.menu.dbtextresources.view");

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

	private Pages selectedPage = Pages.autoSettings;

	private String lastSelectedModule;
	private Map<String, Pages> lastSelectedPages;

	public String getTitle() {
		if (selectedPage.name().equals("autoSettings")) {
			return SSMSMessages.getMessage(selectedPage.getTitleKey(), localeService.getLocale());
		}
		return SSMSMessages.getMessage(selectedPage.getTitleKey(), localeService.getLocale());
	}

	public String getSelectedPage() {
		// store and get the last selected page per module
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();

		String moduleId = (String) sessionMap.get("selectedModule");

		if (lastSelectedPages == null) {
			lastSelectedPages = new HashMap<String, Pages>();
		}
		
		boolean moduleChanged = true;
		Pages lastPage = null;
		if (lastSelectedModule != null) {
			moduleChanged = !lastSelectedModule.equals(moduleId);

			// store the last selected page for the last selected module
			lastSelectedPages.put(lastSelectedModule, selectedPage);
		}
		
		if (moduleChanged) {

			// get the last selected page for the current selected module
			lastPage = lastSelectedPages.get(moduleId);

			// set the default page if the module is selected the first time
			if (lastPage != null) {
				selectedPage = lastPage;
			} else {
				selectedPage = Pages.autoSettings;
			}

			lastSelectedModule = moduleId;
		}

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

		selectedPage = Pages.autoSettings;

		return AbstractNavigationBean.LINK_RELOAD;
	}

	/**
	 * @return navigation string for db text resources view
	 */
	public String goDbTextResourcesView() {
		if (userSession.isUserinRole(KernelPermissions.DB_TEXT_RESOURCE_VIEW) == false) {
			return AbstractNavigationBean.LINK_RELOAD;
		}

		selectedPage = Pages.dbTextResources;

		return AbstractNavigationBean.LINK_RELOAD;
	}

	public boolean isSupportTextResource() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		String moduleId = (String) sessionMap.get("selectedModule");

		ModuleControl moduleControl = moduleManager.getModuleControl(moduleId);
		if (moduleControl != null) {
			return moduleControl.isSupportTextResource();
		}

		return false;
	}
}