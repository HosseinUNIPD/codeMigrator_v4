package com.kobil.ssms.kernel.logic.logic.iam;

import java.io.IOException;
import java.io.Serializable;
import java.net.URI;
import java.net.URISyntaxException;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult;
import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.ManagementLoginResult;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.util.RandomUtils;
import com.kobil.utils.string.StringUtils;
import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.oauth2.sdk.AccessTokenResponse;
import com.nimbusds.oauth2.sdk.AuthorizationCode;
import com.nimbusds.oauth2.sdk.AuthorizationCodeGrant;
import com.nimbusds.oauth2.sdk.AuthorizationRequest;
import com.nimbusds.oauth2.sdk.AuthorizationResponse;
import com.nimbusds.oauth2.sdk.AuthorizationSuccessResponse;
import com.nimbusds.oauth2.sdk.ErrorObject;
import com.nimbusds.oauth2.sdk.ParseException;
import com.nimbusds.oauth2.sdk.ResponseMode;
import com.nimbusds.oauth2.sdk.ResponseType;
import com.nimbusds.oauth2.sdk.Scope;
import com.nimbusds.oauth2.sdk.TokenRequest;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.oauth2.sdk.auth.ClientAuthentication;
import com.nimbusds.oauth2.sdk.auth.ClientSecretBasic;
import com.nimbusds.oauth2.sdk.auth.Secret;
import com.nimbusds.oauth2.sdk.http.HTTPRequest;
import com.nimbusds.oauth2.sdk.http.HTTPResponse;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.State;
import com.nimbusds.oauth2.sdk.token.AccessToken;
import com.nimbusds.oauth2.sdk.token.Tokens;
import com.nimbusds.openid.connect.sdk.OIDCTokenResponseParser;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;

/**
 * IAM login logic. 
 * 
 * @author Roman Trenda / Joachim Frank
 *
 */
@Named("iamLogin")
@SessionScoped
public class IamLogin implements Serializable {
	
	private static final long serialVersionUID = -1607485666935284248L;

	private static final Logger logger = LogManager.getLogger(IamLogin.class);
 
	/**Fix endpoint to which IAM will redirect the browser, when an authorization code was created.
	 * <br> ML instructed, that the redirection must ALWAYS contain a tenantId. These possible URL must be configured at IAM as 'valid redirection URLs'.
	 */
	private static final String OIDC_REDIRECT_TARGET = "/oidcRedirect?ks_tenantId=%s";

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	RoleCertificateManager roleCertificateManager;

	@Inject
	TenantContext tenantCtx;

	@Inject
	IamDataManager iamDataManager;

	@Inject
	IamConfigHolder iamConfigHolder;

    @Inject
    TokenVerifier tokenVerifier;

	ManagementLoginResult mgtLoginResult = null;

	/**
	 * Reset all IAM login data.
	 */
	@PostConstruct
	public void resetIamLoginResult() {
		mgtLoginResult = null;
	}

	/**
	 * Executes the IAM login steps.
	 * 
	 * @param httpServletRequest
	 * 
	 * @return
	 */
	public VerifyLoginResult loginIam(HttpServletRequest httpServletRequest) {
		
		// check if the request contains an error or authorization code
		String error = httpServletRequest.getParameter("error");
		String code = httpServletRequest.getParameter("code");

		try {
			// when we get neither a code nor an error, it's the first SSMS call and we have to redirect to the IAM
			if (code == null && error == null) {
				return setupRedirectUrlToFetchIamAuthorizationCode(httpServletRequest);
			}

			// when we get a authorization code, we have to retrieve the JWT token and validate its content
			if (code != null) {
				return authorizeUser(httpServletRequest);
			}
		} catch (IamException e) {
			logger.warn("IAM login failed with error code " + e.getErrorCode()
					+ (e.getOperatorName() == null ? "" : " for operator " + e.getOperatorName()) + ".");
			return new VerifyLoginResult(true, false, e.getOperatorName(), e.getErrorCode());
		}
		
		// so we got an error, login failed
		logger.info("IAM login failed with error " + error);
		
		return new VerifyLoginResult(true, false, VerifyLoginResult.ErrorCode.IAM_ERROR, error);
	}

