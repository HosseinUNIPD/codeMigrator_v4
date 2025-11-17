package com.kobil.ssms.kernel.logic.syncservice.response;

/**
 * Error code related to REST Services.
 * 
 * @author Tarana Desai
 *
 */
public enum RestServicesErrorCode {

	/**
	 * A general, not specified error.
	 */
	GENERAL_ERROR(703001940),
	
	/**
	 * Invalid user input.
	 */
	INVALID_DATA(703001941),
	
	/**
	 * Resource not found. 
	 */
	NOT_FOUND(703001942),
	
	/**
	 * Operation timeout, but it might processed successfully at server.
	 */
	REQUEST_TIMEOUT(703001943),
	
	/**
	 * The server is currently unable to handle the request due to a temporary overloading, please try again later.
	 */
	SERVICE_UNAVAILABLE(703001944),
	
	/**
	 * Tenant is INACTIVE or SUSPENDED. Cannot use REST services
	 */
	PASSIVE_TENANT(703001945),
	
	/**
	 * Tenant ID retrieved from auth data does not match AbsSync's URL Tenant ID 
	 */
	TENANTS_MISMATCH(703001946)
	;
	
	private int code;
	
	private RestServicesErrorCode(int code) {
		this.code = code;
	}
	
	public int getCode() {
		return code;
	}
	
	
}
