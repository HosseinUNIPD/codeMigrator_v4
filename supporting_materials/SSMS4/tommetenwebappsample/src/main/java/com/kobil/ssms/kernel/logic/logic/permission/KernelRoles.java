package com.kobil.ssms.kernel.logic.logic.permission;

/**
 * 
 * All known roles.
 * 
 * @author Jens Zoerkler, Marcus Lippert
 * 
 */
public final class KernelRoles {
	
	private KernelRoles() {
		// do not construct
	}
	
	 /**
	 * A normal role after authentication with an operation certificate.
	 */
	public static final String SUPER_ADMIN = "SUPER_ADMIN";
	
	 /**
	 * A normal role after authentication with an operation certificate.
	 */
	public static final String ADMIN = "ADMIN";
	
	 /**
	 * A normal role after authentication with an operation certificate.
	 */
	public static final String HELPDESK = "HELPDESK";
	
	 /**
	 * A normal role after authentication with an operation certificate.
	 */
	public static final String REVIEWER = "REVIEWER";
}