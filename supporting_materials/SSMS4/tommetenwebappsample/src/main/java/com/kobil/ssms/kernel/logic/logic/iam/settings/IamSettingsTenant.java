package com.kobil.ssms.kernel.logic.logic.iam.settings;

import com.kobil.ssms.kernel.logic.logic.settings.Kgui;
import com.kobil.ssms.kernel.logic.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.logic.settings.StatusSettings;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "iamSettingsTenant")
public class IamSettingsTenant extends StatusSettings implements ModuleSettings, IamSettingsTenantInterface {

    private static final long serialVersionUID = 1L;

    private static final String DEF_TEXT_FIELD_WIDTH = "width: 350px";

    @Kgui(help = "If enabled authentication of operators for GUI and SOAP-MGT-interface is processed using an IAM server. Communication is based on OpenID Connect protocol. Default: disabled")
    boolean enableIAM = false;

    @Kgui(help = "If enabled operators with role 'SUPER_ADMIN' can login using their certificate, although IAM-login is required for other operators. This gives superAdmins access to SSMS, when IAM server is down or misConfigured. Default: disabled")
    boolean enableOperatorLogin = false;

	@Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "If the discovery url is configured some configuration parameters (iamUrl, authorizationCodeEndpoint, tokenEndpoint and jwkSetUrl) will be loaded from this url. If successfully loaded the respective IAM settings parameters are ignored. Default: empty")
	String discoveryUrl = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "This field is used for verification of claim 'iss' in tokens. Note: If either AuthorizationCodeEndpoint or TokenEndpoint or both start with '/', the content of this field will be prefixed to AuthorizationCodeEndpoint or TokenEndpoint. In this case iamUrl must start with 'http://' or 'https://', must contain host and port (if required) and must not end with '/'. E.g. \"https://kobil.ergon.ch:8080\". Note: When 'Discovery Url' is configured, the automatically detected URL will overrule the setting of 'IAM URL' Default: empty")
    String iamUrl = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "This field is used for retrieving the authorization code. It can be a complete URL or when starting with '/' this relative path (e.g. \"/auth/oauth2/authorizationCodeEndpoint\") will be prefixed by content of iamUrl. Note: When 'Discovery Url' is configured, the automatically detected URL will overrule the setting of 'Authorization Code Endpoint'. Default: empty")
    String authorizationCodeEndpoint = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "This field is used for retrieving the authorization token. It can be a complete URL or when starting with '/' this relative path (e.g. \"/auth/oauth2/tokenEndpoint\") will be prefixed by content of iamUrl. Note: When 'Discovery Url' is configured, the automatically detected URL will overrule the setting of 'Token Endpoint' Default: empty")
    String tokenEndpoint = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "This field is used for logging out from the IAM server. It can be a complete URL or when starting with '/' this relative path (e.g. \"/auth/oauth2/logoutEndpoint\") will be prefixed by content of iamUrl. Default: /protocol/openid-connect/logout")
    String logoutEndpoint = "/protocol/openid-connect/logout";

    //"When an operator's session is closed, the browser is redirected to IAM's logout endpoint. Then IAM shall redirect the browser back to SSMS. That redirection URL is given as an URL parameter in the redirection to IAM's logout endpoint. The name of this parameter can different. The field specifies the name of this URL parameter. Default: redirect_uri"
	@Kgui(ignore = true)
	String logoutRedirectParameterName = "redirect_uri";

	@Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "The URL for retrieving JSON Web Keys, which are used to validate the JWT's signature. Note: When 'Discovery Url' is configured, the automatically detected URL will overrule the setting of 'JWK Set URL' Default: empty")
	String jwkSetUrl = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "The client ID of SSMS to be defined by the IAM administration. It is the unique identifier for the application managed by IAM. Default: empty")
    String clientId = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "The client secret for SSMS to be defined by the IAM administration. Default: empty")
    String clientSecret = "";

    @Kgui(style = DEF_TEXT_FIELD_WIDTH, help = "The scope(s) (separated by blanks) used by SSMS to authorize access to required user details provided by OIDC standard claims in the access token. Default: \"openid\"")
    String scope = "openid";

    @Kgui(help = "If enabled, SSMS sends additionally a nonce when requesting the authorization code. This nonce will become part of the tokens and will be verified by SSMS when retrieving the token. This ensures, that the IAM request was initiated by SSMS and prevents relay attacks. Default: \"true\"")
    boolean useNonce = true;

    @Kgui(help = "Time in milliseconds for waiting for reply data by IAM server or the maximum period of inactivity between two consecutive data packets. Default: 5000")
    @DecimalMin(value = "1", message = "Cannot be less than 1")
    @Digits(fraction = 0, integer = 10, message = "Maximum 10 digits")
    int socketTimeout = 5000;

    @Kgui(help = "Time in milliseconds for establishing the connection to IAM server. Default: 5000")
    @DecimalMin(value = "1", message = "Cannot be less than 1")
    @Digits(fraction = 0, integer = 10, message = "Maximum 10 digits")
    int connectTimeout = 5000;

    @Override
    public String getIamUrl() {
        return iamUrl;
    }

    @Override
    public void setIamUrl(String iamURL) {
        this.iamUrl = iamURL;
    }

    @Override
    public boolean isEnableOperatorLogin() {
        return enableOperatorLogin;
    }

    @Override
    public void setEnableOperatorLogin(boolean enableOperatorLogin) {
        this.enableOperatorLogin = enableOperatorLogin;
    }

    @Override
    public String getAuthorizationCodeEndpoint() {
        return authorizationCodeEndpoint;
    }

    @Override
    public void setAuthorizationCodeEndpoint(String authorizationCodeEndpoint) {
        this.authorizationCodeEndpoint = authorizationCodeEndpoint;
    }

    @Override
    public String getTokenEndpoint() {
        return tokenEndpoint;
    }

    @Override
    public void setTokenEndpoint(String tokenEndpoint) {
        this.tokenEndpoint = tokenEndpoint;
    }

    @Override
    public String getLogoutEndpoint() {
        return logoutEndpoint;
    }

    @Override
    public void setLogoutEndpoint(String logoutEndpoint) {
        this.logoutEndpoint = logoutEndpoint;
    }

    @Override
    public String getClientSecret() {
        return clientSecret;
    }

    @Override
    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    @Override
    public boolean isEnableIAM() {
        return enableIAM;
    }

    @Override
    public void setEnableIAM(boolean enableIAM) {
        this.enableIAM = enableIAM;
    }

    @Override
    public String getClientId() {
        return clientId;
    }

    @Override
    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public String getScope() {
        return scope;
    }

    @Override
    public void setScope(String scope) {
        this.scope = scope;
    }

    @Override
    public boolean isUseNonce() {
        return useNonce;
    }

    @Override
    public void setUseNonce(boolean useNonce) {
        this.useNonce = useNonce;
    }

    @Override
    public int getSocketTimeout() {
        return socketTimeout;
    }

    @Override
    public void setSocketTimeout(int socketTimeout) {
        this.socketTimeout = socketTimeout;
    }

    @Override
    public int getConnectTimeout() {
        return connectTimeout;
    }

    @Override
    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

	@Override
	public String getDiscoveryUrl() {
		return discoveryUrl;
	}

	@Override
	public void setDiscoveryUrl(String discoveryUrl) {
		this.discoveryUrl = discoveryUrl;
	}

	@Override
	public String getJwkSetUrl() {
		return jwkSetUrl;
	}

	@Override
	public void setJwkSetUrl(String jwkSetUrl) {
		this.jwkSetUrl = jwkSetUrl;
	}

	@Override
	public String getLogoutRedirectParameterName() {
		return logoutRedirectParameterName;
	}

	@Override
	public void setLogoutRedirectParameterName(String logoutRedirectParameterName) {
		this.logoutRedirectParameterName = logoutRedirectParameterName;
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