	/**
	 * Compose an URI, that will redirect the browser to IAM.
	 * <br>Note: IAM will create the authorizationCode and then will redirect the browser back to SSMS (the according URL contains the code).
	 * 
	 * @param httpServletRequest
	 * @return VerifyLoginResult containing the redirection URL to forward the browser to IAM.
	 * @throws IamException in case of an error
	 */
	private VerifyLoginResult setupRedirectUrlToFetchIamAuthorizationCode(HttpServletRequest httpServletRequest) throws IamException {
		ClientID clientId = getClientId();

		Scope scope = getScope();

		String urlCodeEndpoint = getUrlCodeEndpoint();

		String iamNonce = null;
		if (iamConfigHolder.isUseNonce(tenantCtx.getTenantId())) {
			iamNonce = RandomUtils.generateRandomAlphaNumericString(64);
			logger.info("Nonce set to: " + iamNonce.toString());
		}

		OidcAuthInfo authInfo = iamDataManager.newState();
		logger.info("state created: " + authInfo.getState().getValue());
        authInfo.setTargetUrl(httpServletRequest.getRequestURL().toString());
        authInfo.setTargetQueryParameters(httpServletRequest.getQueryString());
        authInfo.setRedirectUri(determineRedirectUri(httpServletRequest, tenantCtx.getTenantId()));
        authInfo.setNonce(iamNonce);

		AuthorizationRequest authRequest = prepareAuthorizationRequest(urlCodeEndpoint, scope,
				authInfo.getState(), authInfo.getRedirectUri(), clientId, iamNonce);

		String redirectTo = authRequest.toURI().toString();
		logger.info("redirectTo=" + redirectTo);
		return new VerifyLoginResult(true, false, redirectTo);
	}

	private ClientID getClientId() throws IamException {
		String strClientId = iamConfigHolder.getClientId(tenantCtx.getTenantId());
		if (strClientId == null || strClientId.trim().isEmpty()) {
			logger.info("IAM login failed, no client ID set.");
			throw new IamException(ErrorCode.IAM_MISSING_CLIENT_ID);
		}
		return new ClientID(strClientId);
	}

	private Scope getScope() throws IamException {
		String strScope = iamConfigHolder.getScope(tenantCtx.getTenantId());
		if (strScope != null && strScope.trim().isEmpty() == false) {
			Scope scope = new Scope(strScope);
			logger.info("Scope set to: " + scope.toString());
			return scope;
		}
		return null;
	}

	private String getUrlCodeEndpoint() throws IamException {
		String authorizationCodeEndpoint = iamConfigHolder.getAuthorizationCodeEndpoint(tenantCtx.getTenantId()).toString();
		if (authorizationCodeEndpoint == null || authorizationCodeEndpoint.trim().isEmpty()) {
			logger.info("IAM login failed, no authorization code endpoint set.");
			throw new IamException(ErrorCode.IAM_MISSING_AUTHORIZATION_CODE_ENDPOINT);
		}

		String urlCodeEndpoint = authorizationCodeEndpoint;
		if (authorizationCodeEndpoint.startsWith("/")) {
			String iamUrl = getIAMUrl();
			if (iamUrl == null || iamUrl.trim().isEmpty()) {
				logger.info("IAM login failed, no IAM URL set.");
				throw new IamException(ErrorCode.IAM_URL_MISSING);
			}
			urlCodeEndpoint = iamUrl + urlCodeEndpoint;
		}
		logger.info("urlCodeEndpoint: " + urlCodeEndpoint);
		return urlCodeEndpoint;
	}

