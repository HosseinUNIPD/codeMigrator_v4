package com.kobil.ssms.kernel.logic.logic.iam;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.iam.settings.IamSettings;
import com.kobil.ssms.kernel.logic.logic.iam.settings.IamSettingsTenant;
import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.nimbusds.oauth2.sdk.GeneralException;
import com.nimbusds.oauth2.sdk.id.Issuer;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;

/**
 * This class provides the IAM configuration.
 * 
 * If a discovery URL {@link IamSettingsTenant#setDiscoveryUrl(String)} is set the IAM configuration is provided by IAM-Provider.
 * Otherwise the IAM configuration is provided by IAM settings.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
@ApplicationScoped
public class IamConfigHolder {

	private static final Logger logger = LogManager.getLogger(IamConfigHolder.class);

	private Map<String, IamConfig> iamConfigs = new ConcurrentHashMap<>();

	@Inject
	TenantContext tenantContext;

	@Inject
	@Named("iamSettings")
	private IamSettings iamSettings;

	@PostConstruct
	public void initialize() {
		init(iamSettings);
	}

	public synchronized void init(IamSettings iamSettings) {
		logger.info("load IamSettings");

		if (iamSettings.isEnableIAM()) {
			String discoveryUrl = iamSettings.getDiscoveryUrl();
			if (discoveryUrl != null && discoveryUrl.trim().isEmpty() == false) {
				discoverIamConfiguration(discoveryUrl);
			} else {
				DefaultConfigUrls defConfUrls = new DefaultConfigUrls(iamSettings.getIamUrl(),
						iamSettings.getAuthorizationCodeEndpoint(), iamSettings.getTokenEndpoint(),
						iamSettings.getJwkSetUrl());
				logger.info("Using IAM configuration provided by IAM settings: iamUrl=" + defConfUrls.getIamUrl()
						+ "; authorizationCodeEndpoint=" + defConfUrls.getAuthorizationCodeEndpoint()
						+ "; tokenEndpoint=" + defConfUrls.getTokenEndpoint() + "; jwkSetUrl="
						+ defConfUrls.getJwkSetUrl());
				updateIamConfigs(tenantContext.getTenantId(), null, defConfUrls, null, null, false);
				DefaultConfigValues defConfValues = new DefaultConfigValues(iamSettings.isEnableIAM(),
						iamSettings.isEnableOperatorLogin(), iamSettings.getClientId(), iamSettings.getClientSecret(),
						iamSettings.getScope(), iamSettings.isUseNonce(), iamSettings.getSocketTimeout(),
						iamSettings.getConnectTimeout(), iamSettings.getLogoutEndpoint(),
						iamSettings.getLogoutRedirectParameterName());
				iamConfigs.get(tenantContext.getTenantId()).setDefConfValues(defConfValues);
			}
		} else {
			removeIamConfig(tenantContext.getTenantId());
		}
	}

	public void addTenant(String tenantId) {
		if (iamConfigs.containsKey(tenantId)) {
			return;
		}

		synchronized (this) {
			if (iamConfigs.containsKey(tenantId)) {
				return;
			}
			init(iamSettings);
		}
	}

	public URI getIamUrl(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		Issuer iamUrl = getOrElse(tenantId, () -> iamConfigs.get(tenantId).getOidcProviderMetadata().getIssuer(),
				() -> iamConfigs.get(tenantId).getDefConfUrls().getIamUrl());
		try {
			return new URI(iamUrl.getValue());
		} catch (URISyntaxException e) {
			logger.error("Failed to load IAM configuration (iamUrl).", e);
			throw new RuntimeException(e);
		}
	}

	public URI getAuthorizationCodeEndpoint(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return getOrElse(tenantId,
				() -> iamConfigs.get(tenantId).getOidcProviderMetadata().getAuthorizationEndpointURI(),
				() -> iamConfigs.get(tenantId).getDefConfUrls().getAuthorizationCodeEndpoint());
	}

	public URI getTokenEndpoint(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return getOrElse(tenantId, () -> iamConfigs.get(tenantId).getOidcProviderMetadata().getTokenEndpointURI(),
				() -> iamConfigs.get(tenantId).getDefConfUrls().getTokenEndpoint());
	}

	public URI getJwkSetUrl(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return getOrElse(tenantId, () -> iamConfigs.get(tenantId).getOidcProviderMetadata().getJWKSetURI(),
				() -> iamConfigs.get(tenantId).getDefConfUrls().getJwkSetUrl());
	}

	public boolean isEnableIAM(String tenantId) {
		if (iamConfigs.containsKey(tenantId) == false) {
			return false;
		}
		return iamConfigs.get(tenantId).getDefConfValues().isEnableIAM();
	}

	public boolean isEnableOperatorLogin(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().isEnableOperatorLogin();
	}

	public String getClientId(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getClientId();
	}

	public String getClientSecret(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getClientSecret();
	}

	public String getScope(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getScope();
	}

	public boolean isUseNonce(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().isUseNonce();
	}

	public int getSocketTimeout(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getSocketTimeout();
	}

	public int getConnectTimeout(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getConnectTimeout();
	}

	public String getLogoutEndpoint(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getLogoutEndpoint();
	}

	public String getLogoutRedirectParameterName(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		return iamConfigs.get(tenantId).getDefConfValues().getLogoutRedirectParameterName();
	}

	private void discoverIamConfiguration(String discoveryUrl) {
		try {
			OIDCProviderMetadata oidcProviderMetadata = OIDCProviderMetadata.resolve(new Issuer(discoveryUrl));
			updateIamConfigs(tenantContext.getTenantId(), oidcProviderMetadata, null, null, discoveryUrl, false);
			logger.info("Using IAM configuration provided by IAM-Provider on URL " + discoveryUrl + ".");
		} catch (GeneralException | IOException e) {
			updateIamConfigs(tenantContext.getTenantId(), null, null, null, discoveryUrl, true);
			logger.error("Failed to load IAM-Provider metadata from " + discoveryUrl + ".", e);
		}

		DefaultConfigValues defConfValues = new DefaultConfigValues(iamSettings.isEnableIAM(),
				iamSettings.isEnableOperatorLogin(), iamSettings.getClientId(), iamSettings.getClientSecret(),
				iamSettings.getScope(), iamSettings.isUseNonce(), iamSettings.getSocketTimeout(),
				iamSettings.getConnectTimeout(), iamSettings.getLogoutEndpoint(),
				iamSettings.getLogoutRedirectParameterName());
		iamConfigs.get(tenantContext.getTenantId()).setDefConfValues(defConfValues);
	}

	private synchronized void rediscoverOnDemand(String tenantId) throws IamException {
		doesIamConfigExist(tenantId);
		if (iamConfigs.get(tenantId).isFailedToDiscover() == true) {
			if (iamConfigs.get(tenantId).getDiscoveryUrl() != null
					&& iamConfigs.get(tenantId).getDiscoveryUrl().trim().isEmpty() == false) {
				discoverIamConfiguration(iamConfigs.get(tenantId).getDiscoveryUrl());
				if (iamConfigs.get(tenantId).isFailedToDiscover() == true) {
					throw new IamException(ErrorCode.IAM_OIDC_PROVIDER_ERROR);
				}
			}
		}
	}

	private void updateIamConfigs(String tenantId, OIDCProviderMetadata oidcProviderMetadata,
			DefaultConfigUrls defConfUrls, DefaultConfigValues defaultConfigValues, String discoveryUrl,
			boolean failedToDiscover) {
		if (tenantId != null && tenantId.isEmpty() == false) {
			IamConfig iamConfig = iamConfigs.get(tenantId);

			if (iamConfig == null) {
				iamConfig = new IamConfig(oidcProviderMetadata, defConfUrls, defaultConfigValues, discoveryUrl,
						failedToDiscover);
				iamConfigs.put(tenantId, iamConfig);
			} else {
				iamConfig.setOidcProviderMetadata(oidcProviderMetadata);
				iamConfig.setDefConfUrls(defConfUrls);
				iamConfig.setDefConfValues(defaultConfigValues);
				iamConfig.setDiscoveryUrl(discoveryUrl);
				iamConfig.setFailedToDiscover(failedToDiscover);
			}
		}
	}

	private void removeIamConfig(String tenantId) {
		if (iamConfigs.containsKey(tenantId)) {
			iamConfigs.remove(tenantId);
			logger.info("IamConfig for tenantId " + tenantId + " was successfully removed.");
		} else {
			logger.info("IamConfig for tenantId " + tenantId + " did not exist.");
		}
	}

	private <T> T getOrElse(String tenantId, Supplier<T> primary, Supplier<T> defaultValue) throws IamException {
		doesIamConfigExist(tenantId);

		if (iamConfigs.get(tenantId).isFailedToDiscover() == true) { // this 'if' is only for performance
			rediscoverOnDemand(tenantId);
		}

		if (iamConfigs.get(tenantId).getOidcProviderMetadata() != null) {
			return primary.get();
		} else {
			return defaultValue.get();
		}
	}

	private void doesIamConfigExist(String tenantId) throws IamException {
		if (iamConfigs.containsKey(tenantId) == false) {
			throw new IamException(ErrorCode.IAM_CONFIG_DOES_NOT_EXIST);
		}
	}

	private static class IamConfig {
		private OIDCProviderMetadata oidcProviderMetadata;
		private DefaultConfigUrls defConfUrls;
		private DefaultConfigValues defConfValues;
		private String discoveryUrl;
		private boolean failedToDiscover;

		public OIDCProviderMetadata getOidcProviderMetadata() {
			return oidcProviderMetadata;
		}

		public void setOidcProviderMetadata(OIDCProviderMetadata oidcProviderMetadata) {
			this.oidcProviderMetadata = oidcProviderMetadata;
		}

		public DefaultConfigUrls getDefConfUrls() {
			return defConfUrls;
		}

		public void setDefConfUrls(DefaultConfigUrls defConfUrls) {
			this.defConfUrls = defConfUrls;
		}

		public DefaultConfigValues getDefConfValues() {
			return defConfValues;
		}

		public void setDefConfValues(DefaultConfigValues defConfValues) {
			this.defConfValues = defConfValues;
		}

		public String getDiscoveryUrl() {
			return discoveryUrl;
		}

		public void setDiscoveryUrl(String discoveryUrl) {
			this.discoveryUrl = discoveryUrl;
		}

		public boolean isFailedToDiscover() {
			return failedToDiscover;
		}

		public void setFailedToDiscover(boolean failedToDiscover) {
			this.failedToDiscover = failedToDiscover;
		}

		public IamConfig(OIDCProviderMetadata oidcProviderMetadata, DefaultConfigUrls defConfUrls,
				DefaultConfigValues defConfValues, String discoveryUrl, boolean failedToDiscover) {
			super();
			this.oidcProviderMetadata = oidcProviderMetadata;
			this.defConfUrls = defConfUrls;
			this.defConfValues = defConfValues;
			this.discoveryUrl = discoveryUrl;
			this.failedToDiscover = failedToDiscover;
		}
	}

	private static class DefaultConfigUrls {
		private final Issuer iamUrl;
		private final URI authorizationCodeEndpoint;
		private final URI tokenEndpoint;
		private final URI jwkSetUrl;

		public Issuer getIamUrl() {
			return iamUrl;
		}

		public URI getAuthorizationCodeEndpoint() {
			return authorizationCodeEndpoint;
		}

		public URI getTokenEndpoint() {
			return tokenEndpoint;
		}

		public URI getJwkSetUrl() {
			return jwkSetUrl;
		}

		DefaultConfigUrls(String iamUrl, String authorizationCodeEndpoint, String tokenEndpoint, String jwkSetUrl) {
			try {
				this.iamUrl = new Issuer(iamUrl);
				this.authorizationCodeEndpoint = new URI(authorizationCodeEndpoint);
				this.tokenEndpoint = new URI(tokenEndpoint);
				this.jwkSetUrl = new URI(jwkSetUrl);
			} catch (URISyntaxException e) {
				logger.error("Failed to load IAM configuration from iamSettings.", e);
				throw new RuntimeException(e);
			}
		}
	}

	private static class DefaultConfigValues {
		private final boolean enableIAM;
		private final boolean enableOperatorLogin;
		private final String clientId;
		private final String clientSecret;
		private final String scope;
		private final boolean useNonce;
		private final int socketTimeout;
		private final int connectTimeout;
		private final String logoutEndpoint;
		private final String logoutRedirectParameterName;

		public boolean isEnableIAM() {
			return enableIAM;
		}

		public boolean isEnableOperatorLogin() {
			return enableOperatorLogin;
		}

		public String getClientId() {
			return clientId;
		}

		public String getClientSecret() {
			return clientSecret;
		}

		public String getScope() {
			return scope;
		}

		public boolean isUseNonce() {
			return useNonce;
		}

		public int getSocketTimeout() {
			return socketTimeout;
		}

		public int getConnectTimeout() {
			return connectTimeout;
		}

		public String getLogoutEndpoint() {
			return logoutEndpoint;
		}

		public String getLogoutRedirectParameterName() {
			return logoutRedirectParameterName;
		}

		DefaultConfigValues(boolean enableIAM, boolean enableOperatorLogin, String clientId, String clientSecret,
				String scope, boolean useNonce, int socketTimeout, int connectTimeout, String logoutEndpoint,
				String logoutRedirectParameterName) {
			this.enableIAM = enableIAM;
			this.enableOperatorLogin = enableOperatorLogin;
			this.clientId = clientId;
			this.clientSecret = clientSecret;
			this.scope = scope;
			this.useNonce = useNonce;
			this.socketTimeout = socketTimeout;
			this.connectTimeout = connectTimeout;
			this.logoutEndpoint = logoutEndpoint;
			this.logoutRedirectParameterName = logoutRedirectParameterName;
		}
	}
}