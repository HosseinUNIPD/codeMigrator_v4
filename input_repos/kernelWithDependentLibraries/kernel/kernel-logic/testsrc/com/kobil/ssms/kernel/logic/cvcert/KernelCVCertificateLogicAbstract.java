package com.kobil.ssms.kernel.logic.cvcert;

import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.kernel.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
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
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.*;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import java.util.Date;

import static org.junit.Assert.*;


// http://arquillian.org/arquillian-core/

@RunWith(Arquillian.class)
public abstract class KernelCVCertificateLogicAbstract {


	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, CommunicationManager.class, EntityTransactionInterceptor.class,
				InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
				KernelCommunicationLogic.class, KernelConfigLogic.class, KernelJunitTestAuditingLogic.class,
				KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
				LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
				MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
				TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
				X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Inject
	KernelCVCertificateLogic cvCertificateLogic;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	EntityManager em;

	private static boolean firstTest = true;

	private static KernelTenant subTenant;

	private static KernelCvcertificate masterCvCertificate;

	@BeforeClass
	public static void setupClass() {
		firstTest = true;
	}

	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;

			subTenant = KernelTenantTestHelper.createSubTenant();
			em.getTransaction().begin();
			em.persist(subTenant);
			em.flush();
			em.getTransaction().commit();
			
			
		}
	}

	@After
	public void tearDown() throws Exception {
		
		tenantCtx.switchTenant(subTenant.getId());
		cvCertificateLogic.deleteAllCVCertificates();
		
		tenantCtx.switchToMasterTenant();
		cvCertificateLogic.deleteAllCVCertificates();
		
		EntityManagerHelper.close(em);
	}

	@Test
	public void findCVCertificates_callFromMaster() throws KernelTenantException {
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		
		masterCvCertificate = dummyCert(CVCertificateProfiles.CV_CA);

		em.getTransaction().begin();
		em.persist(masterCvCertificate);
		em.flush();
		em.getTransaction().commit();

		KernelCvcertificate cvCertificates = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_CA);
		assertArrayEquals(cvCertificates.getCert(), masterCvCertificate.getCert());

		KernelCvcertificate cvCertificatesTenant = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_ASM_CA);
		assertNull("master must NOT access subTenant certificate", cvCertificatesTenant);
	}

	@Test
	public void findCVCertificates_callSubTenant() throws KernelTenantException {
		
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		
		masterCvCertificate = dummyCert(CVCertificateProfiles.CV_CA);

		em.getTransaction().begin();
		em.persist(masterCvCertificate);
		em.flush();
		em.getTransaction().commit();
		
		tenantCtx.initTenantByKsTenantId(subTenant.getId());

		KernelCvcertificate subTenantCvCertificate = dummyCert(CVCertificateProfiles.CV_ASM_CA);
		em.getTransaction().begin();
		em.persist(subTenantCvCertificate);
		em.flush();
		em.getTransaction().commit();

		KernelCvcertificate cvCertificatesAsmCa = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_ASM_CA);
		assertNotNull(cvCertificatesAsmCa);
		assertArrayEquals("subTenant can access own certificate ", cvCertificatesAsmCa.getCert(), subTenantCvCertificate
				.getCert());

		KernelCvcertificate cvCertificatesCVCA = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_CA);
		assertNotNull(cvCertificatesCVCA);
		assertArrayEquals(cvCertificatesCVCA.getCert(), masterCvCertificate.getCert());
		
		tenantCtx.switchToMasterTenant();
	}
	
	@Test
	public void findROOT_CVCertificates_BySubTenant() throws KernelTenantException {
		
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		
		masterCvCertificate = dummyCert(CVCertificateProfiles.CV_ROOT);

		em.getTransaction().begin();
		em.persist(masterCvCertificate);
		em.flush();
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenant.getId());
		assertEquals("Was not switched to sub tenant", subTenant.getTenantId(), tenantCtx.getTenantId());
		
		KernelCvcertificate cvCertificates = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_ROOT);
		assertArrayEquals(cvCertificates.getCert(), masterCvCertificate.getCert());
		
		tenantCtx.switchToMasterTenant();

	}
	
	@Test
	public void find_CA_CVCertificates_BySubTenant() throws KernelTenantException {
		
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		
		masterCvCertificate = dummyCert(CVCertificateProfiles.CV_CA);

		em.getTransaction().begin();
		em.persist(masterCvCertificate);
		em.flush();
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenant.getId());
		assertEquals("Was not switched to sub tenant", subTenant.getTenantId(), tenantCtx.getTenantId());
		
		KernelCvcertificate cvCertificates = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_CA);
		assertArrayEquals(cvCertificates.getCert(), masterCvCertificate.getCert());
		
		tenantCtx.switchToMasterTenant();

		
	}

	private KernelCvcertificate dummyCert(CVCertificateProfiles profiles) {
		KernelCvcertificate cvCert = new KernelCvcertificate();
		cvCert.setCar(RandomStringUtils.random(10, true, false));
		cvCert.setChr(RandomStringUtils.random(10, true, false));
		cvCert.setCed(new Date());
		cvCert.setCert(RandomUtils.nextBytes(1024));

		cvCert.setProfile((short) profiles.getValue());
		return cvCert;
	}
}
