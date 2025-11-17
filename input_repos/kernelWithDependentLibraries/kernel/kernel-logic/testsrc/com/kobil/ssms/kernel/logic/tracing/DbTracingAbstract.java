package com.kobil.ssms.kernel.logic.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.common.collect.ImmutableMap;
import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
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
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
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
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.UnitTestUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Status;
import io.opencensus.trace.export.SpanData;

/**
 * @author Konstantin Shchenyatskiy
 *
 */
@RunWith(Arquillian.class)
public abstract class DbTracingAbstract {

	public static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive.addClasses(CommunicationManager.class, EntityTransactionInterceptor.class,
				InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
				KernelCommunicationLogic.class, KernelConfigLogic.class, ITTestAuditingLogic.class,
				KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
				LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
				MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
				TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
				X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, TraceTestHandler.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class );
	}

	@Inject
	UserManager userManager;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	EntityManager em;

	@Inject
    TraceTestHandler testTraceHandler;

	@Inject
    TestTraceManager testTraceManager;

	private static boolean firstTest = true;
	
	 @BeforeClass
     public static void setupClass() {
         firstTest = true;
         TestTraceManager.tweakExporterDelay();
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
		}
		kernelSettings.setAllowToChangeUserID(true);
		testTraceHandler.init();
	}

	@After
	public void tearDown() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelUser").executeUpdate();
		transaction.commit();
		
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void dbTracingTest() throws Exception {
		String userLoginId = "dbTracingTestUser";

		String spanName = "dbTracingTest";
		Scope scope = testTraceManager.startScopedSpan(spanName);

		String userId = userManager.addUser(userLoginId);
		userManager.deleteUser(userId);

		scope.close();

		testTraceHandler.waitForExport(3);
		SpanContainer spanContainer = testTraceHandler.getSpanContainerBySpanName(spanName);
		assertNotNull("Span container is null", spanContainer);

		SpanData spanData = spanContainer.getSpan();
		assertNotNull("Span data is null", spanData);
		assertEquals("Name of span is wrong", spanName, spanData.getName());
		assertFalse("Span's child does not exist", CollectionUtils.isEmpty(spanContainer.getChildSpans()));
		assertEquals("Wrong the number of spans", 2, spanContainer.getChildSpans().size());

		Map<String, String> attributesToCheck = ImmutableMap
				.of("ssms.dbTransaction.status", "COMMITTED", "ssms.dbTransaction.class",
						"com.kobil.ssms.kernel.logic.user.UserManager", "ssms.dbTransaction.method", "addUser");

		validateDatabaseSpan(spanContainer.getChildSpans().get(0), attributesToCheck);

		attributesToCheck = ImmutableMap
				.of("ssms.dbTransaction.status", "COMMITTED", "ssms.dbTransaction.class",
						"com.kobil.ssms.kernel.logic.user.UserManager", "ssms.dbTransaction.method", "deleteUsers");

		validateDatabaseSpan(spanContainer.getChildSpans().get(1), attributesToCheck);

	}

	private void validateDatabaseSpan(SpanContainer container, Map<String, String> attributesToCheck) {
	 	assertNotNull("Span container is null", container);
	 	assertTrue("Span's children exist", CollectionUtils.isEmpty(container.getChildSpans()));

	 	SpanData spanData = container.getSpan();
	 	assertNotNull("Span data is null", spanData);
		assertEquals("Name of span is wrong", Constants.TRACING_TRANSACTION, spanData.getName());
		assertEquals("Span's status is wrong", Status.OK, spanData.getStatus());

		Map<String, AttributeValue> attributes = spanData.getAttributes().getAttributeMap();
		assertEquals("The number of attributes is wrong", 3, attributes.size());

		attributesToCheck.forEach((k, v) -> {
			assertTrue("The attribute name does not exist", attributes.containsKey(k));
			assertEquals("The attribute value is wrong", AttributeValue.stringAttributeValue(v), attributes.get(k));
		});
	}
}
