package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * Class represents the data container (data transfer object) holding the data for transfer with external services.
 * 
 * See a description of all parameters in the respective setter methods of the parameters.
 *
 */
@XmlType(propOrder = { "newRoleName", "accessToAllUsers", "permissionsOfRole" })
@XmlRootElement(name = "role")
@XmlAccessorType(XmlAccessType.FIELD)
public class AddRoleParam {

	@XmlElement(required = true)
	private String newRoleName;
	
	@XmlElement(required = false, defaultValue = "false")
	private boolean accessToAllUsers;

	@XmlElement(required = false)
	private String permissionsOfRole;
	
	public String getNewRoleName() {
		return newRoleName;
	}

	/**
	 * This value is required.
	 * 
	 * @param newRoleName The name for the new role.
	 */
	public void setNewRoleName(String newRoleName) {
		this.newRoleName = newRoleName;
	}

	public boolean isAccessToAllUsers() {
		return accessToAllUsers;
	}

	/**
	 * This value is optional (default value is false).
	 * 
	 * @param accessToAllUsers
	 * 			<code>true</code> The corresponding operators are allowed to access all users.
	 * 			<code>false</code> The corresponding operators are allowed to access only users which are assigned to the current role.
	 */
	public void setAccessToAllUsers(boolean accessToAllUsers) {
		this.accessToAllUsers = accessToAllUsers;
	}

	public String getPermissionsOfRole() {
		return permissionsOfRole;
	}

	/**
	 * This value is optional.
	 * 
	 * @param permissionsOfRole The name of an existing role. The new role will have the same permissions.
	 * 							If not set, the new role does not have any permission.
	 * 							If set, the new role will have the same permissions.
	 */
	public void setPermissionsOfRole(String permissionsOfRole) {
		this.permissionsOfRole = permissionsOfRole;
	}

}