	/**
	 * Get a JWT token from IAM and validate it.
	 * <br>Note: IAM created an authorization code and sent to SSMS by redirecting the browser. SSMS will send the code to IAM, which then creates a JWT.
	 * 
	 * @param httpServletRequest
	 * @return VerifyLoginResult, containing the result of the token verification.
	 * @throws IamException in case of an error
	 */
	private VerifyLoginResult authorizeUser(HttpServletRequest httpServletRequest) throws IamException {
		AuthorizationSuccessResponse authSuccessResponse = getAuthorizationSuccessResponse(httpServletRequest);

		OidcAuthInfo oidcAuthInfo = getAndValidateIamState(authSuccessResponse);

        AuthorizationCodeGrant codeGrant = getAuthorizationCodeGrant(authSuccessResponse, oidcAuthInfo.getRedirectUri());

        ClientAuthentication clientAuth = setupClientAuthentication();

		String strTokenEndpoint = getTokenEndpoint();

        TokenResponse tokenResponse = getTokenFromIam(strTokenEndpoint, clientAuth, codeGrant);

        Tokens tokens = getTokens(tokenResponse);

        // It was decided to NOT validate the AccessToken until a customer requires the validation.
        // validateAccessToken(tokens.getAccessToken());

        IDTokenClaimsSet idTokenClaimsSet = validateIdentityToken(tokens.toOIDCTokens().getIDToken());

        String operatorName = getOperatorName(idTokenClaimsSet);

        validateTenantId(idTokenClaimsSet, operatorName);

        if (iamConfigHolder.isUseNonce(tenantCtx.getTenantId())) {
        	validateNonce(idTokenClaimsSet, operatorName, oidcAuthInfo.getNonce());
        }

		mgtLoginResult = roleCertificateManager.verifyManagementLoginWithIam(operatorName);
        boolean successfulLogin = mgtLoginResult.isSuccessfulLogin();
        if (successfulLogin == false) {
    		return new VerifyLoginResult(true, false, VerifyLoginResult.ErrorCode.IAM_INVALID_OPERATOR);
        }

        URI targetUri = relativizeTargetURL(oidcAuthInfo, httpServletRequest);
		return new VerifyLoginResult(true, successfulLogin, targetUri);
	}

	private URI relativizeTargetURL(OidcAuthInfo authInfo, HttpServletRequest httpServletRequest) throws IamException {
		try {
			URI originalTarget = null;
			if (authInfo.getTargetQueryParameters() != null) {
			    originalTarget = new URI(String.format("%s?%s", authInfo.getTargetUrl(), authInfo.getTargetQueryParameters()));
			} else {
			    originalTarget = new URI(authInfo.getTargetUrl());
			}
			logger.info("Original target: '{}'", originalTarget);

			URI baseTarget = new URI(httpServletRequest.getRequestURL().toString()).resolve(new URI(httpServletRequest.getContextPath()));
			logger.info("Base target: '{}'", baseTarget);
	        URI relativizedTarget = baseTarget.relativize(originalTarget);
	        logger.info("Relativized target: '{}'", relativizedTarget);

	        return relativizedTarget;
		} catch (URISyntaxException e) {
			logger.warn("Relativizing targetURL failed.", e);
			throw new IamException(ErrorCode.IAM_RELATIVIZE_TARGET_URL);
		}
	}

