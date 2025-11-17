package com.kobil.ssms.kernel.logic.logic.util;

import com.kobil.ssms.kernel.logic.logic.permission.UserSession;

/**
 * This class contains all utility functions used by all ssms logic classes
 * @author Tarana Desai
 *
 */
public class SsmsLogicUtils {
	
	public static boolean isNoAccessToAllUsers(UserSession userSession) {
		return (userSession != null && userSession.getRole() != null && !userSession.getRole().isSystemRole() && !userSession
				.getRole().isAccessToAllUsers());
	}

}
