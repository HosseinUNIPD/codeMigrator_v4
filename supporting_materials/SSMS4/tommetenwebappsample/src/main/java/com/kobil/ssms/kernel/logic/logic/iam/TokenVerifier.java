package com.kobil.ssms.kernel.logic.logic.iam;

import java.net.MalformedURLException;
import java.net.URI;
import java.text.ParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTClaimNames;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.Issuer;
import com.nimbusds.oauth2.sdk.token.AccessToken;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import com.nimbusds.openid.connect.sdk.validators.IDTokenValidator;

@ApplicationScoped
public class TokenVerifier {
    private static final Logger logger = LogManager.getLogger(TokenVerifier.class);
    // TODO: How about PSxxx?
    // TODO: Configurable?
    private static final Set<JWSAlgorithm> ACCEPTED_JWS_ALGORITHMS = new HashSet<>(
            Arrays.asList(
                    JWSAlgorithm.ES256,
                    JWSAlgorithm.ES384,
                    JWSAlgorithm.ES512,
                    JWSAlgorithm.RS256,
                    JWSAlgorithm.RS384,
                    JWSAlgorithm.RS512));

	private Map<String, Verifier> verifiers = new ConcurrentHashMap<>();

	@Inject
	private IamConfigHolder iamConfigHolder;

	@Inject
	private TenantContext tenantContext;

	@PostConstruct
	public void initialize() {
		init(iamConfigHolder);
	}

	public synchronized void init(IamConfigHolder iamConfigHolder) {
		String tenantId = tenantContext.getTenantId();
		if (iamConfigHolder.isEnableIAM(tenantId) == false) {
			// If IAM is disabled, there is no need to initialize.
			logger.info("Initialisation of TokenVerifier is skipped, because IAM is disabled.");
			removeVerifier(tenantId);
			return;
		}

		try {
			JWKSource<SecurityContext> keySource = null;
			int httpConnectTimeoutMs = iamConfigHolder.getConnectTimeout(tenantId);
			int httpReadTimeoutMs = iamConfigHolder.getSocketTimeout(tenantId);
			int httpSizeLimitBytes = 100000;
			DefaultResourceRetriever drd = new DefaultResourceRetriever(httpConnectTimeoutMs, httpReadTimeoutMs, httpSizeLimitBytes);
			URI jwkSetUrl = iamConfigHolder.getJwkSetUrl(tenantId);
			try {
				keySource = JWKSourceBuilder.create(jwkSetUrl.toURL(), drd).cacheForever().retrying(true).build();
			} catch (MalformedURLException | IllegalArgumentException e) {
				logger.error(String.format("Error parsing URL of JWKS endpoint '%s'!", jwkSetUrl.toString()), e);
				throw new RuntimeException(e);
			}

			JWSKeySelector<SecurityContext> keySelector = new JWSVerificationKeySelector<>(ACCEPTED_JWS_ALGORITHMS,
					keySource);
			Issuer issuer = new Issuer(iamConfigHolder.getIamUrl(tenantId).toString());

			ClientID clientId = new ClientID(iamConfigHolder.getClientId(tenantId));
			IDTokenValidator idTokenValidator = new IDTokenValidator(issuer, clientId, keySelector, null);

			// It was decided to NOT validate the AccessToken. A jwtProcessor would be required for that.
			// We create it knowing that we will not use it, but it will be there when we need it.
			ConfigurableJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
			jwtProcessor.setJWSKeySelector(keySelector);
			jwtProcessor.setJWTClaimsSetVerifier(
					new DefaultJWTClaimsVerifier<>(new JWTClaimsSet.Builder().issuer(issuer.getValue()).build(),
							new HashSet<>(Arrays.asList(JWTClaimNames.SUBJECT, JWTClaimNames.EXPIRATION_TIME))));

			updateVerifiers(tenantId, jwtProcessor, idTokenValidator);

			logger.info("TokenVerifier initialised: issuer=" + issuer.getValue() + "; clientId=" + clientId.getValue()
					+ "; JwksEndpoint=" + jwkSetUrl.toString());
		} catch (IamException e) {
			logger.warn("Failed to initialize Token Verifier with error code " + e.getErrorCode()
					+ (e.getOperatorName() == null ? "" : " for operator " + e.getOperatorName()) + ".");
		}
	}