	private AuthorizationSuccessResponse getAuthorizationSuccessResponse(HttpServletRequest httpServletRequest) throws IamException {
		// Note: the received HttpServletRequest reads https://frank-tp:8443/ssms-gui/oidcRedirect?ks_tenantId=Tenant1&state=x3GER5CMnov14vVUJ0vHm_ferMnVXTorX6yNwRLGz7c&session_state=6a3f89ff-8ddd-46a0-9b35-8c643b7737ce&code=d47fe248-a58a-43fe-9320-a028ded4e561.6a3f89ff-8ddd-46a0-9b35-8c643b7737ce.1d168fe7-9933-4877-84d5-b8a89cbf06ee
		// AuthorizationResponse.parse(uri) parses to a AuthorizationResponse, which contains the state and a redirectURI (reading https://frank-tp:8443/ssms-gui/oidcRedirect)
		
		try {
			URI uri = resolveUri(httpServletRequest);
			AuthorizationResponse authorizationResponse = AuthorizationResponse.parse(uri);
	        if (authorizationResponse.indicatesSuccess() == false) {
	            logger.warn("Received error instead of code: '{}'", authorizationResponse.toErrorResponse().getErrorObject());
	            throw new IamException(ErrorCode.IAM_AUTH_RESPONSE_WITH_ERROR);
	        }
	        return authorizationResponse.toSuccessResponse();
		} catch (ParseException e) {
			logger.warn("Evaluating AuthorizationResponse failed.", e);
			throw new IamException(ErrorCode.IAM_AUTH_RESPONSE_EVALUATE);
		}
	}

	private String getState(AuthorizationSuccessResponse authSuccessResponse) throws IamException {
		State state = authSuccessResponse.getState();
		if (state == null) {
			logger.info("No state was provided in AuthorizationResponse.");
			throw new IamException(ErrorCode.IAM_MISSING_STATE);
		}
		String stateReceived = state.getValue();
		logger.info("stateReceived=" + stateReceived);
		return stateReceived;
	}

	private AuthorizationCodeGrant getAuthorizationCodeGrant(AuthorizationSuccessResponse authSuccessResponse, URI uriUsedForAuthorisationRequestToIam) throws IamException {
		logger.info("uriUsedForAuthorisationRequestToIam: " + uriUsedForAuthorisationRequestToIam);
		AuthorizationCode code = authSuccessResponse.getAuthorizationCode();
        return new AuthorizationCodeGrant(code, uriUsedForAuthorisationRequestToIam);
	}

	/**AuthorizationSuccessResponse contains a state. Validate that SSMS knows this state. It must exist in a map.
	 * @param authSuccessResponse 
	 * @param state
	 * @return return the OidcAuthInfo (stored in map)
	 * @throws IamException
	 */
	private OidcAuthInfo getAndValidateIamState(AuthorizationSuccessResponse authSuccessResponse) throws IamException {
		String state = getState(authSuccessResponse);
		OidcAuthInfo oidcAuthInfo = iamDataManager.removeFromNonceMap(state);
		if (oidcAuthInfo == null) {
			logger.info("Provided state was unknown: " + state);
			throw new IamException(ErrorCode.IAM_UNKNOWN_STATE);
		}
		return oidcAuthInfo;
	}

	private ClientAuthentication setupClientAuthentication() throws IamException {
        String strClientId = iamConfigHolder.getClientId(tenantCtx.getTenantId());
		if (strClientId == null || strClientId.trim().isEmpty()) {
			logger.info("IAM login failed, no clientSecret set.");
			throw new IamException(ErrorCode.IAM_MISSING_CLIENT_ID);
		}
		ClientID clientId = new ClientID(strClientId);
		logger.info("clientId: " + clientId.getValue());

		String clientSecret = iamConfigHolder.getClientSecret(tenantCtx.getTenantId());
		if (clientSecret == null || clientSecret.isEmpty()) {
			logger.info("IAM login failed, no clientSecret set.");
			throw new IamException(ErrorCode.IAM_MISSING_CLIENTSECRET);
		}
		return new ClientSecretBasic(clientId, new Secret(clientSecret));
	}

