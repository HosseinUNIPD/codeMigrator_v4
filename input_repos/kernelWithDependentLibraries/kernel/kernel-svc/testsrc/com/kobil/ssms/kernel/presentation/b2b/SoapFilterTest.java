package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import org.junit.Ignore;
import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.servlet.SoapFilter;
import com.kobil.ssms.test.MyLogEntry;
import com.kobil.ssms.test.MyLogger;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

public class SoapFilterTest {
	MyLogger myLogger = new MyLogger("mylogger");

	private static final int allowedPort = 8445;
	private static final String portalId1 = "portalId1";
	private static final String secret1 = "secret1";
	private static final String portalId2 = "portalId2";
	private static final String secret2 = "secret2";
	private static final String requestUri = "https://myRequestUri:" + allowedPort;
	private static final String remoteAddr = "remoteAddr";
	private static final UUID tenantId = UUID.randomUUID();

	private final String MASTER_TENANT_ID = "MASTER_ID";

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		myLogger.reset();
	}

	@Test
	public void portNotAllowed() throws Exception {
		boolean authenticationRequired = false;
		int notAllowedPort = 443;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, notAllowedPort, requestUri);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertNull("wrong resolved PortalId", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Access to 'https://myRequestUri:8445' denied for IPAddress=remoteAddr on port=443; allowedPort=8445; remote host=null; SERVER_ADDR=<not set>",
				MyLogEntry.WARN);
	}

	@Test
	public void ipNotAllowed() throws Exception {
		boolean authenticationRequired = false;
		String notAllowedIp = "1.2.3.4";
		MockHttpRequest request = new MockHttpRequest(notAllowedIp, allowedPort, requestUri);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		Set<String> allowedIPAddresses = new HashSet<>(10);
		allowedIPAddresses.add("127.0.0.1");
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired, allowedIPAddresses, false);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertNull("wrong resolved PortalId", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Access to 'https://myRequestUri:8445' denied for IPAddress=1.2.3.4 on port=8445; allowedPort=8445; remote host=null; SERVER_ADDR=<not set>",
				MyLogEntry.WARN);
	}

	/**
	 * PortalId is given as parameter, but secret is not given as parameter. Note: I do not know, how this scenario can be established!
	 * SSMS must return http-401. This will allow a calling browser to open a popup, where user must insert his credentials.
	 * @throws Exception
	 */
	@Test
	public void authenticationRequired_PortalIdAsParameter() throws Exception {
		boolean authenticationRequired = true;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.setParameter("portalId", portalId1);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastButOneLogEntry(), "portalSharedSecret not delivered for ssmsPortalId=portalId1. Default portalId will be used. [Request from remoteAddr to url https://myRequestUri:8445]",
				MyLogEntry.INFO);
		validateLogEntry(getLastLogEntry(), "Unauthorized request to 'https://myRequestUri:8445'. Authentication required. [Request from remoteAddr to url https://myRequestUri:8445]",
				MyLogEntry.WARN);
	}

	@Test
	public void unsupportedAuthenticationType() throws Exception {
		boolean authenticationRequired = true;
		String authenticationType = "UnknownType ";
		String credentials = portalId1 + ":" + secret1;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.addHeader("Authorization", authenticationType + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Unsupported AuthenticationType: UnknownType cG9ydGFsSWQxOnNlY3JldDE=",
				MyLogEntry.WARN);
	}

	/**
	 * Credentials are too short (at least required 3; e.g. "a:b")
	 * @throws Exception
	 */
	@Test
	public void credentialsAreTooShort() throws Exception {
		boolean authenticationRequired = true;
		String credentials = "ab";
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Authentication credentials are too short: Basic YWI=", MyLogEntry.WARN);
	}

	@Test
	public void credentialsWithoutColon() throws Exception {
		boolean authenticationRequired = true;
		String credentials = "abc";
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "PortalId separator not found:Basic YWJj", MyLogEntry.WARN);
	}

	@Test
	public void unknownPortalId() throws Exception {
		boolean authenticationRequired = true;
		String credentialsWithUnknownPortalId = "UnknownPortalId:aaa";
		String encodedAuthString = createEncodedAuthString(credentialsWithUnknownPortalId);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "PortalId unknown: UnknownPortalId", MyLogEntry.WARN);
	}

	@Test
	public void wrongSecret() throws Exception {
		boolean authenticationRequired = true;
		String credentialsWithWrongSecret = portalId1 + ":Wrong";
		String encodedAuthString = createEncodedAuthString(credentialsWithWrongSecret);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Invalid password from portal with portalId=portalId1", MyLogEntry.WARN);
	}

	/**
	 * SSMS must return http-401. This will allow a calling browser to open a popup, where user must insert his credentials.
	 * @throws Exception
	 */
	@Test
	public void authenticationRequired_NoCredentials() throws Exception {
		boolean authenticationRequired = true;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertNull("PortalId must not be resolved", SoapFilter.getPortalId());
		assertFalse("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Unauthorized request to 'https://myRequestUri:8445'. Authentication required. [Request from remoteAddr to url https://myRequestUri:8445]",
				MyLogEntry.WARN);
	}

	@Test
	@Ignore // Currently authentication is always required
	public void success_NoAuthenticationRequired() throws Exception {
		boolean authenticationRequired = false;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("wrong resolved PortalId", SoapFilter.NO_AUTH_PORTAL_ID, SoapFilter.getPortalId());
		assertTrue("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Request to 'myRequestUri' accepted without authentication: [Request from remoteAddr to port 8445]",
				MyLogEntry.DEBUG);
	}

	@Test
	public void success_AuthenticationRequired_PortalId1() throws Exception {
		boolean authenticationRequired = true;
		String credentials = portalId1 + "@" + MASTER_TENANT_ID + ":" + secret1;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("wrong resolved PortalId", portalId1, SoapFilter.getPortalId());
		assertTrue("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Authentication accepted for request from portalId=portalId1. [Request from remoteAddr to url https://myRequestUri:8445]", MyLogEntry.DEBUG);
	}

	@Test
	public void success_AuthenticationRequired_PortalId2_withTracing() throws Exception {
		boolean authenticationRequired = true;
		String allowedIp = "127.0.0.1"; // additional test: use an allowed IP
		String credentials = portalId2 +  "@" + MASTER_TENANT_ID + ":" + secret2;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(allowedIp, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		request.addHeader("traceparent","00000000000000000000000000000000000-0000000000000000-00");
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		Set<String> allowedIPAddresses = new HashSet<>(10);
		allowedIPAddresses.add(allowedIp);
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired, allowedIPAddresses, true);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("wrong resolved PortalId", portalId2, SoapFilter.getPortalId());
		assertTrue("not forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Authentication accepted for request from portalId=portalId2. [Request from " + allowedIp + " to url https://myRequestUri:8445]", MyLogEntry.DEBUG);
	}
	
	@Test
	public void success_AuthenticationRequired_PortalId2_withTracingFailed() throws Exception {
		boolean authenticationRequired = true;
		String allowedIp = "127.0.0.1"; // additional test: use an allowed IP
		String credentials = portalId2 +  "@" + MASTER_TENANT_ID + ":" + secret2;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(allowedIp, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		request.addHeader("traceparent","00-"); //Invalid traceparent format :String index out of range: 52
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		Set<String> allowedIPAddresses = new HashSet<>(10);
		allowedIPAddresses.add(allowedIp);
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired, allowedIPAddresses, true);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("wrong resolved PortalId", portalId2, SoapFilter.getPortalId());
		assertFalse("not forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Invalid traceparent format :String index out of range: 52", MyLogEntry.INFO);
	}

	@Test
	public void success_AuthenticationRequired_PortalId2() throws Exception {
		boolean authenticationRequired = true;
		String allowedIp = "127.0.0.1"; // additional test: use an allowed IP
		String credentials = portalId2 +  "@" + MASTER_TENANT_ID + ":" + secret2;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(allowedIp, allowedPort, requestUri);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		Set<String> allowedIPAddresses = new HashSet<>(10);
		allowedIPAddresses.add(allowedIp);
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired, allowedIPAddresses, false);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("wrong resolved PortalId", portalId2, SoapFilter.getPortalId());
		assertTrue("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Authentication accepted for request from portalId=portalId2. [Request from 127.0.0.1 to url https://myRequestUri:8445]",	MyLogEntry.DEBUG);
	}

	@Test
	@Ignore // Currently authentication is always required
	public void portNotAllowed_AjpRequest() throws Exception {
		boolean authenticationRequired = false;
		int notAllowedPort = 443;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, notAllowedPort, requestUri);
		request.setAttribute(Constants.SERVER_ADDR, "MyServerAddr");
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		SoapFilter soapFilter = setupSoapFilter(authenticationRequired);

		soapFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("wrong resolved PortalId", SoapFilter.NO_AUTH_PORTAL_ID, SoapFilter.getPortalId());
		assertTrue("forwarded", filterChain.redirected);
		validateLogEntry(getLastLogEntry(), "Request to 'myRequestUri' accepted without authentication: [Request from remoteAddr to port 443]", MyLogEntry.DEBUG);
	}

	private PortalServicesConfig preparePortalServicesConfig(boolean authenticationRequired) {
		PortalServicesConfig portalServices = new PortalServicesConfig();
		portalServices.setAuthenticationRequired(authenticationRequired);

		portalServices.getPortals().put(portalId1, new PortalService(portalId1, secret1, "blaBla"));
		portalServices.getPortals().put(portalId2, new PortalService(portalId2, secret2, "blaBla"));
		return portalServices;
	}

	private String marshallPortalServicesConfig(PortalServicesConfig portalServices) throws Exception {
		StringWriter writer = new StringWriter();
		JAXBContext jc = JAXBContext.newInstance(PortalServicesConfig.class);

		Marshaller marshaller = jc.createMarshaller();
		marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
		marshaller.setProperty(Marshaller.JAXB_FRAGMENT, Boolean.FALSE);

		marshaller.marshal(portalServices, writer);
		return writer.getBuffer().toString();
	}

	private PortalServicesConfig unmarshallPortalServicesConfig(String config) throws Exception {
		JAXBContext jc = JAXBContext.newInstance(PortalServicesConfig.class);
		Unmarshaller unmarshaller = jc.createUnmarshaller();
		PortalServicesConfig portalServicesConfig = (PortalServicesConfig) unmarshaller.unmarshal(new StringReader(
				config));
		return portalServicesConfig;
	}

	private SoapFilter setupSoapFilter(boolean authenticationRequired) throws Exception {
		return setupSoapFilter(authenticationRequired, null, false);
	}

	private SoapFilter setupSoapFilter(boolean authenticationRequired, Set<String> allowedIPAddresses, boolean isTracingEnabled) throws Exception {
		SoapFilter soapFilter = new SoapFilter();

		TenantContext tenantCtx = mock(TenantContext.class);
		when(tenantCtx.getKsTenantId()).thenReturn(tenantId);
		ReflectionUtils.setPrivateField(soapFilter, "tenantCtx", tenantCtx);

		PortalServicesConfig portalServices = preparePortalServicesConfig(authenticationRequired);
		portalServices.setAuthenticationRequired(authenticationRequired);
		String config = marshallPortalServicesConfig(portalServices);
		PortalServicesConfig portalServicesConfig = unmarshallPortalServicesConfig(config);

		KernelConfigLogic kernelConfigLogic = mock(KernelConfigLogic.class);
		UnitTestUtils.replaceLogger(soapFilter.getClass(), myLogger);
		ReflectionUtils.setPrivateField(soapFilter, "kernelConfigLogic", kernelConfigLogic);
		when(kernelConfigLogic.getPortalServicesConfig()).thenReturn(portalServicesConfig);
		ReflectionUtils.setPrivateField(soapFilter, "allowedPort", allowedPort);
		ReflectionUtils.setPrivateField(soapFilter, "threadStorageportalId", new ThreadLocal<String>());
		if (allowedIPAddresses != null) {
			ReflectionUtils.setPrivateField(soapFilter, "allowedIPAddresses", allowedIPAddresses);
		}

		TraceManager traceManager = mock(TraceManager.class);
		when(traceManager.isTracingEnable()).thenReturn(isTracingEnabled);//todo tracemaneger add
		ReflectionUtils.setPrivateField(soapFilter, "traceManager", traceManager);
		return soapFilter;
	}

	private String createEncodedAuthString(String credentials) throws Exception {
		return Base64.encode(credentials.getBytes(StandardCharsets.UTF_8));
	}

	private void validateLogEntry(MyLogEntry lastLogEntry, String message, String logLevel) {
		assertEquals("wrong log message", message, lastLogEntry.getMessage());
		assertEquals("wrong log level", logLevel, lastLogEntry.getLevel());
	}

	private MyLogEntry getLastLogEntry() {
		return myLogger.getLastLogEntry();
	}

	private MyLogEntry getLastButOneLogEntry() {
		return myLogger.getLastButOneLogEntry();
	}
}