package com.kobil.ssms.kernel.logic.jgroups;

public class ClusterEvent {
	
	public static final int LICENCE_UPDATE = 1;
	public static final int SETTINGS_UPDATE = 2;
	public static final int DB_RESOURCES_UPDATE = 3;
	public static final int PORTAL_SERVICES_UPDATE = 4;
	public static final int PUSH_NOTIFICATION_CONFIG_UPDATE = 5;
	public static final int ROLE_PERMISSION_UPDATE = 6;
	public static final int ASM_CA_UPDATE = 7;
	public static final int TENANT_UPDATE = 8;
	public static final int DEFAULT_TENANT_UPDATE = 9;
	
	private ClusterEvent() {
		// avoid false construction
	}

	public static final String describe(int event) {
		switch (event) {
		case LICENCE_UPDATE:
			return "LICENCE_UPDATE";
		case SETTINGS_UPDATE:
			return "SETTINGS_UPDATE";
		case DB_RESOURCES_UPDATE:
			return "DB_RESOURCES_UPDATE";
		case PORTAL_SERVICES_UPDATE:
			return "PORTAL_SERVICES_UPDATE";
		case PUSH_NOTIFICATION_CONFIG_UPDATE:
			return "PUSH_NOTIFICATION_CONFIG_UPDATE";
		case ROLE_PERMISSION_UPDATE:
			return "ROLE_PERMISSION_UPDATE";
		case ASM_CA_UPDATE:
			return "ASM_CA_UPDATE";
		case TENANT_UPDATE:
			return "TENANT_UPDATE";
		case DEFAULT_TENANT_UPDATE:
			return "DEFAULT_TENANT_UPDATE";
		default:
			return "unknown";
		}
	}
}
