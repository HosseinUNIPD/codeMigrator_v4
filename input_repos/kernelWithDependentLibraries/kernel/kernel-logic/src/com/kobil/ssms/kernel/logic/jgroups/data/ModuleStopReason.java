package com.kobil.ssms.kernel.logic.jgroups.data;

/**
 * Reason why a module was specified
 * 
 * Certain reason demand that a module is not restarted once it is stopped.
 * 
 * @author Simon Kulessa
 */
public enum ModuleStopReason {
	
	NO_REASON_SPECIFIED(false),
	STOP_ALL_MODULES(false),
	RESTART_MODULE(false),
	JGROUPS_NOT_AVAILABLE(true);

	private boolean doNotStart;

	private ModuleStopReason(boolean doNotStart) {
		this.doNotStart = doNotStart;
	}

	public boolean isDoNotStart() {
		return this.doNotStart;
	}
}
