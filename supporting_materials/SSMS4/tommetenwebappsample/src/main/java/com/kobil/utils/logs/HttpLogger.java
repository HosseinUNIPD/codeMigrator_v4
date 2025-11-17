package com.kobil.utils.logs;

import java.util.Enumeration;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpLogger {

	/**
	 * Log the content of an HTTP servlet request. The log is written in level DEBUG.
	 * <br>It is recommended that a call to this method is guarded with a statement "if (logger.isDebugEnabled())" or "if (logger.isTraceEnabled())"
	 * @param logger
	 * @param request
	 * @param id must end with a blank; example: 'ASM '
	 */
	public static void logRequest(Logger logger, HttpServletRequest request, String id) {
		if (request == null) {
			logger.warn(id + ": request is null");
			return;
		}

		logger.trace(id + "---Log Request");
		logger.trace(id + " Method:             " + request.getMethod());
		logger.trace(id + " RequestURL:         " + request.getRequestURL());
		logger.trace(id + " QueryString:        " + request.getQueryString());
		logger.trace(id + " Scheme:             " + request.getScheme());
		logger.trace(id + " ServerName:         " + request.getServerName());
		logger.trace(id + " LocalAddr:          " + request.getLocalAddr());
		logger.trace(id + " LocalName:          " + request.getLocalName());
		logger.trace(id + " ServerPort:         " + request.getServerPort());
		logger.trace(id + " LocalPort:          " + request.getLocalPort());
		logger.trace(id + " ContextPath:        " + request.getContextPath());
		logger.trace(id + " RequestURI:         " + request.getRequestURI());
		logger.trace(id + " ServletPath:        " + request.getServletPath());
		logger.trace(id + " ContentLength:      " + request.getContentLength());
		logger.trace(id + " ContentType:        " + request.getContentType());
		logger.trace(id + " Protocol:           " + request.getProtocol());
		logger.trace(id + " RemoteAddr:         " + request.getRemoteAddr());
		logger.trace(id + " RemoteHost:         " + request.getRemoteHost());
		logger.trace(id + " RemotePort:         " + request.getRemotePort());
		logger.trace(id + " RequestedSessionId: " + request.getRequestedSessionId());
		logger.trace(id + " Locale:             " + request.getLocale());

		logger.trace(id + " SslSessionId:       " + readAttribute("jakarta.servlet.request.ssl_session_id", request));
		logger.trace(id + " SslSession:         " + readAttribute("javax.servlet.request.ssl_session", request));
		logger.trace(id + " SERVER_ADDR:        " + readAttribute("SERVER_ADDR", request));
		
		logHeaders(logger, request, id);

		logCookies(logger, request, id);
		
//		logParameters(logger, request, id);
	}

	private static String readAttribute(String attributeName, HttpServletRequest request) {
		String attribute = (String) request.getAttribute(attributeName); 
		if (attribute == null) {
			attribute = "<not set>";
		}
		return attribute;
	}

	private static void logCookies(Logger logger, HttpServletRequest request, String id) {
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				logCookie(logger, cookie, id);
			}
		}
	}

//	/**
//	 * This method must only be used, when request was transported as GET. In
//	 * case of POST or PUT, parameters are encoded into the request body.
//	 * Reading them will change state of request input stream. These parameters
//	 * will not be available for subsequent processing of the request.
//	 * 
//	 * @param logger
//	 * @param request
//	 * @param id
//	 */
//	private static void logParameters(Logger logger, HttpServletRequest request, String id) {
//		Enumeration<String> names = (Enumeration<String>) request.getParameterNames();
//
//		// Good article about URI-Encoding
//		// http://stackoverflow.com/questions/469874/how-do-i-correctly-decode-unicode-parameters-passed-to-a-servlet/12763865#12763865
//
//		List<String> parameterNames = Collections.list((Enumeration<String>) names);
//		if ((parameterNames != null) && (!parameterNames.isEmpty())) {
//			for (String parameterName : parameterNames) {
//				String value = request.getParameter(parameterName);
//				// Decoding not necessary, if URI-Encoding is activated in TomCat's server.xml !!
//				// Annotation: URLDecoder.decode should NOT be used to decode a URL. The name is error-prone. This
//				// method should be ONLY used to decode form-data !!
//				// String parameterName1 = URLDecoder.decode(parameterName, "UTF8");
//				// String value1 = URLDecoder.decode(value, "UTF8");
//				if (ValidationUtils.checkNullOrEmpty(parameterName) == false) {
//					if (parameterName.toLowerCase().contains("password") || parameterName.toLowerCase().contains("passwort")) {
//						if (ValidationUtils.checkNullOrEmpty(value) == false) {
//							value = "****";
//						}
//					}
//				}
//				logger.debug(id + " Parameter:          " + parameterName + "=" + value);
//			}
//		} else {
//			logger.debug(id + " Parameter:          none");
//		}
//	}

	private static void logHeaders(Logger logger, HttpServletRequest request, String id) {
		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
		    String headerName = headerNames.nextElement();
		    Enumeration<String> values = request.getHeaders(headerName);
		    while (values.hasMoreElements()) {
		    	String value = values.nextElement();
		    	logger.trace(id + " " + headerName + "=" + value);
		    }
		}
	}

	/**
	 * log the content of a cookie
	 */
	private static void logCookie(Logger logger, Cookie cookie, String id) {
		if (cookie == null) {
			logger.debug(id + ": cookie is null");
			return;
		}
		logger.trace(id + "---Log Cookie");
		logger.trace(id + " Name:               " + cookie.getName());
		// deprecated logger.trace(id + " Comment:            " + cookie.getComment());
		logger.trace(id + " Domain:             " + cookie.getDomain());
		logger.trace(id + " MaxAge:             " + cookie.getMaxAge());
		logger.trace(id + " Path:               " + cookie.getPath());
		logger.trace(id + " Value:              " + cookie.getValue());
		// deprecated logger.trace(id + " Version:            " + cookie.getVersion());
	}
}
