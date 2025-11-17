package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "KernelOperator")
@XmlAccessorType(XmlAccessType.FIELD)
public class KernelOperator {
	@XmlElement(required=true)
	private String email;
	@XmlElement(required=true)
	private String keyPass;
	@XmlElement()
	private Integer roleId;
	@XmlElement()
	private String roleName;
	@XmlElement(required=true)
	private String name;
	@XmlElement()
	private String signerKeyPass;

	public KernelOperator(String email, String keyPass, Integer roleId, String roleName,  String name, String signerKeyPass) {
		super();
		this.email = email;
		this.keyPass = keyPass;
		this.roleId = roleId;
		this.roleName = roleName;
		this.name = name;
		this.signerKeyPass = signerKeyPass;
	}

	public KernelOperator() {
		super();
	}

	public String getEmail() {
		return email;
	}

	/**
	 * This value is required.
	 * 
	 * @param email
	 * 			The operator's email address.
	 */
	public void setEmail(String email) {
		this.email = email;
	}

	public String getKeyPass() {
		return keyPass;
	}

	/**
	 * This value is required.
	 * 
	 * @param keyPass
	 * 			The operator's password.
	 */
	public void setKeyPass(String keyPass) {
		this.keyPass = keyPass;
	}

	@Deprecated
	public Integer getRoleId() {
		return roleId;
	}

	/**
	 * @Deprecated
	 * Do not use {@link #roleId} any longer. Use {@link #roleName} instead. <br>
	 *
	 * This parameter is optional. It is used to find the corresponding role of the target tenant (subtenant).
	 * See {@link RoleType} for all available roleIds.
	 * It will be used during assigning. <br>
	 *
	 * ATTENTION: If both {@link #roleId} and {@link #roleName} are set than {@link #roleName} has priority and {@link #roleId} will be ignored.
	 *
	 */
	@Deprecated
	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public String getRoleName() {
		return roleName;
	}

	/**
	 * This value is optional. <br>
	 * 
	 * ATTENTION: Since {@link #roleId} is deprecated it is strongly recommended to use {@link #roleName} to specify the operator role.
	 * 
	 * @param roleName
	 * 			The operator's role (e.g. SUPER_ADMIN).
	 */
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getName() {
		return name;
	}

	/**
	 * This value is required.
	 * 
	 * @param name
	 * 			The operator's name.
	 */
	public void setName(String name) {
		this.name = name;
	}

	public String getSignerKeyPass() {
		return signerKeyPass;
	}

	/**
	 * This value is optional. <br>
	 * 
	 * ATTENTION: If the SSMS CA password is stored in the database, the password from the database has priority.
	 * 
	 * @param signerKeyPass
	 * 			The SSMS CA password.
	 */
	public void setSignerKeyPass(String signerKeyPass) {
		this.signerKeyPass = signerKeyPass;
	}

	@Override
	public String toString() {
		return "KernelOperator [email=" + email + ", roleId=" + roleId + ", roleName=" + roleName + ", name=" + name
				+ "]";
	}

}
