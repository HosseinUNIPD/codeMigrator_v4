package com.kobil.ssms.kernel.logic.iam.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.utils.ReflectionUtils;

/**
 * 
 * 
 * @author Joachim Frank
 *
 */
public class IamSettingsProducerTest {

	private IamSettingsProducer iamSettingsProducer = new IamSettingsProducer();

	/**
	 * The discoveryUrl is optional, therefore null is an allowed value. 
	 * @throws Exception
	 */
	@Test
	public void checkDiscoveryUrl_isNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkDiscoveryUrl",
				new Class[] { IamSettingsTenant.class });

		String discoveryUrl = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setDiscoveryUrl(discoveryUrl);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	/**
	 * The discoveryUrl is optional, therefore an empty value is allowed. 
	 * @throws Exception
	 */
	@Test
	public void checkDiscoveryUrl_isEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkDiscoveryUrl",
				new Class[] { IamSettingsTenant.class });

		String discoveryUrl = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setDiscoveryUrl(discoveryUrl);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkDiscoveryUrl_isBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkDiscoveryUrl",
				new Class[] { IamSettingsTenant.class });

		String discoveryUrl = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setDiscoveryUrl(discoveryUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Discovery Url] must start with 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkDiscoveryUrl_noProtocol() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkDiscoveryUrl",
				new Class[] { IamSettingsTenant.class });

		String discoveryUrl = "keycloak.qa:8443/realms/SSMS";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setDiscoveryUrl(discoveryUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Discovery Url] must start with 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkDiscoveryUrl_invalidUri() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkDiscoveryUrl",
				new Class[] { IamSettingsTenant.class });

		String discoveryUrl = "http://invalid uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setDiscoveryUrl(discoveryUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Discovery Url] is not a valid URI.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkDiscoveryUrl_notReachable() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkDiscoveryUrl",
				new Class[] { IamSettingsTenant.class });

		String discoveryUrl = "http://not.reachable:8443/realms/SSMS";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setDiscoveryUrl(discoveryUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Discovery Url] is not reachable.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkClientId_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientId", new Class[] { IamSettingsTenant.class });

		String clientId = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientId(clientId);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Client Id] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkClientId_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientId", new Class[] { IamSettingsTenant.class });

		String clientId = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientId(clientId);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Client Id] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkClientId_IsBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientId", new Class[] { IamSettingsTenant.class });

		String clientId = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientId(clientId);

		// RT was not sure, whether a blank clientId is a valid case, so we accept it.
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkClientId_IsValid() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientId", new Class[] { IamSettingsTenant.class });

		String clientId = "aValidClientId";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientId(clientId);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}
	
	@Test
	public void checkClientSecret_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientSecret", new Class[] { IamSettingsTenant.class });

		String clientSecret = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientSecret(clientSecret);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Client Secret] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkClientSecret_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientSecret", new Class[] { IamSettingsTenant.class });

		String clientSecret = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientSecret(clientSecret);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Client Secret] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkClientSecret_IsValid() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkClientSecret", new Class[] { IamSettingsTenant.class });

		String clientSecret = "aValidClientSecret";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setClientSecret(clientSecret);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}
	
	@Test
	public void checkIamUrl_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl", new Class[] { IamSettingsTenant.class });

		String iamUrl = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Iam Url] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}
	
	@Test
	public void checkIamUrl_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl", new Class[] { IamSettingsTenant.class });

		String iamUrl = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Iam Url] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}
	
	@Test
	public void checkIamUrl_IsBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl", new Class[] { IamSettingsTenant.class });

		String iamUrl = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Iam Url] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkIamUrl_IsValid_http() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl", new Class[] { IamSettingsTenant.class });

		String iamUrl = "http://www.kobil.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setAuthorizationCodeEndpoint("/authorizationCodeEndpoint");
		iamSettings.setTokenEndpoint("/tokenEndpoint");
		iamSettings.setLogoutEndpoint("/logoutEndpoint/logout");

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkIamUrl_IsValid_https() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl", new Class[] { IamSettingsTenant.class });

		String iamUrl = "https://www.kobil.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setAuthorizationCodeEndpoint("/authorizationCodeEndpoint");
		iamSettings.setTokenEndpoint("/tokenEndpoint");
		iamSettings.setLogoutEndpoint("/logoutEndpoint/logout");

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkIamUrl_WithoutHttps_NotAllowedByAuthorizationCodeEndpoint() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl",
				new Class[] { IamSettingsTenant.class });

		String iamUrl = "www.kobil.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setAuthorizationCodeEndpoint("/theRelativePathRequiresThatIamUrlStartsWithHttp");
		iamSettings.setLogoutEndpoint("");
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message",
						"When either IAM Setting [Authorization Code Endpoint], IAM Setting [Token Endpoint] or IAM Setting [Logout Endpoint] starts with '/', IAM Setting [Iam Url] must start with 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkIamUrl_WithoutHttps_NotAllowedByTokenEndpoint() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl",
				new Class[] { IamSettingsTenant.class });

		String iamUrl = "www.kobil.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setTokenEndpoint("/theRelativePathRequiresThatIamUrlStartsWithHttp");
		iamSettings.setLogoutEndpoint("");
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message",
						"When either IAM Setting [Authorization Code Endpoint], IAM Setting [Token Endpoint] or IAM Setting [Logout Endpoint] starts with '/', IAM Setting [Iam Url] must start with 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkIamUrl_WithoutHttps_NotAllowedByLogoutEndpoint() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl",
				new Class[] { IamSettingsTenant.class });

		String iamUrl = "www.kobil.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setLogoutEndpoint("/theRelativePathRequiresThatIamUrlStartsWithHttp");
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message",
						"When either IAM Setting [Authorization Code Endpoint], IAM Setting [Token Endpoint] or IAM Setting [Logout Endpoint] starts with '/', IAM Setting [Iam Url] must start with 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkIamUrl_WithoutHttps_Allowed() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl", new Class[] { IamSettingsTenant.class });

		String iamUrl = "www.kobil.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setAuthorizationCodeEndpoint("https://www.authorizationCodeEndpoint.com");
		iamSettings.setTokenEndpoint("https://www.tokenEndpoint.com");
		iamSettings.setLogoutEndpoint("https://www.logoutEndpoint/logout");

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkIamUrl_invalidUri() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl",
				new Class[] { IamSettingsTenant.class });

		String iamUrl = "http://invalid uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Iam Url] is not a valid URI.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkIamUrl_EndingSlashNotAllowed() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkIamUrl",
				new Class[] { IamSettingsTenant.class });

		String iamUrl = "https://www.kobil.com/";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setIamUrl(iamUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message",
						"When either IAM Setting [Authorization Code Endpoint], IAM Setting [Token Endpoint] or IAM Setting [Logout Endpoint] starts with '/', IAM Setting [Iam Url] must not end with a slash.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkAuthorizationCodeEndpoint_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Authorization Code Endpoint] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkAuthorizationCodeEndpoint_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Authorization Code Endpoint] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkAuthorizationCodeEndpoint_IsBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Authorization Code Endpoint] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}
	
	@Test
	public void checkAuthorizationCodeEndpoint_InvalidStart() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "endpoint";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Authorization Code Endpoint] has to start with a slash or 'http://' or 'https://'.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkAuthorizationCodeEndpoint_invalidUri() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "http://invalid uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Authorization Code Endpoint] is not a valid URI.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkAuthorizationCodeEndpoint_EndingSlashNotAllowed() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "/endpoint/";
		IamSettingsTenant iamSettingsTenant = new IamSettingsTenant();
		iamSettingsTenant.setAuthorizationCodeEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettingsTenant);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Authorization Code Endpoint] must not end with a slash.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkAuthorizationCodeEndpoint_IsValidHttp() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "http://endpoint.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkAuthorizationCodeEndpoint_IsValidHttps() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "https://endpoint.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkAuthorizationCodeEndpoint_IsValidRelativePath() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkAuthorizationCodeEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "/endpoint";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setAuthorizationCodeEndpoint(endpoint);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkTokenEndpoint_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Token Endpoint] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkTokenEndpoint_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Token Endpoint] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkTokenEndpoint_IsBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Token Endpoint] must not be empty.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}
	
	@Test
	public void checkTokenEndpoint_InvalidStart() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "endpoint";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Token Endpoint] has to start with a slash or 'http://' or 'https://'.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkTokenEndpoint_invalidUri() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "http://invalid uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Token Endpoint] is not a valid URI.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkTokenEndpoint_EndingSlashNotAllowed() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "/endpoint/";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Token Endpoint] must not end with a slash.", settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkTokenEndpoint_IsValidHttp() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "http://endpoint.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkTokenEndpoint_IsValidHttps() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "https://endpoint.com";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkTokenEndpoint_IsValidRelativePath() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkTokenEndpoint", new Class[] { IamSettingsTenant.class });

		String endpoint = "/endpoint";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setTokenEndpoint(endpoint);
		
		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkLogoutEndpoint_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Endpoint] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutEndpoint_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Endpoint] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutEndpoint_IsBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Endpoint] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutEndpoint_InvalidStart() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "endpoint/logout";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message",
						"IAM Setting [Logout Endpoint] has to start with a slash or 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutEndpoint_invalidUri() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "http://invalid uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Endpoint] is not a valid URI.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutEndpoint_EndingSlashNotAllowed() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "/endpoint/logout/";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Endpoint] must not end with a slash.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutEndpoint_IsValidHttp() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "http://endpoint/logout";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkLogoutEndpoint_IsValidHttps() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "https://endpoint/logout";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkLogoutEndpoint_IsValidRelativePath() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutEndpoint",
				new Class[] { IamSettingsTenant.class });

		String endpoint = "/endpoint/logout";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutEndpoint(endpoint);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkLogoutRedirectParameterName_IsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutRedirectParameterName",
				new Class[] { IamSettingsTenant.class });

		String parameterName = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutRedirectParameterName(parameterName);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Redirect Parameter Name] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutRedirectParameterName_IsEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutRedirectParameterName",
				new Class[] { IamSettingsTenant.class });

		String parameterName = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutRedirectParameterName(parameterName);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Redirect Parameter Name] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutRedirectParameterName_IsBlank() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutRedirectParameterName",
				new Class[] { IamSettingsTenant.class });

		String parameterName = " ";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutRedirectParameterName(parameterName);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Logout Redirect Parameter Name] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkLogoutRedirectParameterName_success() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkLogoutRedirectParameterName",
				new Class[] { IamSettingsTenant.class });

		String parameterName = "post_logout_redirect_uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setLogoutRedirectParameterName(parameterName);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkJwkSetUrl_httpUrl_successful() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkJwkSetUrl",
				new Class[] { IamSettingsTenant.class });

		String jwkSetUrl = "http://keycloak.qa:8443/realms/SSMS/protocol/openid-connect/certs";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setJwkSetUrl(jwkSetUrl);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkJwkSetUrl_httpsUrl_successful() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkJwkSetUrl",
				new Class[] { IamSettingsTenant.class });

		String jwkSetUrl = "https://keycloak.qa:8443/realms/SSMS/protocol/openid-connect/certs";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setJwkSetUrl(jwkSetUrl);

		// should run
		method.invoke(iamSettingsProducer, iamSettings);
	}

	@Test
	public void checkJwkSetUrl_isNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkJwkSetUrl",
				new Class[] { IamSettingsTenant.class });

		String jwkSetUrl = null;
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setJwkSetUrl(jwkSetUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Jwk Set Url] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkJwkSetUrl_isEmpty() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkJwkSetUrl",
				new Class[] { IamSettingsTenant.class });

		String jwkSetUrl = "";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setJwkSetUrl(jwkSetUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Jwk Set Url] must not be empty.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkJwkSetUrl_noProtocol() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkJwkSetUrl",
				new Class[] { IamSettingsTenant.class });

		String jwkSetUrl = "keycloak.qa:8443/realms/SSMS/protocol/openid-connect/certs";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setJwkSetUrl(jwkSetUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Jwk Set Url] must start with 'http://' or 'https://'.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}

	@Test
	public void checkJwkSetUrl_invalidUri() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(IamSettingsProducer.class, "checkJwkSetUrl",
				new Class[] { IamSettingsTenant.class });

		String jwkSetUrl = "http://invalid uri";
		IamSettings iamSettings = new IamSettingsMaster();
		iamSettings.setJwkSetUrl(jwkSetUrl);
		try {
			method.invoke(iamSettingsProducer, iamSettings);
			fail("Exception expected.");
		} catch (InvocationTargetException e) {
			if (e.getCause() != null && e.getCause() instanceof SettingsException) {
				SettingsException settingsException = (SettingsException) e.getCause();
				assertEquals("wrong message", "IAM Setting [Jwk Set Url] is not a valid URI.",
						settingsException.getMessage());
			} else {
				throw e;
			}
		}
	}
}
