package com.kobil.ssms.kernel.logic.syncservice.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

import org.apache.commons.lang3.StringUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.ServerData;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListData;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.syncservice.user.SyncServiceTestUtils;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.AddressBookSettings;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanContainer;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.util.UriUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.ABSSyncUnitTestUtils;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

import io.opencensus.trace.Annotation;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Status;
import io.opencensus.trace.export.SpanData;

/**
 *
 * @author Tarana Desai
 *
 */
@RunWith(Arquillian.class)
public class AddressBookClientTracingIT {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class, SsmsTasksManager.class,
				TransactionMethodStackProducer.class, PermissionEscape.class, UserManager.class, KernelRoleLogic.class,
				RoleCertificateManager.class, RolePermissionLogic.class, RolePermissionAssignment.class,
				InformationManager.class, UserRoleMgtLogic.class, KernelAuditingLogic.class, LocaleBean.class,
				SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class, X509CertificateLogic.class,
				AddressBookClient.class, SyncServiceUtils.class, TraceTestHandler.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class, 
				TenantContextMock.class, DefaultTenant.class, KernelCVCertificateLogic.class,
				IamSettingsProducer.class, IamLogin.class, CalculateConfigValue.class, SsmsMonitorManager.class,
				EventRequestLogic.class, IamDataManager.class, KernelGroupLogic.class, KernelUserGroupLogic.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class,
				TokenVerifier.class };
	}

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar")
				.addClasses(addDependencies(EntityManagerHSQLProducer.class)).addAsManifestResource(new ByteArrayAsset(
						("<beans><interceptors><class>" + EntityTransactionInterceptor.class.getName()
								+ "</class></interceptors></beans>").getBytes()), ArchivePaths.create("beans.xml"));
	}

	@Inject
	AddressBookClient addressBookClient;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	private static final String TENANT_ID = "kobil";
	private static final String USER_ID = "userTracingTest";
	private static final String LIST_ID = "listTracingTest";
	private static final String NAME_SPACE_USERS = "users";
	private static final String NAME_SPACE_LISTS = "lists";
	private static final String TRACING_RESPONSE_DESCRIPTION = "Address Book Client Response";
	private static final String TRACING_RESPONSE_CODE = "responseCode";
	private static final String TRACING_RESPONSE_MESSAGE = "responseMessage";
	private static final String TRACING_METHOD = "method";
	private static final String TRACING_SERVER = "server";
	private static final String TRACING_TENANTID = "ksTid";
	private static final String TRACING_PATH = "path";
	private static final String TRACING_NAME_SPACE = "nameSpace";
	private static final String TRACING_QUERY = "query";
	private static final String TRACING_MESSAGE_BODY = "messageBody";
	private static final String TRACING_POST = "POST";
	private static final String TRACING_DELETE = "DELETE";
	private static final String TRACING_GET = "GET";
	private static final String TRACING_PUT = "PUT";
	private static final String USER_SYNCHRONIZATION_FAILED = "User synchronization failed. ABS Response:";

	private static ServerData server;

	@Inject
	EntityManager em;

	@Inject
	TraceTestHandler traceHandler;

	@Inject
	TenantContext tenantCtx;

	@Before
	public void setUp() throws Exception {
		// Must call this function to setup database table before test.
		createDatabaseTable();

//		tenantCtx.initTenantByKsTenantId(UUID.randomUUID());
		Properties absV3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
		kernelSettings.setAddressBookUserName(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
		kernelSettings.setAddressBookPassword(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
		kernelSettings.setUrlsAddressBookServers(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
		kernelSettings.setAddressBookCertificateIgnore(true);
		kernelSettings.setAddressBookTimeoutConnect(20);
		kernelSettings.setAddressBookTimeoutRead(20);
		ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);

		em.getTransaction().begin();
		em.persist(SyncServiceTestUtils.createKobilRootCert());
		em.persist(SyncServiceTestUtils.createSSMSTestInstallationCACert());
		em.getTransaction().commit();

		AddressBookSettings addressBookSettings = AddressBookSettings.from(kernelSettings);

		server = new ServerData(0, encodeAbsUrl(addressBookSettings.getUrlList().get(0)),
				addressBookSettings.getTimeoutConnect(), addressBookSettings.getTimeoutRead(),
				addressBookSettings.getCertificateIgnore());
	}

	protected void createDatabaseTable() throws Exception {
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	@After
	public void cleanUp() {
		UnitTestUtils.uninstallAllDatabaseTables(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	@BeforeClass
	public static void setUpEnvironment() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setSvcRunning(true);
	}

	private void cleanUpABS() throws SyncServiceException {
		AddressBookResponse response = addressBookClient.delete(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, "User");
		assertTrue("User is not deleted. ABS Response :: " + response.getResponseStatus(),
				response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT ||
						response.getResponseStatus() == HttpServletResponse.SC_NOT_FOUND);
	}

	@Test
	public void putTracing() throws SyncServiceException {
		cleanUpABS();
		UserData userData = new UserData();
		userData.setUserType("person");

		AddressBookResponse response = addressBookClient.put(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, userData, "User");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_CREATED,
				response.getResponseStatus());

		validateSpanAttributes(getSpanName("PUT", "User"),
				new String[] {
						TRACING_METHOD, TRACING_PUT,
						TRACING_SERVER, server.getBaseUrl(),
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, USER_ID,
						TRACING_NAME_SPACE, NAME_SPACE_USERS,
						TRACING_QUERY, Constants.TRACING_N_A,
						TRACING_MESSAGE_BODY, "{\"userType\":\"person\",\"staticAttributes\":null}" },
				TRACING_RESPONSE_DESCRIPTION, new Object[] {
						TRACING_RESPONSE_CODE, HttpServletResponse.SC_CREATED,
						TRACING_RESPONSE_MESSAGE, Constants.TRACING_N_A
				}, null);
	}

	@Test
	public void tracingError() {
		UserData userData = new UserData();
		userData.setUserType("person");

		String wrongBaseUrl = "https://notExistedServer356345634/addressbok";

		ServerData notExistServer = new ServerData(0, encodeAbsUrl(wrongBaseUrl), server.getConnectTimeout(),
				server.getReadTimeout(), server.isIgnoreCertificate());

		try {
			addressBookClient.put(notExistServer, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, userData, "User");
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals("Exception error code is wrong", SyncServiceResultCodes.ABS_COMMUNICATION_ERROR,
					e.getErrorCode());
		}

		validateSpanAttributes(getSpanName("PUT", "User"),
				new String[] {
						TRACING_METHOD, TRACING_PUT,
						TRACING_SERVER, wrongBaseUrl,
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, USER_ID,
						TRACING_QUERY, Constants.TRACING_N_A,
						TRACING_NAME_SPACE, NAME_SPACE_USERS,
						TRACING_MESSAGE_BODY, "{\"userType\":\"person\",\"staticAttributes\":null}" },
				"Error: java.net.UnknownHostException", null, Status.INTERNAL);
	}

	@Test
	public void getTracingUserNotExist() throws SyncServiceException{
		AddressBookResponse response = addressBookClient.get(server, NAME_SPACE_USERS, TENANT_ID, "notExistUser", null, "User");
		assertEquals("User exist in ABS.",  HttpServletResponse.SC_NOT_FOUND, response.getResponseStatus());

		validateSpanAttributes(getSpanName("GET", "User"),
				new String[] {
						TRACING_METHOD, TRACING_GET,
						TRACING_SERVER, server.getBaseUrl(),
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, "notExistUser",
						TRACING_QUERY, Constants.TRACING_N_A,
						TRACING_NAME_SPACE, NAME_SPACE_USERS,
						TRACING_MESSAGE_BODY, Constants.TRACING_N_A,
				}, TRACING_RESPONSE_DESCRIPTION, new Object[] {
						TRACING_RESPONSE_CODE, HttpServletResponse.SC_NOT_FOUND,
						TRACING_RESPONSE_MESSAGE, Constants.TRACING_N_A}, null);
	}

	@Test
	public void getTracing() throws SyncServiceException {
		cleanUpABS();


		UserData userData = new UserData();
		userData.setUserType("person");


		AddressBookResponse response = addressBookClient.put(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, userData, "User");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_CREATED,
				response.getResponseStatus());

		response = addressBookClient.get(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, "User");
		assertEquals("User does not exist in ABS.", HttpServletResponse.SC_OK, response.getResponseStatus());

		validateSpanAttributes(getSpanName("GET", "User"),
				new String[] {
						TRACING_METHOD, TRACING_GET,
						TRACING_SERVER, server.getBaseUrl(),
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, USER_ID,
						TRACING_QUERY, Constants.TRACING_N_A,
						TRACING_NAME_SPACE, NAME_SPACE_USERS,
						TRACING_MESSAGE_BODY, Constants.TRACING_N_A,
				}, TRACING_RESPONSE_DESCRIPTION, new Object[] {
						TRACING_RESPONSE_CODE, HttpServletResponse.SC_OK,
						TRACING_RESPONSE_MESSAGE, "{\"user\":{\"ecoId\":\"kobil\",\"userId\":\"userTracingTest\"},\"userType\":\"person\"}"}, null);
	}

	@Test
	public void postTracing() throws SyncServiceException {
		cleanUpABS();
		UserData userData = new UserData();
		userData.setUserType("person");

		AddressBookResponse response = addressBookClient.put(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, userData, "User");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_CREATED,
				response.getResponseStatus());

		String postPath = USER_ID + "/attributes";
		String postQueryAdd = "attributeType=static&op=add";
		String postQueryRemove = "attributeType=static&op=remove";
		String spanName = getSpanName("POST", "User");


		Map<String, String> attributes = new HashMap<>();

		attributes.put("firstName", "test");
		attributes.put("lastName", "user");
		attributes.put("email", "user@kobil.com");
		attributes.put("telephone", "0123456789");

		response = addressBookClient.post(server, NAME_SPACE_USERS, TENANT_ID, postPath, postQueryAdd, attributes, "User");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_NO_CONTENT,
				response.getResponseStatus());


		traceHandler.waitForExportContainer(spanName);

		validateSpanAttributes(traceHandler.getSpanContainerBySpanName(spanName),
				new String[] {
						TRACING_METHOD, TRACING_POST,
						TRACING_SERVER, server.getBaseUrl(),
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, postPath,
						TRACING_NAME_SPACE, NAME_SPACE_USERS,
						TRACING_QUERY, postQueryAdd,
						TRACING_MESSAGE_BODY, "{\"firstName\":\"test\",\"lastName\":\"user\",\"telephone\":\"0123456789\",\"email\":\"user@kobil.com\"}" },
				new Object[] {
						TRACING_RESPONSE_CODE, HttpServletResponse.SC_NO_CONTENT,
						TRACING_RESPONSE_MESSAGE, Constants.TRACING_N_A
				});

	}

	@Test
	public void deleteTracing() throws SyncServiceException {
		cleanUpABS();
		UserData userData = new UserData();
		userData.setUserType("person");

		Map<String, String> attributes = new HashMap<>();

		attributes.put("firstName", "test");
		attributes.put("lastName", "user");
		attributes.put("email", "user@kobil.com");
		attributes.put("telephone", "0123456789");

		userData.setStaticAttributes(attributes);

		AddressBookResponse response = addressBookClient.put(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, userData, "User");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_CREATED,
				response.getResponseStatus());

		response = addressBookClient.delete(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, "User");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_NO_CONTENT,
				response.getResponseStatus());

		validateSpanAttributes(getSpanName("DELETE", "User"),
				new String[] {
						TRACING_METHOD, TRACING_DELETE,
						TRACING_SERVER, server.getBaseUrl(),
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, USER_ID,
						TRACING_NAME_SPACE, NAME_SPACE_USERS,
						TRACING_QUERY, Constants.TRACING_N_A,
						TRACING_MESSAGE_BODY, Constants.TRACING_N_A },
				TRACING_RESPONSE_DESCRIPTION,
				new Object[] { TRACING_RESPONSE_CODE, HttpServletResponse.SC_NO_CONTENT, TRACING_RESPONSE_MESSAGE,
						Constants.TRACING_N_A }, null);
	}

	@Test
	public void getTracingWithHeaders() throws SyncServiceException {
		cleanUpABS();

		addressBookClient.delete(server, NAME_SPACE_LISTS, TENANT_ID, LIST_ID, "List");

		UserData userData = new UserData();
		userData.setUserType("person");

		Map<String, String> userAttributes = new HashMap<>();
		userAttributes.put("firstName", "testFirstName");
		userAttributes.put("lastName", "testLastName");
		userAttributes.put("email", "user@kobil.com");
		userAttributes.put("phone", "0123456789");

		userData.setStaticAttributes(userAttributes);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		HashMap<String, String> attributes = new HashMap<>();
		attributes.put("displayName", "ecoChat");

		listData.setAttributes(attributes);

		AddressBookResponse response = addressBookClient.put(server, NAME_SPACE_USERS, TENANT_ID, USER_ID, null, userData, "List");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_CREATED,
				response.getResponseStatus());

		response = addressBookClient.put(server, NAME_SPACE_LISTS, TENANT_ID, LIST_ID, null, listData, "List");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_CREATED,
				response.getResponseStatus());

		List<UserID> members =  new ArrayList<>();
		members.add(new UserID(USER_ID, TENANT_ID));

		response = addressBookClient.put(server, NAME_SPACE_LISTS, TENANT_ID, LIST_ID + "/members", null, members, "List Members");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_NO_CONTENT,
				response.getResponseStatus());

		MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
		headers.add("prefer", "return=minimal");
		response = addressBookClient.get(server, NAME_SPACE_LISTS, TENANT_ID, LIST_ID + "/members", null, headers, "List Members");

		assertEquals(USER_SYNCHRONIZATION_FAILED + response.getResponseStatus(), HttpServletResponse.SC_OK,
				response.getResponseStatus());

		validateSpanAttributes(getSpanName("GET", "List Members"),
				new String[] {
						TRACING_METHOD, TRACING_GET,
						TRACING_SERVER, server.getBaseUrl(),
						TRACING_TENANTID, TENANT_ID,
						TRACING_PATH, LIST_ID + "/members",
						TRACING_NAME_SPACE, NAME_SPACE_LISTS,
						TRACING_QUERY, Constants.TRACING_N_A,
						"header.prefer", "[return=minimal]",
						TRACING_MESSAGE_BODY, Constants.TRACING_N_A },
				TRACING_RESPONSE_DESCRIPTION,
				new Object[] { TRACING_RESPONSE_CODE, HttpServletResponse.SC_OK, TRACING_RESPONSE_MESSAGE,
						"[{\"ecoId\":\"kobil\",\"userId\":\"userTracingTest\"}]" }, null);
	}

	private void validateSpanAttributes(String spanName, String[] requestAttr, String responseDescription,
			Object[] responseAttr, io.opencensus.trace.Status status) {
		validateSpanAttributes(spanName, null, requestAttr, responseDescription, responseAttr, status);
	}

	private void validateSpanAttributes(SpanContainer spanContainer, String[] requestAttr, Object[] responseAttr) {
		validateSpanAttributes(null, spanContainer, requestAttr, TRACING_RESPONSE_DESCRIPTION, responseAttr, null);
	}

	private void validateSpanAttributes(String spanName, SpanContainer spanContainer, String[] requestAttr, String responseDescription,
			Object[] responseAttr, io.opencensus.trace.Status status) {
		if (spanContainer == null) {
			spanContainer = traceHandler.waitForExportContainer(spanName);
		}

		assertNotNull("Span not found", spanContainer);

		SpanData span = spanContainer.getSpan();

		assertEquals("The status of span is wrong", status == null ? io.opencensus.trace.Status.OK : status,
				spanContainer.getSpan().getStatus());

		Map<String, AttributeValue> requestAttributes = span.getAttributes().getAttributeMap();
		if (requestAttr != null) {
			assertEquals("The number of request arguments must be even", 0, requestAttr.length % 2);

			assertEquals("The number of request arguments is incorrect", requestAttr.length / 2,
					requestAttributes.size());
			for (int i = 0; requestAttr.length > i; i += 2) {
				String key = requestAttr[i];
				String value = requestAttr[i + 1];
				assertTrue("The key \"" + key + "\" not found", requestAttributes.containsKey(key));
				assertEquals("Value is incorrect for key: " + key, AttributeValue.stringAttributeValue(value),
						requestAttributes.get(key));
			}
		} else {
			assertEquals("The number of request arguments not zero", 0, requestAttributes.size());
		}

		List<SpanData.TimedEvent<Annotation>> timedEvents = span.getAnnotations().getEvents();

		if (!timedEvents.isEmpty()) {
			assertEquals("The number of timed events incorrect", 1, timedEvents.size());
			Annotation responseEvent = timedEvents.get(0).getEvent();
			assertTrue("Description of response event is wrong", responseEvent.getDescription().startsWith(responseDescription));
			Map<String, AttributeValue> responseAttributes = responseEvent.getAttributes();

			if (responseAttr != null && responseAttr.length > 0) {
				assertEquals("The number of response arguments must be even", 0, responseAttr.length % 2);

				assertEquals("The number of response arguments is incorrect", responseAttr.length / 2,
						responseAttributes.size());
				for (int i = 0; responseAttr.length > i; i += 2) {
					String key = (String)responseAttr[i];
					Object value = responseAttr[i + 1];
					assertTrue("The key \"" + key + "\" not found", responseAttributes.containsKey(key));
					assertEquals("Value is incorrect for key: " + key, value instanceof String ? AttributeValue.stringAttributeValue((String)value): AttributeValue.longAttributeValue((Integer)value),
							responseAttributes.get(key));
				}
			} else {
				assertEquals("The number of response attributes not zero", 0, responseAttributes.size());
			}
		} else {
			assertTrue("Response description not found", StringUtils.isBlank(responseDescription));
		}

	}

	private String encodeAbsUrl(String url) {
		try {
			return UriUtils.encode(url);
		} catch (URISyntaxException | MalformedURLException e) {
			return url;
		}
	}
	
	private String getSpanName(String method, String resourceName) {
		return "ABSSync: " + method + Constants.SPACE + resourceName;
	}

}
