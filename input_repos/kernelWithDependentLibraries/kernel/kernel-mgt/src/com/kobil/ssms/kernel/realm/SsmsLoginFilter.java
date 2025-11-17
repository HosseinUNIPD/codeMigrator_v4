package com.kobil.ssms.kernel.realm;

import java.io.IOException;
import java.net.URI;
import java.security.cert.X509Certificate;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.LoginException;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.permission.VerifyLoginResult;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException.ErrorCode;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.tracing.SsmsTracingHttpExtractor;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.ConnectionUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.util.LoginOperator;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.utils.logs.HttpLogger;

import io.opencensus.contrib.http.servlet.OcHttpServletFilter;

/**Class is called for each SOAP-MGT-request or certain GUI-requests.
 * <br>GUI-request:
 * <br>1) faces/login/login.jsp -> SsmsLoginFilter.excludeFromFilter() returns true
 * <br>2) User inserts credentials in login.jsp and OperatorLoginBean.action_login is called. When successful, method returns "login". Browser is forwarded to /index.jsp (see faces-config.xml). index.jsp forwards to /faces/helpdesk/index.jsp
 * <br>3) /faces/helpdesk/index.jsp -> SsmsLoginFilter.excludeFromFilter() returns false; the running session is validated in userSession.isLoggedIn()
 * @author Joachim Frank
 * 
 */
@WebFilter(filterName = "LoginFilter", urlPatterns = "/*")
public class SsmsLoginFilter implements Filter {

	private static final Logger logger = Logger.getLogger(SsmsLoginFilter.class);

	private static final String URL_FACES = "/faces";
	private static final String URL_TRINIDAD = "/adf";
	private static final String URL_STYLE = "/style";
	private static final String URL_PICTURES = "/pictures";
	private static final String URL_NOAUTH = "/noauth";
	private static final String URL_LOGIN = "/login";
	private static final String URL_SOAP = "/soap";
	private static final String PAGE_AUTH_ERROR = "/authError";
	private static final String PAGE_LOGIN = "/login.jsp";

	private static final String FACES_REQUEST = "Faces-Request";
	private static final String FACES_AJAX_REQUEST = "partial/ajax";
	private static final String LOGIN_URL = URL_FACES + URL_LOGIN + PAGE_LOGIN;
	private static final String TIMEOUT_PAGE = "faces/index.jsp";

	private static final String MSG_AUTHORIZATION_FAILED = "Authorization failed";
	private static final String MSG_TENANT_NOT_AVAILABLE = "Tenant not available.";

	private final OcHttpServletFilter ocHttpServletFilter = new OcHttpServletFilter();

	@Inject
	private LocaleBean localeBean;

	@Inject
	EntityManagerProducer emp;

	@Inject
	KernelConfigLogic kernelConfigLogic;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	TraceManager traceManager;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	X509CertificateLogic x509CertificateLogic;

	@Inject
	UserSession userSession;

	@Inject
	TemporaryBlockedOperators temporaryBlockedOperators;

	@Inject
	DefaultTenant defaultTenant;

	@Inject
	IamConfigHolder iamConfigHolder;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	private int managementPort;
	private String webName = null;

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		WeldRequestContext requestContext = WeldContextUtils.activateRequestContext();
		ConnectionConfig connectionConfig = null;
		EntityManager emlocal = null;

		try {
			tenantCtx.initTenantLight(masterTenant.getKsTenantId());
			iamConfigHolder.addTenant(tenantCtx.getTenantId());
			emlocal = emp.getUnmanagedEntitymanager();
			connectionConfig = kernelConfigLogic.retrieveConnectionConfig(emlocal,
					localConfigProvider.getLocalNodeID());
		} catch (LogicLayerException | PersistenceException e) {
			managementPort = 8443;
			logger.error("can't retrieve the Management port. Set to " + managementPort, e);
			return;
		} catch (KernelTenantException e) {
			logger.error(String.format("can't initilize Master-tenant[%s]", masterTenant.getKsTenantId()), e);
			return;
		} finally {
			EntityManagerHelper.close(emlocal);
			WeldContextUtils.deactivateRequestContext(requestContext);
		}

		managementPort = connectionConfig.getMgtWebAppPort();
		webName = connectionConfig.getMgtWebAppName();

