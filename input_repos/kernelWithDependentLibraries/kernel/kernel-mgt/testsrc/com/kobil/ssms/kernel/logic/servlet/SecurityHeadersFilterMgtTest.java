package com.kobil.ssms.kernel.logic.servlet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.lang.reflect.Proxy;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsMaster;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsMasterInterface;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsTenant;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsTenantInterface;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link SecurityHeadersFilterMgt}.
 * 
 * @authorJoachim Frank
 *
 */
public class SecurityHeadersFilterMgtTest {

	private static final String IAM_URL = "https://theIam.com";
	private static final String AUTHORIZATION_CODE_ENDPOINT_COMPLETE = "https://iamOfCompleteUrl.com/authorizationCodeEndpoint";
	private static final String AUTHORIZATION_CODE_ENDPOINT_RELATIVE = "/authorizationCodeEndpoint";
	private static final String LOGOUT_ENDPOINT_COMPLETE = "https://iamOfCompleteUrl.com/logoutEndpoint";
	private static final String LOGOUT_ENDPOINT_RELATIVE = "/logoutEndpoint";

	private static final HttpServletRequest REQUEST_DOES_NOT_MATTER = null;

	TenantContext myTenantContext = new MyTenantContext();

	static final Class<?>[] SETTINGS_INTERFACES = {IamSettingsTenantInterface.class, IamSettingsMasterInterface.class, IamSettings.class};

	private static final String CSP_DEFAULT = "default-src 'none'; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self'; frame-src 'self'; connect-src 'self'; frame-ancestors 'self'; form-action 'self'";

	@Test
	public void getCspValue_IamIsDisabled() throws Exception {
		IamConfigHolder iamConfigHolder = new IamConfigHolder();
		ReflectionUtils.setPrivateField(iamConfigHolder, "tenantContext", myTenantContext);
		IamSettingsTenant tenantSettings = new IamSettingsTenant();
		tenantSettings.setEnableIAM(false);
		IamSettingsMaster masterSettings = new IamSettingsMaster();
		IamSettings iamSettings = enhanceTenantSettings(tenantSettings, masterSettings);
		ReflectionUtils.setPrivateField(iamConfigHolder, "iamSettings", iamSettings);
		iamConfigHolder.addTenant(MyTenantContext.TENANT_ID);

		SecurityHeadersFilterMgt securityHeadersFilterMgt = new SecurityHeadersFilterMgt();
		securityHeadersFilterMgt.tenantContext = myTenantContext;
		securityHeadersFilterMgt.iamConfigHolder = iamConfigHolder;

		String out = securityHeadersFilterMgt.getCspValue(REQUEST_DOES_NOT_MATTER);

		assertEquals("wrong csp value", CSP_DEFAULT + ";", out);
	}

	@Test
	public void getCspValue_EndpointsAreCompletePaths() throws Exception {
		IamConfigHolder iamConfigHolder = setupIamConfigHolder("doesNotMatter", AUTHORIZATION_CODE_ENDPOINT_COMPLETE, LOGOUT_ENDPOINT_COMPLETE);

		SecurityHeadersFilterMgt securityHeadersFilterMgt = new SecurityHeadersFilterMgt();
		securityHeadersFilterMgt.tenantContext = myTenantContext;
		securityHeadersFilterMgt.iamConfigHolder = iamConfigHolder;

		String out = securityHeadersFilterMgt.getCspValue(REQUEST_DOES_NOT_MATTER);
		assertEquals("wrong csp value", CSP_DEFAULT + " " + AUTHORIZATION_CODE_ENDPOINT_COMPLETE + "/" + " " + LOGOUT_ENDPOINT_COMPLETE + "/" + ";", out);
	}

