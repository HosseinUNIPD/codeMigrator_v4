package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.security.Permission;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import org.apache.commons.lang.reflect.FieldUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.AdvancedSettingsWsProxy;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingBuffer;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogic;
import com.kobil.ssms.kernel.logic.cert.KernelCertificateLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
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
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.storage.period.KernelStoragePeriodCleaner;
import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodTaskManager;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

@RunWith(Arquillian.class)
public abstract class KernelManagementWsStorageAbstract {
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingAssignment.class,
				KernelCommunicationLogicFake.class, MembershipLogic.class, KernelSettingsProducer.class,
				LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class,
				PathProvider.class, LicenceService.class, ServerLogic.class, UpdateLoginDate.class,
				KernelAuditingLogic.class, KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class,
				KernelModuleControlMgt.class, SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class,
				SsmsSyncServiceProvider.class, SsmsTasksManager.class, CalculateConfigValue.class,
				SyncServicesMonitor.class, DbTextResources.class, AdvancedSettingsWsProxy.class, TestTraceManager.class,
				SpanInformationLogicKernel.class, KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class,
				TraceTestHandler.class, IamSettingsProducer.class, IamLogin.class, StoragePeriodTaskManager.class,
				KernelStoragePeriodCleaner.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TenantContextMock.class, MasterTenant.class, TestTraceManager.class, KernelTenantLogic.class,
				DefaultTenant.class, TenantSessionContext.class, ReadonlyEntityManager.class, KernelUserGroupLogic.class,
				EventRequestLogic.class, KernelGroupLogic.class, SsmsMonitorManager.class, KernelModuleMonitor.class,
				RequestsStatisticsManager.class, KernelAuditingBuffer.class, KernelCVCertificateLogic.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	UserManager userManager;
	
	@Inject
	EntityManager em;

	@Inject
	KernelAuditingLogic kernelAuditingLogic;
		
	@Inject
	UserSession userSession;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	KernelSettings kernelSettings;

	@Inject
	KernelAuditingWSLogicWrapper kernelAuditingWSLogicWrapper;

	@Inject
	AdvancedSettingsWsProxy advancedSettingsWsProxy;

	@Inject
	StoragePeriodTaskManager storagePeriodTaskManager;
	
	@Inject
	TenantContext tenantCtx;


	private static final int STORAGE_TIME = 2;

	private static final String SHOULD_BE_REMOVED = "shouldBeRemoved";
	private static final int ACTION_SSMSADD = KernelAuditingAction.SSMSADD.getKey();
	private static final int ACTION_SSMSLOCK = KernelAuditingAction.SSMSLOCK.getKey();

	private static final int SUBJECT_SSMSUSER = KernelAuditingSubject.SSMSUSER.getKey();
	private static final int SUBJECT_SSMSGROUP = KernelAuditingSubject.SSMSGROUP.getKey();

	private static final String MODULE_ID = KernelModuleControl.ID;

	private static final String HIBERNATE_BATCH_SIZE = "hibernate.jdbc.batch_size";
	
	private static int expectedCountRemovedItems_combined_kernel_audits = 0;

	private static final int operatorRoleId = 1;
	private static final String operatorName = "StorageOperator";
	private static KernelRole operatorRole;

	// StoragePeriodTaskManager writes audits with roleId "ADMIN" and operatorName "KERNEL_STORAGE_PERIOD_CLEANUP"
	private static final int ROLE_ID_ADMIN = 2; 
	private static final String OPERATORNAME_TASK = "KERNEL_STORAGE_PERIOD_CLEANUP";
	
	private static boolean firstRun = true;
	
	private KernelManagementWs kernelManagementWs;