		filterConfig.getServletContext().setAttribute(OcHttpServletFilter.OC_EXTRACTOR, new SsmsTracingHttpExtractor());
		ocHttpServletFilter.init(filterConfig);
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		
		ServletUtils.setMonitoringStartTime(request);

		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;

		boolean isSoapRequest = isSoapRequest(httpServletRequest);
		boolean isAbsSyncRequest = ServletUtils.isAbsSyncRequest(httpServletRequest);

		try {
			if (logger.isTraceEnabled()) {
				HttpLogger.logRequest(logger, httpServletRequest, "loginFilter");
			}

			LoggerUtils.setMGT();

			if (localeBean.getStartupLocale() == null) {
				localeBean.setLocale(httpServletRequest.getLocale());
			}

			if (excludeFromFilter(httpServletRequest)) {
				logger.debug("excludeFromFilter returned true");
				chain.doFilter(request, response);
				return;
			}

			String iamRedirect = null;
			// check Session Expiration
			if (isSessionControlRequiredForThisResource(httpServletRequest)) {
				if (isSessionInvalid(httpServletRequest)) {
					if (logger.isDebugEnabled()) {
						logger.debug("Session is invalid");
					}

					// If the user is trying to login, we should NOT redirect him to the "session
					// expired" page,
					// but use the newly created session to try and authenticate him. This fixes an
					// issue, where
					// the user receives a session timeout on the first login attempt when he has
					// elapsed the session
					// timeout for non-authenticated sessions while staying on the
					// noauth/expired.html
					// or login/login.jsp
					if (areLoginDataAvailable(httpServletRequest, isSoapRequest) == false) {
						// For Ajax Request
						if (isAjaxRequest(httpServletRequest)) {
							logger.info("Ajax-session is expired. Redirect to /" + webName + "/noauth/expired.html");
							response.setContentType("text/xml");
							response.getWriter().append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>").printf(
									"<partial-response><redirect url=\"/%s/%s\"></redirect></partial-response>",
									webName, "noauth/expired.html");
						} else {
							if (isSendCorrectSoapResponse(isSoapRequest)) {
								logger.info("SOAP-session is expired.");
								ServletUtils.sendSoapFault(httpServletResponse, "SOAP-session is expired");
							} else {
								logger.info("Session is expired. Redirect to /" + webName + "/noauth/expired.html");
								httpServletResponse.sendRedirect("/" + webName + "/noauth/expired.html");
							}
						}
						return;
					}
				}

			}

			int localPort = request.getLocalPort();
			if (localPort != managementPort && !ServletUtils.isAjpRequest(request)) {
				String serverAddr = (String) request.getAttribute(Constants.SERVER_ADDR);
				logger.info((isSoapRequest ? "SOAP-" : "") + "Request is rejected: localPort=" + localPort
						+ " is not managementPort (" + managementPort + ") and it is no AJP-request." + "; remote host="
						+ request.getRemoteHost() + "; SERVER_ADDR=" + (serverAddr == null ? "<not set>" : serverAddr)
						+ "; url=" + httpServletRequest.getRequestURL());
				if (isSendCorrectSoapResponse(isSoapRequest)) {
					ServletUtils.sendSoapFault(httpServletResponse, "Wrong port: " + localPort);
				} else if (isAbsSyncRequest) {
					ServletUtils.sendRestFailureResponse(httpServletResponse, RestServicesErrorCode.GENERAL_ERROR,
							"Wrong port: " + localPort);
				} else {
					httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				}
				return;
			}

