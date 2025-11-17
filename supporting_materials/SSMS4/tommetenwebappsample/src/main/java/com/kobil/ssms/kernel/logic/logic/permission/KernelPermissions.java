package com.kobil.ssms.kernel.logic.logic.permission;

import java.security.Permission;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * 
 * All permissions that are announced by SSMS kernel module
 * 
 * @author Jens Zoerkler, Marcus Lippert
 */

public final class KernelPermissions {
	private KernelPermissions() {
		// do not construct
	}
	private static Set<Permission> kernelDefaultPermissions = new HashSet<Permission>();
	
	public static final List<String> LIST_KERNELPERMISSION_PREFIXES = Arrays.asList("SSMS", "KERNEL", "DB");

	/** general read access to ssms (i.e. user may not log in, if permission is not granted */
	public static final String S_SSMS_VIEW = "SSMS_VIEW";
	/** allow to view the the administration area (all views of kernel) */
	public static final String S_KERNEL_VIEW = "KERNEL_VIEW";
	/** allow to view the system info view */
	public static final String S_SSMS_SYSTEMINFO = "SSMS_SYSTEMINFO";
	/** allow to view the node view */
	public static final String S_SSMS_NODE_VIEW = "SSMS_NODE_VIEW";
	/** allow to manage nodes (i.e. remove node) */
	public static final String S_SSMS_NODE_MANAGE = "SSMS_NODE_MANAGE";
	/** allow to manage modules (i.e. start / stop modules from node view) */
	public static final String S_SSMS_MODULES_MANAGE = "SSMS_MODULES_MANAGE";
	/** allow to view the roles view */
	public static final String S_SSMS_OPERATOR_VIEW = "SSMS_OPERATOR_VIEW";
	/** allow to create Server SSL Certificate */
	public static final String S_SSMS_SERVER_SSL_CERT_CREATE = "SSMS_SERVER_SSL_CERT_CREATE";
	public static final String S_SSMS_PORTAL_SERVICES_VIEW = "SSMS_PORTAL_SERVICES_VIEW";
	/** allow to download certificates (and their associated keys) from the roles view */
	public static final String S_SSMS_OPERATOR_CERT_DOWNLOAD = "SSMS_OPERATOR_CERT_DOWNLOAD";
	/** allow to manage certificates (i.e. create, block, remove, ...) */
	public static final String S_SSMS_OPERATOR_MANAGE = "SSMS_OPERATOR_MANAGE";
	public static final String S_SSMS_PORTAL_SERVICES_MANAGE = "SSMS_PORTAL_SERVICES_MANAGE";
	/** allow to view the licence view */
	public static final String S_SSMS_LICENCE_VIEW = "SSMS_LICENCE_VIEW";
	/** allow to upload licence files */
	public static final String S_SSMS_LICENCE_UPLOAD = "SSMS_LICENCE_UPLOAD";
	/** @Deprecated */
	public static final String S_SSMS_ADVANCED_SETTINGS_VIEW = "SSMS_ADVANCED_SETTINGS_VIEW";
	/** allow to view the advanced settings of kernel */
	public static final String S_KERNEL_ADVANCED_SETTINGS_VIEW = "KERNEL_ADVANCED_SETTINGS_VIEW";
	/** allow to configure the advanced settings of kernel */
	public static final String S_SSMS_ADVANCED_SETTINGS_MANAGE = "SSMS_ADVANCED_SETTINGS_MANAGE";
	/** allow to view the group view */
	public static final String S_SSMS_GROUP_VIEW = "SSMS_GROUP_VIEW";
	/** allow to manage group (i.e. remove group) */
	public static final String S_SSMS_GROUP_MANAGE = "SSMS_GROUP_MANAGE";
	/** allow to manage group (i.e. remove group) */
	public static final String S_SSMS_AUTO_GROUPING = "SSMS_AUTO_GROUPING";
	/** allow to view the DB text resource */
	public static final String S_DB_TEXT_RESOURCE_VIEW = "DB_TEXT_RESOURCE_VIEW";
	/** allow to configure the DB text resource */
	public static final String S_DB_TEXT_RESOURCE_MANAGE = "DB_TEXT_RESOURCE_MANAGE";
	// allow to view role permission management
	public static final String S_SSMS_ROLEPERMISSION_VIEW = "SSMS_ROLEPERMISSION_VIEW";
	// allow to manage role permission management
	public static final String S_SSMS_ROLEPERMISSION_MANAGE = "SSMS_ROLEPERMISSION_MANAGE";
	// allow to manage ssms ca
	public static final String S_SSMS_CA_MANAGE = "SSMS_CA_MANAGE";
	// allow role view
	public static final String S_SSMS_ROLE_VIEW = "SSMS_ROLE_VIEW";
	// allow role managa
	public static final String S_SSMS_ROLE_MANAGE = "SSMS_ROLE_MANAGE";
	// allow the display of menu Access Management (old Operator and Roles menu item)
	public static final String S_SSMS_ACCESS_MANAGEMENT_VIEW = "SSMS_ACCESS_MANAGEMENT_VIEW";
	/** @Deprecated */
	public static final String S_SSMS_USER_VIEW = "SSMS_USER_VIEW";
	// allow users view
	public static final String S_KERNEL_USER_VIEW = "KERNEL_USER_VIEW";
	// allow users manage
	public static final String S_SSMS_USER_MANAGE = "SSMS_USER_MANAGE";
	// allow tenants manage
	public static final String S_SSMS_TENANT_MANAGE = "SSMS_TENANT_MANAGE";
	// allow auditing view
	public static final String S_KERNEL_AUDITING_VIEW = "KERNEL_AUDITING_VIEW";
	// allow monitoring view
	public static final String S_KERNEL_MONITORING_VIEW = "KERNEL_MONITORING_VIEW";
	// allow tenants view
	public static final String S_SSMS_TENANT_VIEW = "SSMS_TENANT_VIEW";

