package com.kobil.ssms.kernel.logic.logic.tracing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleControl;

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