			try {
				logger.debug("mySessionId=" + userSession.getMySessionId());
				if (userSession.isLoggedIn()) { // means if user session is already validated

					LoggerUtils.setMdcTenantInfo(tenantCtx.getKsTenantId().toString(), tenantCtx.getTenantId());

					if (kernelSettings.isEnableSSL_SessionVerification()) {
						String requestSslId = (String) request.getAttribute("javax.servlet.request.ssl_session_id");
						if (requestSslId == null) { // for backward compatibility
							requestSslId = (String) request.getAttribute("javax.servlet.request.ssl_session");
						}

						// SSL Session ID verification is turned on -> check for matching SslId
						if (userSession.verifySslId(requestSslId)) {
							logger.info("verifySslId succeeded for " + userSession.getCommonName());
							doFilterSuccess(request, response, chain);
							return;
						}
					} else {
						// SSL Session ID verification is turned off -> check whether user is logged-in
						// in current HTTP session
						logger.info("UserSession is in state 'loggedIn' for " + userSession.getCommonName());
						doFilterSuccess(request, response, chain);
						return;
					}
				} else {
					LoginOperator operator = null;
					X509Certificate userCertificate = ConnectionUtils.extractUserCert(httpServletRequest);
					if (userCertificate == null) {
						operator = resolveLoginOperator(httpServletRequest);
						if (operator != null) {
							if (operator.tenantName == null || operator.tenantName.isEmpty()) { // no tenantName was given
								KernelTenant defTenant = defaultTenant.get();
								if (defTenant != null) {
									String defaultTenantName = defTenant.getTenantId();
									logger.info("operator.tenantName set to defaultTenantName=" + defaultTenantName);
									operator.tenantName = defaultTenantName;
								}
							}

							String name = operator.getAsString();
							long remainingBlockTime = temporaryBlockedOperators.getRemainingBlockTime(name);
							if (remainingBlockTime > 0) { // an operator, who is currently blocked because he provided wrong credentials, tries to login				
								logger.info((isSoapRequest ? "SOAP: " : "") + String.format("Operator %s tries to login, but is not accepted, because the blocking period remains for %d seconds.", name, remainingBlockTime));
								if (isSendCorrectSoapResponse(isSoapRequest)) {
									ServletUtils.sendAuthorizationRequest(httpServletResponse, MSG_AUTHORIZATION_FAILED + ": Operator is blocked for next " + remainingBlockTime + " seconds");
								} else if (isAbsSyncRequest) {
									buildAndSendAbsSyncFailureResponse(httpServletResponse, null);
								} else {
									httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
								}
								return;
							}
						}
					}
					
					/*
					 * Tenant has been initialized first, so that if authentication fail, it can
					 * still audit fail case in tenant audit.
					 */

					if (initTenant(userCertificate, operator, httpServletRequest, !isAbsSyncRequest)) {
						if (isAbsSyncRequest && rejectAbsSyncCall(httpServletRequest, httpServletResponse)) {
							return;
						}

						// We check here, if it is a SOAP MGT call and Login shall not be audited. In this case,
						// we will also not update last login date of operator.
						if (isSoapRequest && isSoapLoginFilteredInAudit()) {
							userSession.setUpdateLoginDate(false);
						}

						VerifyLoginResult loginResult = userSession.verifyManagementLogin(httpServletRequest,
								isSoapRequest, isAbsSyncRequest);
						if (loginResult.isVerified()) {
							URI targetUri = loginResult.getTargetUri();
							if (targetUri != null) {
								// It was an successful IAM-login. Forwarding the browser to the originally requested page does not work, because the browser does deliver the newly set cookie.
								// As a workaround we redispatch to the page.
								// Backdraw: The URL displayed in the browser starts with "https://frank-tp:8443/ssms-gui/oidcRedirect" !
								String redispUri = "/" + targetUri.toString();
								logger.info("IAM login succeeded. Redispatch to url=" + redispUri);
								RequestDispatcher rd = request.getRequestDispatcher(redispUri);
								rd.forward(request, response);
								return;
							}

							logger.info("access allowed to url=" + httpServletRequest.getRequestURL() + "; queryString=" + httpServletRequest.getQueryString());
							doFilterSuccess(request, response, chain);
							return;
						} else if (loginResult.isIamLogin()) {
							if (loginResult.getRedirectUrl() != null) {
								iamRedirect = loginResult.getRedirectUrl();
							} else {
								// if no redirect URL was set by IAM login, and the login result is false, the
								// user is not allowed to login
								// (i.e. the login dialog must not be displayed)
								httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
								return;
							}
						}
					}
				}

			} catch (Exception exp) {
				if (exp instanceof KernelTenantException) {
					// When we come here the field UserSession.ipAddress is not yet set, so we must set it now.
					userSession.setIpAddressFromRequest(httpServletRequest);
					auditOnMasterTenant(userSession, exp, isSoapRequest);
				}
				logger.warn((isSoapRequest ? "SOAP-" : "") + "Authentication process failed for "
						+ userSession.getCommonName(), exp);
				if (isSendCorrectSoapResponse(isSoapRequest)) {
					ServletUtils.sendAuthorizationRequest(httpServletResponse, MSG_AUTHORIZATION_FAILED);
				} else if (isAbsSyncRequest) {
					buildAndSendAbsSyncFailureResponse(httpServletResponse, exp);
				} else {
					httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				}
				return;
			}

