package com.kobil.ssms.kernel.logic.logic.iam.settings;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.xml.bind.JAXBException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.logic.settings.ParentSettingsProducer;
import com.kobil.ssms.kernel.logic.logic.util.StringUtils;
import com.nimbusds.oauth2.sdk.http.HTTPRequest;

@ApplicationScoped
public class IamSettingsProducer extends ParentSettingsProducer {

	private static final Logger logger = LogManager.getLogger(IamSettingsProducer.class);

	private static final String HTTP = "http://";
	private static final String HTTPS = "https://";
	private static final String SLASH = "/";

	private static final long serialVersionUID = 1L;

	private static final String DISCOVERY_URL = "discoveryUrl";
	private static final String IAMURL = "iamUrl";
	private static final String AUTHORIZATION_CODE_ENDPOINT = "authorizationCodeEndpoint";
	private static final String TOKEN_ENDPOINT = "tokenEndpoint";
	private static final String LOGOUT_ENDPOINT = "logoutEndpoint";
	private static final String LOGOUT_REDIRECT_PARAMETER_NAME = "logoutRedirectParameterName";
	private static final String JWK_SET_URL = "jwkSetUrl";
	private static final String CLIENT_ID = "clientId";
	private static final String CLIENT_SECRET = "clientSecret";

	private static final String IAM_SETTINGS = "IAM Setting [";

	private static final String  IAM_CONFIG_KEY = "iam.settings";
	private static final String  IAM_CONFIG_TENANT_KEY = "iam.settings.TENANT";

	@Inject
	private @Any Event<IamSettings> eventSettings;

	static final Class<?>[] SETTINGS_INTERFACES = {IamSettingsTenantInterface.class, IamSettingsMasterInterface.class, IamSettings.class};

	@RequestScoped
	@Produces
	@Named("iamSettings")
	IamSettings produceIamSettings() { // InjectionPoint injectionPoint
		return wrapSettings( (IamSettingsTenant) getModuleSettings() );
	}

	private IamSettings wrapSettings(IamSettingsTenant tenantSettings) {

		if (tenantSettings instanceof IamSettingsMaster) {
			return (IamSettingsMaster) tenantSettings;
		}

		return enhanceTenantSettings(tenantSettings,
				(IamSettingsMaster) retrieveSettingsForMasterTenant());
	}

	private static IamSettings enhanceTenantSettings(IamSettingsTenant tenantSettings, IamSettingsMaster masterSettings) {
		IamSettingsProxy proxyHandler = new IamSettingsProxy(masterSettings, tenantSettings);

		return (IamSettings) Proxy
				.newProxyInstance(tenantSettings.getClass().getClassLoader(), SETTINGS_INTERFACES, proxyHandler);
	}

	public IamSettings getIamSettings() {
		return wrapSettings((IamSettingsTenant) getModuleSettings());
	}

	@Override
	public boolean writeConfig(ModuleSettings moduleSettings, boolean triggerUpdate)
			throws JAXBException, SettingsException, LogicLayerException {
		LogicLayerException exception = null;
		boolean success = false;

		IamSettingsTenant iamSettings;
		if (moduleSettings instanceof IamSettings) {
			iamSettings = ((IamSettings) moduleSettings).unwrap();
		} else {
			iamSettings = (IamSettingsTenant) moduleSettings;
		}

		checkDiscoveryUrl(iamSettings);

		// skip tests, if IAM is not enabled
		if (iamSettings.isEnableIAM()) {
			checkIamUrl(iamSettings);
			checkAuthorizationCodeEndpoint(iamSettings);
			checkTokenEndpoint(iamSettings);
			checkLogoutEndpoint(iamSettings);
			checkLogoutRedirectParameterName(iamSettings);
			checkJwkSetUrl(iamSettings);
			checkClientId(iamSettings);
			checkClientSecret(iamSettings);
		}
		
		try {
			success = super.writeConfig(iamSettings, triggerUpdate);
		} catch (LogicLayerException e) {
			exception = e;
		}

		eventSettings.fire(wrapSettings((IamSettingsTenant) super.getModuleSettings()));

		if (exception != null) {
			throw exception;
		}

		return success;
	}

