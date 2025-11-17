package com.kobil.ssms.kernel.logic.jgroups.startup;

import java.io.Serializable;

/**
 * Event to be used by other modules in case the startup of JGroups failed
 *
 * @author Simon Kulessa
 *
 */
public class JGroupsStartupEvent implements Serializable {

	private static final long serialVersionUID = -1860578207099507401L;
	private boolean started = false;

	public boolean isStarted() {
		return started;
	}

	public void setStarted(boolean started) {
		this.started = started;
	}

	public String toString() {
		return "JGroups started: " + this.started;
	}
}
