package com.kobil.ssms.kernel.logic.iam;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.URL;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsMaster;
import com.kobil.ssms.kernel.logic.permission.MyHttpServletRequest;
import com.kobil.ssms.kernel.logic.permission.VerifyLoginResult;
import com.kobil.ssms.kernel.logic.permission.VerifyLoginResult.ErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.ManagementLoginResult;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.utilities.UrlComparer;
import com.kobil.ssms.utilities.UrlParamsNonceAndState;
import com.kobil.utils.ReflectionUtils;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

/**
 * @author Joachim Frank / Markus Alberstadt
 *
 */
public class IamLoginTest {

    private static final String CODE = "code";
    private static final String ERROR = "error";
	private static final String STATE = "state";
	private static final String NONCE2 = "nonce";

	private IamLogin iamLogin;

	private MyTokenVerifier myTokenVerifier;

    Method method_setupRedirectUrlToFetchIamAuthorizationCode;

    IamSettings iamSettings;
    RoleCertificateManager roleCertificateManager;
    TenantContext tenantCtx;

	String nonce;
	String iamUrl;
	String clientId;
	String operator;
	String ks_tenantId;

	String ssmsUrl;
	String redirect_uri;

	HttpServletRequest request;

	@SuppressWarnings("restriction")
	private static HttpServer serverIam;
	private static int portIam = 0;

	@SuppressWarnings("restriction")
	@BeforeClass
    public static void before() throws Exception {
        serverIam = HttpServer.create(new InetSocketAddress(0), 0);
        serverIam.setExecutor(null); // creates a default executor
        serverIam.start();
        portIam = serverIam.getAddress().getPort();
    }

	@SuppressWarnings("restriction")
	@AfterClass
    public static void cleanup() {
		if (serverIam != null) {
			serverIam.stop(1);
		}
    }

    @Before
    public void setUp() throws Exception {
    	iamLogin = new IamLogin();

    	method_setupRedirectUrlToFetchIamAuthorizationCode = IamLogin.class.getDeclaredMethod("setupRedirectUrlToFetchIamAuthorizationCode", HttpServletRequest.class);
    	method_setupRedirectUrlToFetchIamAuthorizationCode.setAccessible(true);

    	iamSettings = new IamSettingsMaster();
    	iamLogin.iamConfigHolder = new IamConfigHolder();

    	iamLogin.iamDataManager = new IamDataManager();

    	myTokenVerifier = new MyTokenVerifier();
    	ReflectionUtils.setPrivateField(iamLogin, "tokenVerifier", myTokenVerifier);

    	roleCertificateManager = mock(RoleCertificateManager.class);
    	iamLogin.roleCertificateManager = roleCertificateManager;
    	tenantCtx = mock(TenantContext.class);
    	when(tenantCtx.getTenantId()).thenReturn("test");
    	iamLogin.tenantCtx = tenantCtx;
    	iamLogin.iamConfigHolder.tenantContext = tenantCtx;

    	// common test data
    	nonce = "asgbdfjkasghdjkasdhj";
    	iamUrl = "http://localhost:" + portIam;
    	clientId = "kobiltest";
    	operator = "testOperator";
		ks_tenantId = "test";

		iamSettings.setEnableIAM(true);
		iamSettings.setUseNonce(true);
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setClientId(clientId);
		iamSettings.setClientSecret("mySecret");
		iamSettings.setAuthorizationCodeEndpoint("/auth/oauth2/kobiltest");
		iamSettings.setTokenEndpoint("/token/oauth2/kobiltest");
		iamSettings.setScope("openid something");
    	iamLogin.iamConfigHolder.init(iamSettings);

		ssmsUrl = "https://pc-somebody.kobil.com:8443/ssms-gui/faces/helpdesk/index.jsp";
		redirect_uri = "https://pc-somebody.kobil.com:8443/ssms-gui/oidcRedirect?ks_tenantId=" + ks_tenantId;

		ManagementLoginResult result = new ManagementLoginResult();
		result.setSuccessfulLogin(true);
		when(roleCertificateManager.verifyManagementLoginWithIam(operator)).thenReturn(result);

		request = mock(HttpServletRequest.class);
		StringBuffer urlBuffer = new StringBuffer(ssmsUrl);
		when(request.getRequestURL()).thenReturn(urlBuffer);
		when(request.getContextPath()).thenReturn("/ssms-gui");
    }