	@Override
	protected String getKey() {
		if (tenantCtx.isCurrentTenantMaster()) {
			return IAM_CONFIG_KEY;
		}

		return IAM_CONFIG_TENANT_KEY;
	}

	@Override
	public void updateSettings() throws SettingsException {
		super.updateSettings();
		eventSettings.fire(wrapSettings( (IamSettingsTenant) super.getModuleSettings()));
	}

	@Override
	protected ModuleSettings createFreshSettings() {
		if (tenantCtx.isCurrentTenantMaster()) {
			return new IamSettingsMaster();
		}
		return new IamSettingsTenant();
	}

	@Override
	protected String getModuleId() {
		return KernelModuleControl.ID;
	}

	@Override
	protected Class<?>[] getJaxbClasses() {
		if (tenantCtx.isCurrentTenantMaster()) {
			return new Class<?>[] { IamSettingsMaster.class };
		}

		return new Class<?>[] { IamSettingsTenant.class };
	}

	/**
	 * Checks the discoveryUrl setting (this setting is optional).
	 * @param iamSettings
	 * @throws SettingsException If a discoveryUrl was set and the value is invalid (e.g. discoveryUrl doesn't start with http or https protocol).
	 */
	private void checkDiscoveryUrl(IamSettingsTenant iamSettings) throws SettingsException {
		String discoveryUrl = iamSettings.getDiscoveryUrl();
		String discoveryUrlPropName = StringUtils.convertKeyToName(DISCOVERY_URL);
		if (discoveryUrl != null && discoveryUrl.isEmpty() == false) {
			if (discoveryUrl.startsWith(HTTP) == false && discoveryUrl.startsWith(HTTPS) == false) {
				throw new SettingsException(
						IAM_SETTINGS + discoveryUrlPropName + "] must start with '" + HTTP + "' or '" + HTTPS + "'.");
			}

			URL discoveryUrlToConnect;
			try {
				new URI(discoveryUrl);
				discoveryUrlToConnect = new URL(discoveryUrl);
			} catch (URISyntaxException | MalformedURLException e) {
				throw new SettingsException(IAM_SETTINGS + discoveryUrlPropName + "] is not a valid URI.");
			}

			HTTPRequest httpRequest = new HTTPRequest(HTTPRequest.Method.GET, discoveryUrlToConnect);
			try {
				logger.info("Communicate with discoveryUrl=" + discoveryUrlToConnect);
				httpRequest.send();
			} catch (IOException e) {
				logger.warn("Cannot reach discoveryUrl=" + discoveryUrlToConnect, e);
				throw new SettingsException(IAM_SETTINGS + discoveryUrlPropName + "] is not reachable.");
			}
		}
	}

	/** Checks the iamUrl setting.
	 * @param iamSettings
	 * @throws SettingsException If no iamUrl was set or the iamUrl is invalid in some way.
	 */
	private void checkIamUrl(IamSettingsTenant iamSettings) throws SettingsException {
		String iamUrl = iamSettings.getIamUrl();
		String iamUrlPropName = StringUtils.convertKeyToName(IAMURL);

		if (iamUrl == null || iamUrl.trim().isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + iamUrlPropName + "] must not be empty.");
		}