	// allow tenants delete view
	public static final String S_SSMS_TENANT_DELETE_VIEW = "SSMS_TENANT_DELETE_VIEW";
	/** allow to view the advanced settings of kernel */
	public static final String S_KERNEL_IAM_SETTINGS_VIEW = "KERNEL_IAM_SETTINGS_VIEW";
	/** allow to configure the advanced settings of kernel */
	public static final String S_KERNEL_IAM_SETTINGS_MANAGE = "KERNEL_IAM_SETTINGS_MANAGE";
	/** allow to view the storage period view */
	public static final String S_SSMS_STORAGE_PERIOD_VIEW = "SSMS_STORAGE_PERIOD_VIEW";
	/** allow to manage the storage period view */
	public static final String S_SSMS_STORAGE_PERIOD_MANAGE = "SSMS_STORAGE_PERIOD_MANAGE";

// allow tenants delete manage
	public static final String S_SSMS_TENANT_DELETE_MANAGE = "SSMS_TENANT_DELETE_MANAGE";

	// allow tenants suspend
	public static final String S_SSMS_TENANT_SUSPEND = "SSMS_TENANT_SUSPEND";

	// allow tenants resume
	public static final String S_SSMS_TENANT_RESUME = "SSMS_TENANT_RESUME";

	/** allow to view Ssms-ca management headline */
	public static final String S_SSMS_CA_VIEW = "SSMS_CA_VIEW";

