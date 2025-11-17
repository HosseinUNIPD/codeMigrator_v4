package com.kobil.ssms.kernel.logic.rolepermission;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "role")
public class RoleAssignmentXml {
	
	String role;
	boolean assigned;
	
	@XmlTransient
	Integer roleId;
	
	public String getRole() {
		return role;
	}
	
	public void setRole(String role) {
		this.role = role;
	}
	
	public boolean isAssigned() {
		return assigned;
	}
	
	public void setAssigned(boolean assigned) {
		this.assigned = assigned;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}
}
