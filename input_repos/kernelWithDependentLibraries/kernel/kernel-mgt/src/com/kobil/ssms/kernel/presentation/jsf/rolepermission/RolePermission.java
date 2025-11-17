package com.kobil.ssms.kernel.presentation.jsf.rolepermission;

import com.kobil.ssms.kernel.entity.KernelRole;


public class RolePermission {
	private KernelRole role;
	private String roleName;
	private String permission;
	private String moduleId;
	private boolean assigned;
	private boolean defaultAssignment;
	
	private boolean dummy;
	
	/**
	 * 
	 */
	public RolePermission() {
		super();
	}
	
	/**
	 * 
	 */
	public RolePermission(final KernelRole role, final String permission, final boolean dummy) {
		super();		
		this.role = role;
		this.roleName = role.getRole();
		this.permission = permission;
		this.dummy = dummy;
	}

	/**
	 * @param roleName
	 * @param permission
	 * @param assigned
	 * @param defaultAssignment
	 */
	public RolePermission(final KernelRole role, final String permission, final String moduleId, final boolean dummy) {
		super();
		this.role = role;
		this.roleName = role.getRole();
		this.permission = permission;
		this.moduleId = moduleId;
		this.dummy = dummy;
	}
	

	/**
	 * @return the {@link KernelRole} role
	 */
	public KernelRole getRole() {
		return role;
	}

	/**
	 * @param role - {@link KernelRole} -the role to set
	 */
	public void setRole(KernelRole role) {
		this.role = role;
	}

	/**
	 * @return the roleId
	 */
	public int getRoleId() {
		return this.role.getId();
	}

	/**
	 * @return the roleName
	 */
	public String getRoleName() {
		return roleName;
	}
	
	/**
	 * @param roleName the roleName to set
	 */
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}
	
	/**
	 * @return the permission
	 */
	public String getPermission() {
		return permission;
	}

	/**
	 * @param permission the permission to set
	 */
	public void setPermission(String permission) {
		this.permission = permission;
	}
	
	/**
	 * @return the assigned
	 */
	public boolean isAssigned() {
		return assigned;
	}
	
	/**
	 * @param assigned the assigned to set
	 */
	public void setAssigned(boolean assigned) {
		this.assigned = assigned;
	}
	

	/**
	 * @return the moduleId
	 */
	public String getModuleId() {
		return moduleId;
	}

	/**
	 * @param moduleId the moduleId to set
	 */
	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}
	
	/**
	 * @return the defaultAssignment
	 */
	public boolean isDefaultAssignment() {
		return defaultAssignment;
	}
	
	/**
	 * @param defaultAssignment the defaultAssignment to set
	 */
	public void setDefaultAssignment(boolean defaultAssignment) {
		this.defaultAssignment = defaultAssignment;
	}
	/**
	 * @return the dummy
	 */
	public boolean isDummy() {
		return dummy;
	}

	/**
	 * @param dummy the dummy to set
	 */
	public void setDummy(boolean dummy) {
		this.dummy = dummy;
	}
}
