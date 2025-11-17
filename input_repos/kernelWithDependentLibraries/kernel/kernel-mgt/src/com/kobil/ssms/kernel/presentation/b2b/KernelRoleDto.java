package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

public class KernelRoleDto implements Serializable{

	/**
	 * 
	 * @author Akın Turgut / Kobil Systems GmbH
	 *
	 */
	private static final long serialVersionUID = 1L;

	private String role;

	private boolean active;

	private boolean systemRole;
	
	private boolean accessToAllUsers;
	
	public KernelRoleDto() {
	}

	public KernelRoleDto(String role, boolean active, boolean systemRole, boolean accessToAllUsers) {
		super();
		this.role = role;
		this.active = active;
		this.systemRole = systemRole;
		this.accessToAllUsers = accessToAllUsers;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public boolean isSystemRole() {
		return systemRole;
	}

	public void setSystemRole(boolean systemRole) {
		this.systemRole = systemRole;
	}

	public boolean isAccessToAllUsers() {
		return accessToAllUsers;
	}

	public void setAccessToAllUsers(boolean accessToAllUsers) {
		this.accessToAllUsers = accessToAllUsers;
	}

	@Override
	public String toString() {
		return "KernelRolesDto [role=" + role + ", active=" + active + ", systemRole=" + systemRole
				+ ", accessToAllUsers=" + accessToAllUsers + "]";
	}
	

}
