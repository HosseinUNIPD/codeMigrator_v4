package com.kobil.ssms.kernel.presentation.b2b;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "KernelOperatorRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class KernelOperatorRequest {
	@XmlElement(required=true)
	private String email;
	@XmlElement()
	private Integer roleId;
	@XmlElement()
	private String roleName;
	@XmlElement(required=true)
	private String name;
	@XmlElement(required=true)
	private String keyPass;

	public KernelOperatorRequest(String email, String keyPass, Integer roleId, String roleName,  String name) {
		super();
		this.email = email;
		this.roleId = roleId;
		this.roleName = roleName;
		this.name = name;
		this.keyPass = keyPass;
	}

	public KernelOperatorRequest() {
		super();
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}


	public Integer getRoleId() {
		return roleId;
	}
	
	public String getRoleName() {
		return roleName;
	}
	
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getKeyPass() {
		return keyPass;
	}

	public void setKeyPass(String keyPass) {
		this.keyPass = keyPass;
	}

	@Override
	public String toString() {
		return "KernelOperatorRequest [email=" + email + ", roleId=" + roleId + ", roleName=" + roleName + ", name="
				+ name + "]";
	}

}