package com.kobil.ssms.kernel.logic.rest;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import io.opencensus.contrib.http.servlet.OcHttpServletFilter;
import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;

/**
 * @author galea.FUERTH
 * 
 */
@WebFilter(filterName = "RestLoginFilter", urlPatterns = "/rest/*")
public class RestLoginFilter extends AbstractRestFilter {

	private static final Logger logger = Logger.getLogger(RestLoginFilter.class);

	private static final int IDX_MODULE_ID = 0;
	private static final int IDX_METHOD_NAME = 1;
	private static final int IDX_PATH = 2;

	/**When a logout is received, the session's timeout  will be set to this value (in seconds).
	 */
	private static final int TIMEOUT_AFTER_LOGOUT = 10;
	
	@Inject
	EntityManagerProducer emp;

	@Inject
	KernelConfigLogic configLogic;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	ModuleManager moduleManager;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	private int externalSecurePort = 0;
	
	private int ssmsServicesPort = 0;

	private boolean checkSecurePort = true;

	private OcHttpServletFilter ocHttpServletFilter = new OcHttpServletFilter();

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		if (PermissionEscape.isEscape(KnownEscape.ALLOW_REST_LOGIN_NOSSL)) {
			checkSecurePort = false;
			logger.warn("RestLoginFilter is not restricted to a certain (SSL-)port.");
			return;
		}

		WeldRequestContext requestContext = WeldContextUtils.activateRequestContext();

		EntityManager emlocal = null;

