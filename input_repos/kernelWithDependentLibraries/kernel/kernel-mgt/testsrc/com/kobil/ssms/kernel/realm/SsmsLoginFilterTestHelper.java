package com.kobil.ssms.kernel.realm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509CertificateExtension;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.OperatorBlockData;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.test.HttpHandler_IAM;
import com.kobil.ssms.utilities.UrlComparer;
import com.kobil.ssms.utilities.UrlParamsNonceAndState;
import com.kobil.utils.ReflectionUtils;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;

import io.opencensus.contrib.http.servlet.OcHttpServletFilter;

public class SsmsLoginFilterTestHelper {

	public static final String URL_SOAP = "/soap/mgt/asm/AsmManagementWs";
	public static final String URL_FACES = "/faces";
	public static final String URL_FACES_LOGIN = "/faces/login/login.jsp";
	public static final String HTTPHEADER_FACES_REQUEST = "Faces-Request";
	public static final String FACES_AJAX_REQUEST = "partial/ajax";
	public static final String URL_LOGIN_JSP = "/login/login.jsp";
	public static final String URL_TRINIDAD = "/adf";
	public static final String URL_STYLE = "/style";
	public static final String URL_PICTURES = "/pictures";
	public static final String URL_NOAUTH = "/noauth";
	public static final String INDEX_JSP = "/index.jsp";
	public static final String MY_CONTEXT_PATH = "MyContextPath";

	public static final String STATE = "state";
	public static final String NONCE = "nonce";
	public static final String CODE = "code";
	public static final String SCOPE = "scope";
	public static final String REDIRECT_URI = "redirect_uri";
	public static final String RESPONSE_MODE = "response_mode";
	public static final String RESPONSE_TYPE = "response_type";

	public static final String ENCODED_EQUAL = "%3D";
	public static final String ENCODED_QUEST = "%3F";
	public static final String ENCODED_SLASH = "%2F";
	public static final String ENCODED_COLON = "%3A";
	public static final String ENCODED_BLANK = "%20";

