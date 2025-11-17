package com.kobil.ssms.kernel.logic.logic.iam.settings;

public interface IamSettingsTenantInterface {

    public String getIamUrl();

    public void setIamUrl(String iamURL);

    public boolean isEnableOperatorLogin();

    public void setEnableOperatorLogin(boolean enableOperatorLogin);

    public String getAuthorizationCodeEndpoint();

    public void setAuthorizationCodeEndpoint(String authorizationCodeEndpoint);

    public String getTokenEndpoint();

    public void setTokenEndpoint(String tokenEndpoint);

    public String getClientSecret();

    public void setClientSecret(String clientSecret);

    public boolean isEnableIAM();

    public void setEnableIAM(boolean enableIAM);

    public String getClientId();

    public void setClientId(String clientId);

    public String getScope();

    public void setScope(String scope);

    public boolean isUseNonce();

    public void setUseNonce(boolean useNonce);

    public int getSocketTimeout();

    public void setSocketTimeout(int socketTimeout);

    public int getConnectTimeout();

    public void setConnectTimeout(int connectTimeout);

	public String getDiscoveryUrl();

	public void setDiscoveryUrl(String discoveryUrl);

	public String getJwkSetUrl();

	public void setJwkSetUrl(String jwkSetUrl);

	public String getLogoutEndpoint();

	public void setLogoutEndpoint(String logoutEndpoint);

	public String getLogoutRedirectParameterName();

	public void setLogoutRedirectParameterName(String logoutRedirectParameterName);
}
