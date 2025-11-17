package com.kobil.ssms.kernel.logic.logic.servlet;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.utils.logs.HttpLogger;

/**
 * This filter will be processed for all incoming SSMS requests, such as:
 * <ul>
 * 	<li> GUI - default port 8443 </li>
 * 	<li> SOAP MGT - default port 8443 </li>
 *  <li> REST MGT - default port 8443 </li>
 *  <li> SOAP SVC - default port 8445 </li>
 *  <li> REST SVC - default port 8445 </li>
 *  <li> REST AST - default port 80 </li>
 *  <li> REST AST SECURE - default port 443 </li>
 * </ul>
 *
 * This filter is adding security headers to every SSMS response to improve the security.<br>
 * The header Content-Security-Policy differs for SVC- and MGT-requests, see classes SecurityHeadersFilterSvc and SecurityHeadersFilterMgt</br></br>
 *
 * Content-Security-Policy</br>
 * Is an effective measure to protect your site from XSS attacks. By white listing sources of approved content, you can prevent the browser from loading malicious assets.</br>
 * See <a href="https://www.w3.org/TR/CSP2/">https://www.w3.org/TR/CSP2/</a> or
 * <a href="https://owasp.org/www-project-secure-headers/#content-security-policy">https://owasp.org/www-project-secure-headers/#content-security-policy</a> or
 * <a href="https://content-security-policy.com/">https://content-security-policy.com/</a> for more information.</br></br>
 *
 * Referrer-Policy</br>
 * Is a header that allows a site to control how much information the browser includes with navigations away from a document and should be set by all sites.</br>
 * See <a href="https://owasp.org/www-project-secure-headers/#referrer-policy">https://owasp.org/www-project-secure-headers/#referrer-policy</a> for more information.</br></br>
 *
 * Permissions-Policy</br>
 * Is a header that allows a site to control which features and APIs can be used in the browser.</br>
 * See <a href="https://owasp.org/www-project-secure-headers/#permissions-policy">https://owasp.org/www-project-secure-headers/#permissions-policy</a> for more information.</br></br>
 *
 * @author Markus Alberstadt, Joachim Frank / KOBIL Systems GmbH
 *
 */
public abstract class SecurityHeadersFilter implements Filter {

	private static final Logger logger = LogManager.getLogger(SecurityHeadersFilter.class);

	private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";
	private static final String REFERRER_POLICY = "Referrer-Policy";
	private static final String PERMISSIONS_POLICY = "Permissions-Policy";

	private static final String PERMISSIONS_DEFAULT = "accelerometer=(),ambient-light-sensor=(),autoplay=(),battery=(),camera=(),display-capture=(),document-domain=(),encrypted-media=(),execution-while-not-rendered=(),execution-while-out-of-viewport=(),fullscreen=(),geolocation=(),gyroscope=(),layout-animations=(),legacy-image-formats=(),magnetometer=(),microphone=(),midi=(),navigation-override=(),oversized-images=(),payment=(),picture-in-picture=(),publickey-credentials-get=(),sync-xhr=(),usb=(),vr=(),wake-lock=(),screen-wake-lock=(),web-share=(),xr-spatial-tracking=()";

	private static final String REFERRER_DEFAULT = "no-referrer";

	/**Note-1: The directive 'form-action' is of special interest and therefore placed at the end.
	 * Note-2: The trailing semicolon is missing !
	 */
	protected static final String CSP_DEFAULT = "default-src 'none'; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self'; frame-src 'self'; connect-src 'self'; frame-ancestors 'self'; form-action 'self'";

	protected static final String SEMI_COLON = ";";

	public abstract String getCspValue(HttpServletRequest httpServletRequest);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;

		if (logger.isTraceEnabled()) {
			HttpLogger.logRequest(logger, httpServletRequest, "SecurityHeadersFilter");
		}

		httpServletResponse.setHeader(CONTENT_SECURITY_POLICY, getCspValue(httpServletRequest));

		httpServletResponse.setHeader(REFERRER_POLICY, REFERRER_DEFAULT);

		// By specifying an empty origin list, the specified features will be disabled for all documents, including
		// nested documents, regardless of their origin.
		httpServletResponse.setHeader(PERMISSIONS_POLICY, PERMISSIONS_DEFAULT);

		// Let request continue chain filter.
		chain.doFilter(request, response);
	}

	@Override
	public void destroy() {
		// nothing to do
	}
}