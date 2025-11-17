package com.kobil.ssms.kernel.logic.rest;

import java.util.HashMap;
import java.util.Map;

import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;

public class MyModuleManager extends ModuleManager {
	private Map<String, ModuleControl> moduleControls = new HashMap<String, ModuleControl>();

	public MyModuleManager(ModuleControl moduleControl) {
		super();
		if (moduleControl != null) {
			moduleControls.put(moduleControl.getModuleId(), moduleControl);
		}
	}

	public MyModuleManager(ModuleControl moduleControl, ModuleControl moduleControlForAuthentication) {
		super();
		if (moduleControl != null) {
			moduleControls.put(moduleControl.getModuleId(), moduleControl);
		}
		if (moduleControlForAuthentication !=  null) {
			moduleControls.put(moduleControlForAuthentication.getModuleId(), moduleControlForAuthentication);
		}
	}

	@Override
	public ModuleControl getModuleControl(String moduleId) {
		return moduleControls.get(moduleId);
	}
}
