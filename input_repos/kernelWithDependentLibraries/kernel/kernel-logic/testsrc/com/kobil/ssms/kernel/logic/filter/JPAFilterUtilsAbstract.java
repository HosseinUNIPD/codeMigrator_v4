package com.kobil.ssms.kernel.logic.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelActivationdata;
import com.kobil.ssms.kernel.entity.KernelActivationdata_;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.entity.KernelX509Certificate_;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.FakeLicenceService;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProviderFake;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Simon Kulessa / Joachim Frank
 *
 *         == > < != IS NULL NOT NULL * ? >= String + + + + / / / + + / Numeric
 *         + + + + / / / / / + Date + + + + / / / / / + Boolean / / / / + / / /
 *         / / Present / / / / / + + / / /
 * 
 *
 *         Internal Usable Combined AND + + + OR + + +
 *
 *
 *         + TESTED - NOT TESTED / N/A
 *
 */
@RunWith(Arquillian.class)
public abstract class JPAFilterUtilsAbstract {

	@Inject
	UserManager userManager;

	@Inject
	EntityManager em;

	@Inject
	TenantSessionContext tci;

	private KernelRole ADMIN;
	private KernelRole ADMIN1;
	private KernelRole ADMIN2;
	private KernelRole ADMIN3;
	private KernelRole ADMXXX;

	private enum FakeViewConstants implements ViewConstants {

		VIEW_FAKE("kernel.view.fake");

		private String key;

		private FakeViewConstants(final String key) {
			this.key = key;
		}

		public String getKey() {
			return this.key;
		}
	}

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityTransactionInterceptor.class, KernelAuditingLogic.class,
				KernelAuthorizationRequirements.class, KernelCommunicationLogicFake.class, FakeLicenceService.class,
				KernelConfigLogic.class, ModuleManager.class, LocalConfigProviderFake.class, LicenceLogic.class,
				ITTestAuditingLogic.class, KernelNodeLogic.class, KernelRoleLogic.class,
				KernelSettingsProducer.class, RoleCertificateManager.class, RolePermissionAssignment.class,
				RolePermissionLogic.class, TransactionMethodStackProducer.class, UserManager.class,
				UserRoleMgtLogic.class, UserSession.class, X509CertificateLogic.class, UpdateLoginDate.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				KernelTenantLogic.class, LocaleBean.class, SpanInformationLogicKernel.class, TestTraceManager.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	private static boolean firstTest = true;
	
