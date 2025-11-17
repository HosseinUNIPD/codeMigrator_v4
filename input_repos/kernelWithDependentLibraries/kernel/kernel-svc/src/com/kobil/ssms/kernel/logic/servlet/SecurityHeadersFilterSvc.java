package com.kobil.ssms.kernel.logic.servlet;

import javax.servlet.FilterConfig;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;

@WebFilter(filterName = "SecurityHeadersFilterSvc", urlPatterns = "/*", asyncSupported = true)
public class SecurityHeadersFilterSvc extends SecurityHeadersFilter {

	@Override
	public void init(FilterConfig config) {
	}

	/**Construct the value for the header 'Content-Security-Policy'.
	 * @return The string is the value for the header 'Content-Security-Policy'.
	 */
	@Override
	public String getCspValue(HttpServletRequest httpServletRequest) {
		return CSP_DEFAULT + SEMI_COLON;
	}
}
