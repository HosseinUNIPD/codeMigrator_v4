package com.kobil.ssms.kernel.logic.logic.util;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public class ResourceUtils {

	public static final String getResourceInSamePackage(Class<?> clazz) {
		String className = clazz.getName();
		int lastDot = className.lastIndexOf(".");
		String resName = className.substring(0,lastDot);
		return "/"+resName.replaceAll("\\.", "/");
	}
	
}
