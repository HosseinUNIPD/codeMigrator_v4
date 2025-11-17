package com.kobil.ssms.kernel.logic.rolepermission;

import java.util.List;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "rolePermissions")
public class RolePermissionsXml {
	
	List<RolePermissionAssignmentXml> rolePermission;

	public List<RolePermissionAssignmentXml> getRolePermission() {
		return rolePermission;
	}

	public void setRolePermission(List<RolePermissionAssignmentXml> rolePermission) {
		this.rolePermission = rolePermission;
	}
}
