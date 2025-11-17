package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * Class represents the data container (data transfer object) holding the data that are transferred to external services.
 * 
 * See a description of all parameters in the respective setter methods of the parameters.
 *
 */
@XmlType(propOrder = { "oldRoleName", "newRoleName", "accessToAllUsers" })
@XmlRootElement(name = "role")
@XmlAccessorType(XmlAccessType.FIELD)
public class ModifyRoleParam {

	@XmlElement(required = true)
	private String oldRoleName;
	
	@XmlElement(required = false)
	private String newRoleName;
	
	@XmlElement(required = false, defaultValue = "false")
	private boolean accessToAllUsers;

	public String getOldRoleName() {
		return oldRoleName;
	}

	/**
	 * This value is required.
	 * 
	 * @param oldRoleName
	 * 			The current name of the role to be changed.
	 */
	public void setOldRoleName(String oldRoleName) {
		this.oldRoleName = oldRoleName;
	}

	public String getNewRoleName() {
		return newRoleName;
	}

	/**
	 * This value is optional.
	 * 
	 * @param newRoleName
	 * 			The new name for the role.
	 * 			If this value is not set, the role name does not change.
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

	@Override
	public String toString() {
		return "ModifyRoleParam [oldRoleName=" + oldRoleName + ", newRoleName=" + newRoleName + ", accessToAllUsers="
				+ accessToAllUsers + "]";
	}

}