	// events requests
	public static final String S_SSMS_EVENT_REQUEST_VIEW = "SSMS_EVENT_REQUEST_VIEW";
	public static final String S_SSMS_EVENT_REQUEST_MANAGE = "SSMS_EVENT_REQUEST_MANAGE";
	/**
	 * NOTICE - when add a new permission DO ALSO EXTEND it in getKernelDefaultPermissions below
	 * add it to UserSession and assign it in KernelAuthorizationRequirements when needed
	 */
	public static final Permission SSMS_VIEW = new SimplePermission(S_SSMS_VIEW);
	public static final Permission KERNEL_VIEW = new SimplePermission(S_KERNEL_VIEW);
	public static final Permission SSMS_SYSTEMINFO = new SimplePermission(S_SSMS_SYSTEMINFO);
	public static final Permission SSMS_OPERATOR_VIEW = new SimplePermission(S_SSMS_OPERATOR_VIEW);
	public static final Permission SSMS_SERVER_SSL_CERT_CREATE = new SimplePermission(S_SSMS_SERVER_SSL_CERT_CREATE);
	public static final Permission SSMS_PORTAL_SERVICES_VIEW = new SimplePermission(S_SSMS_PORTAL_SERVICES_VIEW);
	public static final Permission SSMS_OPERATOR_CERT_DOWNLOAD = new SimplePermission(S_SSMS_OPERATOR_CERT_DOWNLOAD);
	public static final Permission SSMS_OPERATOR_MANAGE = new SimplePermission(S_SSMS_OPERATOR_MANAGE);
	public static final Permission SSMS_PORTAL_SERVICES_MANAGE = new SimplePermission(S_SSMS_PORTAL_SERVICES_MANAGE);
	public static final Permission SSMS_LICENCE_UPLOAD = new SimplePermission(S_SSMS_LICENCE_UPLOAD);
	public static final Permission SSMS_LICENCE_VIEW = new SimplePermission(S_SSMS_LICENCE_VIEW);
	public static final Permission KERNEL_ADVANCED_SETTINGS_VIEW = new SimplePermission(S_KERNEL_ADVANCED_SETTINGS_VIEW);
	public static final Permission SSMS_ADVANCED_SETTINGS_MANAGE = new SimplePermission(S_SSMS_ADVANCED_SETTINGS_MANAGE);
	public static final Permission SSMS_GROUP_VIEW = new SimplePermission(S_SSMS_GROUP_VIEW);
	public static final Permission SSMS_GROUP_MANAGE = new SimplePermission(S_SSMS_GROUP_MANAGE);
	public static final Permission SSMS_AUTO_GROUPING = new SimplePermission(S_SSMS_AUTO_GROUPING);
	public static final Permission DB_TEXT_RESOURCE_VIEW = new SimplePermission(S_DB_TEXT_RESOURCE_VIEW);
	public static final Permission DB_TEXT_RESOURCE_MANAGE = new SimplePermission(S_DB_TEXT_RESOURCE_MANAGE);
	public static final Permission SSMS_ROLEPERMISSION_VIEW = new SimplePermission(S_SSMS_ROLEPERMISSION_VIEW);
	public static final Permission SSMS_ROLEPERMISSION_MANAGE = new SimplePermission(S_SSMS_ROLEPERMISSION_MANAGE);
	public static final Permission SSMS_CA_MANAGE = new SimplePermission(S_SSMS_CA_MANAGE);
	public static final Permission SSMS_ROLE_VIEW = new SimplePermission(S_SSMS_ROLE_VIEW);
	public static final Permission SSMS_ROLE_MANAGE = new SimplePermission(S_SSMS_ROLE_MANAGE);
	public static final Permission SSMS_ACCESS_MANAGEMENT_VIEW = new SimplePermission(S_SSMS_ACCESS_MANAGEMENT_VIEW);
	public static final Permission KERNEL_USER_VIEW = new SimplePermission(S_KERNEL_USER_VIEW);
	public static final Permission SSMS_TENANT_VIEW = new SimplePermission(S_SSMS_TENANT_VIEW);
	public static final Permission SSMS_USER_MANAGE = new SimplePermission(S_SSMS_USER_MANAGE);
	public static final Permission SSMS_TENANT_MANAGE = new SimplePermission(S_SSMS_TENANT_MANAGE);
	public static final Permission SSMS_STORAGE_PERIOD_VIEW = new SimplePermission(S_SSMS_STORAGE_PERIOD_VIEW);
	public static final Permission SSMS_STORAGE_PERIOD_MANAGE = new SimplePermission(S_SSMS_STORAGE_PERIOD_MANAGE);
	public static final Permission KERNEL_AUDITING_VIEW = new SimplePermission(S_KERNEL_AUDITING_VIEW);
	public static final Permission KERNEL_MONITORING_VIEW = new SimplePermission(S_KERNEL_MONITORING_VIEW);
	public static final Permission SSMS_TENANT_DELETE_VIEW = new SimplePermission(S_SSMS_TENANT_DELETE_VIEW);
	public static final Permission SSMS_TENANT_DELETE_MANAGE = new SimplePermission(S_SSMS_TENANT_DELETE_MANAGE);
	public static final Permission SSMS_TENANT_SUSPEND = new SimplePermission(S_SSMS_TENANT_SUSPEND);
	public static final Permission SSMS_TENANT_RESUME = new SimplePermission(S_SSMS_TENANT_RESUME);
	public static final Permission KERNEL_IAM_SETTINGS_VIEW = new SimplePermission(S_KERNEL_IAM_SETTINGS_VIEW);
	public static final Permission KERNEL_IAM_SETTINGS_MANAGE = new SimplePermission(S_KERNEL_IAM_SETTINGS_MANAGE);
	public static final Permission SSMS_CA_VIEW = new SimplePermission(S_SSMS_CA_VIEW);
	public static final Permission SSMS_EVENT_REQUEST_VIEW = new SimplePermission(S_SSMS_EVENT_REQUEST_VIEW);
	public static final Permission SSMS_EVENT_REQUEST_MANAGE = new SimplePermission(S_SSMS_EVENT_REQUEST_MANAGE);

