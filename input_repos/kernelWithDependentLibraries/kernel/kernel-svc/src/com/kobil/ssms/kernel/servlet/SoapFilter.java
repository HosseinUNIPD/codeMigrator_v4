package com.kobil.ssms.kernel.servlet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import io.opencensus.contrib.http.servlet.OcHttpServletFilter;

/**Class is called for each SOAP-SVC-request.
 *
 */
@WebFilter(filterName = "SOAPProtectionFilter", urlPatterns = "/soap/svc/*", asyncSupported = false)
public class SoapFilter implements Filter {

	protected Set<String> allowedIPAddresses = new HashSet<>(10);

	private int allowedPort = -1; // default
	
	private final OcHttpServletFilter ocHttpServletFilter = new OcHttpServletFilter();

	public static final Logger logger = Logger.getLogger(SoapFilter.class);

	@Inject
	protected KernelConfigLogic kernelConfigLogic;

	protected LocalConfigProvider localConfigProvider;

	@Inject
	protected ModuleManager moduleManager;
	
	@Inject
	TraceManager traceManager;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	public static ThreadLocal<String> threadStorageportalId = new ThreadLocal<>();

	public static final String NO_AUTH_PORTAL_ID = "NO_AUTH_PORTAL_ID";

	
	@Override
	public final void init(FilterConfig filterConfig) throws ServletException {

		if (moduleManager == null) {
			throw new IllegalArgumentException("moduleManager must not be null");
		}

		SoapFilter.threadStorageportalId = new ThreadLocal<>();

		ocHttpServletFilter.init(filterConfig);
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		ServletUtils.setMonitoringStartTime(request);

		LoggerUtils.setSVC();

		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;

		if (logger.isTraceEnabled()) {
			logRequestData(httpServletRequest);
		}

		if (allowedPort == -1) {
			determineAllowedPort();
		}

		String remoteIPAddress = request.getRemoteAddr();
		int localPort = request.getLocalPort();
		if (!isRequestAllowed(remoteIPAddress, localPort, request)) {
			String serverAddr = (String) request.getAttribute(Constants.SERVER_ADDR);
			logger.warn("Access to '" + httpServletRequest.getRequestURI() + "' denied for IPAddress="
					+ remoteIPAddress + " on port=" + localPort +
					"; allowedPort=" + allowedPort +
					"; remote host=" + request.getRemoteHost() +
					"; SERVER_ADDR=" + (serverAddr == null ? "<not set>" : serverAddr));
			ServletUtils.sendSoapFault(httpServletResponse, "Invalid access for IPAddress : " + remoteIPAddress + " on Port : " + localPort);
			return;
		}

		String credentials = httpServletRequest.getHeader("Authorization");
		String ssmsPortalId = null;
		String ssmsPortalSharedSecret = null;

		if (credentials == null) {
			ssmsPortalId = request.getParameter("portalId");
			if (ssmsPortalId != null) {
				ssmsPortalSharedSecret = request.getParameter("portalSharedSecret");
				if (ssmsPortalSharedSecret == null) {
					logger.info("portalSharedSecret not delivered for ssmsPortalId=" + ssmsPortalId + ". Default portalId will be used." + getRequestInfo(httpServletRequest));
					ssmsPortalId = null; // invalidate the portal id
				}
			}
		}

		try {
			if (credentials == null && ssmsPortalId == null) {
				logger.warn("Unauthorized request to '" + httpServletRequest.getRequestURI() + "'. Authentication required." + getRequestInfo(httpServletRequest));
				// Authorization is not started or credentials are not received before, it must ask to the user by
				// showing pop up via browser or SOAP UI
				ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
				return;
			} else if (credentials != null
					&& (credentials.length() < 7 || !credentials.substring(0, 6).equalsIgnoreCase("Basic "))) {
				logger.warn("Unsupported AuthenticationType: " + credentials);
				ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
				return;
			} else { // Portal sent HTTP Basic Authentication (required for MultipPortal scenario!)

				// 14.11.2013 EG: If credentials are delivered by portal, they must be correct and will be used be SSMS,
				// even if authentication is not required!
				String tenantLoginId = null;

				if (credentials != null) {
					String basicAuthEncoded = credentials.substring(6);
					String basicAuthClearText = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
					if (basicAuthClearText.length() < 3) {
						logger.warn("Authentication credentials are too short: " + credentials);
						ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
						return;
					}
					int idxSeparator = basicAuthClearText.indexOf(':');
					if (idxSeparator == -1) {
						logger.warn("PortalId separator not found:" + credentials);
						ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
						return;
					}

					String portalIdAndTenantLoginId = basicAuthClearText.substring(0, idxSeparator);

					int tenantSeparator = portalIdAndTenantLoginId.indexOf('@');

					ssmsPortalId = portalIdAndTenantLoginId;

					if (tenantSeparator != -1) {
						tenantLoginId = portalIdAndTenantLoginId.substring(tenantSeparator + 1);
					    ssmsPortalId = portalIdAndTenantLoginId.substring(0, tenantSeparator);
					}

					ssmsPortalSharedSecret = basicAuthClearText.substring(idxSeparator + 1);
				}

				tenantCtx.initTenantByTenantLoginId(tenantLoginId);

				PortalService portalService = kernelConfigLogic.getPortalServicesConfig().getPortals().get(ssmsPortalId);
				if (portalService == null ) {
					logger.warn("PortalId unknown: " + ssmsPortalId);
					ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
					return;
				}
				if (!portalService.getSharedSecret().equals(ssmsPortalSharedSecret)) {
					logger.warn("Invalid password from portal with portalId=" + ssmsPortalId);
					ServletUtils.sendAuthorizationRequest(httpServletResponse, "Authorization failed");
					return;
				}

				if (logger.isDebugEnabled()) {
					logger.debug("Authentication accepted for request from portalId=" + ssmsPortalId + "." + getRequestInfo(httpServletRequest));
				}

				SoapFilter.threadStorageportalId.set(ssmsPortalId);
			}
		} catch (Exception e) {
			logger.warn("PORTAL Access to '" + httpServletRequest.getRequestURI() + "' denied. Cause: " + e.getMessage() + getRequestInfo(httpServletRequest));
			ServletUtils.sendSoapFault(httpServletResponse, "Authorization failed");
			return;
		}

		if (traceManager.isTracingEnable()) {
			try {
				ocHttpServletFilter.doFilter(request, response, chain);
			} catch (StringIndexOutOfBoundsException e) {
				// Currently; we just recognize invalid traceParent pattern with StringIndexOutOfBoundsException so
				// added if condition to separate this error from all other StringIndexOutOfBoundsExceptions.
				if (e.getMessage().equals("String index out of range: 52")) {
					logger.info("Invalid traceparent format :" + e.getMessage());
					ServletUtils.sendSoapFault(httpServletResponse, "Invalid traceparent format");
				}
			}
		} else {
			chain.doFilter(request, response);
		}
	}