	@SuppressWarnings("restriction")
	@Test
    public void loginIam_CompleteRun_WithoutNonce() throws Exception {
		iamSettings.setUseNonce(false);
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode(false);
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		String token = createTokenData(1, null, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, true, ErrorCode.NO_ERROR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void loginIam_CompleteRun_WithoutNonce_TokenEndpointIsCompleteUrl() throws Exception {
		iamSettings.setUseNonce(false);
    	iamLogin.iamConfigHolder.init(iamSettings);
		String tokenEndpointAsRelativePath = iamSettings.getTokenEndpoint();
		String tokenEndpointAsCompleteUrl = iamUrl + iamSettings.getTokenEndpoint();
		iamSettings.setTokenEndpoint(tokenEndpointAsCompleteUrl);
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode(false);
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		String token = createTokenData(1, null, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(tokenEndpointAsRelativePath, new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, true, ErrorCode.NO_ERROR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void loginIam_CompleteRun_WithNonce() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String nonceInUrl = queryParams.get(NONCE2);

		String token = createTokenData(1, nonceInUrl, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, true, ErrorCode.NO_ERROR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void loginIam_CompleteRun_WithNonce_TokenEndpointIsCompleteUrl() throws Exception {
		String tokenEndpointAsRelativePath = iamSettings.getTokenEndpoint();
		String tokenEndpointAsCompleteUrl = iamUrl + iamSettings.getTokenEndpoint();
		iamSettings.setTokenEndpoint(tokenEndpointAsCompleteUrl);
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String nonceInUrl = queryParams.get(NONCE2);

		String token = createTokenData(1, nonceInUrl, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(tokenEndpointAsRelativePath, new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, true, ErrorCode.NO_ERROR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void loginIam_CompleteRun_OperatorInvalid() throws Exception {
		RoleCertificateManager roleCertificateManager1 = mock(RoleCertificateManager.class);
    	iamLogin.roleCertificateManager = roleCertificateManager1;    	
    	ManagementLoginResult result = new ManagementLoginResult();
    	result.setSuccessfulLogin(false);
    	when(roleCertificateManager1.verifyManagementLoginWithIam(operator)).thenReturn(result);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String nonceInUrl = queryParams.get(NONCE2);

		String token = createTokenData(1, nonceInUrl, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_INVALID_OPERATOR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void loginIam_CompleteRun_OperatorInvalid_TokenEndpointIsCompleteUrl() throws Exception {
		RoleCertificateManager roleCertificateManager1 = mock(RoleCertificateManager.class);
    	iamLogin.roleCertificateManager = roleCertificateManager1;    	
    	ManagementLoginResult result = new ManagementLoginResult();
    	result.setSuccessfulLogin(false);
    	when(roleCertificateManager1.verifyManagementLoginWithIam(operator)).thenReturn(result);

		String tokenEndpointAsRelativePath = iamSettings.getTokenEndpoint();
		String tokenEndpointAsCompleteUrl = iamUrl + iamSettings.getTokenEndpoint();
		iamSettings.setTokenEndpoint(tokenEndpointAsCompleteUrl);
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String nonceInUrl = queryParams.get(NONCE2);

		String token = createTokenData(1, nonceInUrl, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(tokenEndpointAsRelativePath, new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_INVALID_OPERATOR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

    @Test
    public void loginIam_Error() throws Exception {
    	MyHttpServletRequest myRequest = new MyHttpServletRequest();
    	String errorDescription = "myError";
		myRequest.setParameter("error", errorDescription);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
 		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_ERROR, errorDescription, false);
    }

    @Test
    public void loginIam_Error_NoErrorDescription() throws Exception {
    	MyHttpServletRequest myRequest = new MyHttpServletRequest();
    	String errorDescription = "";
		myRequest.setParameter("error", errorDescription);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
 		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_ERROR, errorDescription, false);
    }

    @Test
    public void authorizeUser_IamSentError() throws Exception {
    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
		String errMsg = "myError";
		myRequest.setParameter(ERROR, errMsg);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_ERROR, errMsg, false);
    }

    /**IAM sent a code and an error, so the login must fail.
     * @throws Exception
     */
    @Test
    public void authorizeUser_IamSentErrorAndCode() throws Exception {
    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
		myRequest.setParameter(ERROR, "myError");
		myRequest.setParameter(CODE, "12345678");
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_AUTH_RESPONSE_WITH_ERROR, null, false);
    }

    /**IAM sent the parameter 'response', which must be a JWT. Because it is not a JWT, parsing will fail.
     * @throws Exception
     */
    @Test
    public void authorizeUser_IamSentResponseAndCode() throws Exception {
    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
		myRequest.setParameter("response", "myResponse");
		myRequest.setParameter(CODE, "12345678");
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_AUTH_RESPONSE_EVALUATE, null, false);
    }

    @Test
    public void authorizeUser_StateNotSet() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE); // in this test we do not deliver this state back to SSMS

    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_STATE, null, false);
    }

    @Test
    public void authorizeUser_StateIsEmpty() throws Exception {
    	String emptyState = "";
    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, emptyState);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_STATE, null, false);
    }

    @Test
    public void authorizeUser_StateIsUnknown() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

    	String unknownState = stateInUrl + "Unknown"; // provide a state, which is not stored in SSMS's map
    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, unknownState);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_UNKNOWN_STATE, null, false);
    }

	/**The clientId is not configured.
	 * @throws Exception
	 */
	@Test
    public void authorizeUser_ClientIdIsNull() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		iamSettings.setClientId(null);
    	iamLogin.iamConfigHolder.init(iamSettings);
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENT_ID, null, false);
    }

	/**The clientId is not configured.
	 * @throws Exception
	 */
	@Test
    public void authorizeUser_ClientIdIsEmpty() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		iamSettings.setClientId("");
    	iamLogin.iamConfigHolder.init(iamSettings);
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENT_ID, null, false);
    }

	/**The clientId is configured as blank.
	 * @throws Exception
	 */
	@Test
    public void authorizeUser_ClientIdIsBlank() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		iamSettings.setClientId(" ");
    	iamLogin.iamConfigHolder.init(iamSettings);
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENT_ID, null, false);
    }

	/**The clientSecret is not configured.
	 * @throws Exception
	 */
	@Test
    public void authorizeUser_ClientSecretIsNull() throws Exception {
		iamSettings.setClientSecret(null);
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENTSECRET, null, false);
    }

	/**The clientSecret is not configured.
	 * @throws Exception
	 */
	@Test
    public void authorizeUser_ClientSecretIsEmpty() throws Exception {
		iamSettings.setClientSecret("");
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENTSECRET, null, false);
    }

	/**RT was not sure, whether blank is allowed, so we skip this test.
	 * @throws Exception
	 */
	@Ignore
	@Test
    public void authorizeUser_ClientSecretIsBlank() throws Exception {
		iamSettings.setClientSecret(" ");
    	iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENTSECRET, null, false);
    }

	@Test
    public void authorizeUser_IamServerNotExists() throws Exception {
		iamSettings.setIamUrl("http://notExistingServer.com");
    	iamLogin.iamConfigHolder.init(iamSettings);
		
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_SEND_HTTP_REQUEST, null, false);
    }

    @Test
    public void authorizeUser_IamUrlIsMissing() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
    	Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

    	iamSettings.setIamUrl(null);
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (Exception e) {
			assertEquals("wrong message", "The value must not be null or empty string", e.getMessage());
		}
		
