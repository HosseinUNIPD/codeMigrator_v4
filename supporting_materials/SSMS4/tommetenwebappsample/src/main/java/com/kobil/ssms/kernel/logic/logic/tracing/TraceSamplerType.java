package com.kobil.ssms.kernel.logic.logic.tracing;

import java.util.HashMap;

/**
 * Types of Trace Sampler supported by SSMS.
 *  
 * @author Tarana Desai
 *
 */
public enum TraceSamplerType {
	
	NEVER("Never"),
	ALWAYS("Always"),
	PROBABILISTIC("Probabilistic");
	
	private String displayName;
	
	private static final HashMap<String, TraceSamplerType> SAMPLERS;

	static {
		HashMap<String, TraceSamplerType> elements = new HashMap<>();
		for (TraceSamplerType sampler : TraceSamplerType.values()) {
			if (elements.putIfAbsent(sampler.getDisplayName(), sampler) != null) {
				throw new IllegalStateException(
						"TraceExporter '" + sampler.getDisplayName() + "' has already been defined.");
			}
		}

		SAMPLERS = elements;
	}

	
	private TraceSamplerType(String displayName) {
		this.displayName = displayName;
	}
	
	public static TraceSamplerType fromName(String displayName) {
		return SAMPLERS.get(displayName);
	}

	public String getDisplayName() {
		return this.displayName;
	}


}