	private String getTokenEndpoint() throws IamException {
		URI uriTokenEndpoint = iamConfigHolder.getTokenEndpoint(tenantCtx.getTenantId());
		if (uriTokenEndpoint == null) {
			logger.info("IAM login failed, no token endpoint set.");
			throw new IamException(ErrorCode.IAM_MISSING_TOKEN_ENDPOINT);
		}
		String tokenEndpoint = uriTokenEndpoint.toString();
		String strTokenEndpoint = tokenEndpoint;
		if (tokenEndpoint.startsWith("/")) {
			String iamUrl = getIAMUrl();
			if (iamUrl == null || iamUrl.trim().isEmpty()) {
				logger.info("IAM login failed, no IAM URL set.");
				throw new IamException(ErrorCode.IAM_URL_MISSING);
			}
			strTokenEndpoint = iamUrl + tokenEndpoint;
		}
		logger.info("strTokenEndpoint: " + strTokenEndpoint);
		return strTokenEndpoint;
	}

	private TokenResponse getTokenFromIam(String strTokenEndpoint, ClientAuthentication clientAuth,	AuthorizationCodeGrant codeGrant) throws IamException {
		HTTPRequest httpRequest = null;
        try {
        	TokenRequest tokenRequest = new TokenRequest(new URI(strTokenEndpoint), clientAuth, codeGrant);
			httpRequest = tokenRequest.toHTTPRequest();
		} catch (URISyntaxException e) {
			logger.warn("Creation of HTTPRequest failed.", e);
			throw new IamException(ErrorCode.IAM_CREATE_HTTP_REQUEST);
		}
        httpRequest.setConnectTimeout(iamConfigHolder.getConnectTimeout(tenantCtx.getTenantId()));
        httpRequest.setReadTimeout(iamConfigHolder.getSocketTimeout(tenantCtx.getTenantId()));

        HTTPResponse httpResponse = null;
        logger.info("sending to IAM-server: url=" + httpRequest.getURL() + "; body=" + replaceHalfCodeWithStars(httpRequest.getBody(), codeGrant.getAuthorizationCode().getValue()));
		try {
			httpResponse = httpRequest.send();
		} catch (IOException e) {
			logger.warn("IAM login failed, could not get token from IAM", e);
			throw new IamException(ErrorCode.IAM_SEND_HTTP_REQUEST);
		}

		TokenResponse tokenResponse = null;
		try {
			tokenResponse = OIDCTokenResponseParser.parse(httpResponse);
		} catch (ParseException e) {
			logger.warn("IAM login failed, could not parse httpResponse: statusCode=" + httpResponse.getStatusCode() + "; headers=" + httpResponse.getHeaderMap()+ "; body=" + httpResponse.getBody(), e);
			throw new IamException(ErrorCode.IAM_TOKEN_RESPONSE_PARSE);
		}
        if (tokenResponse.indicatesSuccess() == false) {
			ErrorObject errorObject = tokenResponse.toErrorResponse().getErrorObject();
			logger.info("Error IAM tokenResponse: HTTPStatusCode=" + errorObject.getHTTPStatusCode() + "; Description=" + errorObject.getDescription() + "; Code=" + errorObject.getCode());
			throw new IamException(ErrorCode.IAM_TOKEN_RESPONSE_ERROR);
        }
        logger.info("JTWs successfully received");
		return tokenResponse;
	}

	private Tokens getTokens(TokenResponse tokenResponse) {
        AccessTokenResponse accessTokenResponse = tokenResponse.toSuccessResponse();
        logger.info("AccessTokenResponse: '{}'", accessTokenResponse.toJSONObject().toJSONString());
        return accessTokenResponse.getTokens();
	}

    /**Parses and processes the specified JWT.
     * <br>see https://connect2id.com/products/nimbus-jose-jwt/examples/validating-jwt-access-tokens
     * @param accessToken
	 * @throws IamException
	 */
	private void validateAccessToken(AccessToken accessToken) throws IamException {
		if (accessToken == null) {
	    	logger.info("AccessToken is null");
	    	throw new IamException(ErrorCode.IAM_MISSING_ACCESS_TOKEN);
	    }
        logger.info("AccessToken={}", accessToken.toJSONString());
        JWTClaimsSet jwtClaimsSet = tokenVerifier.validateAccessToken(tenantCtx.getTenantId(), accessToken);
        logger.info("AccessToken claims: " + (jwtClaimsSet == null ? "<not set>" : jwtClaimsSet));
	}

