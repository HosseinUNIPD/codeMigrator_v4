package com.kobil.ssms.kernel.logic.logic.rolepermission;

import java.util.List;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "permission")
public class RolePermissionAssignmentXml {

	String permission;
	List<RoleAssignmentXml> role;
	
	public String getPermission() {
		return permission;
	}

	public void setPermission(String permission) {
		this.permission = permission;
	}

	public List<RoleAssignmentXml> getRole() {
		return role;
	}

	public void setRole(List<RoleAssignmentXml> role) {
		this.role = role;
	}
}