	/**see https://connect2id.com/products/nimbus-jose-jwt/examples/validating-jwt-access-tokens
	 * @param tenantId
	 * @param accessToken
	 * @return
	 * @throws IamException 
	 */
	public JWTClaimsSet validateAccessToken(String tenantId, AccessToken accessToken) throws IamException {
		if (verifiers.containsKey(tenantId) == false) {
			synchronized (this) {
				if (verifiers.containsKey(tenantId) == false) {
					init(iamConfigHolder);
				}
			}
		}

		doesTokenVerifierExist(tenantId);

        try {
            return verifiers.get(tenantId).getJwtProcessor().process(accessToken.getValue(), (SecurityContext) null);
        } catch (ParseException | BadJOSEException | JOSEException e) {
        	// ParseException: If the string couldn't be parsed to a validJWT.
        	// BadJOSEException: If the JWT is rejected.
        	// JOSEException: If an internal processing exception is encountered.
            logger.info("Verifying AccessToken failed.", e);
            throw new IamException(ErrorCode.IAM_VERIFY_ACCESS_TOKEN);
        }
    }

	/**see https://connect2id.com/blog/how-to-validate-an-openid-connect-id-token
	 * The validator performs the following operations internally:
	 * <br>- Checks if the ID token JWS algorithm matches the expected one.
	 * <br>- Checks the ID token signature (or HMAC) using the provided key material (from the JWK set URL or the client secret).
	 * <br>- Checks if the ID token issuer (iss) matches the IdP and audience (aud) matches the client_id.
	 * <br>- Checks if the ID token is within the specified validity window (between the given issue time and expiration time, given a 1 minute leeway to accommodate clock skew).
	 * <br>- Check the nonce value if one is expected.
	 * <br>If all checks pass the ID token claims set is returned.
	 * @param tenantId
	 * @param identityToken
	 * @return ID token claims set
	 * @throws IamException 
	 */
    public IDTokenClaimsSet validateIdentityToken(String tenantId, JWT identityToken) throws IamException {
		if (verifiers.containsKey(tenantId) == false) {
			synchronized (this) {
				if (verifiers.containsKey(tenantId) == false) {
					init(iamConfigHolder);
				}
			}
		}

		doesTokenVerifierExist(tenantId);

        try {
            return verifiers.get(tenantId).getIdTokenValidator().validate(identityToken, null); // nonce is handled explicitly in IamLogin
        } catch (BadJOSEException | JOSEException e) {
            logger.info("Verifying IdentityToken failed.", e);
        	throw new IamException(ErrorCode.IAM_VERIFY_IDENTITY_TOKEN);
        }
    }

	private void removeVerifier(String tenantId) {
		if (verifiers.containsKey(tenantId)) {
			verifiers.remove(tenantId);
			logger.debug("Token Verifier for tenantId " + tenantId + " was removed successfull.");
		}
	}

	private void updateVerifiers(String tenantId, ConfigurableJWTProcessor<SecurityContext> jwtProcessor,
			IDTokenValidator idTokenValidator) {
		if (tenantId != null && tenantId.isEmpty() == false) {
			Verifier verifier = verifiers.get(tenantId);

			if (verifier == null) {
				verifier = new Verifier(jwtProcessor, idTokenValidator);
				verifiers.put(tenantId, verifier);
			} else {
				verifier.setJwtProcessor(jwtProcessor);
				verifier.setIdTokenValidator(idTokenValidator);
			}
		}
	}

	private void doesTokenVerifierExist(String tenantId) throws IamException {
		if (verifiers.containsKey(tenantId) == false) {
			throw new IamException(ErrorCode.IAM_TOKEN_VERIFIER_DOES_NOT_EXIST);
		}
	}

	private static class Verifier {
		private ConfigurableJWTProcessor<SecurityContext> jwtProcessor;
		private IDTokenValidator idTokenValidator;

		public ConfigurableJWTProcessor<SecurityContext> getJwtProcessor() {
			return jwtProcessor;
		}

		public void setJwtProcessor(ConfigurableJWTProcessor<SecurityContext> jwtProcessor) {
			this.jwtProcessor = jwtProcessor;
		}

		public IDTokenValidator getIdTokenValidator() {
			return idTokenValidator;
		}

		public void setIdTokenValidator(IDTokenValidator idTokenValidator) {
			this.idTokenValidator = idTokenValidator;
		}

		public Verifier(ConfigurableJWTProcessor<SecurityContext> jwtProcessor, IDTokenValidator idTokenValidator) {
			super();
			this.jwtProcessor = jwtProcessor;
			this.idTokenValidator = idTokenValidator;
		}
	}
}
