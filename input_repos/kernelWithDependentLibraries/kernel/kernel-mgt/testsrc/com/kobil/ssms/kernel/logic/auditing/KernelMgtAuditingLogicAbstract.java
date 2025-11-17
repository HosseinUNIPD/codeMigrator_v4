package com.kobil.ssms.kernel.logic.auditing;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.security.Permission;
import java.util.*;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.tracing.SpanContainer;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.utils.ReflectionUtils;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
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
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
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
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import io.opencensus.common.Scope;
import io.opencensus.trace.Annotation;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.export.SpanData;

/**
 * @author Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelMgtAuditingLogicAbstract {
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class, LicenceLogic.class,
				UserRoleMgtLogic.class, UserManager.class, KernelConfigLogic.class, KernelAuditingLogic.class,
				KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
				LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class,
				PathProvider.class, LicenceService.class, ServerLogic.class, UpdateLoginDate.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, KernelMgtAuditingLogic.class, KernelAuditingBuffer.class, 
				TestTraceManager.class, TraceTestHandler.class, SpanInformationLogicKernel.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				LocaleBean.class, KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				KernelAuditingAssignment.class, IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class,
				ModuleManager.class, EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	private KernelMgtAuditingLogic kernelMgtAuditingLogic;

	@Inject
	EntityManager em;

	private static UserSession mockUserSession;

	private static String operatorName = "operator";

	private static int operatorRoleId = -1;
	
	private static KernelRole kernelRole;

	private static boolean firstTest = true;
	
    @Inject
    private TraceTestHandler testTraceHandler;
    
    @Inject
    private TestTraceManager testTraceManager;
    
    @Inject
    @Named("kernelSettings")
	private KernelSettings kernelSettings;

	@BeforeClass
	public static void setupClass() {
		firstTest = true;
		TestTraceManager.tweakExporterDelay();

	}

	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
			
			String roleName = "roleNameMgtAuditTests";
			kernelRole = addRoleToDb(roleName);
			operatorRoleId = kernelRole.getId();
			
			kernelSettings.setTraceAuditing(true);
		}
		mockUserSession = mock(UserSession.class);
		when(mockUserSession.isUserinRole(any())).thenReturn(true);
		when(mockUserSession.getRole()).thenReturn(kernelRole);
		when(mockUserSession.getName()).thenReturn(operatorName);

		kernelMgtAuditingLogic = setupKernelMgtAuditingLogic();
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void doAudit_5Parameters() throws Exception {
		String details = "doAudit_5Parameters";

		int subject = 2;
		KernelAuditingAction kernelAction = KernelAuditingAction.SSMSLOGIN_SOAP;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		int countAuditsBefore = KernelTestHelper.getAuditCount(em);
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAudit(subject, kernelAction.getKey(), moduleId, subjectid, details);
		em.getTransaction().commit();
		assertEquals("Count of audits must be increased", countAuditsBefore + 1, KernelTestHelper.getAuditCount(em));

		KernelAuditing kernelAuditing = KernelTestHelper.getLastAuditing(em);
		KernelTestHelper.validateAudit(kernelAuditing, details, subject, kernelAction.getKey(), moduleId, subjectid, operatorName, operatorRoleId, null);
	}

	@Test
	public void doAudit_5Parameters_FilteredOut() throws Exception {
		String details = "doAudit_5Parameters";

		int subject = 2;
		KernelAuditingAction kernelAction = KernelAuditingAction.SSMSLOGIN_SOAP;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		setAuditFilter(kernelAction.getKey());

		int countAuditsBefore = KernelTestHelper.getAuditCount(em);
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAudit(subject, kernelAction.getKey(), moduleId, subjectid, details);
		em.getTransaction().commit();
		assertEquals("Count of audits must not change", countAuditsBefore, KernelTestHelper.getAuditCount(em));
	}

	@Test
	public void doAudit_9Parameters() {
		String details = "doAudit_9Parameters";

		int subject = 3;
		KernelAuditingAction kernelAction = KernelAuditingAction.SSMSLOGIN;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;
		String ipAddress = "ipAddress-" + details;

		int countAuditsBefore = KernelTestHelper.getAuditCount(em);
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAudit(em, subject, kernelAction.getKey(), moduleId, subjectid, details, operatorName, operatorRoleId, ipAddress);
		em.getTransaction().commit();
		assertEquals("Count of audits must be increased", countAuditsBefore + 1, KernelTestHelper.getAuditCount(em));
		
		KernelAuditing kernelAuditing = KernelTestHelper.getLastAuditing(em);
		KernelTestHelper.validateAudit(kernelAuditing, details, subject, kernelAction.getKey(), moduleId, subjectid, operatorName, operatorRoleId, ipAddress);
	}

	/**No audit must be written.
	 * @throws Exception
	 */
	@Test
	public void doAudit_9Parameters_FilteredOut() throws Exception {
		String details = "doAudit_9Parameters";

		int subject = 3;
		KernelAuditingAction kernelAction = KernelAuditingAction.SSMSLOGIN;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;
		String ipAddress = "ipAddress-" + details;

		setAuditFilter(kernelAction.getKey());

		int countAuditsBefore = KernelTestHelper.getAuditCount(em);
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAudit(em, subject, kernelAction.getKey(), moduleId, subjectid, details, operatorName, operatorRoleId, ipAddress);
		em.getTransaction().commit();
		assertEquals("Count of audits must not change", countAuditsBefore, KernelTestHelper.getAuditCount(em));
	}


	private void setAuditFilter(int... actionNumbers) throws Exception {
		Set<Integer> auditFilter = new HashSet<>();
		for (int actionNumber : actionNumbers) {
			auditFilter.add(actionNumber);
		}
		
		Field field = KernelMgtAuditingLogic.class.getDeclaredField("auditFilter");
		field.setAccessible(true);
		field.set(kernelMgtAuditingLogic, auditFilter);
	}

	@Test
	public void doAudit_tracingTest() {
		kernelSettings.setTraceAuditing(true);

		String details = "doAudit_tracingTest";
		Scope scope = testTraceManager.startScopedSpan(details + "_span");

		int subject = 3;
		int action = 42;
		String moduleId = "moduleId-" + subject;
		String subjectId = "subjectid-" + details;
		String ipAddress = "ipAddress-" + details;

		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAudit(em, subject, action, moduleId, subjectId, details, operatorName, operatorRoleId, ipAddress);
		em.getTransaction().commit();
		

		KernelAuditing kernelAuditing = KernelTestHelper.getLastAuditing(em);
		KernelTestHelper.validateAudit(kernelAuditing, details, subject, action, moduleId, subjectId, operatorName, operatorRoleId, ipAddress);
		scope.close();

		String spanName = details + "_span";
		SpanContainer spanContainer = testTraceHandler.waitForExportContainer(spanName);

		assertNotNull(spanContainer);
        assertEquals("Span name is wrong", spanName, spanContainer.getSpan().getName());
        assertTrue("Root span does not have children spans", CollectionUtils.isNotEmpty(spanContainer.getChildSpans()));
        SpanData spanData = spanContainer.getChildSpans().get(0).getSpan();
        assertEquals("Span name is wrong", Constants.TRACING_TRANSACTION, spanData.getName());

        List<SpanData.TimedEvent<Annotation>> annotations = spanData.getAnnotations().getEvents();
        assertNotNull(annotations.get(0));

        SpanData.TimedEvent<Annotation> annotation = annotations.get(0);
        assertEquals("incorrect Description", "SSMS audit entry written to database", annotation.getEvent().getDescription());
        assertEquals("incorrect Audit Operator Name", AttributeValue.stringAttributeValue(operatorName), annotation.getEvent().getAttributes().get("ssms.auditing.operatorName"));
        assertEquals("incorrect Audit Details", AttributeValue.stringAttributeValue(details), annotation.getEvent().getAttributes().get("ssms.auditing.details"));
        assertEquals("incorrect Audit Module ID", AttributeValue.stringAttributeValue(moduleId), annotation.getEvent().getAttributes().get("ssms.auditing.moduleId"));
        assertEquals("incorrect Audit Action", AttributeValue.longAttributeValue(action), annotation.getEvent().getAttributes().get("ssms.auditing.action"));
        assertEquals("incorrect Audit Subject ID", AttributeValue.stringAttributeValue(subjectId), annotation.getEvent().getAttributes().get("ssms.auditing.subjectId"));
        assertEquals("incorrect Audit Subject", AttributeValue.longAttributeValue(subject), annotation.getEvent().getAttributes().get("ssms.auditing.subject"));
        assertEquals("incorrect Ip Address", AttributeValue.stringAttributeValue(ipAddress), annotation.getEvent().getAttributes().get("ssms.auditing.ipAddress"));
        assertEquals("incorrect Audit Operator Role ID", AttributeValue.longAttributeValue(operatorRoleId), annotation.getEvent().getAttributes().get("ssms.auditing.operatorRoleId"));
        assertNotNull("incorrect Audit Date", annotation.getEvent().getAttributes().get("ssms.auditing.logDate"));
	}

	@Test
	public void doAuditLoginFailure_OperatorNameIsNull() throws Exception {
		String details = "doAuditLoginFailure";

		int subject = 7;
		int action = 14;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		String operatorNameNull = null;
		UserSession mockUserSessionWithNulls = mock(UserSession.class);
		when(mockUserSessionWithNulls.isUserinRole((Permission)any())).thenReturn(true);
		when(mockUserSessionWithNulls.getRole()).thenReturn(null);
		when(mockUserSessionWithNulls.getName()).thenReturn(operatorNameNull);
		kernelMgtAuditingLogic.userSession = mockUserSessionWithNulls;

		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAuditLoginFailure(subject, action, moduleId, subjectid, details);
		em.getTransaction().commit();
		
		String operatorNameNotSet = KernelMgtAuditingLogic.OPERATORNAME_NOT_SET; // because no operator is set in UserSession, SSMS will write OPERATORNAME_NOT_SET
		KernelAuditing kernelAuditing = KernelTestHelper.getLastAuditing(em);
		Integer nullOperatorRoleId = null;
		KernelTestHelper.validateAudit(kernelAuditing, details, subject, action, moduleId, subjectid, operatorNameNotSet, nullOperatorRoleId, null);
	}

	@Test
	public void doAuditLoginFailure_OperatorNameIsEmpty() throws Exception {
		String details = "doAuditLoginFailure";

		int subject = 7;
		int action = 14;
		String moduleId = "moduleId-" + subject;
		String subjectid = "subjectid-" + details;

		String operatorNameEmpty = "";
		UserSession mockUserSessionWithNulls = mock(UserSession.class);
		when(mockUserSessionWithNulls.isUserinRole((Permission)any())).thenReturn(true);
		when(mockUserSessionWithNulls.getRole()).thenReturn(null);
		when(mockUserSessionWithNulls.getName()).thenReturn(operatorNameEmpty);
		kernelMgtAuditingLogic.userSession = mockUserSessionWithNulls;

		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAuditLoginFailure(subject, action, moduleId, subjectid, details);
		em.getTransaction().commit();
		
		String operatorNameNotSet = KernelMgtAuditingLogic.OPERATORNAME_NOT_SET; // because no operator is set in UserSession, SSMS will write OPERATORNAME_NOT_SET
		KernelAuditing kernelAuditing = KernelTestHelper.getLastAuditing(em);
		Integer nullOperatorRoleId = null;
		KernelTestHelper.validateAudit(kernelAuditing, details, subject, action, moduleId, subjectid, operatorNameNotSet, nullOperatorRoleId, null);
	}

	@Test
	public void doAuditLoginFailure_UserSession_Name_is_empty() {
		int subject = 7;
		int action = 14;
		String moduleId = "moduleId-" + subject;
		String details = "doAuditLoginFailure";
		String subjectid = "subjectid-" + details;
		String operatorName = "ON_1";
		UserSession mockUserSessionWithNulls = mock(UserSession.class);
		when(mockUserSessionWithNulls.isUserinRole((Permission)any())).thenReturn(true);
		when(mockUserSessionWithNulls.getRole()).thenReturn(null);
		when(mockUserSessionWithNulls.getName()).thenReturn(operatorName);
		kernelMgtAuditingLogic.userSession = mockUserSessionWithNulls;
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAuditLoginFailure(subject, action, moduleId, subjectid, details);
		em.getTransaction().commit();
		KernelAuditing kernelAuditing = KernelTestHelper.getLastAuditing(em);
		Integer nullOperatorRoleId = null;
		KernelTestHelper.validateAudit(kernelAuditing, details, subject, action, moduleId, subjectid, operatorName, nullOperatorRoleId, null);
	}

	@Test
	public void doAuditLoginFailure_KernelAuditing_is_null() {
		int subject = 7;
		KernelAuditingAction action = KernelAuditingAction.SSMSADD;
		String moduleId = "moduleId-" + subject;
		String details = "doAuditLoginFailure";
		String subjectid = "subjectid-" + details;
		String operatorName = "ON_1";
		KernelAuditing kernelAuditingBefore = KernelTestHelper.getLastAuditing(em);
		assertNotNull(kernelAuditingBefore);
		UserSession mockUserSessionWithNulls = mock(UserSession.class);
		when(mockUserSessionWithNulls.isUserinRole((Permission)any())).thenReturn(true);
		when(mockUserSessionWithNulls.getRole()).thenReturn(null);
		when(mockUserSessionWithNulls.getName()).thenReturn(operatorName);
		KernelSettingsMaster kernelSettings = new KernelSettingsMaster();
		kernelSettings.setAuditFilter(action.name());
		try {
			Field kernelAuditingAssignment = KernelMgtAuditingLogic.class.getDeclaredField("kernelAuditingAssignment");
			kernelAuditingAssignment.setAccessible(true);
			KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
			Field auditingActionsSet = KernelAuditingAssignment.class.getDeclaredField("auditingActionsSet");
			auditingActionsSet.setAccessible(true);
			Set<AuditingAction> actions = new HashSet<AuditingAction>(Arrays.asList(KernelAuditingAction.values()));
			auditingActionsSet.set(auditingAssignment, actions);
			kernelAuditingAssignment.set(kernelMgtAuditingLogic, auditingAssignment);
		} catch (NoSuchFieldException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		}
		kernelMgtAuditingLogic.kernelSettings = kernelSettings;
		kernelMgtAuditingLogic.init();
		kernelMgtAuditingLogic.listenKernelSettings(kernelSettings);
		kernelMgtAuditingLogic.userSession = mockUserSessionWithNulls;
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAuditLoginFailure(subject, action.key, moduleId, subjectid, details);
		em.getTransaction().commit();
		KernelAuditing kernelAuditingAfter = KernelTestHelper.getLastAuditing(em);
		assertNotNull(kernelAuditingAfter);
		assertTrue(kernelAuditingAfter.toString().equals(kernelAuditingBefore.toString()));
	}

	@Test
	public void doAuditLoginFailure_UserSession_is_null() {
		int subject = 7;
		int action = 14;
		String moduleId = "moduleId-" + subject;
		String details = "doAuditLoginFailure";
		String subjectid = "subjectid-" + details;
		KernelAuditing kernelAuditingBefore = KernelTestHelper.getLastAuditing(em);
		assertNotNull(kernelAuditingBefore);
		kernelMgtAuditingLogic.userSession = null;
		em.getTransaction().begin();
		kernelMgtAuditingLogic.doAuditLoginFailure(subject, action, moduleId, subjectid, details);
		em.getTransaction().commit();
		KernelAuditing kernelAuditingAfter = KernelTestHelper.getLastAuditing(em);
		assertNotNull(kernelAuditingAfter);
		assertTrue(kernelAuditingAfter.toString().equals(kernelAuditingBefore.toString()));
	}

	@Test
	public void collectAuditSubjectsAndActions_empty() throws Exception {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		List<String> modulesList = auditingAssignment.getModulesList();
		assertTrue(modulesList.isEmpty());
		ModuleManager  moduleManager  = mock(ModuleManager.class);
		Map<String, ModuleControl> moduleControlMap = new HashMap<String, ModuleControl>();
		when(moduleManager.getModulesControlMap()).thenReturn(moduleControlMap);
		ReflectionUtils.setPrivateField(auditingAssignment, "moduleManager", moduleManager);
		auditingAssignment.init();
		assertTrue(modulesList.isEmpty());
	}

	@Test
	public void collectAuditSubjectsAndActions_success() throws Exception {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		List<String> modulesList = auditingAssignment.getModulesList();
		assertTrue(modulesList.isEmpty());
		ModuleManager  moduleManager  = mock(ModuleManager.class);
		Map<String, ModuleControl> moduleControlMap = new HashMap<String, ModuleControl>();
		ModuleControl moduleControl = new KernelModuleControlMgt();
		moduleControlMap.put(moduleControl.getModuleId(), moduleControl);
		when(moduleManager.getModulesControlMap()).thenReturn(moduleControlMap);
		ReflectionUtils.setPrivateField(auditingAssignment, "moduleManager", moduleManager);
		auditingAssignment.init();
		assertNotNull(modulesList);
		assertEquals(1, modulesList.size());
	}

	@Test
	public void collectAuditSubjectsAndActions_trace_success() throws Exception {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		Logger.getLogger(KernelAuditingAssignment.class).setLevel(Level.TRACE);
		List<String> modulesList = auditingAssignment.getModulesList();
		assertTrue(modulesList.isEmpty());
		ModuleManager  moduleManager  = mock(ModuleManager.class);
		Map<String, ModuleControl> moduleControlMap = new HashMap<String, ModuleControl>();
		ModuleControl moduleControl = new KernelModuleControlMgt();
		moduleControlMap.put(moduleControl.getModuleId(), moduleControl);
		when(moduleManager.getModulesControlMap()).thenReturn(moduleControlMap);
		ReflectionUtils.setPrivateField(auditingAssignment, "moduleManager", moduleManager);
		auditingAssignment.init();
		assertNotNull(modulesList);
		assertEquals(1, modulesList.size());
	}

	@Test
	public void collectAuditSubjectsAndActions_getAuditingActions_null() throws Exception {
		KernelAuditingAssignment auditingAssignment = new KernelAuditingAssignment();
		List<String> modulesList = auditingAssignment.getModulesList();
		assertTrue(modulesList.isEmpty());
		ModuleManager  moduleManager  = mock(ModuleManager.class);
		Map<String, ModuleControl> moduleControlMap = new HashMap<String, ModuleControl>();
		ModuleControl moduleControl = mock( KernelModuleControlMgt.class);
		when(moduleControl.getAuditingActions()).thenThrow(new NullPointerException("NPE"));
		moduleControlMap.put(moduleControl.getModuleId(), moduleControl);
		when(moduleManager.getModulesControlMap()).thenReturn(moduleControlMap);
		ReflectionUtils.setPrivateField(auditingAssignment, "moduleManager", moduleManager);
		auditingAssignment.init();
		assertNotNull(modulesList);
		assertEquals(0, modulesList.size());
	}

	private KernelMgtAuditingLogic setupKernelMgtAuditingLogic() throws Exception {
		KernelMgtAuditingLogic kernelMgtAuditingLogic = new KernelMgtAuditingLogic();
		kernelMgtAuditingLogic.userSession = mockUserSession;
		kernelMgtAuditingLogic.em = em;
		kernelMgtAuditingLogic.kernelSettings = kernelSettings;
		kernelMgtAuditingLogic.listenKernelSettings(new KernelSettingsMaster()); // auditFilter will be empty

		return kernelMgtAuditingLogic;
	}

	private KernelRole addRoleToDb(String roleName) throws Exception {
		return addRoleToDb(roleName, true, true, true);
	}

	private KernelRole addRoleToDb(String roleName, boolean isActive, boolean isSystemRole, boolean accessToAllUsers) throws Exception {

		KernelRole roleToAdd = new KernelRole();
		roleToAdd.setRole(roleName);
		roleToAdd.setActive(isActive);
		roleToAdd.setSystemRole(isSystemRole);
		roleToAdd.setAccessToAllUsers(accessToAllUsers);

		em.getTransaction().begin();
		em.persist(roleToAdd);
		em.flush();
		em.getTransaction().commit();
		
		return roleToAdd;
	}
	
}
