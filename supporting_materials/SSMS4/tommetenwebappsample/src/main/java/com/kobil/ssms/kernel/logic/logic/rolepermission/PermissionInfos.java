package com.kobil.ssms.kernel.logic.logic.rolepermission;

/**
 * Role permission import data.
 * 
 * @author Roman.Trenda
 */
public class PermissionInfos {
	
	private RolePermissionsXml rolePermissionsXml;
	private int numberTotalRolePermissions;
	private int numberUnchangedPermissions;
	private int numberUnknownPermissions;
	private int numberInvalidRoles;
	private String fileName;

	public PermissionInfos(RolePermissionsXml rolePermissionsXml, int numberTotalRolePermissions,
			int numberUnchangedPermissions, int numberUnknownPermissions, int numberInvalidRoles) {
		this.rolePermissionsXml = rolePermissionsXml;
		this.numberTotalRolePermissions = numberTotalRolePermissions;
		this.numberUnchangedPermissions = numberUnchangedPermissions;
		this.numberUnknownPermissions = numberUnknownPermissions;
		this.numberInvalidRoles = numberInvalidRoles;
		this.fileName = "";
	}

	public RolePermissionsXml getRolePermissionsXml() {
		return rolePermissionsXml;
	}

	public void setRolePermissionsXml(RolePermissionsXml rolePermissionsXml) {
		this.rolePermissionsXml = rolePermissionsXml;
	}

	public int getNumberTotalRolePermissions() {
		return numberTotalRolePermissions;
	}

	public void setNumberTotalRolePermissions(int numberTotalRolePermissions) {
		this.numberTotalRolePermissions = numberTotalRolePermissions;
	}

	public int getNumberUnchangedPermissions() {
		return numberUnchangedPermissions;
	}

	public void setNumberUnchangedPermissions(int numberUnchangedPermissions) {
		this.numberUnchangedPermissions = numberUnchangedPermissions;
	}

	public int getNumberUnknownPermissions() {
		return numberUnknownPermissions;
	}

	public void setNumberUnknownPermissions(int numberUnknownPermissions) {
		this.numberUnknownPermissions = numberUnknownPermissions;
	}

	public int getNumberInvalidRoles() {
		return numberInvalidRoles;
	}

	public void setNumberInvalidRoles(int numberInvalidRoles) {
		this.numberInvalidRoles = numberInvalidRoles;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
}
