package com.kobil.ssms.kernel.logic.presentation.jsf;

import java.util.NoSuchElementException;

/**
 * @author Tarana Desai
 *
 */
public enum KernelViewConstants implements ViewConstants {
	
	VIEW_GROUPS("kernel.view.groups"),
	VIEW_ROLE("kernel.view.role"),
	VIEW_USERS("kernel.view.users"),
	VIEW_TENANTS("kernel.view.tenants"),
	VIEW_EVENT_REQUESTS("kernel.view.requests"),
	VIEW_AUDITING("kernel.view.auditing"),
	VIEW_MONITORING("kernel.view.monitoring"),
	VIEW_USERPROPERTIES("kernel.view.userproperties"),
	VIEW_GROUPPROPERTIES("kernel.view.groupproperties");
	
	private String key;

	KernelViewConstants(final String key) {
		this.key = key;
	}

	@Override
	public String getKey() {
		return key;
	}

	public static KernelViewConstants parse(String variableName) {
		if (variableName == null) {
			throw new NoSuchElementException("Unknown value: null");
		}

		if (variableName.equals(VIEW_USERS.getKey())) {
			return VIEW_USERS;
		} else if (variableName.equals(VIEW_TENANTS.getKey())) {
			return VIEW_TENANTS;
		} else if (variableName.equals(VIEW_EVENT_REQUESTS.getKey())) {
			return VIEW_EVENT_REQUESTS;
		} else if (variableName.equals(VIEW_ROLE.getKey())) {
			return VIEW_ROLE;
		} else if (variableName.equals(VIEW_GROUPS.getKey())) {
			return VIEW_GROUPS;
		} else if (variableName.equals(VIEW_AUDITING.getKey())) {
			return VIEW_AUDITING;
		} else if (variableName.equals(VIEW_MONITORING.getKey())) {
			return VIEW_MONITORING;
		} else if (variableName.equals(VIEW_USERPROPERTIES.getKey())) {
			return VIEW_USERPROPERTIES;
		} else if (variableName.equals(VIEW_GROUPPROPERTIES.getKey())) {
			return VIEW_GROUPPROPERTIES;
		}

		throw new NoSuchElementException("Unknown value: " + variableName);
	}
}