    /**see https://connect2id.com/blog/how-to-validate-an-openid-connect-id-token
     * The validator performs the following operations internally:
     * <br>- Checks if the ID token JWS algorithm matches the expected one.
     * <br>- Checks the ID token signature (or HMAC) using the provided key material (from the JWK set URL or the client secret).
     * <br>- Checks if the ID token issuer (iss) matches the IdP and audience (aud) matches the client_id.
     * <br>- Checks if the ID token is within the specified validity window (between the given issue time and expiration time, given a 1 minute leeway to accommodate clock skew).
     * <br>- Check the nonce value if one is expected.
     * <br>If all checks pass the ID token claims set is returned.
     * @param identityToken
     * @return ID token claims set
	 * @throws IamException
	 */
	private IDTokenClaimsSet validateIdentityToken(JWT identityToken) throws IamException {
        if (identityToken == null) {
        	logger.info("IdentityToken is null");
        	throw new IamException(ErrorCode.IAM_MISSING_ID_TOKEN);
        }
        IDTokenClaimsSet idTokenClaimsSet = tokenVerifier.validateIdentityToken(tenantCtx.getTenantId(), identityToken);
        logger.info("IdentityToken claims: " + (idTokenClaimsSet == null ? "<not set>" : idTokenClaimsSet));
		return idTokenClaimsSet;
	}

	private String getOperatorName(IDTokenClaimsSet idTokenClaimsSet) throws IamException {
        String operatorName = idTokenClaimsSet.getStringClaim("SSMS_Operatorname");
        if (operatorName == null) {
        	logger.info("IAM login failed, missing claim SSMS_operator.");
        	throw new IamException(ErrorCode.IAM_MISSING_OPERATOR);
        }
        logger.info("operatorName provided as: " + operatorName);
		return operatorName;
	}

	private void validateTenantId(IDTokenClaimsSet idTokenClaimsSet, String operatorName) throws IamException {
		String ks_tenantId = idTokenClaimsSet.getStringClaim("SSMS_ks_tenantId");
		if (ks_tenantId == null) {
			logger.info("IAM login failed, missing claim SSMS_ks_tenantId.");
			throw new IamException(ErrorCode.IAM_MISSING_TENANT, operatorName);
		}

		// tenant has to match the tenant information from the token
		if (ks_tenantId.equals(tenantCtx.getTenantId()) == false) {
			logger.info(()->String.format("IAM login failed for '%s', claim SSMS_ks_tenantId '%s' does not match current tenantId '%s'.", operatorName, ks_tenantId, tenantCtx.getTenantId()));
			throw new IamException(ErrorCode.IAM_INVALID_TENANT, operatorName);
		}
	}

	private void validateNonce(IDTokenClaimsSet idTokenClaimsSet, String operatorName, String expectedNonce) throws IamException {
    	String nonce = idTokenClaimsSet.getStringClaim("nonce");
    	if (nonce == null) {
        	logger.info("IAM login failed, missing nonce from IAM.");
        	throw new IamException(ErrorCode.IAM_MISSING_NONCE, operatorName);
    	}

        if (expectedNonce == null || expectedNonce.equals(nonce) == false) {
        	logger.info("IAM login failed, invalid nonce: expected=" + expectedNonce + "; received=" + nonce);
        	throw new IamException(ErrorCode.IAM_INVALID_NONCE, operatorName);
        }
	}

	/**
	 * Get the IAM login result. 
	 * 
	 * @return	The result of the IAM login process.
	 */
	public ManagementLoginResult getMgtLoginResult() {
		return mgtLoginResult;
	}
	
	/**
	 * Is the IAM login process finished ?
	 * 
	 * @return	true, if the IAM login process is finished, else false.
	 */
	public boolean isIamLoginFinished( ) {
		return (mgtLoginResult != null);
	}