		String authorizationEndpoint = iamSettings.getAuthorizationCodeEndpoint();
		String tokenEndpoint = iamSettings.getTokenEndpoint();
		String logoutEndpoint = iamSettings.getLogoutEndpoint();
		if ((authorizationEndpoint != null && authorizationEndpoint.startsWith(SLASH))
				|| (tokenEndpoint != null && tokenEndpoint.startsWith(SLASH))
				|| (logoutEndpoint != null && logoutEndpoint.startsWith(SLASH))) {
			String authEndpointPropName = StringUtils.convertKeyToName(AUTHORIZATION_CODE_ENDPOINT);
			String tokenEndpointPropName = StringUtils.convertKeyToName(TOKEN_ENDPOINT);
			String logoutEndpointPropName = StringUtils.convertKeyToName(LOGOUT_ENDPOINT);
			if ((iamUrl.startsWith(HTTP) == false) && (iamUrl.startsWith(HTTPS) == false)) {
				throw new SettingsException("When either " + IAM_SETTINGS + authEndpointPropName + "], " + IAM_SETTINGS
						+ tokenEndpointPropName + "] or " + IAM_SETTINGS + logoutEndpointPropName + "] starts with '"
						+ SLASH + "', " + IAM_SETTINGS + iamUrlPropName + "] must start with '" + HTTP + "' or '"
						+ HTTPS + "'.");
			}

			try {
				new URI(iamUrl);
			} catch (URISyntaxException e) {
				throw new SettingsException(IAM_SETTINGS + iamUrlPropName + "] is not a valid URI.");
			}

			if (iamUrl.endsWith(SLASH)) {
				throw new SettingsException("When either " + IAM_SETTINGS + authEndpointPropName + "], " + IAM_SETTINGS
						+ tokenEndpointPropName + "] or " + IAM_SETTINGS + logoutEndpointPropName + "] starts with '"
						+ SLASH + "', " + IAM_SETTINGS + iamUrlPropName + "] must not end with a slash.");
			}
		}
	}

	/** Checks the authorization code endpoint setting.
	 * @param iamSettings
	 * @throws SettingsException If no endpoint was set or the endpoint is invalid in some way.
	 */
	private void checkAuthorizationCodeEndpoint(IamSettingsTenant iamSettings) throws SettingsException{
		String authorizationCodeEndpoint = iamSettings.getAuthorizationCodeEndpoint();
		String authEndpointPropName = StringUtils.convertKeyToName(AUTHORIZATION_CODE_ENDPOINT);

		if (authorizationCodeEndpoint == null || authorizationCodeEndpoint.trim().isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + authEndpointPropName + "] must not be empty.");
		}

		if (authorizationCodeEndpoint.startsWith(SLASH) == false) {
			if (authorizationCodeEndpoint.startsWith(HTTP) == false
					&& authorizationCodeEndpoint.startsWith(HTTPS) == false) {
				throw new SettingsException(IAM_SETTINGS + authEndpointPropName + "] has to start with a slash or '"
						+ HTTP + "' or '" + HTTPS + "'.");
			}

			try {
				new URI(authorizationCodeEndpoint);
			} catch (URISyntaxException e) {
				throw new SettingsException(IAM_SETTINGS + authEndpointPropName + "] is not a valid URI.");
			}
		}

		if (authorizationCodeEndpoint.endsWith(SLASH)) {
			throw new SettingsException(IAM_SETTINGS + authEndpointPropName + "] must not end with a slash.");
		}
	}

	/** Checks the token endpoint setting.
	 * @param iamSettings
	 * @throws SettingsException If no endpoint was set or the endpoint is invalid in some way.
	 */
	private void checkTokenEndpoint(IamSettingsTenant iamSettings) throws SettingsException{
		String tokenEndpoint = iamSettings.getTokenEndpoint();
		String tokenEndpointPropName = StringUtils.convertKeyToName(TOKEN_ENDPOINT);

		if (tokenEndpoint == null || tokenEndpoint.trim().isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + tokenEndpointPropName + "] must not be empty.");
		}

		if (tokenEndpoint.startsWith(SLASH) == false) {
			if (tokenEndpoint.startsWith(HTTP) == false && tokenEndpoint.startsWith(HTTPS) == false) {
				throw new SettingsException(IAM_SETTINGS + tokenEndpointPropName + "] has to start with a slash or '"
						+ HTTP + "' or '" + HTTPS + "'.");
			}

			try {
				new URI(tokenEndpoint);
			} catch (URISyntaxException e) {
				throw new SettingsException(IAM_SETTINGS + tokenEndpointPropName + "] is not a valid URI.");
			}
		}

		if (tokenEndpoint.endsWith(SLASH)) {
			throw new SettingsException(IAM_SETTINGS + tokenEndpointPropName + "] must not end with a slash.");
		}
	}

	/**
	 * Checks the logout endpoint setting.
	 * @param iamSettings
	 * @throws SettingsException If no endpoint was set or the endpoint is invalid in some way.
	 */
	private void checkLogoutEndpoint(IamSettingsTenant iamSettings) throws SettingsException {
		String logoutEndpoint = iamSettings.getLogoutEndpoint();
		String logoutEndpointPropName = StringUtils.convertKeyToName(LOGOUT_ENDPOINT);

		if (logoutEndpoint == null || logoutEndpoint.trim().isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + logoutEndpointPropName + "] must not be empty.");
		}

		if (logoutEndpoint.startsWith(SLASH) == false) {
			if (logoutEndpoint.startsWith(HTTP) == false && logoutEndpoint.startsWith(HTTPS) == false) {
				throw new SettingsException(IAM_SETTINGS + logoutEndpointPropName + "] has to start with a slash or '"
						+ HTTP + "' or '" + HTTPS + "'.");
			}

			try {
				new URI(logoutEndpoint);
			} catch (URISyntaxException e) {
				throw new SettingsException(IAM_SETTINGS + logoutEndpointPropName + "] is not a valid URI.");
			}
		}

		if (logoutEndpoint.endsWith(SLASH)) {
			throw new SettingsException(IAM_SETTINGS + logoutEndpointPropName + "] must not end with a slash.");
		}
	}

	/**
	 * Checks the logout redirect parameter name setting.
	 * @param iamSettings
	 * @throws SettingsException If no parameter name was set.
	 */
	private void checkLogoutRedirectParameterName(IamSettingsTenant iamSettings) throws SettingsException {
		String logoutRedirectParameterName = iamSettings.getLogoutRedirectParameterName();
		String logoutRedirectParameterNamePropName = StringUtils.convertKeyToName(LOGOUT_REDIRECT_PARAMETER_NAME);

		if (logoutRedirectParameterName == null || logoutRedirectParameterName.trim().isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + logoutRedirectParameterNamePropName + "] must not be empty.");
		}
	}

	/**
	 * Checks the jwkSetUrl setting.
	 * @param iamSettings
	 * @throws SettingsException If no jwkSetUrl was set or the value is invalid (e.g. jwkSetUrl doesn't start with http or https protocol).
	 */
	private void checkJwkSetUrl(IamSettingsTenant iamSettings) throws SettingsException {
		String jwkSetUrl = iamSettings.getJwkSetUrl();
		String jwkSetUrlPropName = StringUtils.convertKeyToName(JWK_SET_URL);

		if (jwkSetUrl == null || jwkSetUrl.isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + jwkSetUrlPropName + "] must not be empty.");
		}

		if (jwkSetUrl.startsWith(HTTP) == false && jwkSetUrl.startsWith(HTTPS) == false) {
			throw new SettingsException(
					IAM_SETTINGS + jwkSetUrlPropName + "] must start with '" + HTTP + "' or '" + HTTPS + "'.");
		}

		try {
			new URI(jwkSetUrl);
		} catch (URISyntaxException e) {
			throw new SettingsException(IAM_SETTINGS + jwkSetUrlPropName + "] is not a valid URI.");
		}
	}

	/**
	 * Checks the client ID setting.
	 *
	 * @param iamSettings
	 *
	 * @throws SettingsException	If no client ID was set.
	 */
	private void checkClientId(IamSettingsTenant iamSettings) throws SettingsException{
		String clientId = iamSettings.getClientId();

		if(clientId == null || clientId.isEmpty()) {
			String clientIdPropName = StringUtils.convertKeyToName(CLIENT_ID);
			throw new SettingsException(IAM_SETTINGS + clientIdPropName + "] must not be empty.");
		}
	}

	/**
	 * Checks the client secret setting.
	 *
	 * @param iamSettings
	 *
	 * @throws SettingsException	If no client secret was set.
	 */
	private void checkClientSecret(IamSettingsTenant iamSettings) throws SettingsException{
		String clientSecret = iamSettings.getClientSecret();
		String clientSecretPropName = StringUtils.convertKeyToName(CLIENT_SECRET);

		if(clientSecret == null || clientSecret.isEmpty()) {
			throw new SettingsException(IAM_SETTINGS + clientSecretPropName + "] must not be empty.");
		}
	}
}
