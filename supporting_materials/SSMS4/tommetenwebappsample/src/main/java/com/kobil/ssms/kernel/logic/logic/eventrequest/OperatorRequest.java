package com.kobil.ssms.kernel.logic.logic.eventrequest;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name ="operator")
public class OperatorRequest implements EventRequest {
	/**
	 * 
	 */
	private static final long serialVersionUID = -4985819943102827214L;
	
	private String name;
	private String email;
	private Integer roleId;
	private String password;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}