package com.kobil.ssms.kernel.presentation.jsf;

import java.util.Map;

import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.inject.Inject;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean.ModulePage;
import com.kobil.ssms.kernel.presentation.jsf.auditing.KernelAuditingBean;
import com.kobil.ssms.kernel.presentation.jsf.dbtextresources.DbTextResourceBean;
import com.kobil.ssms.kernel.presentation.jsf.licencing.LicenceManagementBean;
import com.kobil.ssms.kernel.presentation.jsf.monitoring.KernelMonitoringBean;
import com.kobil.ssms.kernel.presentation.jsf.rolepermission.RolePermissionBean;
import com.kobil.ssms.kernel.presentation.jsf.roles.RoleCertificateManagementBean;
import com.kobil.ssms.kernel.presentation.jsf.roles.RoleManagementBean;
import com.kobil.ssms.kernel.presentation.jsf.settings.AutoSettingsBean;
import com.kobil.ssms.kernel.presentation.jsf.storagePeriod.StoragePeriodManagementBean;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantBean;
import com.kobil.ssms.kernel.presentation.jsf.user.KernelUserBean;

/**
 *
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
@RequestScoped
public class KernelPhaseControlBean implements PhasesListener {

	private static final Logger logger = Logger.getLogger(KernelPhaseControlBean.class);

	@Inject
	KernelNavigationBean kernelNavigationBean;

	@Inject
	LicenceManagementBean licenceManagementBean;

	@Inject
	private DbTextResourceBean dbTextResourceBean;

	@Inject
	private AutoSettingsBean autoSettingsBean;

	@Inject
	private AdvancedSettingsNavigationBean advancedSettingsNavigationBean;

	@Inject
	private RolePermissionBean rolePermissionBean;

	@Inject
	private RoleManagementBean roleManagementBean;

	@Inject
	private RoleNavigationBean roleNavigationBean;

	@Inject
	private RoleCertificateManagementBean roleCertificateManagementBean;

	@Inject
	private KernelUserBean kernelUserBean;

	@Inject
	private KernelTenantBean kernelTenantBean;

	@Inject
	private KernelAuditingBean kernelAuditingBean;

	@Inject
	private KernelMonitoringBean kernelMonitoringBean;

	@Inject
	private EventRequestBean eventRequestBean;

	@Inject
	private NavigationBean navigationBean;

	@Inject
	private StoragePeriodManagementBean storagePeriodManagementBean;

	public void beforePhase(PhaseEvent e) {

		if (e.getPhaseId() == PhaseId.RENDER_RESPONSE) {

			Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();

			String moduleID = (String) sessionMap.get("selectedModule");
			logger.debug("module id: " + moduleID);

			if (moduleID == null) {
				eventRequestBean.updateWaitingRequestsNumber();
				return;
			}

			if (moduleID.equals(KernelModuleControl.ID)) {
				logger.debug("module identified as kernel module");

				KernelNavigationBean.Pages page = KernelNavigationBean.Pages.valueOf(kernelNavigationBean.getSelectedPage());
				if (page == null) {
					page = KernelNavigationBean.Pages.info;
				}
				String currentPage = page.name();
				logger.info("view identified as " + currentPage);

				switch (page) {
					case licenceManagement:
						licenceManagementBean.reloadLicenceInformation();
						break;
					case users:
						if (navigationBean.isPageChanged(currentPage)) {
							kernelUserBean.reloadUsers();
						}
						break;
					case tenants:
						if (navigationBean.isPageChanged(currentPage)) {
							kernelTenantBean.reloadTenants();
						}
						break;
					case eventRequests:
						if (navigationBean.isPageChanged(currentPage)) {
							eventRequestBean.reloadData();
						}
						break;
					case accessManagement:
						if ("rolesManagement".equals(roleNavigationBean.getSelectedPage())) {
							currentPage = "rolesManagement";
							if (navigationBean.isPageChanged(currentPage)) {
								roleManagementBean.reloadData();
							}
						}
						if ("rolePermissions".equals(roleNavigationBean.getSelectedPage())) {
							currentPage = "rolePermissions";
							rolePermissionBean.reloadData();
						}
						if ("certManagement".equals(roleNavigationBean.getSelectedPage())) {
							currentPage = "certManagement";
							if (navigationBean.isPageChanged(currentPage)) {
								roleCertificateManagementBean.reloadData();
							}
						}
						break;
					case kernelAuditing:
						if (navigationBean.isPageChanged(currentPage)) {
							kernelAuditingBean.reloadAuditingData();
						}

						break;
					case monitoring:
						kernelMonitoringBean.reloadMonitoringItems();
						break;
					case storagePeriod:
						storagePeriodManagementBean.reloadStoragePeriodInformation();
						break;
					default:
						break;
				}
				logger.info("data loaded for page " + page);

				navigationBean.setPreviousPage(currentPage);
			}

			eventRequestBean.updateWaitingRequestsNumber();

			ModulePage selectedModulePage = (ModulePage) sessionMap.get(moduleID + "Page");
			if (selectedModulePage != null && "advancedSettings".equals(selectedModulePage.toString())) {
				if ("dbTextResources".equals(advancedSettingsNavigationBean.getSelectedPage())) {
					dbTextResourceBean.reloadData();
				} else if ("autoSettings".equals(advancedSettingsNavigationBean.getSelectedPage())) {
					autoSettingsBean.checkLoadedSettings();
				}
			}
		}
	}
}