	@BeforeClass
    public static void setupClass() {
        firstTest = true;
    }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
		}
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void filterNumber() throws Exception {

		List<KernelActivationdata> list = createActivationdataInDb(em, 4);

		{ // Test Equals
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.EQUALS,
					new JPAFilterColumnInfo(KernelActivationdata_.id, FilterType.NUMERIC), 3));

			verifyResultNumber(em, filters, list.get(2));
		}

		{ // Test NotEquals
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.NEQUALS,
					new JPAFilterColumnInfo(KernelActivationdata_.id, FilterType.NUMERIC), 3));

			verifyResultNumber(em, filters, list.get(0), list.get(1), list.get(3));
		}

		{ // Test Lesser
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.LESSER,
					new JPAFilterColumnInfo(KernelActivationdata_.id, FilterType.NUMERIC), 3));

			verifyResultNumber(em, filters, list.get(0), list.get(1));
		}

		{ // Test Greater
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.GREATER,
					new JPAFilterColumnInfo(KernelActivationdata_.id, FilterType.NUMERIC), 2));

			verifyResultNumber(em, filters, list.get(2), list.get(3));
		}

		{ // Test Greater Equals
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.GREATER_EQUALS,
					new JPAFilterColumnInfo(KernelActivationdata_.id, FilterType.NUMERIC), 2));

			verifyResultNumber(em, filters, list.get(1), list.get(2), list.get(3));
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterString_Equals() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		try {
			cert1 = createX509CertificateInDb("dn", ADMIN, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("nd", ADMIN, new Date(System.currentTimeMillis()), true);

			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn"));

			verifyResultDate(em, filters, cert1);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterString_NotEquals() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		try {
			cert1 = createX509CertificateInDb("dn", ADMIN, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("nd", ADMIN, new Date(System.currentTimeMillis()), true);

			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.NEQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn"));

			verifyResultDate(em, filters, cert2);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterString_LesserThan() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, new Date(System.currentTimeMillis()), true);
			cert3 = createX509CertificateInDb("dn3", ADMIN3, new Date(System.currentTimeMillis()), true);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.LESSER,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn2"));
	
			verifyResultDate(em, filters, cert1);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterString_GreaterThan() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, new Date(System.currentTimeMillis()), true);
			cert3 = createX509CertificateInDb("dn3", ADMIN3, new Date(System.currentTimeMillis()), true);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.GREATER,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn2"));
	
			verifyResultDate(em, filters, cert3);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterString_EqualsWithStarWildcard() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, new Date(System.currentTimeMillis()), true);
			cert3 = createX509CertificateInDb("dxn3", ADMXXX, new Date(System.currentTimeMillis()), true);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn*"));
	
			verifyResultDate(em, filters, cert1, cert2);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterString_EqualsWithQuestionMarkWildcard() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, new Date(System.currentTimeMillis()), true);
			cert3 = createX509CertificateInDb("dxn2", ADMXXX, new Date(System.currentTimeMillis()), true);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dx?2"));
	
			verifyResultDate(em, filters, cert3);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterBoolean_IS_1() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, new Date(System.currentTimeMillis()), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, new Date(System.currentTimeMillis()), false);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.IS,
					new JPAFilterColumnInfo(KernelX509Certificate_.blocked, FilterType.BOOLEAN), false));
			filters.addFilter(new InternalSearchFilter(2, FilterConditionType.EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn*"));
			filters.addFilter(new InternalSearchFilter(3, FilterConditionType.ISNULL, // NOTE: TYPE DOESN'T MATTER
					new JPAFilterColumnInfo(KernelX509Certificate_.cert, FilterType.PRESENT), false));
	
			verifyResultDate(em, filters, new KernelX509Certificate[] {});
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterBoolean_IS_2() {

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, new Date(System.currentTimeMillis()), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, new Date(System.currentTimeMillis()), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, new Date(System.currentTimeMillis()), false);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.OR);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.IS,
					new JPAFilterColumnInfo(KernelX509Certificate_.blocked, FilterType.BOOLEAN), true));
			filters.addFilter(new InternalSearchFilter(2, FilterConditionType.ISNOTNULL, // NOTE: TYPE DOESN'T MATTER
					new JPAFilterColumnInfo(KernelX509Certificate_.cert, FilterType.PRESENT), true));
	
			verifyResultDate(em, filters, cert1, cert2, cert3);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterDate_1() {

		TimeZone timeZone = Calendar.getInstance().getTimeZone();

		Calendar date1 = new GregorianCalendar(timeZone);
		date1.set(Calendar.YEAR, 2010);
		date1.set(Calendar.MONTH, Calendar.JANUARY);
		date1.set(Calendar.DATE, 1);

		Calendar date2 = new GregorianCalendar(timeZone);
		date2.set(Calendar.YEAR, 2010);
		date2.set(Calendar.MONTH, Calendar.AUGUST);
		date2.set(Calendar.DATE, 6);

		Calendar date3 = new GregorianCalendar(timeZone);
		date3.set(Calendar.YEAR, 2011);
		date3.set(Calendar.MONTH, Calendar.JANUARY);
		date3.set(Calendar.DATE, 1);

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, date1.getTime(), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, date2.getTime(), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, date3.getTime(), false);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.GREATER,
					new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE), date1.getTime()));
			filters.addFilter(new InternalSearchFilter(2, FilterConditionType.LESSER, // NOTE: TYPE DOESN'T MATTER
					new JPAFilterColumnInfo(KernelX509Certificate_.notBefore, FilterType.DATE), date3.getTime()));
	
			verifyResultDate(em, filters, cert2);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterDate_2() {

		TimeZone timeZone = Calendar.getInstance().getTimeZone();

		Calendar date1 = new GregorianCalendar(timeZone);
		date1.set(Calendar.YEAR, 2010);
		date1.set(Calendar.MONTH, Calendar.JANUARY);
		date1.set(Calendar.DATE, 1);
		date1.set(Calendar.HOUR_OF_DAY, 12);

		Calendar date2 = new GregorianCalendar(timeZone);
		date2.set(Calendar.YEAR, 2010);
		date2.set(Calendar.MONTH, Calendar.AUGUST);
		date2.set(Calendar.DATE, 6);

		Calendar date3 = new GregorianCalendar(timeZone);
		date3.set(Calendar.YEAR, 2011);
		date3.set(Calendar.MONTH, Calendar.JANUARY);
		date3.set(Calendar.DATE, 1);

		Calendar date4 = new GregorianCalendar(timeZone);
		date4.set(Calendar.YEAR, 2010);
		date4.set(Calendar.MONTH, Calendar.JANUARY);
		date4.set(Calendar.DATE, 1);
		date4.set(Calendar.HOUR_OF_DAY, 18);

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		KernelX509Certificate cert4 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, date1.getTime(), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, date2.getTime(), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, date3.getTime(), false);
			cert4 = createX509CertificateInDb("dn4", ADMXXX, date4.getTime(), false);
	
			FilterCollection<InternalSearchFilter> filters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.OR);
			filters.addFilter(new InternalSearchFilter(1, FilterConditionType.GREATER_EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE), date3.getTime()));
			filters.addFilter(new InternalSearchFilter(2, FilterConditionType.EQUALS, // NOTE: TYPE DOESN'T MATTER
					new JPAFilterColumnInfo(KernelX509Certificate_.notBefore, FilterType.DATE), date1.getTime()));
	
			verifyResultDate(em, filters, cert1, cert3, cert4);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			if (cert4 != null) {
				em.remove(cert4);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterDate_Equals_NotEquals() {

		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

		TimeZone timeZone = Calendar.getInstance().getTimeZone();

		Calendar date1 = new GregorianCalendar(timeZone);
		date1.set(Calendar.YEAR, 2010);
		date1.set(Calendar.MONTH, Calendar.JANUARY);
		date1.set(Calendar.DATE, 1);
		date1.set(Calendar.HOUR_OF_DAY, 0);
		date1.set(Calendar.MINUTE, 0);
		date1.set(Calendar.SECOND, 0);
		date1.set(Calendar.MILLISECOND, 0);

		Calendar date2 = new GregorianCalendar(timeZone);
		date2.set(Calendar.YEAR, 2010);
		date2.set(Calendar.MONTH, Calendar.JANUARY);
		date2.set(Calendar.DATE, 1);
		date2.set(Calendar.HOUR_OF_DAY, 23);
		date2.set(Calendar.MINUTE, 59);
		date2.set(Calendar.SECOND, 59);
		date2.set(Calendar.MILLISECOND, 0); //Note: when we set to 999, then tests fail on MsSql. MsSql seems to round 01.01.2018 23:59:59,999 to 02.01.2018 00:00:00, 000

		Calendar date3 = new GregorianCalendar(timeZone);
		date3.set(Calendar.YEAR, 2010);
		date3.set(Calendar.MONTH, Calendar.JANUARY);
		date3.set(Calendar.DATE, 1);
		date3.set(Calendar.HOUR_OF_DAY, 12);
		date3.set(Calendar.MINUTE, 0);
		date3.set(Calendar.SECOND, 0);
		date3.set(Calendar.MILLISECOND, 0);

		Calendar date4 = new GregorianCalendar(timeZone);
		date4.set(Calendar.YEAR, 2010);
		date4.set(Calendar.MONTH, Calendar.JANUARY);
		date4.set(Calendar.DATE, 2);
		date4.set(Calendar.HOUR_OF_DAY, 12);
		date4.set(Calendar.MINUTE, 0);
		date4.set(Calendar.SECOND, 0);
		date4.set(Calendar.MILLISECOND, 0);

		Calendar otherDate = new GregorianCalendar(timeZone);
		otherDate.set(Calendar.YEAR, 2013);
		otherDate.set(Calendar.MONTH, Calendar.FEBRUARY);
		otherDate.set(Calendar.DATE, 3);
		otherDate.set(Calendar.HOUR_OF_DAY, 17);
		otherDate.set(Calendar.MINUTE, 15);
		otherDate.set(Calendar.SECOND, 12);
		otherDate.set(Calendar.MILLISECOND, 0);

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		KernelX509Certificate cert4 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, date1.getTime(), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, date2.getTime(), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, date3.getTime(), false);
			cert4 = createX509CertificateInDb("dn4", ADMXXX, date4.getTime(), false);
	
			{
				FilterCollection<UsableSearchFilter> usableFilters = new FilterCollection<UsableSearchFilter>(
						LogicalOperators.AND);
				usableFilters.addFilter(new UsableSearchFilter(FakeViewConstants.VIEW_FAKE, // NOTE: TYPE DOESN'T MATTER
						1, FilterConditionType.NEQUALS,
						new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE),
						formatter.format(otherDate.getTime()), otherDate.getTime()));
	
				verifyResultDate(em, usableFilters, cert1, cert2, cert3, cert4);
			}

			{
				FilterCollection<UsableSearchFilter> usableFilters = new FilterCollection<UsableSearchFilter>(
						LogicalOperators.AND);
				usableFilters.addFilter(new UsableSearchFilter(FakeViewConstants.VIEW_FAKE, // NOTE: TYPE DOESN'T MATTER
						1, FilterConditionType.NEQUALS,
						new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE),
						formatter.format(date2.getTime()), date2.getTime()));
	
				verifyResultDate(em, usableFilters, cert4);
			}
	
			{
				FilterCollection<UsableSearchFilter> usableFilters = new FilterCollection<UsableSearchFilter>(
						LogicalOperators.AND);
				usableFilters.addFilter(new UsableSearchFilter(FakeViewConstants.VIEW_FAKE, // NOTE: TYPE DOESN'T MATTER
						1, FilterConditionType.EQUALS,
						new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE),
						formatter.format(date3.getTime()), date2.getTime()));
	
				verifyResultDate(em, usableFilters, cert1, cert2, cert3);
			}
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			if (cert4 != null) {
				em.remove(cert4);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterDate_Combined_AND() {

		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

		TimeZone timeZone = Calendar.getInstance().getTimeZone();

		Calendar date1 = new GregorianCalendar(timeZone);
		date1.set(Calendar.YEAR, 2010);
		date1.set(Calendar.MONTH, Calendar.JANUARY);
		date1.set(Calendar.DATE, 1);
		date1.set(Calendar.HOUR_OF_DAY, 12);

		Calendar date2 = new GregorianCalendar(timeZone);
		date2.set(Calendar.YEAR, 2010);
		date2.set(Calendar.MONTH, Calendar.AUGUST);
		date2.set(Calendar.DATE, 6);

		Calendar date3 = new GregorianCalendar(timeZone);
		date3.set(Calendar.YEAR, 2011);
		date3.set(Calendar.MONTH, Calendar.JANUARY);
		date3.set(Calendar.DATE, 1);

		Calendar date4 = new GregorianCalendar(timeZone);
		date4.set(Calendar.YEAR, 2010);
		date4.set(Calendar.MONTH, Calendar.JANUARY);
		date4.set(Calendar.DATE, 1);
		date4.set(Calendar.HOUR_OF_DAY, 18);

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		KernelX509Certificate cert4 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, date1.getTime(), true);
			cert2 = createX509CertificateInDb("dn2", ADMIN2, date2.getTime(), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, date3.getTime(), false);
			cert4 = createX509CertificateInDb("dn4", ADMXXX, date4.getTime(), false);
	
			FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.OR);
			internalFilters.addFilter(new InternalSearchFilter(1, FilterConditionType.EQUALS, // NOTE: TYPE DOESN'T MATTER
					new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE), date2.getTime()));
			internalFilters.addFilter(new InternalSearchFilter(1, FilterConditionType.GREATER_EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE), date3.getTime()));
	
			FilterCollection<UsableSearchFilter> usableFilters = new FilterCollection<UsableSearchFilter>(
					LogicalOperators.AND);
			usableFilters.addFilter(new UsableSearchFilter(FakeViewConstants.VIEW_FAKE, // NOTE: TYPE DOESN'T MATTER
					3, FilterConditionType.NEQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE),
					formatter.format(date3.getTime()), date3.getTime()));
	
			CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, usableFilters);
	
			verifyResult(em, cFilter, cert2);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			if (cert4 != null) {
				em.remove(cert4);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}

	@Test
	public void filterDate_Combined_OR() {

		TimeZone timeZone = Calendar.getInstance().getTimeZone();

		Calendar date1 = new GregorianCalendar(timeZone);
		date1.set(Calendar.YEAR, 2010);
		date1.set(Calendar.MONTH, Calendar.JANUARY);
		date1.set(Calendar.DATE, 1);
		date1.set(Calendar.HOUR_OF_DAY, 0);
		date1.set(Calendar.MINUTE, 0);
		date1.set(Calendar.SECOND, 0);
		date1.set(Calendar.MILLISECOND, 0);

		Calendar date2 = new GregorianCalendar(timeZone);
		date2.set(Calendar.YEAR, 2010);
		date2.set(Calendar.MONTH, Calendar.JANUARY);
		date2.set(Calendar.DATE, 1);
		date2.set(Calendar.HOUR_OF_DAY, 23);
		date2.set(Calendar.MINUTE, 59);
		date2.set(Calendar.SECOND, 59);
		date2.set(Calendar.MILLISECOND, 999);

		Calendar date3 = new GregorianCalendar(timeZone);
		date3.set(Calendar.YEAR, 2010);
		date3.set(Calendar.MONTH, Calendar.JANUARY);
		date3.set(Calendar.DATE, 1);
		date3.set(Calendar.HOUR_OF_DAY, 12);
		date3.set(Calendar.MINUTE, 0);
		date3.set(Calendar.SECOND, 0);
		date3.set(Calendar.MILLISECOND, 0);

		Calendar date4 = new GregorianCalendar(timeZone);
		date4.set(Calendar.YEAR, 2010);
		date4.set(Calendar.MONTH, Calendar.FEBRUARY);
		date4.set(Calendar.DATE, 2);
		date4.set(Calendar.HOUR_OF_DAY, 0);
		date4.set(Calendar.MINUTE, 0);
		date4.set(Calendar.SECOND, 0);
		date4.set(Calendar.MILLISECOND, 0);

		KernelX509Certificate cert1 = null;
		KernelX509Certificate cert2 = null;
		KernelX509Certificate cert3 = null;
		KernelX509Certificate cert4 = null;
		try {
			cert1 = createX509CertificateInDb("dn1", ADMIN1, date1.getTime(), true);
			cert2 = createX509CertificateInDb("addn2", ADMIN2, date2.getTime(), false);
			cert3 = createX509CertificateInDb("dn3", ADMXXX, date3.getTime(), false);
			cert4 = createX509CertificateInDb("addn4", ADMXXX, date4.getTime(), false);
	
			// Test1:
			FilterCollection<UsableSearchFilter> usableFilters = new FilterCollection<UsableSearchFilter>(
					LogicalOperators.AND);
			usableFilters.addFilter(new UsableSearchFilter(FakeViewConstants.VIEW_FAKE, // NOTE: TYPE DOESN'T MATTER
					3, FilterConditionType.ISNOTNULL, // NOTE: TYPE DOESN'T MATTER
					new JPAFilterColumnInfo(KernelX509Certificate_.cert, FilterType.PRESENT), "", // NOTE: does not matter for this test
					true));
	
			verifyResultDate(em, usableFilters, cert2, cert4, cert1, cert3);
	
			// Test2:
			FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			internalFilters.addFilter(new InternalSearchFilter(1, FilterConditionType.EQUALS,
					new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING), "dn*"));
			internalFilters.addFilter(new InternalSearchFilter(2, FilterConditionType.LESSER,
					new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE), date4.getTime()));
	
			verifyResultDate(em, internalFilters, cert1, cert3);
	
			// Test3:
			CombinedFilter cFilter = new CombinedFilter(LogicalOperators.OR, internalFilters, usableFilters);
			verifyResult(em, cFilter, cert2, cert4, cert1, cert3);
		} finally {
			em.getTransaction().begin();
			em.remove(cert1);
			if (cert2 != null) {
				em.remove(cert2);
			}
			if (cert3 != null) {
				em.remove(cert3);
			}
			if (cert4 != null) {
				em.remove(cert4);
			}
			em.getTransaction().commit();
		}

		// Validation of audit data not needed here
	}
	
	private KernelX509Certificate createX509CertificateInDb(String dn, KernelRole role, Date date, boolean blocked) {
		em.getTransaction().begin();
		KernelX509Certificate cert = createX509Certificate(dn, role, date, blocked);
		em.persist(cert);
		em.getTransaction().commit();
		return cert;
	}

	/**
	 * Note that
	 * {@link JPAFilterUtilsAbstract#compareKernelX509Certificates(KernelX509Certificate, KernelX509Certificate)}
	 * only compares subjectDN fields.
	 * 
	 * That means if you call this method, make sure you pass different names
	 * within the same test method.
	 */
	private KernelX509Certificate createX509Certificate(String dn, KernelRole role, Date date, boolean blocked) {

		KernelX509Certificate cert = new KernelX509Certificate();
		cert.setId(new KernelX509CertificatePK(dn, "certSN"));
		cert.setSubjectDN(dn);
		cert.setNotBefore(date);
		cert.setNotAfter(date);
		cert.setProfile("X509_CA");
		cert.setState("PRODUCED");
		cert.setRole(role);
		cert.setBlocked(blocked);

		cert.setCert(new byte[] { 1 });

		return cert;
	}

	private List<KernelActivationdata> createActivationdataInDb(EntityManager em, int count) throws Exception {

		TimeZone timeZone = Calendar.getInstance().getTimeZone();
		Calendar calendar = new GregorianCalendar(timeZone);
		calendar.set(Calendar.YEAR, 2030);
		calendar.set(Calendar.MONTH, Calendar.FEBRUARY);
		calendar.set(Calendar.DATE, 2);

		List<KernelActivationdata> list = new ArrayList<>();

		for (int i = 1; i <= count; i++) {
			String userLoginId = "Activation" + i;
			userManager.addUser(userLoginId);

			KernelActivationdata data = new KernelActivationdata();
			data.setKernelUser(userManager.getUserByLoginId(userLoginId));
			data.setActivationPWD("123456");
			data.setActivationPWDNotAfter(calendar.getTime());

			em.getTransaction().begin();
			em.persist(data);
			em.getTransaction().commit();
			
			assertEquals(i, data.getId());

			list.add(data);
		}

		return list;
	}

	private void verifyResultNumber(EntityManager em, FilterCollection<?> filters, KernelActivationdata... expectedResult) {

		CriteriaBuilder builder = em.getCriteriaBuilder();
		CriteriaQuery<KernelActivationdata> cQuery = builder.createQuery(KernelActivationdata.class);
		Root<KernelActivationdata> from = cQuery.from(KernelActivationdata.class);
		cQuery.select(from);

		Predicate p = JPAFilterFactory.getFilterPredicates(builder, from, filters);

		cQuery.where(p);

		TypedQuery<KernelActivationdata> typedQuery = em.createQuery(cQuery);
		typedQuery.setMaxResults(100);

		List<KernelActivationdata> result = typedQuery.getResultList();
		assertTrue(result != null);
		assertEquals(expectedResult.length, result.size());
		if (expectedResult.length == 1) {
			assertEquals("Invalid single result", expectedResult[0], result.get(0));
			return;
		}

		int validated = 0;
		for (KernelActivationdata kernelActivationdata : result) {
			for (KernelActivationdata expected : expectedResult) {
				if (expected.getId() == kernelActivationdata.getId()) {
					validated++;
					break;
				}
			}
		}

		assertTrue("not all results validated", expectedResult.length == validated);
	}

	private void verifyResultDate(EntityManager em, FilterCollection<?> filters, KernelX509Certificate... expectedResult) {
		CriteriaBuilder builder = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cQuery = builder.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> from = cQuery.from(KernelX509Certificate.class);
		cQuery.select(from);

		Predicate p = JPAFilterFactory.getFilterPredicates(builder, from, filters);
		cQuery.where(p);
		cQuery.orderBy(builder.asc(from.get(KernelX509Certificate_.subjectDN)));
		TypedQuery<KernelX509Certificate> typedQuery = em.createQuery(cQuery);
		typedQuery.setMaxResults(100);

		List<KernelX509Certificate> result = typedQuery.getResultList();
		assertTrue(result != null);
		assertEquals(expectedResult.length, result.size());
		KernelX509Certificate[] resultArray = result.toArray(new KernelX509Certificate[0]);
		for (int i = 0; i < expectedResult.length; i++) {
			assertTrue(compareKernelX509Certificates(expectedResult[i], resultArray[i]));
		}
	}

	private void verifyResult(EntityManager em, CombinedFilter filters, KernelX509Certificate... expectedResult) {

		CriteriaBuilder builder = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cQuery = builder.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> from = cQuery.from(KernelX509Certificate.class);
		cQuery.select(from);

		Predicate p = JPAFilterFactory.getFilterPredicates(builder, from, filters);
		cQuery.where(p);

		TypedQuery<KernelX509Certificate> typedQuery = em.createQuery(cQuery);
		typedQuery.setMaxResults(100);

		List<KernelX509Certificate> result = typedQuery.getResultList();
		assertTrue(result != null);
		assertEquals(expectedResult.length, result.size());
		if (expectedResult.length == 1) {
			assertTrue("Invalid single result", compareKernelX509Certificates(expectedResult[0], result.get(0)));
			return;
		}

		int validated = 0;
		for (KernelX509Certificate kernelX509Certificate : result) {
			for (KernelX509Certificate expected : expectedResult) {
				if (compareKernelX509Certificates(expected, kernelX509Certificate)) {
					validated++;
					break;
				}
			}
		}

		assertTrue("not all results validated", expectedResult.length == validated);
	}

	/**
	 * This is a limited comparison of two {@link KernelX509Certificate}
	 * objects. It only compares certificates' subjectDN. This is sufficient as
	 * long you choose different names when calling
	 * {@link JPAFilterUtilsAbstract#createX509Certificate(String, KernelRole, Date, boolean)}
	 * within your same test method.
	 */
	private boolean compareKernelX509Certificates(KernelX509Certificate c1, KernelX509Certificate c2) {

		if (c1 == null ? c2 == null : c1.equals(c2)) {
			return true;
		}

		return Objects.equals(c1.getSubjectDN(), c2.getSubjectDN());
	}

}
