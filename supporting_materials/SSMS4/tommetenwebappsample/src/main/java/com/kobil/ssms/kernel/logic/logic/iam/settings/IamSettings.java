package com.kobil.ssms.kernel.logic.logic.iam.settings;

import com.kobil.ssms.kernel.logic.logic.settings.ModuleSettings;

public interface IamSettings extends ModuleSettings, IamSettingsMasterInterface, IamSettingsTenantInterface  {

	IamSettingsTenant unwrap();
}
