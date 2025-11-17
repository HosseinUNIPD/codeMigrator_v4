package com.kobil.ssms.kernel.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelMonitoring;
import com.kobil.ssms.kernel.entity.KernelMonitoring_;
import com.kobil.ssms.kernel.logic.MonitorTestdataGenerator.MonitoringTestdata;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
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
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * This class contains test cases for {@link MonitorLogic}.
 * 
 * @author Markus Alberstadt / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class MonitorLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityTransactionInterceptor.class, TransactionMethodStackProducer.class,
				KernelSettingsProducer.class, KernelConfigLogic.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, KernelRoleLogic.class,
				InformationManager.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelCommunicationLogic.class, MembershipLogic.class, LocalConfigProvider.class,
				CommunicationManager.class, PathProvider.class, KernelRemoteLogic.class, ModuleManager.class,
				ServerLogic.class, LicenceService.class, KernelAuditingLogic.class, MonitorLogic.class,
				CalculateConfigValue.class, KernelModuleControl.class, DbTextResources.class,
				KernelJunitTestAuditingLogic.class, UpdateLoginDate.class, SsmsSyncServiceProvider.class,
				KernelModuleControlMgt.class, TenantSessionContext.class, MasterTenant.class,
				ReadonlyEntityManager.class, KernelCVCertificateLogic.class, KernelTenantLogic.class, LocaleBean.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				SsmsTasksManager.class, TestTraceManager.class, SsmsMonitorManager.class, KernelModuleMonitor.class,
				SyncServicesMonitor.class, RequestsStatisticsManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private EntityManager em;

	@Inject
	private MonitorLogic monitorLogic;
	
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() throws Exception {
		UnitTestUtils.ensureIaikIsInstalled();

		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void getKernelMonitoringList_successful() throws LogicLayerException {
		
		assertNotNull(em);
		em.clear();

		Calendar currentDay = (Calendar) GregorianCalendar.getInstance().clone();
		currentDay.set(Calendar.HOUR_OF_DAY, 0);
		currentDay.set(Calendar.MINUTE, 0);
		currentDay.set(Calendar.SECOND, 0);
		currentDay.set(Calendar.MILLISECOND, 0);
		currentDay.add(Calendar.DATE, -2);

		Calendar currentWeek = (Calendar) GregorianCalendar.getInstance().clone();
		currentWeek.set(Calendar.HOUR_OF_DAY, 0);
		currentWeek.set(Calendar.MINUTE, 0);
		currentWeek.set(Calendar.SECOND, 0);
		currentWeek.set(Calendar.MILLISECOND, 0);
		currentWeek.add(Calendar.DATE, -8);

		Calendar currentMonth = (Calendar) GregorianCalendar.getInstance().clone();
		currentMonth.set(Calendar.HOUR_OF_DAY, 0);
		currentMonth.set(Calendar.MINUTE, 0);
		currentMonth.set(Calendar.SECOND, 0);
		currentMonth.set(Calendar.MILLISECOND, 0);
		currentMonth.add(Calendar.MONTH, -1);
		currentMonth.add(Calendar.DATE, -1);

		Calendar currentYear = (Calendar) GregorianCalendar.getInstance().clone();
		currentYear.set(Calendar.HOUR_OF_DAY, 0);
		currentYear.set(Calendar.MINUTE, 0);
		currentYear.set(Calendar.SECOND, 0);
		currentYear.set(Calendar.MILLISECOND, 0);
		currentYear.add(Calendar.YEAR, -1);
		currentYear.add(Calendar.DATE, -1);

		/**
		 * No database entries / No result.
		 */
		assertEquals(0,
				monitorLogic.getKernelMonitoringList(createCombinedFilter(currentDay.getTime())).getResultList().size());

		assertEquals(0,
				monitorLogic.getKernelMonitoringList(createCombinedFilter(currentWeek.getTime())).getResultList().size());

		assertEquals(0,
				monitorLogic.getKernelMonitoringList(createCombinedFilter(currentMonth.getTime())).getResultList().size());

		assertEquals(0,
				monitorLogic.getKernelMonitoringList(createCombinedFilter(currentYear.getTime())).getResultList().size());

		/**
		 * Add one database entry, todays date.
		 */
		storeKernelMonitoringEntityinDb(
				MonitorTestdataGenerator.createKernelMonitoring(new Date(), MonitoringTestdata.RECORD_1.getData()));

		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentDay.getTime())).getResultList(), 1, MonitoringTestdata.RECORD_1.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentWeek.getTime())).getResultList(), 1, MonitoringTestdata.RECORD_1.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentMonth.getTime())).getResultList(), 1, MonitoringTestdata.RECORD_1.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentYear.getTime())).getResultList(), 1, MonitoringTestdata.RECORD_1.getData());

		/**
		 * Add second database entry, todays date.
		 */
		storeKernelMonitoringEntityinDb(
				MonitorTestdataGenerator.createKernelMonitoring(new Date(), MonitoringTestdata.RECORD_2.getData()));
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentDay.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentWeek.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentMonth.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentYear.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());

		/**
		 * Add third database entry, two years old date. Must not be a part of
		 * the results.
		 */
		Calendar twoYearsAgoDate = (Calendar) GregorianCalendar.getInstance().clone();
		twoYearsAgoDate.set(Calendar.HOUR_OF_DAY, 0);
		twoYearsAgoDate.set(Calendar.MINUTE, 0);
		twoYearsAgoDate.set(Calendar.SECOND, 0);
		twoYearsAgoDate.set(Calendar.MILLISECOND, 0);
		twoYearsAgoDate.add(Calendar.YEAR, -2);
		twoYearsAgoDate.add(Calendar.DATE, -1);

		storeKernelMonitoringEntityinDb(MonitorTestdataGenerator.createKernelMonitoring(twoYearsAgoDate.getTime(),
				MonitoringTestdata.RECORD_3.getData()));
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentDay.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentWeek.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentMonth.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter(currentYear.getTime())).getResultList(), 2, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData());


		/**
		 * Database must contain three entries.
		 */
		validateKernelMonitoringList(monitorLogic.getKernelMonitoringList(createCombinedFilter()).getResultList(), 3, MonitoringTestdata.RECORD_1.getData(), MonitoringTestdata.RECORD_2.getData(), MonitoringTestdata.RECORD_3.getData());

	}

	private void validateKernelMonitoringList(List<KernelMonitoring> resultList, int expectedSize, String... expectedData) {
		assertEquals(expectedSize,	resultList.size());

		int found = 0;
		int i = 0;
		for (i = 0; i < expectedSize; i++) {
			for (KernelMonitoring kernelMonitoring : resultList) {
				if(expectedData[i].equals(kernelMonitoring.getData())) {
					found++;
					if (found == expectedSize) {
						return;
					}
					break;
				}
			}
		}
		fail("expectedData not found");
	}

	private static CombinedFilter createCombinedFilter(final Date date) {

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createDateInternalSearchFilter(1, KernelMonitoring_.timestamp,
				FilterConditionType.GREATER, date));

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);

		return cFilters;

	}

	private static CombinedFilter createCombinedFilter() {

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.OR);

		internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelMonitoring_.data,
				FilterConditionType.EQUALS, "*"));

		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);

		return cFilters;

	}

	private void storeKernelMonitoringEntityinDb(final KernelMonitoring kernelMonitoring) {

		em.getTransaction().begin();
		em.persist(kernelMonitoring);
		em.getTransaction().commit();

	}

}
