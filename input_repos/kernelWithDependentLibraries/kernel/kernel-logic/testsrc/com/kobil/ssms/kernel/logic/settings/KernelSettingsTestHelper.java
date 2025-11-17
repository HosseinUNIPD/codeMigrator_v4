package com.kobil.ssms.kernel.logic.settings;

public class KernelSettingsTestHelper {
	
	public static KernelSettings defaultMasterSettings() {
		return new KernelSettingsMaster();
	}

	public static KernelSettings defaultTenantSettings() {
		return KernelSettingsProducer.enhanceTenantSettings( new KernelSettingsTenant(), new KernelSettingsMaster());
	}
}
