package com.kobil.ssms.kernel.logic.util;

import javax.servlet.http.HttpServletRequest;

import org.jboss.weld.context.http.HttpSessionContext;

/**
 * this class contains WELD (so not CDI, but CDI implementation) specific helper
 * functions
 * 
 * @author Manuel Hartl / FlexSecure GmbH *
 */
public class WeldUtils {
	public static void attachThreadToSession(HttpServletRequest request) {
		assert request !=null : "request==null";
		HttpSessionContext httpSessionContext = CDIUtils.getReference(HttpSessionContext.class);
		if (!httpSessionContext.dissociate((HttpServletRequest) request)) {
			throw new RuntimeException("could not delete thread local information");
		}
		if (!httpSessionContext.associate((HttpServletRequest) request)) {
			throw new RuntimeException("could not associate thread local information");
		}
		httpSessionContext.activate();
	}

	/* TODO: Not used?
	public static void attachThreadToRequest(ServletRequest request) {
		assert request !=null : "request==null";
		HttpRequestContext httpRequestContext = CDIUtils.getReference(HttpRequestContext.class);
		if (!httpRequestContext.dissociate(request)) {
			throw new RuntimeException("could not delete thread local information");
		}
		if (!httpRequestContext.associate(request)) {
			throw new RuntimeException("could not associate thread local information");
		}
		httpRequestContext.activate();
	}*/

}
