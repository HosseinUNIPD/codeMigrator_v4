package com.kobil.ssms.kernel.logic.task;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.task.ScheduledSsmsTask.Information;
import com.kobil.ssms.kernel.logic.tenant.*;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.inject.Inject;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(Arquillian.class)
public class SsmsTasksManagerTest {

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar").addClasses(new Class<?>[] {
				EntityManagerHSQLProducer.class, DatabaseEncryption.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelTenantLogic.class, X509CertificateLogic.class,
				KernelRoleLogic.class, TenantSessionContext.class, RolePermissionLogic.class, UserRoleMgtLogic.class,
				KernelJunitTestAuditingLogic.class, KernelCommunicationLogicFake.class, RolePermissionAssignment.class,
				KernelRoleLogic.class, RolePermissionLogic.class, UserSession.class, LicenceService.class,
				KernelAuthorizationRequirements.class, UpdateLoginDate.class, LocalConfigProvider.class,
				KernelSettingsProducer.class, RoleCertificateManager.class, UserManager.class, KernelConfigLogic.class,
				KernelNodeLogic.class, KernelAuditingLogic.class, TenantSessionContext.class, MasterTenant.class,
				ReadonlyEntityManager.class, KernelCVCertificateLogic.class, LocaleBean.class, ModuleManager.class,
				TenantManager.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsTasksManager.class, CalculateConfigValue.class, TestTraceManager.class,
				DefaultTenant.class, EventRequestLogic.class, LicenceLogic.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class }).addAsManifestResource(
						new StringAsset(("<beans><interceptors><class>" + EntityTransactionInterceptor.class.getName()
								+ "</class>" + "</interceptors></beans>")),
						ArchivePaths.create("beans.xml"));
	}

	private static boolean firstRun = true;

	private static TasksResult tasksResult = new TasksResult();

	private static class TasksResult {
		private Map<SsmsTask, List<Long>> tasks = new HashMap<>();

		List<Long> getExecuting(SsmsTask ssmsTask) {
			return tasks.get(ssmsTask);
		}

		void executed(SsmsTask ssmsTask) {
			tasks.computeIfAbsent(ssmsTask, t -> new ArrayList<>()).add(System.currentTimeMillis());
		}

		boolean isExecuted(SsmsTask ssmsTask) {
			return tasks.containsKey(ssmsTask);
		}

		void clean() {
			tasks = new HashMap<>();
		}
	}


	@Inject
	public SsmsTasksManager ssmsTasksManager;

	@Inject
	public TenantContext tenantContext;

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	@Before
	public void setUp() throws Exception {
		tasksResult.clean();
		if (firstRun) {
			tenantContext.initTenantByTenantLoginId("MASTER");
			firstRun = false;
		}
		SettingsProducer.setMgtRunning(true);
	}

	@Test
	public void executeValidationError() {
		try {
			ssmsTasksManager.execute(null);
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", "Ssms Task cannot be null", e.getMessage());
		}

		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "IntervalSsmsTaskGroup", "IntervalSsmsTaskName"){
			@Override
			public void execute() {}
		};

		try {
			ssmsTasksManager.execute(intervalSsmsTask);
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", String.format("Ssms Task %s with type %s cannot be executed in this way", intervalSsmsTask.getTaskName(), intervalSsmsTask.getSsmsTaskExecutionType()), e.getMessage());
		}
	}

	@Test
	public void executeWithIntervalValidationError() {
		try {
			ssmsTasksManager.executeWithInterval(null, 0, 0, TimeUnit.SECONDS);
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", "Ssms Task cannot be null", e.getMessage());
		}

		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "OneShotSsmsTaskGroup", "OneShotSsmsTaskName"){
			@Override
			protected void runTask() {
			}
		};

		try {
			ssmsTasksManager.executeWithInterval(oneShotSsmsTask, 0, 0, TimeUnit.SECONDS);
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", String.format("Ssms Task %s with type %s cannot be executed in this way", oneShotSsmsTask.getTaskName(), oneShotSsmsTask.getSsmsTaskExecutionType()), e.getMessage());
		}

		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "AlwaysRunningSsmsTaskGroup", "AlwaysRunningSsmsTaskName"){
			@Override
			protected void processStep() {}

			@Override
			protected void init() {}
		};

		try {
			ssmsTasksManager.executeWithInterval(alwaysRunningSsmsTask, 0, 0, TimeUnit.SECONDS);
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", String.format("Ssms Task %s with type %s cannot be executed in this way", alwaysRunningSsmsTask.getTaskName(), alwaysRunningSsmsTask.getSsmsTaskExecutionType()), e.getMessage());
		}
	}

	@Test
	public void executeDailyValidationError() {
		try {
			ssmsTasksManager.executeDaily(null, LocalTime.of(0, 0));
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", "Ssms Task cannot be null", e.getMessage());
		}

		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "OneShotSsmsTaskGroup", "OneShotSsmsTaskName"){
			@Override
			protected void runTask() {
			}
		};

		try {
			ssmsTasksManager.executeDaily(oneShotSsmsTask, LocalTime.of(0, 0));
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", String.format("Ssms Task %s with type %s cannot be executed in this way", oneShotSsmsTask.getTaskName(), oneShotSsmsTask.getSsmsTaskExecutionType()), e.getMessage());
		}

		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "AlwaysRunningSsmsTaskGroup", "AlwaysRunningSsmsTaskName"){
			@Override
			protected void processStep() {}

			@Override
			protected void init() {}
		};

		try {
			ssmsTasksManager.executeDaily(alwaysRunningSsmsTask, LocalTime.of(0, 0));
			fail("Exception expected");
		} catch (SsmsTaskException e) {
			assertEquals("Wrong exception message", String.format("Ssms Task %s with type %s cannot be executed in this way", alwaysRunningSsmsTask.getTaskName(), alwaysRunningSsmsTask.getSsmsTaskExecutionType()), e.getMessage());
		}
	}

	@Test
	public void executeSuccessOneShotSsmsTask() throws InterruptedException {
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "OneShotSsmsTaskGroup", "OneShotSsmsTaskName"){
			@Override
			protected void runTask() {
				tasksResult.executed(this);
			}
		};

		try {
			ssmsTasksManager.execute(oneShotSsmsTask);
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.execute throw exception");
		}
		Thread.sleep(500);
		assertTrue("Task is not executed", tasksResult.isExecuted(oneShotSsmsTask));
		assertEquals("The number of executions is wrong", 1, tasksResult.getExecuting(oneShotSsmsTask).size());
		assertTrue("Time of execution is wrong", System.currentTimeMillis()
				- tasksResult.getExecuting(oneShotSsmsTask).get(0) < 500 + 100 /* gap 100 ms */);
	}

	@Test
	public void executeSuccessAlwaysRunningSsmsTask() throws InterruptedException {
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "AlwaysRunningSsmsTaskGroup", "AlwaysRunningSsmsTaskName"){

			private int iterationCount;

			@Override
			protected void processStep() {
				if (iterationCount > 0) {
					tasksResult.executed(this);
					iterationCount--;
				}
			}

			@Override
			protected void init() {
				iterationCount = 3;
			}
		};

		try {
			ssmsTasksManager.execute(alwaysRunningSsmsTask);
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.execute throw exception");
		}
		Thread.sleep(500);
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		assertTrue("Task is not executed", tasksResult.isExecuted(alwaysRunningSsmsTask));
		assertEquals("The number of executions is wrong", 3, tasksResult.getExecuting(alwaysRunningSsmsTask).size());
	}

	@Test
	public void executeDailySuccess() throws InterruptedException {
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "IntervalSsmsTaskGroup", "IntervalSsmsTaskName"){
			@Override
			public void execute() {
				tasksResult.executed(this);
			}
		};

		try {
			ssmsTasksManager.executeDaily(intervalSsmsTask, LocalTime.now());
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.executeDaily throw exception");
		}
		Thread.sleep(500);
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		assertTrue("Task is not executed", tasksResult.isExecuted(intervalSsmsTask));
		assertEquals("The number of executions is wrong", 1, tasksResult.getExecuting(intervalSsmsTask).size());
		assertTrue("Time of execution is wrong", System.currentTimeMillis()
				- tasksResult.getExecuting(intervalSsmsTask).get(0) < 500 + 50 /* gap 50 ms */);
	}

	@Test
	public void executeWithIntervalSuccess() throws InterruptedException {
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "IntervalSsmsTaskGroup", "IntervalSsmsTaskName"){
			@Override
			public void execute() {
				tasksResult.executed(this);
			}
		};

		try {
			ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 1, TimeUnit.SECONDS);
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.executeWithInterval throw exception");
		}
		Thread.sleep(1500);
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		assertTrue("Task is not executed", tasksResult.isExecuted(intervalSsmsTask));
		assertEquals("The number of executions is wrong", 2, tasksResult.getExecuting(intervalSsmsTask).size());
	}
	
	@Test
	public void destroyTaskOneShotNotPresent() throws InterruptedException {
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(),
				"destroyTaskOneShotNotPresent", "destroyTaskOneShotNotPresent") {
			@Override
			protected void runTask() {
				tasksResult.executed(this);
			}
		};

		try {
			ssmsTasksManager.execute(oneShotSsmsTask);
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.execute throw exception");
		}
		Thread.sleep(500);
		assertFalse("OneShotSsmsTask cannot be destroyed because is absent in ssmsTasksManager",
				ssmsTasksManager.destroyTask(oneShotSsmsTask.getTaskName()));
	}

	@Test
	public void destroyTaskWithInterval() throws InterruptedException  {
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "destroyTaskWithInterval", "destroyTaskWithInterval"){
			@Override
			public void execute() {
				tasksResult.executed(this);
			}
		};

		try {
			ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 1, TimeUnit.SECONDS);
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.executeWithInterval throw exception");
		}
		Thread.sleep(1100);
		assertTrue("Failure during IntervalSsmsTask destroying...",
				ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName()));
	}
	
	@Test
	public void destroyTaskDaily() throws InterruptedException {
		IntervalSsmsTask dailySsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "destroyTaskDaily", "destroyTaskDaily"){
			@Override
			public void execute() {
				tasksResult.executed(this);
			}
		};

		try {
			ssmsTasksManager.executeDaily(dailySsmsTask, LocalTime.now());
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.executeDaily throw exception");
		}
		Thread.sleep(1100);
		assertTrue("Failure during DAILY IntervalSsmsTask destroying...",
				ssmsTasksManager.destroyTask(dailySsmsTask.getTaskName()));
	}
	
	@Test
	public void destroyTaskAlwaysRunning() throws InterruptedException {
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "destroyTaskAlwaysRunning", "destroyTaskAlwaysRunning"){

			private int iterationCount;

			@Override
			protected void processStep() {
				if (iterationCount > 0) {
					tasksResult.executed(this);
					iterationCount--;
				}
			}

			@Override
			protected void init() {
				iterationCount = 3;
			}
		};

		try {
			ssmsTasksManager.execute(alwaysRunningSsmsTask);
		} catch (SsmsTaskException e) {
			fail("SsmsTaskManager.execute throw exception");
		}
		Thread.sleep(500);
		assertTrue("Failure during AlwaysRunningSsmsTask destroying...",
				ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName()));
	}
	
	
	@Test
	public void getTasksInformation() throws InterruptedException, SsmsTaskException {
		assertTrue("TasksInformation must be empty", ssmsTasksManager.getTasksInformation().isEmpty());

		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "getTasksInformation 0",
				"getTasksInformation 0") {
			@Override
			protected void runTask() {
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		assertTrue("TasksInformation must be empty after OneShotSsmsTask execution", ssmsTasksManager.getTasksInformation().isEmpty());
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getTasksInformation 1", "getTasksInformation 1"){
			@Override
			public void execute() {
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 1, TimeUnit.SECONDS);
		Thread.sleep(1100);
		assertTrue("TasksInformation must contain 1 task", ssmsTasksManager.getTasksInformation().size() == 1);
		Information information1 = ssmsTasksManager.getTasksInformation().get(0);
		assertTrue("TasksInformation must contain an IntervalSsmsTask task", information1.getName().equals(intervalSsmsTask.getTaskName()));
		assertTrue("Incorrect SsmsTaskExecutionType", information1.getSsmsTaskExecutionType() == SsmsTaskExecutionType.INTERVAL);
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getTasksInformation 2", "getTasksInformation 2"){
			@Override
			public void execute() {
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now());
		Thread.sleep(1100);
		assertTrue("TasksInformation must contain 2 tasks", ssmsTasksManager.getTasksInformation().size() == 2);
		Information information2 = ssmsTasksManager.getTasksInformation().stream().filter( i -> i.getName().equals(dailyIntervalSsmsTask.getTaskName())).findFirst().get();
		assertNotNull("TasksInformation must contain an IntervalSsmsTask task", information2);
		assertTrue("Incorrect SsmsTaskExecutionType", information2.getSsmsTaskExecutionType() == SsmsTaskExecutionType.INTERVAL);
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "getTasksInformation 3", "getTasksInformation 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertTrue("TasksInformation must contain 3 tasks", ssmsTasksManager.getTasksInformation().size() == 3);
		Information information3 = ssmsTasksManager.getTasksInformation().stream().filter( i -> i.getName().equals(alwaysRunningSsmsTask.getTaskName())).findFirst().get();
		assertNotNull("TasksInformation must contain an ALWAYS_RUNNING task", information3);
		assertTrue("Incorrect SsmsTaskExecutionType", information3.getSsmsTaskExecutionType() == SsmsTaskExecutionType.ALWAYS_RUNNING);
		
		
		
		
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		Thread.sleep(500);
		assertTrue("TasksInformation must contain 2 tasks", ssmsTasksManager.getTasksInformation().size() == 2);
		assertFalse("TasksInformation must NOT contain an IntervalSsmsTask task", ssmsTasksManager.getTasksInformation()
				.stream().filter(i -> i.getName().equals(intervalSsmsTask.getTaskName())).findAny().isPresent());
		
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		Thread.sleep(500);
		assertTrue("TasksInformation must contain 1 task", ssmsTasksManager.getTasksInformation().size() == 1);
		assertFalse("TasksInformation must NOT contain an IntervalSsmsTask task", ssmsTasksManager.getTasksInformation()
				.stream().filter(i -> i.getName().equals(dailyIntervalSsmsTask.getTaskName())).findAny().isPresent());
		
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(500);
		assertTrue("TasksInformation must be empty", ssmsTasksManager.getTasksInformation().isEmpty());
	}
	
	@Test
	public void isRunning() throws SsmsTaskException, InterruptedException {
		
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "isRunning 0",
				"isRunning 0") {
			@Override
			protected void runTask() {
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		assertFalse("SsmsTasksManager does NOT register OneShotSsmsTask tasks", ssmsTasksManager.isRunning(oneShotSsmsTask.getTaskName()));
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "isRunning 1", "isRunning 1"){
			@Override
			public void execute() {
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 1, TimeUnit.SECONDS);
		Thread.sleep(1100);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(intervalSsmsTask.getTaskName()));
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "isRunning 2", "isRunning 2"){
			@Override
			public void execute() {
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now());
		Thread.sleep(1100);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(dailyIntervalSsmsTask.getTaskName()));
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "isRunning 3", "isRunning 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(alwaysRunningSsmsTask.getTaskName()));
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		Thread.sleep(500);
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(intervalSsmsTask.getTaskName()));
		
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		Thread.sleep(500);
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(dailyIntervalSsmsTask.getTaskName()));
		
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(500);
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(alwaysRunningSsmsTask.getTaskName()));
	}
	
	@Test
	public void getActiveCount() throws SsmsTaskException, InterruptedException {
		
		assertEquals("getActiveCount must be 0 at the beginning", 0, ssmsTasksManager.getActiveCount());
		
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "getActiveCount 0",
				"getActiveCount 0") {
			@Override
			protected void runTask() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		//oneShotSsmsTask is still running
		assertEquals("getActiveCount must be 0 because oneShotSsmsTask is running", 0, ssmsTasksManager.getActiveCount());
		assertEquals("getActiveCountOneShotTask must be 1 because oneShotSsmsTask is running", 1, ssmsTasksManager.getActiveCountOneShotTask());
		Thread.sleep(1000);
		//oneShotSsmsTask completed already
		assertEquals("getActiveCountOneShotTask must be 0 because oneShotSsmsTask had to finish already", 0, ssmsTasksManager.getActiveCountOneShotTask());
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getActiveCount 1", "getActiveCount 1"){
			@Override
			public void execute() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 100, TimeUnit.SECONDS);
		Thread.sleep(500);
		//intervalSsmsTask is still running
		assertEquals("getActiveCount must be 1 because intervalSsmsTask is running", 1, ssmsTasksManager.getActiveCount());
		Thread.sleep(1000);
		//intervalSsmsTask completed already
		assertEquals("getActiveCount must be 0 because intervalSsmsTask had to finish already", 0, ssmsTasksManager.getActiveCount());
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getActiveCount 2", "getActiveCount 2"){
			@Override
			public void execute() {
				try {
					Thread.sleep(3000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now().plusSeconds(1));
		Thread.sleep(2000);
		//dailyIntervalSsmsTask is still running
		assertEquals("getActiveCount must be 1 because dailyIntervalSsmsTask is running", 1, ssmsTasksManager.getActiveCount());
		Thread.sleep(3100);
		//dailyIntervalSsmsTask completed already
		assertEquals("getActiveCount must be 0 because dailyIntervalSsmsTask had to finish already", 0, ssmsTasksManager.getActiveCount());
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "getActiveCount 3", "getActiveCount 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertEquals("getActiveCount must be 1 because alwaysRunningSsmsTask is present", 1, ssmsTasksManager.getActiveCount());
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(1000);
		assertEquals("getActiveCount must be 0 after cleanup", 0, ssmsTasksManager.getActiveCount());
	}

	@Test
	public void getCompletedTaskCount() throws InterruptedException, SsmsTaskException {
		ssmsTasksManager.destroySsmsTaskManager();
		ssmsTasksManager.init();
		assertEquals("getCompletedTaskCount must be 0 at the beginning", 0, ssmsTasksManager.getCompletedTaskCount());
		
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "getCompletedTaskCount 0",
				"getCompletedTaskCount 0") {
			@Override
			protected void runTask() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		//oneShotSsmsTask is still running
		assertEquals("getCompletedTaskCountOneShotTask must be 0 because oneShotSsmsTask is running", 0, ssmsTasksManager.getCompletedTaskCountOneShotTask());
		Thread.sleep(1000);
		//oneShotSsmsTask completed already
		assertEquals("getCompletedTaskCountOneShotTask must be 1 because oneShotSsmsTask had to finish already", 1, ssmsTasksManager.getCompletedTaskCountOneShotTask());
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getCompletedTaskCount 1", "getCompletedTaskCount 1"){
			@Override
			public void execute() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 100, TimeUnit.SECONDS);
		Thread.sleep(500);
		//intervalSsmsTask is still running
		assertEquals("getCompletedTaskCount must be 0 because intervalSsmsTask is running", 0, ssmsTasksManager.getCompletedTaskCount());
		Thread.sleep(1000);
		//intervalSsmsTask completed already
		assertEquals("getCompletedTaskCount must be 1 because intervalSsmsTask had to finish already", 1, ssmsTasksManager.getCompletedTaskCount());
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getCompletedTaskCount 2", "getCompletedTaskCount 2"){
			@Override
			public void execute() {
				try {
					Thread.sleep(3000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now().plusSeconds(1));
		Thread.sleep(2000);
		//dailyIntervalSsmsTask is still running
		assertEquals("getCompletedTaskCount must be 1 because dailyIntervalSsmsTask is running", 1, ssmsTasksManager.getCompletedTaskCount());
		Thread.sleep(3100);
		//dailyIntervalSsmsTask completed already
		assertEquals("getCompletedTaskCount must be 2 because dailyIntervalSsmsTask had to finish already", 2, ssmsTasksManager.getCompletedTaskCount());
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "getCompletedTaskCount 3", "getCompletedTaskCount 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertEquals("getCompletedTaskCount must be 2 because alwaysRunningSsmsTask is never completed (if not forcely destroyed)", 2, ssmsTasksManager.getCompletedTaskCount());
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(1000);
		assertEquals("getCompletedTaskCount must be 3 after cleanup because alwaysRunningSsmsTask was completed", 3, ssmsTasksManager.getCompletedTaskCount());
	}
	
	@Test
	public void getTaskCount() throws SsmsTaskException, InterruptedException {
		ssmsTasksManager.destroySsmsTaskManager();
		ssmsTasksManager.init();
		assertEquals("getTaskCount must be 0 at the beginning", 0, ssmsTasksManager.getTaskCount());
		
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "getTaskCount 0",
				"getTaskCount 0") {
			@Override
			protected void runTask() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		//oneShotSsmsTask is still running
		assertEquals("getTaskCount must be 0 because oneShotSsmsTask is running", 0, ssmsTasksManager.getTaskCount());
		assertEquals("getTaskCountOneShotTask must be 1 because oneShotSsmsTask is running", 1, ssmsTasksManager.getTaskCountOneShotTask());
		Thread.sleep(1000);
		//oneShotSsmsTask completed already
		assertEquals("getTaskCountOneShotTask must be 1 because oneShotSsmsTask had to finish already", 1, ssmsTasksManager.getTaskCountOneShotTask());
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getTaskCount 1", "getTaskCount 1"){
			@Override
			public void execute() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 100, TimeUnit.SECONDS);
		Thread.sleep(500);
		//intervalSsmsTask is still running
		assertEquals("getTaskCount must be 1 because intervalSsmsTask is running", 1, ssmsTasksManager.getTaskCount());
		Thread.sleep(1000);
		//intervalSsmsTask completed already
		assertEquals("getTaskCount must be 2 because intervalSsmsTask had to finish already and next is ready for running", 2, ssmsTasksManager.getTaskCount());
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getTaskCount 2", "getTaskCount 2"){
			@Override
			public void execute() {
				try {
					Thread.sleep(3000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now().plusSeconds(1));
		Thread.sleep(2000);
		//dailyIntervalSsmsTask is still running
		assertEquals("getTaskCount must be 3 because dailyIntervalSsmsTask is running", 3, ssmsTasksManager.getTaskCount());
		Thread.sleep(3100);
		//dailyIntervalSsmsTask completed already
		assertEquals("getTaskCount must be 4 because dailyIntervalSsmsTask had to finish already and next is ready for running", 4, ssmsTasksManager.getTaskCount());
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "getTaskCount 3", "getTaskCount 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertEquals("getCompletedTaskCount must be 5 because alwaysRunningSsmsTask is running", 5, ssmsTasksManager.getTaskCount());
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(1000);
	}

	@Test
	public void getPoolSize() throws SsmsTaskException, InterruptedException {
		ssmsTasksManager.destroySsmsTaskManager();
		ssmsTasksManager.init();
		assertEquals("getPoolSize must be 0 at the beginning", 0, ssmsTasksManager.getPoolSize());
		
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "getTaskCount 0",
				"getTaskCount 0") {
			@Override
			protected void runTask() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		//oneShotSsmsTask is still running
		assertEquals("getPoolSize must be 0 because oneShotSsmsTask is running", 0, ssmsTasksManager.getPoolSize());
		assertEquals("getPoolSizeOneShotTask must be 1 because oneShotSsmsTask is running", 1, ssmsTasksManager.getPoolSizeOneShotTask());
		Thread.sleep(1000);
		//oneShotSsmsTask completed already
		assertEquals("getPoolSizeOneShotTask must be 1 because oneShotSsmsTask had to finish already", 1, ssmsTasksManager.getPoolSizeOneShotTask());
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getPoolSize 1", "getPoolSize 1"){
			@Override
			public void execute() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 100, TimeUnit.SECONDS);
		Thread.sleep(500);
		//intervalSsmsTask is still running
		assertEquals("getPoolSize must be 1 because intervalSsmsTask is running", 1, ssmsTasksManager.getPoolSize());
		Thread.sleep(1000);
		//intervalSsmsTask completed already
		assertEquals("getPoolSize must be 2 because intervalSsmsTask had to finish already and next is ready for running", 2, ssmsTasksManager.getPoolSize());
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getPoolSize 2", "getPoolSize 2"){
			@Override
			public void execute() {
				try {
					Thread.sleep(3000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now().plusSeconds(1));
		Thread.sleep(2000);
		//dailyIntervalSsmsTask is still running
		assertEquals("getPoolSize must be 3 because dailyIntervalSsmsTask is running", 3, ssmsTasksManager.getPoolSize());
		Thread.sleep(3100);
		//dailyIntervalSsmsTask completed already
		assertEquals("getPoolSize must be 4 because dailyIntervalSsmsTask had to finish already and next is ready for running", 4, ssmsTasksManager.getPoolSize());
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "getPoolSize 3", "getPoolSize 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertEquals("getCompletedTaskCount must be 6 because alwaysRunningSsmsTask is running", 5, ssmsTasksManager.getPoolSize());
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(1000);
	}
	
	@Test
	public void getLargestPoolSize() throws SsmsTaskException, InterruptedException {
		ssmsTasksManager.destroySsmsTaskManager();
		ssmsTasksManager.init();
		assertEquals("getLargestPoolSize must be 0 at the beginning", 0, ssmsTasksManager.getLargestPoolSize());
		
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "getTaskCount 0",
				"getTaskCount 0") {
			@Override
			protected void runTask() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		//oneShotSsmsTask is still running
		assertEquals("getLargestPoolSize must be 0 because oneShotSsmsTask is running", 0, ssmsTasksManager.getLargestPoolSize());
		assertEquals("getLargestPoolSizeOneShotTask must be 1 because oneShotSsmsTask is running", 1, ssmsTasksManager.getLargestPoolSizeOneShotTask());
		Thread.sleep(1000);
		//oneShotSsmsTask completed already
		assertEquals("getLargestPoolSizeOneShotTask must be 1 because oneShotSsmsTask had to finish already", 1, ssmsTasksManager.getLargestPoolSizeOneShotTask());
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getLargestPoolSize 1", "getLargestPoolSize 1"){
			@Override
			public void execute() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 100, TimeUnit.SECONDS);
		Thread.sleep(500);
		//intervalSsmsTask is still running
		assertEquals("getLargestPoolSize must be 1 because intervalSsmsTask is running", 1, ssmsTasksManager.getLargestPoolSize());
		Thread.sleep(1000);
		//intervalSsmsTask completed already
		assertEquals("getLargestPoolSize must be 2 because intervalSsmsTask had to finish already and next is ready for running", 2, ssmsTasksManager.getLargestPoolSize());
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "getLargestPoolSize 2", "getLargestPoolSize 2"){
			@Override
			public void execute() {
				try {
					Thread.sleep(3000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now().plusSeconds(1));
		Thread.sleep(2000);
		//dailyIntervalSsmsTask is still running
		assertEquals("getLargestPoolSize must be 3 because dailyIntervalSsmsTask is running", 3, ssmsTasksManager.getLargestPoolSize());
		Thread.sleep(3100);
		//dailyIntervalSsmsTask completed already
		assertEquals("getLargestPoolSize must be 4 because dailyIntervalSsmsTask had to finish already and next is ready for running", 4, ssmsTasksManager.getLargestPoolSize());
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "getLargestPoolSize 3", "getLargestPoolSize 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertEquals("getCompletedTaskCount must be 6 because alwaysRunningSsmsTask is running", 5, ssmsTasksManager.getLargestPoolSize());
		
		
		
		ssmsTasksManager.destroyTask(intervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(dailyIntervalSsmsTask.getTaskName());
		ssmsTasksManager.destroyTask(alwaysRunningSsmsTask.getTaskName());
		Thread.sleep(1000);
	}
	
	@Test
	public void destroySsmsTaskManager() throws SsmsTaskException, InterruptedException {
		OneShotSsmsTask oneShotSsmsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), "destroySsmsTaskManager 0",
				"destroySsmsTaskManager 0") {
			@Override
			protected void runTask() {
			}
		};
		ssmsTasksManager.execute(oneShotSsmsTask);
		Thread.sleep(500);
		assertFalse("SsmsTasksManager does NOT register OneShotSsmsTask tasks", ssmsTasksManager.isRunning(oneShotSsmsTask.getTaskName()));
		
		IntervalSsmsTask intervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "destroySsmsTaskManager 1", "destroySsmsTaskManager 1"){
			@Override
			public void execute() {
			}
		};

		ssmsTasksManager.executeWithInterval(intervalSsmsTask, 0, 1, TimeUnit.SECONDS);
		Thread.sleep(1100);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(intervalSsmsTask.getTaskName()));
		
		IntervalSsmsTask dailyIntervalSsmsTask = new IntervalSsmsTask(tenantContext.getKsTenantId(), "isRunning 2", "isRunning 2"){
			@Override
			public void execute() {
			}
		};

		ssmsTasksManager.executeDaily(dailyIntervalSsmsTask, LocalTime.now());
		Thread.sleep(1100);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(dailyIntervalSsmsTask.getTaskName()));
		
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(), "destroySsmsTaskManager 3", "destroySsmsTaskManager 3"){
			@Override
			protected void processStep() {
				try {
					Thread.sleep(333);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(alwaysRunningSsmsTask.getTaskName()));
		
		ssmsTasksManager.destroySsmsTaskManager();
		Thread.sleep(1000);
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(intervalSsmsTask.getTaskName()));
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(dailyIntervalSsmsTask.getTaskName()));
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(alwaysRunningSsmsTask.getTaskName()));
		assertEquals("getActiveCount must be 0 after destroying", 0, ssmsTasksManager.getActiveCount());
		
		
		ssmsTasksManager.init();
		
	}
	
	@Test
	public void destroySsmsTaskManager_awaitTerminationExpired() throws SsmsTaskException, InterruptedException {
		AlwaysRunningSsmsTask alwaysRunningSsmsTask = new AlwaysRunningSsmsTask(tenantContext.getKsTenantId(),
				"destroySsmsTaskManager_awaitTerminationExpired", "destroySsmsTaskManager_awaitTerminationExpired") {
			
			@Override
			public void shutdown() {
			}
			
			@Override
			protected void processStep() {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}

			@Override
			protected void init() {
			}
		};

		ssmsTasksManager.execute(alwaysRunningSsmsTask);
		Thread.sleep(500);
		assertTrue("SsmsTasksManager should have a task registered", ssmsTasksManager.isRunning(alwaysRunningSsmsTask.getTaskName()));
		
		ssmsTasksManager.destroySsmsTaskManager();
		Thread.sleep(5000);
		assertFalse("SsmsTasksManager should not have a task registered", ssmsTasksManager.isRunning(alwaysRunningSsmsTask.getTaskName()));
		
		ssmsTasksManager.init();
		
	}
}