		try {
			tenantCtx.initTenantLight(masterTenant.getKsTenantId());

			emlocal = emp.getUnmanagedEntitymanager();
			ConnectionConfig config = configLogic.retrieveConnectionConfig(emlocal, localConfigProvider.getLocalNodeID());
			externalSecurePort = config.getExternalServicesSecurePort();
			ssmsServicesPort = config.getSvcWebAppPort();
		} catch (LogicLayerException | PersistenceException e) {
			externalSecurePort = 443;
			ssmsServicesPort = 8445;
			logger.warn("can't retrieve port configuration", e);
			return;
		} catch (KernelTenantException e) {
			logger.error(String.format("can't initialize Master-tenant[%s]", masterTenant.getKsTenantId()), e);
			return;
		} finally {
			EntityManagerHelper.close(emlocal);
			WeldContextUtils.deactivateRequestContext(requestContext);
		}
		ocHttpServletFilter.init(filterConfig);
	}

	@Override
	protected void process(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

		LoggerUtils.setSVC();
		
		if ((request instanceof HttpServletRequest) && (response instanceof HttpServletResponse)) {
			HttpServletRequest httpServletRequest = (HttpServletRequest) request;
			HttpServletResponse httpServletResponse = (HttpServletResponse) response;

			String sessionId = httpServletRequest.getSession().getId();
			LoggerUtils.putSessionContext(sessionId);

			if (validateSecurePort(httpServletRequest, httpServletResponse) == false) {
				return;
			}

			WeldRequestContext requestContext = null;
			WeldSessionContext weldSessionContext = null;
			try {
				requestContext = WeldContextUtils.activateRequestContext();
				weldSessionContext = WeldContextUtils.activateSessionContext();
				try {
					String[] strings = resolve_Path_ModuleId_MethodName(httpServletRequest, httpServletResponse);
					if (strings == null) {
						return;
					}
					String moduleId = strings[IDX_MODULE_ID];
					String methodName = strings[IDX_METHOD_NAME];
					String path = strings[IDX_PATH];
					
					// check if required module exists and is started.
					ModuleControl moduleControl = retrieveModuleControl(moduleId, httpServletRequest, httpServletResponse);
					if (moduleControl == null) {
						return;
					}

					// When the method's name starts with a certain prefix, the method can be performed without OTP
					// authentication, but it can perform basic authentication.
					if (methodName.startsWith(Constants.RESTLOGIN_PREFIX_UNAUTHORIZED_METHOD)) {
						validateBasicAuthentication(moduleControl, methodName, httpServletRequest);
						if (traceManager.isTracingEnable()) {
							ocHttpServletFilter.doFilter(request, response, chain);
						} else {
							chain.doFilter(request, response);
						}
						return;
					}

					String tenantLoginId = request.getParameter(Constants.TENANT_ID);
					tenantCtx.initTenantByTenantLoginId(tenantLoginId);

					if (logger.isDebugEnabled()) {
						logSslSessionId(httpServletRequest);
					}

					// Ticket #42827: use session ID instead of SSL session ID to authenticate
					// boolean authenticated = restSession.verifySslId(requestSslId);
					RestSession restSession = CDIUtils.getReference(RestSession.class);
					boolean authenticated = restSession.verifySslId(sessionId);
					if (authenticated) {
						processMethod(methodName, httpServletRequest, httpServletResponse, moduleControl, restSession, chain);
						return;
					}

					// The session is NOT authenticated. All methods except RESTLOGIN_METHOD_LOGIN must be rejected.
					if (ensureMethodLogin(methodName, httpServletResponse, path) == false) {
						return;
					}

					List<String> authModules = retrieveAuthenticationModules(moduleControl, httpServletRequest, httpServletResponse, moduleId);
					if (authModules == null) {
						return;
					}

					ModuleControl moduleControlAuth = null;
					Map<String, Object> loginResultMap = null;
					for (String authModuleId : authModules) {
						moduleControlAuth = moduleManager.getModuleControl(authModuleId);
						if (moduleControlAuth == null) {
							if (logger.isDebugEnabled()) {
								logger.debug("Authenticating module not found: " + authModuleId);
							}
							continue;
						}

						// Do the login (means: check the OTP).
						loginResultMap = moduleControlAuth.restLogin(httpServletRequest.getParameterMap());
						if (loginResultMap != null) {
							int restLoggedInResponse = moduleControl.restLoggedIn(authModuleId, loginResultMap);
							if (restLoggedInResponse == 0) {
								if (logger.isDebugEnabled()) {
									logger.debug("Authentication succeeded against module " + authModuleId);
								}
							} else {
								logger.warn(String.format("REST login failed for module '%s' with error '%d'", moduleId, restLoggedInResponse));
								// #43108  httpServletResponse.sendError(restLoggedInResponse);
								httpServletResponse.setStatus(restLoggedInResponse);
								return;
							}
							break;
						}
					}

					if (loginResultMap == null) {
						logger.info("Module " + moduleId + ": Authentication failed with authenticating modules "
								+ authModules);
						// #43108  httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
						httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
						return;
					}

					/*
					 * We are now logged in
					 */
					loginResultMap.put(Constants.RESTLOGIN_SESSION_ID, sessionId);
					restSession.setLoginResultMap(loginResultMap);
					// Ticket #42827: use session ID instead of SSL session ID to authenticate
					// restSession.setSslId(requestSslId);
					restSession.setSslId(sessionId);
					restSession.setModuleControlAuth(moduleControlAuth);
					
					// When method login returns a class, we have to set the content-type (before getWriter is called!!).
					httpServletResponse.setContentType("application/json");

					int sessionTimeout = resolveSessionTimeout(request);
					PrintWriter printWriter = httpServletResponse.getWriter();
					printWriter.printf("{ \"sessionTimeout\" : %d }", sessionTimeout);
					httpServletRequest.getSession().setMaxInactiveInterval(sessionTimeout);
					httpServletResponse.setStatus(HttpServletResponse.SC_OK);

					// TODO is this missing ??
					// ocHttpServletFilter.doFilter(request, response, chain);
					return;

				} catch (Exception exp) {
					logger.warn("Error occurred: " + exp.getMessage(), exp);
					httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
					return;
				}
			} finally {
				WeldContextUtils.deactivateRequestContext(requestContext);
				WeldContextUtils.deactivateSessionContext(weldSessionContext);
			}
		}
		if (traceManager.isTracingEnable()) {
			ocHttpServletFilter.doFilter(request, response, chain);
		} else {
				chain.doFilter(request, response);
		}
		LoggerUtils.removeSessionContext();
	}

	/**
	 * If sessionTimeout is set by client, then use this now.
	 * Otherwise take the default sessionTimeout from {@link KernelSettings#getRestSessionDefaultTimeout()}.
	 * @param request
	 * @return The session timeout.
	 */
	private static int resolveSessionTimeout(ServletRequest request) {
		KernelSettings kernelSettings = CDIUtils.getReference(KernelSettings.class);
		int sessionTimeout = kernelSettings.getRestSessionDefaultTimeout();

		String sessionTimeoutStr = request.getParameter(Constants.RESTLOGIN_SESSION_TIMEOUT);
		if (sessionTimeoutStr != null && sessionTimeoutStr.isEmpty() == false) {
			try {
				sessionTimeout = Integer.parseInt(sessionTimeoutStr);
			} catch (Exception exp) {
				logger.warn(exp);
			}
		}
		return sessionTimeout;
	}

	private static List<String> retrieveAuthenticationModules(ModuleControl moduleControl,
			HttpServletRequest request, HttpServletResponse response, String moduleId) throws Exception {
		List<String> authModules = moduleControl.getRestAuthenticationModules();
		if (authModules == null) {
			logger.info("ModuleControl for module " + moduleId + " has no authentication modules: port=" + request.getLocalPort()
					+ "; remote host=" + request.getRemoteHost());
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return null;
		}
		if (logger.isDebugEnabled()) {
			logger.debug("authenticating modules: " + authModules);
		}
		return authModules;
	}

	private static boolean ensureMethodLogin(String methodName, HttpServletResponse httpServletResponse, String path) throws Exception {
		if (Constants.RESTLOGIN_METHOD_LOGIN.equalsIgnoreCase(methodName) == false) {
			logger.info("REST-API: Only login is allowed, but another method is called: " + path);
			httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return false;
		}
		return true;
	}

	private void processMethod(String methodName, HttpServletRequest request, HttpServletResponse response,
			ModuleControl moduleControl, RestSession restSession, FilterChain chain) throws Exception {
		// Method hello is something like a heart beat by client.
		if (Constants.RESTLOGIN_METHOD_HELLO.equalsIgnoreCase(methodName)) {
			logger.info("REST-API: method 'hello' is called.");
			response.setStatus(HttpServletResponse.SC_OK);
			return;
		}

		if (Constants.RESTLOGIN_METHOD_LOGOUT.equalsIgnoreCase(methodName)) {
			if (logger.isDebugEnabled()) {
				logger.debug("restLogout called"); // TODO for user=
			}
			moduleControl.restLogout(restSession.getLoginResultMap());

			restSession.setSslId(null);
			request.getSession().setMaxInactiveInterval(TIMEOUT_AFTER_LOGOUT);
			response.setStatus(HttpServletResponse.SC_OK);
			return;
		}

		if (logger.isDebugEnabled()) {
			logger.debug("Method " + methodName + " passed because already authenticated");
		}

		if (traceManager.isTracingEnable()) {
			ocHttpServletFilter.doFilter(request, response, chain);
		} else {
			chain.doFilter(request, response);
		}
		return;
	}

	private static void logSslSessionId(HttpServletRequest request) {
		String requestSslId = (String) request.getAttribute("javax.servlet.request.ssl_session_id");
		logger.debug("SslId(1)=" + requestSslId);
		if (requestSslId == null) { // for backward compatibility
			requestSslId = (String) request.getAttribute("javax.servlet.request.ssl_session");
			logger.debug("SslId(2)=" + requestSslId);
		}
	}

	private ModuleControl retrieveModuleControl(String moduleId, HttpServletRequest request, HttpServletResponse response) throws IOException {
		ModuleControl moduleControl = moduleManager.getModuleControl(moduleId);
		if (moduleControl == null || moduleControl.isStarted() == false) {
			logger.warn(String.format("Module '%s' is not started, rejecting REST call on host '%s' with port '%d'",
					moduleId, request.getRemoteHost(), request.getLocalPort()));
			response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
			return null;
		}
		return moduleControl;
	}

	private String[] resolve_Path_ModuleId_MethodName(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String path = request.getPathInfo();
		if (path == null || path.trim().isEmpty()) {
			//Attention: path is sometimes null, when http-request is done with browser.
			// Try to read the path in another way.
			path = request.getServletPath();
			if (path == null || path.trim().isEmpty()) {
				logger.warn("path is not set for" + getRequestInfo(request));
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				return null;
			}
		}
		return resolveModuleIdAndMethodName(path, response);
	}

	private static String[] resolveModuleIdAndMethodName(String path, HttpServletResponse httpServletResponse) throws IOException {
		int idxModuleStart = path.indexOf('/', 0);
		if (idxModuleStart == -1) {
			logger.info("invalid REST URL: " + path);
			httpServletResponse.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
			return null;
		}

		int idxModuleEnd = path.indexOf('/', idxModuleStart + 1);
		if (idxModuleEnd == -1) {
			logger.info("invalid REST URL: " + path);
			httpServletResponse.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
			return null;
		}

		String moduleId = path.substring(idxModuleStart + 1, idxModuleEnd);
		String methodName = path.substring(idxModuleEnd + 1);
		if (logger.isDebugEnabled()) {
			logger.debug(String.format("Resolved module name '%s' and method name '%s' for path '%s'.", moduleId, methodName, path));
		}

		String[] response = new String[3];
		response[IDX_MODULE_ID] = moduleId;
		response[IDX_METHOD_NAME] = methodName;
		response[IDX_PATH] = path;
		return response;
	}

	private boolean validateSecurePort(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if (checkSecurePort) {
			int localPort = request.getLocalPort();
			if (localPort != externalSecurePort && localPort != ssmsServicesPort && ServletUtils.isAjpRequest(request) == false) {
				String serverAddr = (String) request.getAttribute(Constants.SERVER_ADDR);
				logger.warn("Rest not supported on this port: localPort=" + localPort
						+ " is not externalSecurePort (" + externalSecurePort + ") and not ssmsServicesPort ("+ ssmsServicesPort + ") and it is no AJP-request." +
				" remote host=" + request.getRemoteHost() +
				"; SERVER_ADDR=" + (serverAddr == null ? "<not set>" : serverAddr) +
				"; url=" + request.getRequestURL());
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				return false;
			}
		}
		return true;
	}

	private void validateBasicAuthentication(ModuleControl moduleControl, String methodName, HttpServletRequest httpServletRequest) throws Exception {
		List<String> basicAuthMethods = moduleControl.getRestBasicAuthenticationMethods();
		if (logger.isDebugEnabled()) {
			logger.debug("basicAuthMethods=" + basicAuthMethods);
		}

		// this method call must be with Basic Authentication
		if (basicAuthMethods.contains(methodName)) {

			String headerAuthorization = httpServletRequest.getHeader("Authorization");

			if (headerAuthorization == null) {
				throw new Exception("Required http header 'Authorization' is not delivered.");
			}
			if (headerAuthorization.length() < 7) {
				throw new Exception("Data of http header 'Authorization' are too short.");
			}
			String authType = headerAuthorization.substring(0, 6);
			if (authType.equalsIgnoreCase("Basic ") == false) {
				throw new Exception("Data of http header 'Authorization' are not valid: " + authType);
			}

			String basicAuthEncoded = headerAuthorization.substring(6);
			String basicAuthReceived = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
			if (basicAuthReceived.length() < 3) {
				throw new Exception("Authentication credentials are too short.");
			}
			int idxSeparator = basicAuthReceived.indexOf(':');
			if (idxSeparator == -1) {
				throw new Exception("Authentication separator not found.");
			}

			int tenantIdSeparator = basicAuthReceived.indexOf('@');
			String basicAuthReceivedWithoutTenantId = basicAuthReceived;

			if (tenantIdSeparator == -1) {
				//  go with default tenant, for API backward capability
				tenantCtx.initTenantByKsTenantId(null);
			}else {
				String tenantId = basicAuthReceived.substring(tenantIdSeparator + 1, idxSeparator);
				tenantCtx.initTenantByTenantLoginId(tenantId);
				basicAuthReceivedWithoutTenantId = basicAuthReceived.substring(0, tenantIdSeparator)
						+ ":" + basicAuthReceived.substring(idxSeparator + 1);
			}
			
			String expectedUsername = kernelSettings.getUsernameForRESTServices();
			String expectedPassword = kernelSettings.getPasswordForRESTServices();
			if (expectedUsername == null || expectedPassword == null) {
				throw new Exception("Username and/or password for REST interface are not configured in SSMS--Administration--AdvancedSettings.");
			}

			String basicAuthCredentials = expectedUsername + ":" + expectedPassword;
			if (basicAuthReceivedWithoutTenantId.equals(basicAuthCredentials) == false) {
				logger.info("Username and/or password do not match. username=" + basicAuthReceived.substring(0, idxSeparator));
				throw new Exception("Invalid username/password.");
			}

			if (logger.isDebugEnabled()) {
				logger.debug("Method " + methodName + " passed with authentication");
			}
		} else {
			if (logger.isDebugEnabled()) {
				logger.debug("Method " + methodName + " passed without authentication");
			}
		}
	}

	@Override
	public void destroy() {
		// nothing to do
	}

	private static String getRequestInfo(ServletRequest request) {
		String remoteIPAddress = request.getRemoteAddr();
		int localPort = request.getLocalPort();
		return " [Request from " + remoteIPAddress + " to port " + localPort + "]";
	}

}