	@Test
	public void getCspValue_EndpointsAreRelativeAndCompletePaths1() throws Exception {
		IamConfigHolder iamConfigHolder = setupIamConfigHolder(IAM_URL, AUTHORIZATION_CODE_ENDPOINT_COMPLETE, LOGOUT_ENDPOINT_RELATIVE);

		SecurityHeadersFilterMgt securityHeadersFilterMgt = new SecurityHeadersFilterMgt();
		securityHeadersFilterMgt.tenantContext = myTenantContext;
		securityHeadersFilterMgt.iamConfigHolder = iamConfigHolder;

		String out = securityHeadersFilterMgt.getCspValue(REQUEST_DOES_NOT_MATTER);
		assertEquals("wrong csp value", CSP_DEFAULT + " " + AUTHORIZATION_CODE_ENDPOINT_COMPLETE + "/" + " " + IAM_URL + "/" + ";", out);
	}

	@Test
	public void getCspValue_EndpointsAreRelativeAndCompletePaths2() throws Exception {
		IamConfigHolder iamConfigHolder = setupIamConfigHolder(IAM_URL, AUTHORIZATION_CODE_ENDPOINT_RELATIVE, LOGOUT_ENDPOINT_COMPLETE);

		SecurityHeadersFilterMgt securityHeadersFilterMgt = new SecurityHeadersFilterMgt();
		securityHeadersFilterMgt.tenantContext = myTenantContext;
		securityHeadersFilterMgt.iamConfigHolder = iamConfigHolder;

		String out = securityHeadersFilterMgt.getCspValue(REQUEST_DOES_NOT_MATTER);
		assertEquals("wrong csp value", CSP_DEFAULT + " " + LOGOUT_ENDPOINT_COMPLETE + "/" + " " + IAM_URL + "/" + ";", out);
	}

	@Test
	public void getCspValue_EndpointsAreRelativePaths() throws Exception {
		IamConfigHolder iamConfigHolder = setupIamConfigHolder(IAM_URL, AUTHORIZATION_CODE_ENDPOINT_RELATIVE, LOGOUT_ENDPOINT_RELATIVE);

		SecurityHeadersFilterMgt securityHeadersFilterMgt = new SecurityHeadersFilterMgt();
		securityHeadersFilterMgt.tenantContext = myTenantContext;
		securityHeadersFilterMgt.iamConfigHolder = iamConfigHolder;

		String out = securityHeadersFilterMgt.getCspValue(REQUEST_DOES_NOT_MATTER);
		assertEquals("wrong csp value", CSP_DEFAULT + " " + IAM_URL + "/" + ";", out);
	}

	/**An additional test, which tests, that iamUrl cannot be empty.
	 * @throws Exception
	 */
	@Test
	public void setupIamConfigHolder_EndpointsAreCompletePaths_IamUrlIsEmpty() throws Exception {
		String emptyIamUrl = "";
		try {
			setupIamConfigHolder(emptyIamUrl, AUTHORIZATION_CODE_ENDPOINT_COMPLETE, LOGOUT_ENDPOINT_COMPLETE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong exception message", "The value must not be null or empty string", e.getMessage());
		}
	}

	private IamConfigHolder setupIamConfigHolder(String iamURL, String authorizationCodeEndpoint, String logoutEndpoint) {
		IamConfigHolder iamConfigHolder = new IamConfigHolder();
		ReflectionUtils.setPrivateField(iamConfigHolder, "tenantContext", myTenantContext);
		IamSettingsTenant tenantSettings = new IamSettingsTenant();
		tenantSettings.setEnableIAM(true);
		tenantSettings.setIamUrl(iamURL);
		tenantSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpoint);
		tenantSettings.setLogoutEndpoint(logoutEndpoint);
		IamSettingsMaster masterSettings = new IamSettingsMaster();
		IamSettings iamSettings = enhanceTenantSettings(tenantSettings, masterSettings);
		ReflectionUtils.setPrivateField(iamConfigHolder, "iamSettings", iamSettings);
		iamConfigHolder.addTenant(MyTenantContext.TENANT_ID);
		return iamConfigHolder;
	}

	private static IamSettings enhanceTenantSettings(IamSettingsTenant tenantSettings, IamSettingsMaster masterSettings) {
		MyIamSettingsProxy proxyHandler = new MyIamSettingsProxy(masterSettings, tenantSettings);

		return (IamSettings) Proxy
				.newProxyInstance(tenantSettings.getClass().getClassLoader(), SETTINGS_INTERFACES, proxyHandler);
	}
}