	/**
	 * @return the asmDefaultPermissions (all defined !)
	 */

	public static Set<Permission> getKernelDefaultPermissions(boolean currentTenantIsMaster) {
		kernelDefaultPermissions.clear();
		kernelDefaultPermissions.add(DB_TEXT_RESOURCE_MANAGE);
		kernelDefaultPermissions.add(DB_TEXT_RESOURCE_VIEW);
		kernelDefaultPermissions.add(KERNEL_VIEW);
		if(currentTenantIsMaster) {
			kernelDefaultPermissions.add(SSMS_CA_MANAGE);
			kernelDefaultPermissions.add(SSMS_LICENCE_UPLOAD);
			kernelDefaultPermissions.add(SSMS_LICENCE_VIEW);
			kernelDefaultPermissions.add(SSMS_TENANT_VIEW);
			kernelDefaultPermissions.add(SSMS_TENANT_MANAGE);
			kernelDefaultPermissions.add(SSMS_CA_VIEW);
		} else {
			kernelDefaultPermissions.add(SSMS_TENANT_DELETE_VIEW);
			kernelDefaultPermissions.add(SSMS_TENANT_DELETE_MANAGE);
		}

		kernelDefaultPermissions.add(SSMS_PORTAL_SERVICES_MANAGE);
		kernelDefaultPermissions.add(SSMS_PORTAL_SERVICES_VIEW);
		kernelDefaultPermissions.add(SSMS_SERVER_SSL_CERT_CREATE);
		kernelDefaultPermissions.add(KERNEL_ADVANCED_SETTINGS_VIEW);
		kernelDefaultPermissions.add(SSMS_ADVANCED_SETTINGS_MANAGE);
		kernelDefaultPermissions.add(SSMS_OPERATOR_CERT_DOWNLOAD);
		kernelDefaultPermissions.add(SSMS_OPERATOR_MANAGE);
		kernelDefaultPermissions.add(SSMS_OPERATOR_VIEW);
		kernelDefaultPermissions.add(SSMS_GROUP_MANAGE);
		kernelDefaultPermissions.add(SSMS_GROUP_VIEW);
		kernelDefaultPermissions.add(SSMS_ROLEPERMISSION_MANAGE);
		kernelDefaultPermissions.add(SSMS_ROLEPERMISSION_VIEW);
		kernelDefaultPermissions.add(SSMS_SYSTEMINFO);
		kernelDefaultPermissions.add(SSMS_VIEW);
		kernelDefaultPermissions.add(SSMS_AUTO_GROUPING);
		kernelDefaultPermissions.add(SSMS_ROLE_MANAGE);
		kernelDefaultPermissions.add(SSMS_ROLE_VIEW);
		kernelDefaultPermissions.add(SSMS_ACCESS_MANAGEMENT_VIEW);
		kernelDefaultPermissions.add(KERNEL_USER_VIEW);
		kernelDefaultPermissions.add(SSMS_USER_MANAGE);
		kernelDefaultPermissions.add(SSMS_STORAGE_PERIOD_VIEW);
		kernelDefaultPermissions.add(SSMS_STORAGE_PERIOD_MANAGE);
		kernelDefaultPermissions.add(KERNEL_AUDITING_VIEW);
		kernelDefaultPermissions.add(KERNEL_MONITORING_VIEW);
		kernelDefaultPermissions.add(SSMS_TENANT_SUSPEND);
		kernelDefaultPermissions.add(SSMS_TENANT_RESUME);
		kernelDefaultPermissions.add(KERNEL_IAM_SETTINGS_VIEW);
		kernelDefaultPermissions.add(KERNEL_IAM_SETTINGS_MANAGE);
		kernelDefaultPermissions.add(SSMS_EVENT_REQUEST_VIEW);
		kernelDefaultPermissions.add(SSMS_EVENT_REQUEST_MANAGE);
		return Collections.unmodifiableSet(kernelDefaultPermissions);
	}
}