	public static final String CLIENT_ID = "client_id";
	public static final String MY_CLIENT_ID = "myClientId";
	public static final String CLIENT_SECRET = "myClientSecret";
	public static final String SCOPE_WITH_BLANK = "my Scope";
	public static final String ENCODED_SCOPE = SCOPE_WITH_BLANK.replace(" ", ENCODED_BLANK);
	public static final String PLUS_ENCODED_SCOPE = SCOPE_WITH_BLANK.replace(" ", "+");
	public static final String URL_SSMS_GUI = "https://localhost:8443/ssms-gui/faces/helpdesk/index.jsp";
	public static final String ENCODED_URL_SSMS_GUI = URL_SSMS_GUI.replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH);
	public static final String AUTHORIZATION_CODE_ENDPOINT = "/AuthorizationCodeEndpoint";
	public static final String TOKEN_ENDPOINT = "/TokenEndpoint";

	public static final String URL_KERNEL_READINESS = "/kernel/_readiness";
	public static final String URL_KERNEL_LIVENESS = "/kernel/_liveness";
	public static final String URL_REST = "/rest";

	public static final String MY_IP = "1.2.3.4";

	public static MyHttpServletResponse setupMyHttpServletResponse(boolean withOutputStream) {
		MyHttpServletResponse response = new MyHttpServletResponse();
		if (withOutputStream) {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			PrintWriter pw = new PrintWriter(baos, true);
			response.setPrintWriter(pw);
			response.setBaos(baos);
		}
		return response;
	}

	public static void validateRequestSucceeded(MyFilterChain chain, UserSession userSession, MyHttpServletResponse response, HttpSession httpSession,
			int expectedStatusCode, int expectedTimeout, String expectedPrincipalName, String expectedCommonName, String sslId) {
		assertTrue("method FilterChain.dofilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", expectedStatusCode, response.getStatus());
		assertEquals("wrong PrincipalName", expectedPrincipalName, userSession.getPrincipalName());
		assertEquals("wrong commonName", expectedCommonName, userSession.getCommonName());
		assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
		assertEquals("wrong sslId", sslId, userSession.getSslId());
		assertEquals("wrong MaxInactiveInterval", expectedTimeout, httpSession.getMaxInactiveInterval());
	}

	public static void validateRequestFailed(MyFilterChain chain, UserSession userSession, MyHttpServletResponse response, HttpSession httpSession, int expectedStatusCode, int expectedTimeout, String redirectUrl) {
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", expectedStatusCode, response.getStatus());
		assertNull("PrincipalName must not be set in UserSession", userSession.getPrincipalName());
		assertNull("commonName must not be set in UserSession", userSession.getCommonName());
		assertNull("KernelRole must not be set in UserSession", userSession.getRole());
		assertNull("sslId must not be set in UserSession", userSession.getSslId());
		assertEquals("wrong MaxInactiveInterval", expectedTimeout, httpSession.getMaxInactiveInterval());
		if (redirectUrl == null) {
			assertNull("redirectUrl not be set", response.getRedirectUrl());
		} else {
			assertEquals("wrong redirectUrl", redirectUrl, response.getRedirectUrl());
		}
	}

	public static long validateCertExtension(int expectedFailedLogin, EntityManager em, String issuerDn, String certSn) {
		return validateCertExtension(expectedFailedLogin, true, em, issuerDn, certSn);
	}

	/**
	 * @param expectedFailedLogin
	 * @param successCase KernelX509CertificateExtension.lastUsed is only set in case of successful login
	 * @param em
	 * @param issuerDn
	 * @param certSn
	 * @return
	 */
	public static long validateCertExtension(int expectedFailedLogin, boolean successCase, EntityManager em, String issuerDn, String certSn) {
		KernelX509CertificateExtension certExtension = em.find(KernelX509CertificateExtension.class, new KernelX509CertificatePK(issuerDn, certSn));
		assertNotNull("certExtension must exist", certExtension);
		assertEquals("wrong FailedLogins", expectedFailedLogin, certExtension.getFailedLogins());

		if (successCase) {
			long now = System.currentTimeMillis();
			long tolerance = 2000;
			long lastUsed = certExtension.getLastUsed().getTime();
			assertTrue("lastUsed is too old: now=" + now + "; lastUsed=" + lastUsed, now - tolerance < lastUsed);
			assertTrue("lastUsed is too new: now=" + now + "; lastUsed=" + lastUsed, now + tolerance > lastUsed);
			return lastUsed;
		}
		return -1;
	}

	public static void certExtensionMustNotExist(EntityManager em, String issuerDn, String certSn) {
		KernelX509CertificateExtension certExtension = em.find(KernelX509CertificateExtension.class, new KernelX509CertificatePK(issuerDn, certSn));
		assertNull("certExtension must not exist", certExtension);
	}

	public static void removeCertExtension(EntityManager em, String issuerDn, String certSn) {
		KernelX509CertificateExtension certExtension = em.find(KernelX509CertificateExtension.class, new KernelX509CertificatePK(issuerDn, certSn));
		if (certExtension != null) {
			em.getTransaction().begin();
			em.remove(certExtension);
			em.getTransaction().commit();
		}
	}

	public static void validateManagementPort(SsmsLoginFilter ssmsLoginFilter, int expectedManagementPort) throws Exception {
		Integer managementPort = ReflectionUtils.getPrivateField(ssmsLoginFilter, "managementPort");
		assertEquals("wrong managementPort", expectedManagementPort, managementPort.intValue());
	}

	public static void validateWebName(SsmsLoginFilter ssmsLoginFilter, String expectedWebName) throws Exception {
		String webName = ReflectionUtils.getPrivateField(ssmsLoginFilter, "webName");
		assertEquals("wrong webName", expectedWebName, webName);
	}

	public static MyHttpServletRequest setupMyHttpServletRequest(boolean isSoapRequest, boolean isSessionControlRequired,
			boolean isSessionInvalid, boolean isAjaxRequest, boolean setGermanLocale, MyHttpSession myHttpSession, int localPort, String remoteAddr) {
		return setupMyHttpServletRequest(isSoapRequest, isSessionControlRequired, isSessionInvalid, isAjaxRequest,
				setGermanLocale, myHttpSession, localPort, remoteAddr, null, null);
	}

	public static MyHttpServletRequest setupMyHttpServletRequest(boolean isSoapRequest, boolean isSessionControlRequired,
			boolean isSessionInvalid, boolean isAjaxRequest, boolean setGermanLocale, MyHttpSession myHttpSession, int localPort,
			String remoteAddr, String subTenantLoginId, String contextPath) {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setRequestURL("https://localhost:8080");
		request.setQueryString("");
		request.setLocalPort(localPort);
		request.setRemoteAddress(remoteAddr);
		if (subTenantLoginId != null) {
			request.setParameter("ks_tenantId", subTenantLoginId); // side-effect: queryString in the request is set. queryString is used in class IamLogin.
		}

		if (setGermanLocale == true) {
			request.setLocale("de");
		}

		if (isSoapRequest == true) {
			request.setServletPath(URL_SOAP);
		} else {
			request.setServletPath(URL_FACES);
		}

		if (isSessionControlRequired == true) {
			request.setRequestURI("/ssms-gui");
		} else {
			request.setRequestURI(URL_FACES_LOGIN);
		}

		if (contextPath != null) {
			request.setContextPath(contextPath);
			request.setRequestURI(contextPath);
		}

		if (isSessionInvalid == true) {
			request.setRequestedSessionId("MyRequestedSessionId");
		} else {
			request.setRequestedSessionId(null);
		}

		if (isAjaxRequest == true) {
			request.setHeader(HTTPHEADER_FACES_REQUEST, FACES_AJAX_REQUEST);
		}

		if (myHttpSession == null) {
			myHttpSession = new MyHttpSession();
		}
		request.setSession(myHttpSession);

		return request;
	}

	public static MyHttpServletRequest setupMyHttpServletRequest(boolean setGermanLocale, String errorCode, String authorizationCode, String state,
			int localPort, String remoteAddr, String requestUrl) {
		return setupMyHttpServletRequest(setGermanLocale, errorCode, authorizationCode, state,	localPort, remoteAddr, requestUrl, null);
	}

	public static MyHttpServletRequest setupMyHttpServletRequest(boolean setGermanLocale, String errorCode, String authorizationCode, String state,
			int localPort, String remoteAddr, String requestUrl, String contextPath) {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setRequestURL(requestUrl);
		request.setLocalPort(localPort);
		request.setRemoteAddress(remoteAddr);
		
		if (setGermanLocale == true) {
			request.setLocale("de");
		}
		
		request.setServletPath(URL_FACES);
		request.setRequestURI("/ssms");
		request.setRequestedSessionId(null);

		if (contextPath != null) {
			request.setContextPath(contextPath);
			request.setRequestURI(contextPath);
		}

		if (errorCode != null) {
			request.setParameter("error", errorCode);
		}
		if (authorizationCode != null) {
			request.setParameter("code", authorizationCode);
		}
		if (state != null) {
			request.setParameter(STATE, state);
		}

		MyHttpSession myHttpSession = new MyHttpSession();
		request.setSession(myHttpSession);

		return request;
	}

	public static MyHttpServletRequest setupMyHttpServletRequestWithTenant(boolean setGermanLocale, String errorCode, String authorizationCode, String state,
			int localPort, String remoteAddr, String requestUrl, String subTenantLoginId) {
		return setupMyHttpServletRequestWithTenant(setGermanLocale, errorCode, authorizationCode, state, localPort, remoteAddr, requestUrl, subTenantLoginId, null);
	}

	public static MyHttpServletRequest setupMyHttpServletRequestWithTenant(boolean setGermanLocale, String errorCode, String authorizationCode, String state,
			int localPort, String remoteAddr, String requestUrl, String subTenantLoginId, String contextPath) {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setRequestURL(requestUrl);
		if (subTenantLoginId != null) {
			request.setParameter("ks_tenantId", subTenantLoginId); // side-effect: queryString in the request is set. queryString is used in class IamLogin.
		}
		request.setLocalPort(localPort);
		request.setRemoteAddress(remoteAddr);
		
		if (setGermanLocale == true) {
			request.setLocale("de");
		}
		
		request.setServletPath(URL_FACES);

		request.setRequestURI("/ssms");
		request.setRequestedSessionId(null);

		if (contextPath != null) {
			request.setContextPath(contextPath);
			request.setRequestURI(contextPath);
		}

		if (errorCode != null) {
			request.setParameter("error", errorCode);
		}
		if (authorizationCode != null) {
			request.setParameter("code", authorizationCode);
		}
		if (state != null) {
			request.setParameter(STATE, state);
		}

		MyHttpSession myHttpSession = new MyHttpSession();
		request.setSession(myHttpSession);

		return request;
	}

	public static void addKernelConfigToDb(String webName, int mgtWebAppPort, EntityManager em, KernelConfigLogic kernelConfigLogic) throws Exception {
		String value =
				"<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
				"<connection>" +
				"   <ciphers>TLS_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA256, TLS_RSA_WITH_AES_128_CBC_SHA</ciphers>" +
				"   <enableSessionCookiePath>false</enableSessionCookiePath>" +
				"   <externalServicesPort>80</externalServicesPort>" +
				"   <externalServicesSecurePort>443</externalServicesSecurePort>" +
				"   <mgtWebAppName>" + webName + "</mgtWebAppName>" +
				"   <mgtWebAppPort>" + mgtWebAppPort + "</mgtWebAppPort>" +
				"   <sessionCookiePath>/</sessionCookiePath>" +
				"   <svcWebAppName>ssms-services</svcWebAppName>" +
				"   <svcWebAppPort>8445</svcWebAppPort>" +
				"   <tomcatAJPPort>8009</tomcatAJPPort>" +
				"   <tomcatEnableAJP>true</tomcatEnableAJP>" +
				"   <uriEncoding>UTF-8</uriEncoding>" +
				"</connection>";

		em.getTransaction().begin();
		kernelConfigLogic.addOrUpdateKernelConfig(em, "MyNodeId", "kernel", "kernel.config.connection", value, false);
		em.getTransaction().commit();
	}

	public static void validateResponseAndSsmsState(MyHttpServletResponse response, MyFilterChain chain, UserSession userSession) {
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 401, response.getStatus());
		assertNull("redirectUrl must be null", response.getRedirectUrl());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
	}

	public static void validateHeaders(Headers headers, IamSettings iamSettings) throws Exception {
		// header: Content-type
		List<String> listContentType = headers.get("Content-type");
		assertNotNull("Missing header 'Content-type'", listContentType);
		assertEquals("header Content-type has wrong size", 1, listContentType.size());
		assertEquals("wrong value header Content-type", "application/x-www-form-urlencoded; charset=UTF-8", listContentType.get(0));

		// header: Authorization
		List<String> listAuthorization = headers.get("Authorization");
		assertNotNull("Missing header 'Authorization'", listAuthorization);
		assertEquals("header Authorization has wrong size", 1, listAuthorization.size());
		String credentials = listAuthorization.get(0);
		assertNotNull("credentials must not be null", credentials);
		if (credentials.length() < 7 || credentials.substring(0, 6).equalsIgnoreCase("Basic ") == false) {
			fail("Unsupported AuthenticationType: " + credentials);
		}
		String basicAuthEncoded = credentials.substring(6);
		String basicAuthClearText = new String(Base64.decode(basicAuthEncoded), StandardCharsets.UTF_8);
		assertEquals("wrong value header Authorization", iamSettings.getClientId() + ":" + iamSettings.getClientSecret(), basicAuthClearText);
	}

	public static void validateRequestToIam(HttpExchange he, IamSettings iamSettings) throws Exception {
		assertEquals("wrong RequestMethod", "POST", he.getRequestMethod());
		SsmsLoginFilterTestHelper.validateHeaders(he.getRequestHeaders(), iamSettings);
	}

	public static Map<String, String> splitQuery(String urlString) throws Exception {
		URL url = new URL(urlString);
	    Map<String, String> query_pairs = new HashMap<String, String>();
	    String query = url.getQuery();
	    String[] pairs = query.split("&");
	    for (String pair : pairs) {
	        int idx = pair.indexOf("=");
	        //query_pairs.put(URLDecoder.decode(pair.substring(0, idx), "UTF-8"), URLDecoder.decode(pair.substring(idx + 1), "UTF-8"));
	        query_pairs.put(pair.substring(0, idx), pair.substring(idx + 1));
	    }
	    return query_pairs;
	}

	public static SsmsLoginFilter setupSsmsLoginFilter(UserSession userSession, KernelSettings kernelSettings,
			EntityManagerProducer emp, KernelConfigLogic kernelConfigLogic, LocalConfigProvider localConfigProvider,
			TraceManager traceManager, MasterTenant masterTenant, TenantContext tenantCtx,
			X509CertificateLogic x509CertificateLogic, TemporaryBlockedOperators temporaryBlockedOperators,
			DefaultTenant defaultTenant, IamConfigHolder iamConfigHolder) throws Exception {
		SsmsLoginFilter ssmsLoginFilter = new SsmsLoginFilter();
		ssmsLoginFilter.userSession = userSession;
		ssmsLoginFilter.kernelSettings = kernelSettings;
		ssmsLoginFilter.emp = emp;
		ssmsLoginFilter.kernelConfigLogic = kernelConfigLogic;
		ssmsLoginFilter.localConfigProvider = localConfigProvider;
		ssmsLoginFilter.traceManager = traceManager;
		ssmsLoginFilter.masterTenant = masterTenant;
		ssmsLoginFilter.tenantCtx = tenantCtx;
		ssmsLoginFilter.x509CertificateLogic = x509CertificateLogic;
		ssmsLoginFilter.temporaryBlockedOperators = temporaryBlockedOperators;
		ssmsLoginFilter.defaultTenant = defaultTenant;
		ssmsLoginFilter.iamConfigHolder = iamConfigHolder;
		ReflectionUtils.setPrivateField(ssmsLoginFilter, "localeBean", new LocaleBean());

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);
		ssmsLoginFilter.init(filterConfig);

		return ssmsLoginFilter;
	}

	public static SsmsLoginFilter setupSsmsLoginFilter_forInitSucess(KernelSettings kernelSettings, EntityManagerProducer emp, KernelConfigLogic kernelConfigLogic,
			LocalConfigProvider localConfigProvider, MasterTenant masterTenant, TenantContext tenantCtx, IamConfigHolder iamConfigHolder) {
		SsmsLoginFilter ssmsLoginFilter = new SsmsLoginFilter();
		ssmsLoginFilter.kernelSettings = kernelSettings;
		ssmsLoginFilter.emp = emp;
		ssmsLoginFilter.kernelConfigLogic = kernelConfigLogic;
		ssmsLoginFilter.localConfigProvider = localConfigProvider;
		ssmsLoginFilter.masterTenant = masterTenant;
		ssmsLoginFilter.tenantCtx = tenantCtx;
		ssmsLoginFilter.iamConfigHolder = iamConfigHolder;
		return ssmsLoginFilter;
	}

	public static SsmsLoginFilter setupSsmsLoginFilter_forInitFailed(KernelSettings kernelSettings, EntityManagerProducer emp, KernelConfigLogic kernelConfigLogic,
			LocalConfigProvider localConfigProvider, MasterTenant masterTenant, TenantContext tenantCtx, IamConfigHolder iamConfigHolder) {
		SsmsLoginFilter ssmsLoginFilter = new SsmsLoginFilter();
		ssmsLoginFilter.kernelSettings = kernelSettings;
		ssmsLoginFilter.emp = emp;
		ssmsLoginFilter.kernelConfigLogic = kernelConfigLogic;
		ssmsLoginFilter.localConfigProvider = localConfigProvider;
		ssmsLoginFilter.masterTenant = masterTenant;
		ssmsLoginFilter.tenantCtx = tenantCtx;
		ssmsLoginFilter.iamConfigHolder = iamConfigHolder;
		return ssmsLoginFilter;
	}

	public static Map<String, String> processLoginUntilSsmsRedirectsToIam(SsmsLoginFilter ssmsLoginFilter, String specialUrlIam, UserSession userSession, String urlIAM,
			String authorizationCodeEndpoint, String encodedUrlSsmsGui, String myClientId, String encodedScope, int localPort, String remoteAddr, String requestUrl,
			String ksTenantId, IamDataManager iamDataManager, String contextPath) throws Exception {
		String urlIam = urlIAM;
		if (specialUrlIam != null) {
			urlIam = specialUrlIam;
		}

		MyHttpServletRequest request = null;
		if (ksTenantId != null) {
			request = setupMyHttpServletRequestWithTenant(true, null, null, null, localPort, remoteAddr, requestUrl, ksTenantId, contextPath);
		} else {
			request = setupMyHttpServletRequest(true, null, null, null, localPort, remoteAddr, requestUrl, contextPath);
		}
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();

		ssmsLoginFilter.doFilter(request, response, chain);
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String expectedRedirectUrl = authorizationCodeEndpoint + "?response_type=code&response_mode=query&redirect_uri=https%3A%2F%2Flocalhost%3A8443%2Fssms-gui%2FoidcRedirect%3Fks_tenantId%3D" + ksTenantId +
				"&client_id=" + myClientId + "&scope=" + encodedScope + urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		if (authorizationCodeEndpoint.startsWith("/")) {
			expectedRedirectUrl = urlIam + expectedRedirectUrl;
		}
		validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.
		return splitQuery(redirectUrl);
	}

	public static HttpHandler_IAM prepareHttpHandler_IAM(String responseOfIam) {
		HttpHandler_IAM httpHandler = new HttpHandler_IAM();
		if (responseOfIam != null) {
			httpHandler.setResponse(responseOfIam);
		}
		return httpHandler;
	}

	public static UUID addTenant(KernelTenantLogic kernelTenantLogic, String tenantLoginId, boolean isDefaultTenant, String fullname, String commonName) throws KernelTenantException {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();

		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(true);
		kernelTenant.setFullName(fullname);
		kernelTenant.setContactEmail("testEmail@test.my");
		kernelTenant.setContactPhone("123456789");
		kernelTenant.setDefaultTenant(isDefaultTenant);

		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName(commonName);
		operator.setOrganization("organization");
		operator.setCountryCode("TR");
		operator.setPassPhrase("123456");
		operator.setConfirmPassPhrase("123456");
		operator.setCaKeyStorePassphrase("123456");

		UUID uuid = kernelTenantLogic.addTenant(kernelTenantOperator);
		kernelTenant.setId(uuid);
		return uuid;
	}

	public static void validateBlockData(OperatorBlockData data, String operator, int expctedBlockDuration) {
		assertNotNull("OperatorBlockData must exist for " + operator, data);
		assertEquals("wrong BlockDuration", expctedBlockDuration, data.getBlockDuration());
		assertTrue("wrong BlockedSince", data.getBlockedSince() >= (System.currentTimeMillis() - 1000));
	}

	public static void validateUrls(String expectedRedirectUrl, String redirectUrl) {
		assertEquals("RedirectURL is wrong.\nexpected=" + expectedRedirectUrl + "\nfound   =" + redirectUrl, UrlComparer.OK, UrlComparer.urlsMatch(expectedRedirectUrl, redirectUrl));
	}
}