	/**
	 * Change ${tenantId} with Current tenant
	 *
	 * @return	Full IAM Url after change it.
	 * @throws IamException 
	 */
	private String getIAMUrl() throws IamException {
		String iamURL = iamConfigHolder.getIamUrl(tenantCtx.getTenantId()).toString();
		if(iamURL != null) {
			iamURL = iamURL.replace("${tenantId}", tenantCtx.getTenantId());
			logger.info("iamURL= {}", iamURL);
		}
		return iamURL;
	}

    /**
     * @param endPoint
     * @param scope
     * @param state
     * @param uriRedirectBack After IAM created the authorization code it will redirect the browser back to this URI (this is the SSMS).
     * @param clientId
     * @param nonce (can be null)
     * @return
     * @throws IamException 
     */
    private static AuthorizationRequest prepareAuthorizationRequest(String endPoint, Scope scope, State state, URI uriRedirectBack, ClientID clientId, String nonce) throws IamException {
    	URI endpointURI = null;
		try {
			endpointURI = new URI(endPoint);
		} catch (URISyntaxException e) {
			logger.warn("Composing redirection URL failed.", e);
			throw new IamException(ErrorCode.IAM_REDIRECTION);
		}

    	AuthorizationRequest.Builder builder = new AuthorizationRequest.Builder(new ResponseType(ResponseType.Value.CODE), clientId)
                .scope(scope)
                .state(state)
                .redirectionURI(uriRedirectBack)
                .endpointURI(endpointURI)
                .responseMode(ResponseMode.QUERY);
    	if (nonce != null) {
    		builder = builder.customParameter("nonce", nonce);
    	}
    	
    	return builder.build();
    }

	/**Find in replaceIn the string toBeReplaced. If found star out the first half of toBeReplaced and replace toBeReplaced in replaceIn with the stared version.
	 * <br>If toBeReplaced is not found in replaceIn, replaceIn will be returned.
	 * @param replaceIn
	 * @param toBeReplaced 
	 * @return
	 */
	private static String replaceHalfCodeWithStars(String replaceIn, String toBeReplaced) {
		if (replaceIn == null || replaceIn.length() < 2 || toBeReplaced == null || toBeReplaced.length() < 2) {
			return replaceIn;
		}

		int idx = replaceIn.indexOf(toBeReplaced);
		if (idx == -1) {
			return replaceIn;
		}
		
		String stared = StringUtils.writeHalfStars(toBeReplaced);
		
		return replaceIn.replace(toBeReplaced, stared);
	}

	private static URI resolveUri(HttpServletRequest httpServletRequest) throws IamException {
		String queryString = httpServletRequest.getQueryString();
		try {
			if (queryString != null && queryString.isEmpty() == false) {
				return new URI(String.format("%s?%s", httpServletRequest.getRequestURL(), queryString));
			} else {
				return new URI(httpServletRequest.getRequestURL().toString());
			}
		} catch (URISyntaxException e) {
			logger.warn("Resolving URI failed.", e);
			throw new IamException(ErrorCode.IAM_REDIRECTION);
		}
    }

	private static URI determineRedirectUri(HttpServletRequest httpServletRequest, String tenantId) throws IamException {
        logger.info("Context PATH: {}", httpServletRequest.getContextPath());
        logger.info("RequestURL: {}", httpServletRequest.getRequestURL());

        URI target;
		try {
			target = new URI(httpServletRequest.getRequestURL().toString())
					.resolve(httpServletRequest.getContextPath() + String.format(OIDC_REDIRECT_TARGET, tenantId));
		} catch (URISyntaxException e) {
			logger.warn("Composing redirection URI failed.", e);
			throw new IamException(ErrorCode.IAM_REDIRECTION);
		}
        logger.info("Determined redirect URI as {}", target);

        return target;
    }
}