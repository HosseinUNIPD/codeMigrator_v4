package com.kobil.ssms.kernel.logic.tracing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class TraceWsRestriction {
	
	private static final Logger logger = LogManager.getLogger(TraceWsRestriction.class);
	
	@Inject
	ModuleManager moduleManager;
	
	private Map<String, Map<String, List<String>>> traceRestrictionsPerModule = new HashMap<>();

	/**
	 * collect soap method parameters restricted for tracing
	 */
	@PostConstruct
	public void init() {
		
		for (ModuleControl control : moduleManager.getModulesControlMap().values()) {
			try {
				if (traceRestrictionsPerModule.containsKey(control.getModuleId())) {
					Map<String, List<String>> restictedSoapParams = traceRestrictionsPerModule
							.get(control.getModuleId());
					restictedSoapParams.putAll(control.getSoapTracingRestrictions());
				} else {
					traceRestrictionsPerModule.put(control.getModuleId().toLowerCase(),
							control.getSoapTracingRestrictions());
				}

				if (logger.isTraceEnabled()) {
					logger.trace(
							"Append soap method parameters restricted for tracing for module " + control.getModuleId());
				}
			} catch (NullPointerException npe) {
				logger.error("Missing tracing restriction information of module '" + control.getModuleId());
			}
		}
	}
	
	public Map<String, Map<String, List<String>>> getTraceRestrictionsPerModule() {
		return traceRestrictionsPerModule;
	}
}
