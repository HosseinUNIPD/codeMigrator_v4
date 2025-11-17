package com.kobil.ssms.kernel.logic.monitor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.kobil.ssms.kernel.logic.logic.info.KsEntry;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;

/**
 * 
 * @author Alexandr Tabakov	
 *
 */
public class ModuleMonitor extends SsmsJmxMetricMBean {

	protected Map<String, String> moduleProperties = new HashMap<>();
	
	public void updateModuleInfo(ModuleInformation moduleInformation) {
		List<KsEntry> moduleProperties = moduleInformation.getModuleProperties();
		for (KsEntry ksEntry : moduleProperties) {
			this.moduleProperties.put(ksEntry.getName(), ksEntry.getValue());
		}
	}
	
	protected String findModulePropByName(String propName) {
		return moduleProperties.get(propName) != null ? moduleProperties.get(propName) : "n/a";
	}

	@Override
	public String getName() {
		return "ModuleControlMonitor";
	}

	@Override
	public String getPostfix() {
		return "kernel.monitor";
	}

	@Override
	public String getType() {
		return SettingsProducer.getNodeType().name();
	}

	@Override
	public String getSampledNode() {
		// TODO Auto-generated method stub
		return null;
	}

}