	protected static void setupBeforeDatabaseInitialization() throws Exception {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	 @BeforeClass
     public static void setupClass() {
		 firstRun = true;
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;
			kernelSettings.setTableMaximumLength(25000);
		}
		SettingsProducer.setMgtRunning(true);

		kernelManagementWs = setupKernelManagementWs();

		KernelTestHelper.removeAllAuditEntries(em);
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	@Test
	public void getStorageCleanupCombinedStatistic_NoPermission() throws Exception {
		String userLoginId = "getStorageCleanupCombinedStatistic_NoPermission";
		
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getStorageCleanupCombinedStatistic();
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getStorageCleanupNewestStatistic_NoPermission() throws Exception {
		String userLoginId = "getStorageCleanupNewestStatistic_NoPermission";
		
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getStorageCleanupNewestStatistic();
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void isStorageCleanupRunning_NoPermission() throws Exception {
		String userLoginId = "isStorageCleanupRunning_NoPermission";
		
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.isStorageCleanupRunning();
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void stopStorageCleanup_NoPermission() throws Exception {
		String userLoginId = "stopStorageCleanup_NoPermission";
		
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.stopStorageCleanup();
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void startStorageCleanup_NoPermission() throws Exception {
		String userLoginId = "startStorageClean_NoPermission";
		
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.startStorageCleanup(STORAGE_TIME, false);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void startStorageCleanup_DryRun() throws Exception {
		int countOfItemsToBeDeleted = 3;
		

		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSUSER, ACTION_SSMSADD, MODULE_ID,
				"subjectIdDry1", "detailsDry1", null, operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "detailsDry2", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 0), operatorName, operatorRoleId, operatorRole, "ipAddress");		
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "detailsDry3", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 1), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				"subjectIdDry4", "detailsDry4", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, -1), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "detailsDry4", KernelTestHelper.yearsAndDaysInPast(2*STORAGE_TIME, 200), operatorName, operatorRoleId, operatorRole, "ipAddress");
		validateCountOfAudits(5, countOfItemsToBeDeleted);

		// Wait a second. Cleaner task will not delete an audit, which was created in identical second two years ago!
		Thread.sleep(1000);

		boolean result = kernelManagementWs.startStorageCleanup(STORAGE_TIME, true);
		assertTrue("wrong result", result);

		waitForDeletionTaskToComplete(20);

		validateCountOfAudits(5 + 1, countOfItemsToBeDeleted); // the 1 is for the audit written by StoragePeriodTaskManager
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSSTORAGEPERIOD, KernelAuditingAction.SSMSREMOVE, KernelModuleControl.ID,
				"Number of entries (found during dry run) is " + countOfItemsToBeDeleted, KernelModuleControl.ID, OPERATORNAME_TASK, ROLE_ID_ADMIN, null);

		KernelTestHelper.validateNewestStatistic(kernelManagementWs.storagePeriodTaskManager.getNewestStatistic(), MODULE_ID, STORAGE_TIME, countOfItemsToBeDeleted);
		validateStorageCleanupNewestResult(kernelManagementWs.getStorageCleanupNewestStatistic(), MODULE_ID, STORAGE_TIME, countOfItemsToBeDeleted);
		KernelTestHelper.validateCombinedStatistic(kernelManagementWs.storagePeriodTaskManager.getCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
		validateStorageCleanupCombinedResult(kernelManagementWs.getStorageCleanupCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
	}

	@Test
	 public void startStorageCleanup() throws Exception {
		int countOfItemsToBeDeleted = 3;
		expectedCountRemovedItems_combined_kernel_audits = expectedCountRemovedItems_combined_kernel_audits + countOfItemsToBeDeleted;

		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSUSER, ACTION_SSMSADD, MODULE_ID,
				"subjectId11", "details11", null, operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "details12", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 0), operatorName, operatorRoleId, operatorRole, "ipAddress");		
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "details13", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 1), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				"subjectId14", "details14", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, -1), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "details14", KernelTestHelper.yearsAndDaysInPast(2*STORAGE_TIME, 200), operatorName, operatorRoleId, operatorRole, "ipAddress");
		validateCountOfAudits(5, countOfItemsToBeDeleted);
		
		// Wait a second. Cleaner task will not delete an audit, which was created in identical second two years ago!
		Thread.sleep(1000);

		boolean result = kernelManagementWs.startStorageCleanup(STORAGE_TIME, false);
		assertTrue("wrong result", result);

		waitForDeletionTaskToComplete(20);
		
		validateCountOfAudits(2 + 1, 0); // the 2 is for the audit written by StoragePeriodTaskManager
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSSTORAGEPERIOD, KernelAuditingAction.SSMSREMOVE, KernelModuleControl.ID,
				"Number of removed entries is " + countOfItemsToBeDeleted, KernelModuleControl.ID, OPERATORNAME_TASK, ROLE_ID_ADMIN, null);

		KernelTestHelper.validateNewestStatistic(kernelManagementWs.storagePeriodTaskManager.getNewestStatistic(), MODULE_ID, STORAGE_TIME, countOfItemsToBeDeleted);
		validateStorageCleanupNewestResult(kernelManagementWs.getStorageCleanupNewestStatistic(), MODULE_ID, STORAGE_TIME, countOfItemsToBeDeleted);
		KernelTestHelper.validateCombinedStatistic(kernelManagementWs.storagePeriodTaskManager.getCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
		validateStorageCleanupCombinedResult(kernelManagementWs.getStorageCleanupCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
	}

	@Test
	public void startStorageCleanup_startTwice() throws Exception {
		int countOfItemsToBeDeleted = 3;
		
		expectedCountRemovedItems_combined_kernel_audits = expectedCountRemovedItems_combined_kernel_audits + countOfItemsToBeDeleted;

		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSUSER, ACTION_SSMSADD, MODULE_ID,
				"subjectId1", "details1", null, operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "details2", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 0), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "details3", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 1), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				"subjectId4", "details4", KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, -1), operatorName, operatorRoleId, operatorRole, "ipAddress");
		KernelTestHelper.setupInDbAuditing(em, SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
				SHOULD_BE_REMOVED, "details5", KernelTestHelper.yearsAndDaysInPast(2*STORAGE_TIME, 200), operatorName, operatorRoleId, operatorRole, "ipAddress");
		validateCountOfAudits(5, countOfItemsToBeDeleted);

		// Wait a second. Cleaner task will not delete an audit, which was created in identical second two years ago!
		Thread.sleep(1000);

		boolean result = kernelManagementWs.startStorageCleanup(STORAGE_TIME, false);
		assertTrue("wrong result", result);

		// Starting the cleanup a second time must not be possible.
		result = kernelManagementWs.startStorageCleanup(STORAGE_TIME, false);
		assertFalse("wrong result on second call", result);

		waitForDeletionTaskToComplete(20);
		
		validateCountOfAudits(2 + 1,0); // the 1 is for the audit written by StoragePeriodTaskManager
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSSTORAGEPERIOD, KernelAuditingAction.SSMSREMOVE, KernelModuleControl.ID,
				"Number of removed entries is " + countOfItemsToBeDeleted, KernelModuleControl.ID, OPERATORNAME_TASK, ROLE_ID_ADMIN, null);

		KernelTestHelper.validateNewestStatistic(kernelManagementWs.storagePeriodTaskManager.getNewestStatistic(), MODULE_ID, STORAGE_TIME, countOfItemsToBeDeleted);
		validateStorageCleanupNewestResult(kernelManagementWs.getStorageCleanupNewestStatistic(), MODULE_ID, STORAGE_TIME, countOfItemsToBeDeleted);
		KernelTestHelper.validateCombinedStatistic(kernelManagementWs.storagePeriodTaskManager.getCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
		validateStorageCleanupCombinedResult(kernelManagementWs.getStorageCleanupCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
	}

	@Test
	public void startStorageCleanup_Thousands() throws Exception {
		int hibernateBatchSize = determineBatchSetting();

		int countRemain = 1200;
		insertBatch_Remain(countRemain, hibernateBatchSize);

		int countDelete = 2222; // deletion of 22220 lastet 70 seconds 
		insertBatch_ShouldBeRemoved(countDelete, hibernateBatchSize);

		validateCountOfAudits(countRemain + countDelete, countDelete);

		// dry run
		boolean result = kernelManagementWs.startStorageCleanup(STORAGE_TIME, true);
		assertTrue("wrong result", result);
		waitForDeletionTaskToComplete(120);
		validateCountOfAudits(countRemain + countDelete + 1, countDelete); // the 1 is for the audit written by StoragePeriodTaskManager
		int backup = AuditingTestUtils.ALLOWED_MS;
		AuditingTestUtils.ALLOWED_MS = 60000;
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSSTORAGEPERIOD, KernelAuditingAction.SSMSREMOVE, KernelModuleControl.ID,
				"Number of entries (found during dry run) is " + countDelete, KernelModuleControl.ID, OPERATORNAME_TASK, ROLE_ID_ADMIN, null);
		AuditingTestUtils.ALLOWED_MS = backup;
		KernelTestHelper.validateNewestStatistic(kernelManagementWs.storagePeriodTaskManager.getNewestStatistic(), MODULE_ID, STORAGE_TIME, countDelete);
		validateStorageCleanupNewestResult(kernelManagementWs.getStorageCleanupNewestStatistic(), MODULE_ID, STORAGE_TIME, countDelete);
		KernelTestHelper.validateCombinedStatistic(kernelManagementWs.storagePeriodTaskManager.getCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
		validateStorageCleanupCombinedResult(kernelManagementWs.getStorageCleanupCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);

		// real run
		expectedCountRemovedItems_combined_kernel_audits = expectedCountRemovedItems_combined_kernel_audits + countDelete;
		result = kernelManagementWs.startStorageCleanup(STORAGE_TIME, false);
		assertTrue("wrong result", result);
		waitForDeletionTaskToComplete(120);
		validateCountOfAudits(countRemain + 2, 0); // the 2 is for the audits written by StoragePeriodTaskManager
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSSTORAGEPERIOD, KernelAuditingAction.SSMSREMOVE, KernelModuleControl.ID,
				"Number of removed entries is " + countDelete, KernelModuleControl.ID, OPERATORNAME_TASK, ROLE_ID_ADMIN, null);
		KernelTestHelper.validateNewestStatistic(kernelManagementWs.storagePeriodTaskManager.getNewestStatistic(), MODULE_ID, STORAGE_TIME, countDelete);
		validateStorageCleanupNewestResult(kernelManagementWs.getStorageCleanupNewestStatistic(), MODULE_ID, STORAGE_TIME, countDelete);
		KernelTestHelper.validateCombinedStatistic(kernelManagementWs.storagePeriodTaskManager.getCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
		validateStorageCleanupCombinedResult(kernelManagementWs.getStorageCleanupCombinedStatistic(), MODULE_ID, expectedCountRemovedItems_combined_kernel_audits);
	}

	private void insertBatch_Remain(int countRemain, int hibernateBatchSize) {
		System.out.print("insertRemain: " + countRemain);
		long start = System.currentTimeMillis();

		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		for (int i = 0; i < countRemain; i++) {
			KernelAuditing auditingEntry = setupAuditing(SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
					"mustRemain","mustRemain"+i,  null, operatorName, operatorRoleId, operatorRole, "ipAddress");
			em.persist(auditingEntry);
			
			if ((i % hibernateBatchSize ) == 0) {
				em.flush();
				em.clear();
			}
		}
		transaction.commit();

		System.out.println("...done after " + (System.currentTimeMillis()-start) + "ms");
	}

	private void insertBatch_ShouldBeRemoved(int countDelete, int hibernateBatchSize) {
		System.out.print("insertShouldBeRemoved: " + countDelete);
		long start = System.currentTimeMillis();

		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		for (int i = 0; i < countDelete; i++) {
			KernelAuditing auditingEntry = setupAuditing(SUBJECT_SSMSGROUP, ACTION_SSMSLOCK, MODULE_ID,
					SHOULD_BE_REMOVED, "beRemoved" + i, KernelTestHelper.yearsAndDaysInPast(STORAGE_TIME, 1), operatorName, operatorRoleId, operatorRole, "ipAddress");
			em.persist(auditingEntry);
			
			if ((i % hibernateBatchSize ) == 0) {
				em.flush();
				em.clear();
			}
		}
		transaction.commit();

		System.out.println("...done after " + (System.currentTimeMillis()-start) + "ms");
	}

	private int determineBatchSetting() {
		Map<String, Object> emProperties = em.getEntityManagerFactory().getProperties();
		return Integer.parseInt((emProperties.get(HIBERNATE_BATCH_SIZE) == null) ? "50"
				: (String) emProperties.get(HIBERNATE_BATCH_SIZE));
	}

	private KernelAuditing setupAuditing(Integer subject, Integer action, String moduleId,
			String subjectId, String details, Date timestamp, String operatorName, Integer operatorRoleId, KernelRole operatorRole, String ipAddress) {
		KernelAuditing auditingEntry = new KernelAuditing();
		auditingEntry.setAuditSubject(subject);
		auditingEntry.setAuditAction(action);
		auditingEntry.setAuditModuleId(moduleId);
		auditingEntry.setAuditSubjectId(subjectId);
		auditingEntry.setAuditDetails(details);
		if (timestamp == null) {
			timestamp = new Date();
		}
		auditingEntry.setAuditTimestamp(timestamp);
		auditingEntry.setAuditOperatorName(operatorName);
		auditingEntry.setAuditOperatorRoleId(operatorRoleId);
		auditingEntry.setKernelRole(operatorRole);
		auditingEntry.setIpAddress(ipAddress);
		return auditingEntry;
	}

	private KernelManagementWs setupKernelManagementWs_WithoutPermission(String userLoginId) throws Exception {
		kernelManagementWs.userSession = mock(UserSession.class);
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		when(kernelManagementWs.userSession.isUserinRole((Permission)any())).thenReturn(false);
		when(kernelManagementWs.userSession.getName()).thenReturn(userLoginId);
		return kernelManagementWs;
	}

	private KernelManagementWs setupKernelManagementWs() throws Exception {
		KernelManagementWs kernelManagementWs = new KernelManagementWs();
		kernelManagementWs.userSession = userSession;

		userSession.setCommonName(operatorName);
		operatorRole = kernelRoleLogic.getKernelRoleById(operatorRoleId);
		userSession.setRole(operatorRole);

		X509CertificateLogic x509CertificateLogic = new X509CertificateLogic();
		Field field = X509CertificateLogic.class.getDeclaredField("em");
		field.setAccessible(true);
		field.set(x509CertificateLogic, em);
		
		KernelCertificateLogic kernelCertificateLogic = new KernelCertificateLogic();
		field = KernelCertificateLogic.class.getDeclaredField("x509CertificateLogic");
		field.setAccessible(true);
		field.set(kernelCertificateLogic, x509CertificateLogic);
		
		kernelManagementWs.kernelCertificateLogic = kernelCertificateLogic;
		kernelManagementWs.userManager = userManager;
		kernelManagementWs.kernelAuditingWSLogicWrapper = kernelAuditingWSLogicWrapper;
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		kernelManagementWs.storagePeriodTaskManager = storagePeriodTaskManager;

		return kernelManagementWs;
	}

	private void validateCountOfAudits(int expectedCount_total, int expectedCount_DetailsIsShouldBeDeleted) throws Exception {
		assertEquals("Wrong size expectedCount_total", expectedCount_total, KernelTestHelper.getAuditCount(em));

		KernelAuditingFilter kernelAuditingFilter = new KernelAuditingFilter();
		kernelAuditingFilter.setSubjectId(SHOULD_BE_REMOVED);
		kernelAuditingFilter.setFrom(KernelTestHelper.yearsAndDaysInPast(10, 0)); // either FROM or TO must be set in filter
		kernelAuditingFilter.setLimit(25000);
		KernelAuditingInfo kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter,null,null);
		assertEquals("Wrong size expectedCount_DetailsIsShouldBeDeleted", expectedCount_DetailsIsShouldBeDeleted, kernelAuditingInfo.getAuditingInfoItems().size());
		assertFalse("Wrong MoreResultsAvailable", kernelAuditingInfo.isMoreResultsAvailable());
	}

	/**Wait until the deletion task has finished.
	 * @param seconds Seconds to wait
	 * @throws InterruptedException
	 */
	private void waitForDeletionTaskToComplete(int seconds) throws Exception {
		for (int i = 0; i < seconds; i++) {
			System.out.println("waiting for deletion task to be finished: " + i);
			
			boolean result = kernelManagementWs.isStorageCleanupRunning();
			if (result == false) {
				return;
			}
			Thread.sleep(1000);
		}
		fail("Cleaner job did not finish within " + seconds + "seconds");
	}

	private static void validateStorageCleanupCombinedResult(StorageCleanupCombinedResult combinedResult, String moduleId, int countOfItemsToBeDeleted) {
		List<StorageCleanupCombinedModuleResult> list = combinedResult.getCombinedModuleResults();
		for (StorageCleanupCombinedModuleResult combinedModuleResult : list) {
			if (combinedModuleResult.getModuleId().equals(moduleId)) {
				assertEquals("wrong count of removed items for module=" + moduleId, countOfItemsToBeDeleted, combinedModuleResult.getAmountOfRemovedObjects());
				return;
			}
		}
		fail("combinedResult not as expected for module=" + moduleId);
	}

	private void validateStorageCleanupNewestResult(StorageCleanupNewestResult newestStatistic,
			String moduleId, int storageTime, int countOfItemsToBeDeleted) {
		List<StorageCleanupNewestModuleResult> list = newestStatistic.getNewestModuleResults();
		for (StorageCleanupNewestModuleResult newestModuleResult : list) {
			if (newestModuleResult.getModuleId().equals(moduleId)) {
				assertEquals("wrong storage time for module=" + moduleId, storageTime, newestModuleResult.getStoragePeriod());
				assertEquals("wrong AmountOfRemovedObjects for module=" + moduleId, countOfItemsToBeDeleted, newestModuleResult.getAmountOfRemovedObjects());
				long twoMinutesAgo = System.currentTimeMillis() - 120 * 1000;
				assertTrue("timestamp is too old for module=" + moduleId, newestModuleResult.getTime().getTime() > twoMinutesAgo);
				return;
			}
		}
		fail("newestModuleResult not as expected for module=" + moduleId);
	}

}