//		MyHttpServletRequest myRequest = new MyHttpServletRequest();
//    	myRequest.setRequestURL("https://myrequestUrl.com");
//    	String code = "12345678";
//		myRequest.setParameter(CODE, code);
//		myRequest.setParameter(STATE, stateInUrl);
//		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_URL_MISSING, null, false);
    }

    @Test
    public void authorizeUser_IamUrlIsEmpty() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
    	Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

    	iamSettings.setIamUrl("");
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (Exception e) {
			assertEquals("wrong message", "The value must not be null or empty string", e.getMessage());
		}

//    	MyHttpServletRequest myRequest = new MyHttpServletRequest();
//    	myRequest.setRequestURL("https://myrequestUrl.com");
//    	String code = "12345678";
//		myRequest.setParameter(CODE, code);
//		myRequest.setParameter(STATE, stateInUrl);
//		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_URL_MISSING, null, false);
    }

    @Test
    public void authorizeUser_IamUrlIsBlank() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
    	Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

    	iamSettings.setIamUrl(" ");
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (Exception e) {
			assertEquals("wrong message", "The value must not be null or empty string", e.getMessage());
		}

//    	MyHttpServletRequest myRequest = new MyHttpServletRequest();
//    	myRequest.setRequestURL("https://myRequestUrl.com");
//    	String code = "12345678";
//		myRequest.setParameter(CODE, code);
//		myRequest.setParameter(STATE, stateInUrl);
//		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_URL_MISSING, null, false);
    }

    @Test
    public void authorizeUser_TokenEndpointIsMissing() throws Exception {
    	iamSettings.setTokenEndpoint(null);
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (NullPointerException e) {
			// we cannot do more...
		}

//    	MyHttpServletRequest myRequest = new MyHttpServletRequest();
//    	String code = "12345678";
//		myRequest.setParameter(CODE, code);
//		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_TOKEN_ENDPOINT, null, false);
    }

    @Test
    public void authorizeUser_TokenEndpointIsEmpty() throws Exception {
    	iamSettings.setTokenEndpoint("");
		iamLogin.iamConfigHolder.init(iamSettings);

    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

    	MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = null;
		try {
			verifyLoginResult = iamLogin.loginIam(myRequest);
		} catch (com.nimbusds.oauth2.sdk.SerializeException e) {
			assertEquals("wrong message", "URI is not absolute", e.getMessage());
		}
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_TOKEN_ENDPOINT, null, false);
    }

    @Test
    public void authorizeUser_TokenEndpointIsBlank() throws Exception {
    	iamSettings.setTokenEndpoint(" ");
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (Exception e) {
			assertEquals("wrong message", "java.net.URISyntaxException: Illegal character in path at index 0:  ", e.getMessage());
		}

//    	MyHttpServletRequest myRequest = new MyHttpServletRequest();
//		myRequest.setParameter(CODE, "12345678");
//		myRequest.setParameter(STATE, stateInUrl);
//		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_TOKEN_ENDPOINT, null, false);
    }

	@Test
    public void authorizeUser_IamServerReturns404() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		
		MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
    	String code = "12345678";
		myRequest.setParameter(CODE, code);
		myRequest.setParameter(STATE, stateInUrl);
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_TOKEN_RESPONSE_ERROR, null, false);
    }
	
	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_TokenNotJwt() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		String token = "This response is no JWT token";
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_TOKEN_RESPONSE_PARSE, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_TokenNotJwt_TokenEndpointIsCompleteUrl() throws Exception {  
		String tokenEndpointAsRelativePath = iamSettings.getTokenEndpoint();
		String tokenEndpointAsCompleteUrl = iamUrl + iamSettings.getTokenEndpoint();
		iamSettings.setTokenEndpoint(tokenEndpointAsCompleteUrl);
    	iamLogin.iamConfigHolder.init(iamSettings);
		
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		String token = "This response is no JWT token";
		HttpContext contextGetToken = serverIam.createContext(tokenEndpointAsRelativePath, new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_TOKEN_RESPONSE_PARSE, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

// SSMS doesn't support AccessToken
//	@SuppressWarnings("restriction")
//	@Test
//    public void authorizeUser_AccessTokenCannotBeValidated() throws Exception {	
//    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
//		Map<String, String> queryParams = splitQuery(redirectUrl);
//		String stateInUrl = queryParams.get(STATE);
//		
//		String token = createTokenData(1, nonce, iamUrl, clientId, operator, ks_tenantId, null, false);
//
//		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
//		try {
//			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
//			String code = "12345678";
//			myRequest.setParameter(CODE, code);
//			myRequest.setParameter(STATE, stateInUrl);
//			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(true);
//
//			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
//			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_VERIFY_ACCESS_TOKEN, null, false);
//		} finally {
//			serverIam.removeContext(contextGetToken);
//		}
//    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenIsMissing() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		boolean doNotCreateIdToken = true;
		String token = createTokenData(1, nonce, iamUrl, clientId, operator, ks_tenantId, null, doNotCreateIdToken);

		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_ID_TOKEN, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenIsMissing_TokenEndpointIsCompleteUrl() throws Exception {
		String tokenEndpointAsRelativePath = iamSettings.getTokenEndpoint();
		String tokenEndpointAsCompleteUrl = iamUrl + iamSettings.getTokenEndpoint();
		iamSettings.setTokenEndpoint(tokenEndpointAsCompleteUrl);
    	iamLogin.iamConfigHolder.init(iamSettings);
		
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		
		String token = createTokenData(1, nonce, iamUrl, clientId, operator, ks_tenantId, null, true);

		HttpContext contextGetToken = serverIam.createContext(tokenEndpointAsRelativePath, new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_ID_TOKEN, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	/**Simulate that issuer (iss), audience (aud) or signature does not match.
	 * @throws Exception
	 */
	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenCannotBeValidated() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);

		String token = createTokenData(1, "nonce", iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(true);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_VERIFY_IDENTITY_TOKEN, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenContainsNoOperator() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String missingOperator = null;

		String token = createTokenData(1, "nonce", iamUrl, clientId, missingOperator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_OPERATOR, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenContainsNoTenant() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String missingTenant = null;

		String token = createTokenData(1, "nonce", iamUrl, clientId, operator, missingTenant);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_TENANT, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenContainsInvalidTenant() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String invalidTenant = "invalidTenant";

		String token = createTokenData(1, "nonce", iamUrl, clientId, operator, invalidTenant);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_INVALID_TENANT, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenContainsInvalidNonce() throws Exception {
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String nonceInvalid = "nonceInvalid";

		String token = createTokenData(1, nonceInvalid, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(iamSettings.getTokenEndpoint(), new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_INVALID_NONCE, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

	@SuppressWarnings("restriction")
	@Test
    public void authorizeUser_IdentityTokenContainsInvalidNonce_TokenEndpointIsCompleteUrl() throws Exception {
		String tokenEndpointAsRelativePath = iamSettings.getTokenEndpoint();
		String tokenEndpointAsCompleteUrl = iamUrl + iamSettings.getTokenEndpoint();
		iamSettings.setTokenEndpoint(tokenEndpointAsCompleteUrl);
    	iamLogin.iamConfigHolder.init(iamSettings);
		
    	String redirectUrl = process_setupRedirectUrlToFetchIamAuthorizationCode();
		Map<String, String> queryParams = splitQuery(redirectUrl);
		String stateInUrl = queryParams.get(STATE);
		String nonceInvalid = "nonceInvalid";

		String token = createTokenData(1, nonceInvalid, iamUrl, clientId, operator, ks_tenantId);
		HttpContext contextGetToken = serverIam.createContext(tokenEndpointAsRelativePath, new GetTokenHandler(token));
		try {
			MyHttpServletRequest myRequest = new MyHttpServletRequest(ssmsUrl);
			String code = "12345678";
			myRequest.setParameter(CODE, code);
			myRequest.setParameter(STATE, stateInUrl);
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			VerifyLoginResult verifyLoginResult = iamLogin.loginIam(myRequest);
			validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_INVALID_NONCE, null, false);
		} finally {
			serverIam.removeContext(contextGetToken);
		}
    }

    @Test
    public void setupRedirectUrlToFetchIamAuthorizationCode_success() {
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, true);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamLogin.iamDataManager);
		String expectedRedirectUrl = iamSettings.getIamUrl() + iamSettings.getAuthorizationCodeEndpoint() + "?client_id=" + iamSettings.getClientId() + "&scope=" + iamSettings.getScope().replace(" ", "+") +
				"&response_type=code&response_mode=query&redirect_uri=" + redirect_uri.replace(":", "%3A").replace("/", "%2F") +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();	
		validateUrls(expectedRedirectUrl , verifyLoginResult.getRedirectUrl());
    }

    @Test
    public void setupRedirectUrlToFetchIamAuthorizationCode_success_WithoutNonce() {
		iamSettings.setUseNonce(false);
    	iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, true);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamLogin.iamDataManager);
		String expectedRedirectUrl = iamSettings.getIamUrl() + iamSettings.getAuthorizationCodeEndpoint() + "?client_id=" + iamSettings.getClientId() + "&scope=" + iamSettings.getScope().replace(" ", "+") +
				"&response_type=code&response_mode=query&redirect_uri=" + redirect_uri.replace(":", "%3A").replace("/", "%2F") +
				urlParamsNonceAndState.getStateParam();	
		validateUrls(expectedRedirectUrl , verifyLoginResult.getRedirectUrl());
	}

    @Test
    public void setupRedirectUrlToFetchIamAuthorizationCode_success_ScopeMissing() throws Exception {
    	iamSettings.setScope(null);
    	iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, true);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamLogin.iamDataManager);
		String expectedRedirectUrl = iamSettings.getIamUrl() + iamSettings.getAuthorizationCodeEndpoint() + "?client_id=" + iamSettings.getClientId() +
				"&response_type=code&response_mode=query&redirect_uri=" + redirect_uri.replace(":", "%3A").replace("/", "%2F") +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();	
		validateUrls(expectedRedirectUrl , verifyLoginResult.getRedirectUrl());
	}

    @Test
    public void setupRedirectUrlToFetchIamAuthorizationCode_success_ScopeEmpty() {
    	iamSettings.setScope("");
    	iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, true);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamLogin.iamDataManager);
		String expectedRedirectUrl = iamSettings.getIamUrl() + iamSettings.getAuthorizationCodeEndpoint() + "?client_id=" + iamSettings.getClientId() +
				"&response_type=code&response_mode=query&redirect_uri=" + redirect_uri.replace(":", "%3A").replace("/", "%2F") +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();	
		validateUrls(expectedRedirectUrl , verifyLoginResult.getRedirectUrl());
    }

	@Test
    public void setupRedirectUrlToFetchIamAuthorizationCode_success_ScopeBlank() {
		iamSettings.setScope(" ");
		iamLogin.iamConfigHolder.init(iamSettings);
	
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, true);
	
		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamLogin.iamDataManager);
		String expectedRedirectUrl = iamSettings.getIamUrl() + iamSettings.getAuthorizationCodeEndpoint() + "?client_id=" + iamSettings.getClientId() +
				"&response_type=code&response_mode=query&redirect_uri=" + redirect_uri.replace(":", "%3A").replace("/", "%2F") +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();	
		validateUrls(expectedRedirectUrl , verifyLoginResult.getRedirectUrl());
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_IamUrlMissing() {
		iamSettings.setIamUrl(null);
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "The value must not be null or empty string", e.getMessage());
		}
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_IamUrlEmpty() {
		iamSettings.setIamUrl("");
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "The value must not be null or empty string", e.getMessage());
		}
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_IamUrlBlank() {
		iamSettings.setIamUrl(" ");
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "The value must not be null or empty string", e.getMessage());
		}
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_ClientIdMissing() {
		iamSettings.setClientId(null);
    	iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENT_ID, null, false);
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_ClientIdEmpty() {
		iamSettings.setClientId("");
    	iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENT_ID, null, false);
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_ClientIdBlank() {
		iamSettings.setClientId(" ");
    	iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_CLIENT_ID, null, false);
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_AuthorizationEndpointMissing() {
		iamSettings.setAuthorizationCodeEndpoint(null);
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (NullPointerException e) {
			// we cannot do more...
		}

//		try {
//			iamLogin.loginIam(request);
//			fail("Exception expected");
//		} catch (NullPointerException e) {
//			e.printStackTrace();
//		}
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_AuthorizationEndpointEmpty() {
		iamSettings.setAuthorizationCodeEndpoint("");
		iamLogin.iamConfigHolder.init(iamSettings);

		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_AUTHORIZATION_CODE_ENDPOINT, null, false);
	}

	@Test
	public void setupRedirectUrlToFetchIamAuthorizationCode_AuthorizationEndpointBlank() {
		iamSettings.setAuthorizationCodeEndpoint(" ");
		try {
			iamLogin.iamConfigHolder.init(iamSettings);
			fail("IllegalArgumentException expected");
		} catch (Exception e) {
			assertEquals("wrong message", "java.net.URISyntaxException: Illegal character in path at index 0:  ", e.getMessage());
		}

//		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
//		validateVerifyLoginResult(verifyLoginResult, true, false, ErrorCode.IAM_MISSING_AUTHORIZATION_CODE_ENDPOINT, null, false);
	}

	private void validateVerifyLoginResult(VerifyLoginResult verifyLoginResult, boolean isIam, boolean isVerified, boolean redirectUrlMustBeSet) {
		validateVerifyLoginResult(verifyLoginResult, isIam, isVerified, ErrorCode.NO_ERROR, null, redirectUrlMustBeSet);
	}

	private void validateVerifyLoginResult(VerifyLoginResult verifyLoginResult, boolean isIam, boolean isVerified, VerifyLoginResult.ErrorCode errorCode,
			String errorDetails, boolean redirectUrlMustBeSet) {
		assertEquals("wrong isIam", isIam, verifyLoginResult.isIamLogin());
		assertEquals("wrong isVerified", isVerified, verifyLoginResult.isVerified());
		assertEquals("wrong errorCode", errorCode, verifyLoginResult.getErrorCode());
		assertEquals("wrong ErrorDetails", errorDetails, verifyLoginResult.getErrorDetails());
		if (redirectUrlMustBeSet) {
			assertNotNull("redirectUrl must be set", verifyLoginResult.getRedirectUrl());
		} else {
			assertNull("redirectUrl must not be set", verifyLoginResult.getRedirectUrl());
		}
	}

	private String createTokenData(Integer expiryDelayInMinutes, String nonce, String iamUrl, String clientId, String operator, String ks_tenantId) {
		return createTokenData(expiryDelayInMinutes, nonce, iamUrl, clientId, operator, ks_tenantId, null, false, null);
	}

	private String createTokenData(Integer expiryDelayInMinutes, String nonce, String iamUrl, String clientId,
			String operator, String ks_tenantId, String tokenBody, boolean ignoreIdToken) {
		return createTokenData(expiryDelayInMinutes, nonce, iamUrl, clientId, operator, ks_tenantId, tokenBody,
				ignoreIdToken, null);
	}

	public static String createTokenData(Integer expiryDelayInMinutes, String nonce, String iamUrl, String clientId, String operator,
			String ks_tenantId, String tokenBody, boolean ignoreIdToken, Integer tokenStructureLength) {
		String id_token = null;

		if (ignoreIdToken == false) {
			String id_tokenBody = null;

			if (tokenBody != null) {
				id_tokenBody = tokenBody;
			} else {

				String jwtToken  = "{";

				if (clientId !=null) {
					jwtToken += "\"aud\":\"" + clientId + "\",";
				}

				jwtToken += "\"auth_time\":1584360981,";

				if (iamUrl != null) {
					jwtToken += "\"iss\":\"" + iamUrl + "\",";
				}

				if (operator != null) {
					jwtToken += "\"SSMS_Operatorname\":\"" + operator + "\",";
				}

				if(ks_tenantId != null){
					jwtToken += "\"SSMS_ks_tenantId\":\"" + ks_tenantId + "\",";
				}

				if (expiryDelayInMinutes != null) {
					Calendar now = GregorianCalendar.getInstance();
					now.add(Calendar.MINUTE, expiryDelayInMinutes);

					jwtToken += "\"exp\":" + now.getTimeInMillis()/1000 + ",";
				}

				jwtToken += "\"iat\":1584362000,";

				if (nonce != null) {
					jwtToken += "\"nonce\":\"" + nonce + "\",";
				}

				jwtToken += "\"sub\":\"testuser\"";
				jwtToken += "}";

				java.util.Base64.Encoder encoder = java.util.Base64.getUrlEncoder();
				id_tokenBody = new String(encoder.encode(jwtToken.getBytes()));
			}

			if (tokenStructureLength == null) {
				tokenStructureLength = 3; // the correct structure size of the token
			}

			id_token = "";

			if (tokenStructureLength > 0) {
				id_token += "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.";
			}

			if (tokenStructureLength > 1) {
				id_token += id_tokenBody;
			}

			if (tokenStructureLength > 2) {
				id_token += ".BmSjwB-RDFUI-v9rYB0MrA7mFHLZ0JsLPIiegyxrf54";
			}

			if (tokenStructureLength > 3) {
				id_token += ".BmSjwB-RDFUI-v9rYB0MrA7mFHLZ0JsLPIiegyxrf54";
			}
		}

		String tokenData = "{\"access_token\":\"rpdPy2j-WioxzmgaLo5nwTa-OJQ~-uBqLN_pHSXFursSMVllphARzR-jyiDqGVKQcN1g\",\"refresh_token\":\"5apgG4k-Ni_rVtCTsTt262eqx8o~SddcvY9J2B9O62dVEEyaU1OEjDfkiOyarcxBO-hc\",\"scope\":\"openid\",";
//		String tokenData = "{\"access_token\":\"eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJYd0c4STNKeFZRekFZOFhaRURWVDdHVnd2RjZIU0F2NlR3cGJlOWs3ZldVIn0.eyJleHAiOjE3MTM4ODA3MjQsImlhdCI6MTcxMzg4MDQyNCwiYXV0aF90aW1lIjoxNzEzODgwNDI0LCJqdGkiOiI3Mzc3ZmY5ZS1jNDFlLTQ1NTMtYmY5MS05NTYyYjhiNjQ2YWYiLCJpc3MiOiJodHRwczovL2tleWNsb2FrLnFhOjg0NDMvcmVhbG1zL1NTTVMiLCJhdWQiOiJhY2NvdW50Iiwic3ViIjoiOTJjNjljM2MtNjg4MC00MDRkLWI2MjItOGIxZDQwMDk0MDljIiwidHlwIjoiQmVhcmVyIiwiYXpwIjoic3Ntc19kZXZzX2pmIiwibm9uY2UiOiJ6NDZERDgwVk5qakpMems0VmtDUWJuU2lKVkVyWldlSE1JR1JWTDBwcm4zZXdxOENnQjVXcFB3eVg5WkNQSUZjIiwic2Vzc2lvbl9zdGF0ZSI6ImYxNzMwNjdiLWY0ZmEtNDk3MS04MjE4LTJmNzUwMWU4ZmVkNCIsImFjciI6IjEiLCJyZWFsbV9hY2Nlc3MiOnsicm9sZXMiOlsib2ZmbGluZV9hY2Nlc3MiLCJkZWZhdWx0LXJvbGVzLXNzbXMiLCJ1bWFfYXV0aG9yaXphdGlvbiJdfSwicmVzb3VyY2VfYWNjZXNzIjp7ImFjY291bnQiOnsicm9sZXMiOlsibWFuYWdlLWFjY291bnQiLCJtYW5hZ2UtYWNjb3VudC1saW5rcyIsInZpZXctcHJvZmlsZSJdfX0sInNjb3BlIjoib3BlbmlkIHByb2ZpbGUgZW1haWwiLCJzaWQiOiJmMTczMDY3Yi1mNGZhLTQ5NzEtODIxOC0yZjc1MDFlOGZlZDQiLCJTU01TX2tzX3RlbmFudElkIjoiTWFzdGVyRnJhbmsiLCJlbWFpbF92ZXJpZmllZCI6ZmFsc2UsIlNTTVNfT3BlcmF0b3JuYW1lIjoiaWFtX29wZXJhdG9yX21hc3Rlcl9qZiIsInByZWZlcnJlZF91c2VybmFtZSI6ImlhbV9vcGVyYXRvcl9tYXN0ZXJfamYiLCJnaXZlbl9uYW1lIjoiIiwiZmFtaWx5X25hbWUiOiIifQ.qa1Xr-Al0pT-pCApqN81fUqUuSVUgejMzPZa5ZqTxZB9JbtdXcbOFtkHkLjCgXA4eiYNqsAQnTBYndHWrZs2ssvyzr3bmsN2rmByBD4qr-pRdbe0Njt50eL7qIbFApLnMJh7qwtW3sBwndbvTGuKgL1SHUZLd-rXujESAth9tsJ1a2jdb82u5y1pmzK5mKbs7pBMiO0kLCykKDU66hcof5S9I5BdSmMha8EhET5bypnKjq5PIWRX5w5hzHaJXTT-BLfF2j95y_YvfMJePTbF6yFSZsT5-QgxYmaTokYL2Z7_HzMKakIgE4FmEdnmayKQq8Twen8ziNSZS-YPlJ8csw\",\"refresh_token\":\"5apgG4k-Ni_rVtCTsTt262eqx8o~SddcvY9J2B9O62dVEEyaU1OEjDfkiOyarcxBO-hc\",\"scope\":\"openid\",";

		if (id_token != null) {
			tokenData += "\"id_token\":\"" + id_token + "\",";
		}

		tokenData += "\"token_type\":\"bearer\",\"expires_in\":179}";

		return tokenData;
	}

	private static Map<String, String> splitQuery(String urlString) throws Exception {
		URL url = new URL(urlString);
	    Map<String, String> query_pairs = new HashMap<String, String>();
	    String query = url.getQuery();
	    String[] pairs = query.split("&");
	    for (String pair : pairs) {
	        int idx = pair.indexOf("=");
//	        query_pairs.put(URLDecoder.decode(pair.substring(0, idx), "UTF-8"), URLDecoder.decode(pair.substring(idx + 1), "UTF-8"));
	        query_pairs.put(pair.substring(0, idx), pair.substring(idx + 1));
	    }
	    return query_pairs;
	}

	private static void validateUrls(String expectedRedirectUrl, String redirectUrl) {
		assertEquals("RedirectURL is wrong.\nexpected=" + expectedRedirectUrl + "\nfound   =" + redirectUrl, UrlComparer.OK, UrlComparer.urlsMatch(expectedRedirectUrl, redirectUrl));
	}

    /**IamLogin.setupRedirectUrlToFetchIamAuthorizationCode is processed.
     */
    private String process_setupRedirectUrlToFetchIamAuthorizationCode() throws Exception {
    	return process_setupRedirectUrlToFetchIamAuthorizationCode(true);
    }

    /**IamLogin.setupRedirectUrlToFetchIamAuthorizationCode is processed. 
     */
    private String process_setupRedirectUrlToFetchIamAuthorizationCode(boolean urlContainsNonce) throws Exception {
		VerifyLoginResult verifyLoginResult = iamLogin.loginIam(request);
		validateVerifyLoginResult(verifyLoginResult, true, false, true);
		String redirectUrl = verifyLoginResult.getRedirectUrl();
		
		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamLogin.iamDataManager);
		String expectedRedirectUrl = iamSettings.getIamUrl() + iamSettings.getAuthorizationCodeEndpoint() + "?client_id=" + iamSettings.getClientId() + "&scope=" + iamSettings.getScope().replace(" ", "+") +
				"&response_type=code&response_mode=query&redirect_uri=" + redirect_uri.replace(":", "%3A").replace("/", "%2F") + (urlContainsNonce ? urlParamsNonceAndState.getNonceParam() : "") + urlParamsNonceAndState.getStateParam();	
		validateUrls(expectedRedirectUrl , verifyLoginResult.getRedirectUrl());
		return redirectUrl;
	}

    @SuppressWarnings("restriction")
	static class GetTokenHandler implements HttpHandler {
		private static String response = "";

    	public GetTokenHandler(String response) {
			super();
			GetTokenHandler.response = response;
		}

        @Override
        public void handle(HttpExchange he) throws IOException {
    		BufferedReader inps = new BufferedReader(new InputStreamReader(he.getRequestBody(), "utf-8"));
    		String line = inps.readLine(); // could be used in further tests to validate the input data
    		he.getResponseHeaders().set("Content-Type", "application/json"); // nimbusds requires, that this header is set.
            he.sendResponseHeaders(200, response.length());
            OutputStream os = he.getResponseBody();
			os.write(response.getBytes());
            os.close();
        }
    }
}
