package com.kobil.ssms.kernel.logic.iam.settings;

import com.kobil.ssms.kernel.logic.settings.ModuleSettings;

public interface IamSettings extends ModuleSettings, IamSettingsMasterInterface, IamSettingsTenantInterface  {

	IamSettingsTenant unwrap();
}