			// --------------
			// Authentication failed
			if (iamRedirect != null) {
				httpServletResponse.sendRedirect(iamRedirect);
				// dispose session after 5 seconds
				((HttpServletRequest) request).getSession().setMaxInactiveInterval(5);
				return;
			}

			if (isSendCorrectSoapResponse(isSoapRequest)) {
				logger.warn("Authorization failed for SOAP-request with url=" + httpServletRequest.getRequestURL());
				ServletUtils.sendAuthorizationRequest(httpServletResponse, MSG_AUTHORIZATION_FAILED);
				return;
			} else if (isAbsSyncRequest) {
				sendAbsSyncFailureResponse(httpServletResponse, RestServicesErrorCode.GENERAL_ERROR,
						MSG_AUTHORIZATION_FAILED);
				return;
			} else {
				// redirect to html page
				StringBuilder sb = new StringBuilder();
				sb.append(httpServletRequest.getContextPath());
				if (kernelSettings.isEnableOperatorCredentialAuthentication()) {
					sb.append(LOGIN_URL);
				} else {
					sb.append(URL_NOAUTH);
					sb.append(PAGE_AUTH_ERROR);
					if (Locale.GERMAN.equals(httpServletRequest.getLocale())) {
						sb.append("_de");
					}
					sb.append(".html");
				}

				logger.info("Redirect to " + sb.toString());

				// For Ajax Request
				if (isAjaxRequest(httpServletRequest)) {
					response.setContentType("text/xml");
					response.getWriter().append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>").printf(
							"<partial-response><redirect url=\"%s\"></redirect></partial-response>", sb.toString());
				} else {
					httpServletResponse.sendRedirect(sb.toString());
					// dispose session after 5 seconds
					((HttpServletRequest) request).getSession().setMaxInactiveInterval(5);
				}
				return;
			}
		} catch (KernelTenantException e) {
			if (isSoapRequest) {
				ServletUtils.sendSoapFault(httpServletResponse, "Internal Server Error");
			} else {
				httpServletResponse.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			}
		}
	}

	private LoginOperator resolveLoginOperator(HttpServletRequest httpServletRequest) {
		LoginOperator operator = null;
		try {
			operator = ConnectionUtils.getHttpBasicAuthentication(httpServletRequest);
			if (operator != null) {
				logger.debug("Resolved operator=" + operator.operatorName + ", tenant=" + operator.tenantName);
			}
		} catch (LoginException e) {
			logger.warn("Basic Authorization Error: " + e.getMessage());
		}
		return operator;
	}

	private void doFilterSuccess(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;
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

	private void auditOnMasterTenant(UserSession userSession, Exception exp, boolean isSoapRequest) {
		userSession.auditOnMasterTenant(
				isSoapRequest ? KernelAuditingAction.SSMSLOGIN_SOAP_FAILED : KernelAuditingAction.SSMSLOGIN_FAILED,
				"<not set>", "Tenant initialization failed: " + exp.getMessage(), "<not set>", true);
	}

	/**
	 * This extract user certificate or basic-authentication credentials from given
	 * {@link HttpServletRequest} object and initialize the tenant into current
	 * context, if tenant not found then it initialize with default tenant.
	 * @param userCertificate The operator's certificate (extracted from ServletRequest)
	 * @param operator The operator's credentials (extracted from ServletRequest; http-header "Authorization")
	 * @param httpServletRequest
	 * @param forceDefault       if tenant information does not found on
	 *                           httpServletRequest, try to initialize
	 *                           default-tenant
	 * @return true, if initialize tenant into context, otherwise false.
	 *
	 * @throws KernelTenantException
	 */
	private boolean initTenant(X509Certificate userCertificate, LoginOperator operator, HttpServletRequest httpServletRequest, boolean forceDefault)
			throws KernelTenantException {

		boolean tenantInitialized = false;
		if (userCertificate != null) {
			UUID ksTenantId = retrieveTenant(userCertificate);
			if (ksTenantId != null) {
				tenantCtx.initTenantLight(ksTenantId);
				iamConfigHolder.addTenant(tenantCtx.getTenantId());
				tenantInitialized = true;
			}
		} else {
			if (operator != null) {
				logger.debug("Resolved operator=" + operator.operatorName + ", tenant=" + operator.tenantName);
				tenantCtx.initTenantLight(operator.tenantName);
				iamConfigHolder.addTenant(tenantCtx.getTenantId());
				tenantInitialized = true;
			}
		}

		// tenantInitialized is still false, try to initialize default-tenant
		if (tenantInitialized == false && forceDefault) {
			String ks_tenantId = httpServletRequest.getParameter("ks_tenantId");
			String tenantLoginId = ks_tenantId == null ? StringUtils.EMPTY : ks_tenantId;
			try {
				tenantCtx.initTenantInSessionContext(tenantLoginId);
				iamConfigHolder.addTenant(tenantCtx.getTenantId());
				tenantInitialized = true;
			} catch (Exception ex) {
				logger.warn("Exception caught: " + ex.getMessage());
			}

		}

		return tenantInitialized;
	}

	/**
	 * Returns Tenant-ID of the given {@code certificate}, if it found in Database,
	 * otherwise null.
	 *
	 * @param userCertificate
	 * @return {@link UUID} Tenant ID
	 *
	 * @throws RuntimeException If certificate not found.
	 */
	private UUID retrieveTenant(X509Certificate userCertificate) throws RuntimeException {
		KernelX509Certificate certificate = x509CertificateLogic.getKernelX509Certificate(
				userCertificate.getIssuerX500Principal().getName(),
				String.format("%032d", userCertificate.getSerialNumber()));
		return certificate != null ? certificate.getKsTid() : null;
	}

	private boolean isSendCorrectSoapResponse(boolean isSoapRequest) throws KernelTenantException {
		// check whether context exists/is active. Only if not: switch to master.
		if (isTenantCtxInitialized() == false) {
			tenantCtx.initTenantLight(masterTenant.getKsTenantId());
			iamConfigHolder.addTenant(tenantCtx.getTenantId());
		}
		return (isSoapRequest && isCorrectSoapResponse());
	}

	private boolean isSoapLoginFilteredInAudit() {
		String auditingFilter = kernelSettings.getAuditFilter();
		if (auditingFilter == null) {
			logger.debug("Check audit filter: Filter was null, SOAP login will change login timestamp of operator");
			return false;
		}

		String[] filters = auditingFilter.split("\\|");
		for (String cur : filters) {
			if (KernelAuditingAction.SSMSLOGIN_SOAP.name().equalsIgnoreCase(cur.trim())) {
				if (logger.isDebugEnabled()) {
					logger.debug("Check audit filter: Filter contains '" + KernelAuditingAction.SSMSLOGIN_SOAP
							+ "', SOAP login will not change login timestamp of operator");
				}
				return true;
			}
		}
		if (logger.isDebugEnabled()) {
			logger.debug("Check audit filter: Filter did not contain '" + KernelAuditingAction.SSMSLOGIN_SOAP
					+ "', SOAP login will change login timestamp of operator");
		}
		return false;
	}

	private boolean isCorrectSoapResponse() {
		String value = kernelSettings.getSpecialVariable(Constants.SPECIAL_VAR_CORRECT_SOAP_RESPONSE);
		if (value != null && value.equalsIgnoreCase("false")) {
			return false;
		}
		return true;
	}

	private boolean isSoapRequest(HttpServletRequest httpServletRequest) {
		String servletPath = httpServletRequest.getServletPath();
		logger.debug("servletPath: " + servletPath);
		return servletPath.toLowerCase().startsWith(URL_SOAP);
	}

	private boolean areLoginDataAvailable(HttpServletRequest httpServletRequest, boolean isSoapRequest) {
		return hasCertificate(httpServletRequest) || hasOperatorCredentials(httpServletRequest, isSoapRequest);
	}

	private boolean hasCertificate(HttpServletRequest httpServletRequest) {
		String cipherSuite = (String) httpServletRequest.getAttribute("javax.servlet.request.cipher_suite");
		if (cipherSuite != null) {
			X509Certificate certChain[] = (X509Certificate[]) httpServletRequest
					.getAttribute("javax.servlet.request.X509Certificate");
			return certChain != null && certChain.length > 0;
		}

		return false;
	}

	private boolean hasOperatorCredentials(HttpServletRequest httpServletRequest, boolean isSoapRequest) {
		if (isSoapRequest) {
			try {
				LoginOperator operator = ConnectionUtils.getHttpBasicAuthentication(httpServletRequest);
				if (operator.operatorName.isEmpty() || operator.passPhrase.length == 0) {
					return false;
				}
			} catch (Exception e) {
				logger.warn("Error while http BASIC authentication: " + e.getMessage());
				return false;
			}
			return true;
		}

		return httpServletRequest.getParameter("password") != null
				&& httpServletRequest.getParameter("operatorName") != null;
	}

	@Override
	public void destroy() {
		// nothing to do
	}

	private boolean isAjaxRequest(HttpServletRequest httpServletRequest) {
		return FACES_AJAX_REQUEST.equals(httpServletRequest.getHeader(FACES_REQUEST));
	}

	private boolean excludeFromFilter(HttpServletRequest request) throws KernelTenantException {
		String servletPath = request.getServletPath();
		String pathInfo = request.getPathInfo();
		String queryString = request.getQueryString();

		if (logger.isDebugEnabled()) {
			logger.debug("ServletPath=" + servletPath + "; PathInfo=" + pathInfo + "; QueryString=" + queryString);
		}

		if (servletPath.startsWith("/index.jsp")) {
			logger.trace("No authentication required (0)");
			return true;
		}

		if (checkLivenessAndReadiness(servletPath, pathInfo)) {
			return true;
		}

		if (servletPath.startsWith(URL_NOAUTH) || servletPath.contains(URL_PICTURES) || servletPath.startsWith(URL_STYLE)
				|| servletPath.startsWith(URL_TRINIDAD) || servletPath.equals(Constants.METRICS_ENDPOINT)) {
			logger.trace("No authentication required (1)");
			return true;
		}

		if (pathInfo == null) {
			return false;
		}

		// exclude login pages and pictures in folder "/faces"
		if (servletPath.startsWith(URL_FACES) &&
				(pathInfo.startsWith(URL_LOGIN) || pathInfo.startsWith(URL_PICTURES))) {
			// check whether context exists/is active. Only if not: switch to master.
			if (isTenantCtxInitialized() == false) {
				tenantCtx.initTenantLight(masterTenant.getKsTenantId());
				iamConfigHolder.addTenant(tenantCtx.getTenantId());
			}
			logger.trace("No authentication required (2)");
			return true;
		}

		return false;
	}

	/**There are probes to functionality of SSMS by calling certain URLs (ending in class HealtyRest):
	 * - /ssms-gui/rest/kernel/_readiness (whether all expected SSMS-modules are up and running)
	 * - /ssms-gui/rest/kernel/_liveness (whether the database is reachable)
	 * @param servletPath
	 * @param pathInfo
	 * @return
	 */
	private boolean checkLivenessAndReadiness(String servletPath, String pathInfo) {
		if (pathInfo == null || pathInfo.trim().isEmpty()) {
			// Note: Usually a check of pathInfo would do the job. In the past there seemed to be problems with pathInfo, so the old code also checked the servletPath.
			// We keep this check for legacy reasons.
			if (servletPath.contains("_liveness") || servletPath.contains("_readiness")) {
				logger.trace("No authentication required (3)");
				return true;
			}
			return false;
		}
		if (pathInfo.contains("_liveness") || pathInfo.contains("_readiness")) {
			logger.trace("No authentication required (4)");
			return true;
		}
		return false;
	}

	/*
	 * session shouldn't be checked for some pages. For example: for timeout page..
	 * Since we're redirecting to timeout page from this filter, if we don't disable
	 * session control for it, filter will again redirect to it and this will be
	 * result with an infinite loop...
	 */
	private boolean isSessionControlRequiredForThisResource(HttpServletRequest httpServletRequest) {

		String requestPath = httpServletRequest.getRequestURI();

		if (requestPath == null)
			return false;

		String sessionControlStr = (String) httpServletRequest.getAttribute("isSessionControlRequired");

		boolean isSessionControlRequired = (sessionControlStr == null || "true".equals(sessionControlStr));

		return (!requestPath.contains(TIMEOUT_PAGE) && !requestPath.contains(LOGIN_URL))
				&& !requestPath.equals(httpServletRequest.getContextPath() + "/") && isSessionControlRequired;

	}

	private boolean isSessionInvalid(HttpServletRequest httpServletRequest) {
		String requestedSessionId = httpServletRequest.getRequestedSessionId();
		String sessionId = null;
		HttpSession httpSession = httpServletRequest.getSession();
		if (httpSession != null) {
			sessionId = httpSession.getId();
		}
		boolean sessionInvalid = (requestedSessionId != null)
				&& !httpServletRequest.isRequestedSessionIdValid();
		if (logger.isDebugEnabled()) {
			logger.debug("sessionInvalid=" + sessionInvalid + "; sessionId=" + sessionId + "; requestedSessionId=" + requestedSessionId);
		}
		return sessionInvalid;
	}

	private boolean rejectAbsSyncCall(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse)
			throws IOException, KernelTenantException {
		if (tenantCtx.isSuspended()) {
			sendAbsSyncFailureResponse(httpServletResponse, RestServicesErrorCode.PASSIVE_TENANT,
					MSG_TENANT_NOT_AVAILABLE);
			return true;
		}

		return !verifiedUrlTenantId(httpServletRequest, httpServletResponse);

	}

	private boolean verifiedUrlTenantId(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse)
			throws IOException {
		/*
		 * absSync requestUri examples: /ssms-gui/rest/absSync/lists/TENANT/smth
		 * /ssms-gui/rest/absSync/users/TENANT/smth/smth2
		 *
		 * we should verify whether TENANT in path and tenantId from context are equal
		 */

		Pattern r = Pattern.compile(ServletUtils.URL_ABS_SYNC_INDICATOR + "/\\w*/(\\w*)/");
		Matcher m = r.matcher(httpServletRequest.getRequestURI());

		if (m.find()) {
			if (!tenantCtx.getTenantId().equalsIgnoreCase(m.group(1))) {
				sendAbsSyncFailureResponse(httpServletResponse, RestServicesErrorCode.TENANTS_MISMATCH,
						"TenantId in URL does not match authorized tenantId. Your tenantId in URL is " + m.group(1));
				return false;
			}
			return true;
		} else {
			sendAbsSyncFailureResponse(httpServletResponse, RestServicesErrorCode.INVALID_DATA, "Unexpected URL");
			return false;
		}
	}

	private void buildAndSendAbsSyncFailureResponse(HttpServletResponse httpServletResponse, Exception exp)
			throws IOException {
		RestServicesErrorCode errorCode;
		String errMsg;
		if (exp != null && (exp instanceof KernelTenantException)
				&& ((KernelTenantException) exp).getErrorCode() == ErrorCode.TENANT_PASSIVE) {
			errorCode = RestServicesErrorCode.PASSIVE_TENANT;
			errMsg = MSG_TENANT_NOT_AVAILABLE;
		} else {
			errorCode = RestServicesErrorCode.GENERAL_ERROR;
			errMsg = MSG_AUTHORIZATION_FAILED;
		}
		sendAbsSyncFailureResponse(httpServletResponse, errorCode, errMsg);
	}

	private void sendAbsSyncFailureResponse(HttpServletResponse httpServletResponse, RestServicesErrorCode errorCode,
			String errMsg) throws IOException {
		logger.warn(errMsg);
		ServletUtils.sendRestFailureResponse(httpServletResponse, errorCode, errMsg);
	}

	private boolean isTenantCtxInitialized() {
		try {
			tenantCtx.getKsTenantId();
			return true;
		} catch (KernelTenantRuntimeException e) {
			if (KernelTenantRuntimeException.ErrorCode.TENANT_NOT_INITIALIZED.equals(e.getErrorCode()) && TenantContext.MSG_TENANT_NOT_INITIALIZED.equals(e.getMessage())) {
				logger.warn("Tenant is not initialized: " + e.getMessage());
				return false;
			}
			throw e;
		}
	}
}