	private String getRequestInfo(HttpServletRequest request) {
		String remoteIPAddress = request.getRemoteAddr();
		return " [Request from " + remoteIPAddress + " to url " + request.getRequestURL() + "]";
	}

	private boolean isRequestAllowed(String remoteIPAddress, int localPort, ServletRequest request) {

		if (localPort != allowedPort && !ServletUtils.isAjpRequest(request)) {
			return false;
		}

		return (allowedIPAddresses.size() == 0 || allowedIPAddresses.contains(remoteIPAddress));
	}

	@Override
	public void destroy() {
		// nothing to do here
	}

	public static String getPortalId() {
		if (threadStorageportalId == null) {
			return NO_AUTH_PORTAL_ID;
		}
		return threadStorageportalId.get();
	}

	private void logRequestData(HttpServletRequest request) {
		logger.trace("remoteIPAddress=" + request.getRemoteAddr());
		logger.trace("localPort=" + request.getLocalPort());
		logger.trace("method=" + request.getMethod());
		logger.trace("uri=" + request.getRequestURI());
		logger.trace("query=" + request.getQueryString());

		logger.trace("Http headers");
		Enumeration<String> en = (request).getHeaderNames();
		while (en.hasMoreElements()) {
			String headerName = en.nextElement();
			logger.trace(headerName + "=" + (request).getHeader(headerName));
		}
	}

	private void determineAllowedPort() {
		kernelConfigLogic = CDIUtils.getReference(KernelConfigLogic.class);
		localConfigProvider = CDIUtils.getReference(LocalConfigProvider.class);
		try {
			tenantCtx.initTenantLight(masterTenant.getKsTenantId());
			ConnectionConfig connectionConfig = kernelConfigLogic
					.getConnectionConfig(localConfigProvider.getLocalNodeID());
			if (connectionConfig == null) {
				logger.warn("ConnectionConfig could not be found in the database");
				throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
						"ConnectionConfig could not be found in the database");
			}

			allowedPort = connectionConfig.getSvcWebAppPort();
		} catch (LogicLayerException | KernelTenantException e) {
			allowedPort = ConnectionConfig.DEFAULT_SERVICES_PORT;
			logger.warn("Couldn't read the Connection configuration, Services Port set to default: " + allowedPort,	e);
		}
	}
}
