package com.kobil.ssms.kernel.logic.logic.permission;

import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.security.Permission;
import java.util.Set;

import static com.kobil.ssms.kernel.logic.logic.permission.KernelPermissions.*;


@ApplicationScoped
public class KernelAuthorizationRequirements extends AuthorizationRequirementsAnnouncer {

	@Inject
	private TenantContext tenantCtx;

	@Override
	public String getModuleID() {
		return KernelModuleControl.ID;
	}

	@Override
	public Set<Permission> getDefaultPermissionsOfModule() {
		return KernelPermissions.getKernelDefaultPermissions(tenantCtx.isCurrentTenantMaster());
	}
	
	/** *************************************************************** ** 
	 *  THE FOLLOWING METHODS ARE ONLY USED FOR RECOVERY FUNCTION IN CU **
	 *  DO NOT ADD ANY OTHER PERMISSION DEFAULT ASSIGNMENTS HERE THAN   **
	 *  NEEDED BY SUPER_ADMIN ROLE. THEY HAVE TO BE ADD TO THE INSTALL  **
	 *  SCRIPTS ONLY !!!! WHEN ADD A NEW PERMISSION FOR SUPER_ADMIN IN  **
	 *  THE INSTALL SCRIPTS THAN ADD THEM HERE TOO                      ** 
	 *  *************************************************************** */
	
	private static final Permission[] DEFAULT_RECOVERY_PERMISSIONS_SUPERADMIN = new Permission[] { SSMS_OPERATOR_CERT_DOWNLOAD,
			SSMS_OPERATOR_MANAGE, SSMS_SERVER_SSL_CERT_CREATE, SSMS_LICENCE_VIEW, SSMS_LICENCE_UPLOAD,
			SSMS_SYSTEMINFO, KERNEL_VIEW, SSMS_VIEW, SSMS_PORTAL_SERVICES_VIEW, SSMS_PORTAL_SERVICES_MANAGE,
			KERNEL_ADVANCED_SETTINGS_VIEW, SSMS_ADVANCED_SETTINGS_MANAGE, SSMS_GROUP_VIEW, SSMS_GROUP_MANAGE, SSMS_AUTO_GROUPING,
			DB_TEXT_RESOURCE_VIEW, DB_TEXT_RESOURCE_MANAGE, SSMS_ROLEPERMISSION_MANAGE, SSMS_ROLEPERMISSION_VIEW, SSMS_CA_MANAGE,
			SSMS_ACCESS_MANAGEMENT_VIEW, KERNEL_AUDITING_VIEW, KERNEL_MONITORING_VIEW, SSMS_TENANT_VIEW, SSMS_TENANT_MANAGE,
			SSMS_TENANT_SUSPEND, SSMS_TENANT_RESUME,KERNEL_USER_VIEW, SSMS_EVENT_REQUEST_VIEW, SSMS_EVENT_REQUEST_MANAGE,
			SSMS_STORAGE_PERIOD_VIEW, SSMS_STORAGE_PERIOD_MANAGE};

	@PostConstruct
	void initializeTables() {
		setUpPermissionsForRole(KernelRoles.SUPER_ADMIN, DEFAULT_RECOVERY_PERMISSIONS_SUPERADMIN);
	}
}
