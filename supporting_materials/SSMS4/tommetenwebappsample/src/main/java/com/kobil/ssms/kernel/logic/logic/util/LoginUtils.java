package com.kobil.ssms.kernel.logic.logic.util;

import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import com.kobil.utils.ValidationUtils;

public class LoginUtils {

	/**
	 * Get a parameter from the URL of a HTTP request
	 * 
	 * @param parameter The name of the parameter (case insensitive)
	 * @param request The HTTP request
	 * @return The value of the parameter or null, if it does not exist
	 */
	public static String getParameterFromUrl(String parameter, HttpServletRequest request) {
		if (request == null) {
			return null;
		}
		Enumeration<String> names = (Enumeration<String>) request.getParameterNames();

		if (names != null) {
			String parameterLower = parameter.toLowerCase();

			List<String> parameterNames = Collections.list((Enumeration<String>) names);
			if ((parameterNames != null) && (!parameterNames.isEmpty())) {
				for (String parameterName : parameterNames) {
					if (ValidationUtils.checkNullOrEmpty(parameterName) == false) {
						if (parameterName.toLowerCase().equals(parameterLower)) {
							// found!
							return request.getParameter(parameterName);
						}
					}
				}
			}
		}

		return null;
	}
}
