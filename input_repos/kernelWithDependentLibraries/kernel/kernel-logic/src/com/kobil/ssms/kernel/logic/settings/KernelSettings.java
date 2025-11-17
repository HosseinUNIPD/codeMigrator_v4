
	package com.kobil.ssms.kernel.logic.settings;

/**
 * @author Emanuel Galea
 */

public interface KernelSettings extends KernelSettingsMasterInterface, KernelSettingsTenantInterface, ModuleSettings {
	
	KernelSettingsTenant unwrap();
}
