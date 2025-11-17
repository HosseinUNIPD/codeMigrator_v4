package com.kobil.ssms.kernel.logic.logic.util;

public class LoginOperator {
	public String operatorName;
	public byte[] passPhrase;
	public String tenantName;

	public LoginOperator() {
	}

	public LoginOperator(String operatorName, byte[] passPhrase, String tenantName) {
		super();
		this.operatorName = operatorName;
		this.passPhrase = passPhrase;
		this.tenantName = tenantName;
	}

	public String getAsString() {
		String name = operatorName;
		if (tenantName != null &&  tenantName.isEmpty() == false) {
			name = name + "@" + tenantName;
		}
		return name;
	}
}
