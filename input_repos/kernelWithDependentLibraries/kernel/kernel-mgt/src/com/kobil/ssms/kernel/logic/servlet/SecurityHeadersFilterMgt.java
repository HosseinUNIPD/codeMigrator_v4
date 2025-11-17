package com.kobil.ssms.kernel.logic.servlet;

import javax.inject.Inject;
import javax.servlet.FilterConfig;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamException;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;

@WebFilter(filterName = "SecurityHeadersFilterMgt", asyncSupported = true)
public class SecurityHeadersFilterMgt extends SecurityHeadersFilter {
	private static final String SLASH = "/";

	private static final Logger logger = LogManager.getLogger(SecurityHeadersFilterMgt.class);

	@Inject
	IamConfigHolder iamConfigHolder;

	@Inject
	TenantContext tenantContext;

	@Override
	public void init(FilterConfig config) {
	}

	/**Construct the value for the header 'Content-Security-Policy'.
	 * <br>The directive 'form-action' can be extended with allowed URL, which must be reachable in case IAM is enabled.
	 * @return The string is the value for the header 'Content-Security-Policy'.
	 */
	@Override
	public String getCspValue(HttpServletRequest httpServletRequest) {
		try {
			tenantContext.getKsTenantId();
			logger.trace("TenantContext was already set, proceeeding");
		} catch (Exception e) {
			String ks_tenantId = httpServletRequest.getParameter("ks_tenantId");
			String tenantLoginId = ks_tenantId == null ? StringUtils.EMPTY : ks_tenantId;
			logger.debug(() -> String.format(
					"TenantContext was not available. Manually initalizing from '%s' (or falling back to default). Request was '%s'.",
					ks_tenantId, httpServletRequest.getRequestURI().toString()));
			try {
				tenantContext.initTenantInSessionContext(tenantLoginId);
			} catch (Exception ex) {
				logger.warn("Failed to intinialize tenant. Will go with default CSP settings. Request was '%s'", httpServletRequest.getRequestURI().toString());
				return CSP_DEFAULT + SEMI_COLON;
			}
		}

		String tenantId = tenantContext.getTenantId();
		if (iamConfigHolder.isEnableIAM(tenantId) == false) {
			return CSP_DEFAULT + SEMI_COLON;
		}

		// Allow browser to communicate to IAM-server.
		// Trailing "/" allows for subdirectories, too.
		// We will redirect the browser to either the authorizationCodeEndpoint or the logoutEndpoint. If these are relative URLs, we allow the browser to
		// reach iamUrl (to which both paths are relative). If not relative path we will allow the exact paths.
		boolean processEndpoints = true;
		String authorizationCodeEndpoint = "";
		String logoutEndpoint = "";
		try {
			authorizationCodeEndpoint = iamConfigHolder.getAuthorizationCodeEndpoint(tenantId).toString();
			logoutEndpoint = iamConfigHolder.getLogoutEndpoint(tenantId);
		} catch (IamException e) {
			logger.warn("Failed to read Iam settings. Using default CSP values.", e);
			processEndpoints = false;
		}

		String allowedUrls = "";
		if (processEndpoints) {
			if ((authorizationCodeEndpoint.startsWith(SLASH) == false) || (logoutEndpoint.startsWith(SLASH) == false)) {
				int countUrls = 0;
				if (authorizationCodeEndpoint.startsWith(SLASH) == false) {
					if (authorizationCodeEndpoint.endsWith(SLASH) == false) {
						authorizationCodeEndpoint = authorizationCodeEndpoint + SLASH;
					}
					allowedUrls = allowedUrls + " " + authorizationCodeEndpoint;
					countUrls++;
				}
				if (logoutEndpoint.startsWith(SLASH) == false) {
					if (logoutEndpoint.endsWith(SLASH) == false) {
						logoutEndpoint = logoutEndpoint + SLASH;
					}
					allowedUrls = allowedUrls + " " + logoutEndpoint;
					countUrls++;
				}
				if (countUrls == 2) {
					// The needed URLs are collected, we are done.
					return CSP_DEFAULT + allowedUrls + SEMI_COLON;
				}
			}
		}
		
		String iamUrl = "";
		try {
			iamUrl = iamConfigHolder.getIamUrl(tenantId).toString();
		} catch (IamException e) {
			logger.warn("Failed to read IamUrl.", e);
		}
		if (iamUrl.isEmpty()) { // should never happen
			logger.debug("IamUrl not configured. Using default CSP values plus allowedUrls=" + allowedUrls);
			return CSP_DEFAULT + allowedUrls + SEMI_COLON;
		}
		if (iamUrl.endsWith(SLASH) == false) {
			iamUrl = iamUrl + SLASH;
		}
		return CSP_DEFAULT + allowedUrls + " " + iamUrl + SEMI_COLON;
	}
}
