/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.exception;

/**
 * Class will contain exception itself and a username for which failed attempt to auth was made
 * 
 * @author Emil Seytveliev
 */
public class LoginException extends Exception {
	
	private static final long serialVersionUID = 1L;
	private String operatorName;
	private String tenantName;
	
	public LoginException(String message) {
		super(message);
	}
	
	public LoginException(String operatorName, String tenantId, String message) {
		super(message);
		this.setTenantName(tenantId);
		this.setOperatorName(operatorName);
	}

	public String getTenantName() {
		return tenantName;
	}

	public void setTenantName(String tenantName) {
		this.tenantName = tenantName;
	}

	public String getOperatorName() {
		return operatorName;
	}

	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName;
	}

}
