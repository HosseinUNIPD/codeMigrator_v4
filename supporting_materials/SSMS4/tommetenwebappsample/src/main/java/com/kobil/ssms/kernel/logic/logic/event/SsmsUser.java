package com.kobil.ssms.kernel.logic.logic.event;

/**
 * This class is used as a container for KernelUser information, which is being used when {@linkplain KernelUser} is created/deleted.
 * 
 * @author Tarana Desai
 *
 */
public class SsmsUser {
	
	private String tenantId;
	private String userId;
	private String userLoginId;

	public SsmsUser(String tenantId, String userId, String userLoginId) {
		this.tenantId = tenantId;
		this.userId = userId;
		this.userLoginId = userLoginId;
	}
	
	public String getTenantId() {
		return tenantId;
	}
	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUserLoginId() {
		return userLoginId;
	}
	public void setUserLoginId(String userLoginId) {
		this.userLoginId = userLoginId;
	}
}
