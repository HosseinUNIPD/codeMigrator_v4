package com.kobil.ssms.kernel.servlet;

import javax.servlet.ServletException;

/**
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public class KernelServletException extends ServletException {

	private static final long serialVersionUID = 1L;

	public KernelServletException(String message) {
		super(message);
	}

	public KernelServletException(String message, Throwable t) {
		super(message, t);
	}

}
