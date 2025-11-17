package com.kobil.ssms.kernel.logic.x509;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.FileInputStream;
import java.math.BigInteger;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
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
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;

/**
 * @author Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class X509CertificateLogicAbstract {
	
	public static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive.addClasses(CommunicationManager.class, EntityTransactionInterceptor.class,
				InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
				KernelCommunicationLogic.class, KernelConfigLogic.class, KernelJunitTestAuditingLogic.class,
				KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
				LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
				MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
				TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
				X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class);
	}

	@Inject
	X509CertificateLogic x509CertificateLogic;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	EntityManager em;
	
	@Inject
	TenantContext tenantCtx;
	
	@Inject
	MasterTenant masterTenant;
	
	@Inject
	KernelTenantLogic kernelTenantLogic;

	private final static String TESTDATA_FOLDER = "testdata/x509CertificateLogicCertificates/";

	private static boolean firstTest = true;
	
	private static final String TENANT_ID = "subTenant1";
	private static UUID subTenantUuid;
	
	 @BeforeClass
     public static void setupClass() {
         firstTest = true;
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
			subTenantUuid = addTenant(TENANT_ID);

		}
		
		tenantCtx.switchToMasterTenant();
	}

	@After
	public void tearDown() {
		x509CertificateLogic.deleteAllX509Certificates();
		
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void retrieveKeyAndSubjectDN_NoCertificate() throws Exception {
		try {
			x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_ROOT);
			fail("Exception expected.");
		} catch (LogicLayerInternalErrorException e) {
			assertEquals("No certificates found for X509_ROOT.", e.getMessage());
		}
	}

	@Test
	public void retrieveKeyAndSubjectDN() throws Exception {

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt",
				"dsm-KeyRecoveryOfficer2.p12", CertificateProfiles.X509_SSL_CLIENT, "name", true);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		kernelX509Certificate2.setNotBefore(cal.getTime());
		em.getTransaction().begin();
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();

		KeySubjectInfo keySubjectInfo = x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_SSL_CLIENT);

		assertEquals("PKCS12", keySubjectInfo.getKeyType().name());
		assertEquals("CN=KeyRecoveryOfficer2, UID=aCr0vxxZfe, O=Internal testing, C=DE", keySubjectInfo.getSubjectDN());
	}
	
	@Test
	public void retrieveKeyAndSubjectDNRootBySubTenant() throws Exception {

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt",
				"dsm-KeyRecoveryOfficer2.p12", CertificateProfiles.X509_ROOT, null, false);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		kernelX509Certificate2.setNotBefore(cal.getTime());
		em.getTransaction().begin();
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		KeySubjectInfo keySubjectInfo = x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_ROOT);

		assertEquals("PKCS12", keySubjectInfo.getKeyType().name());
		assertEquals("CN=KeyRecoveryOfficer2, UID=aCr0vxxZfe, O=Internal testing, C=DE", keySubjectInfo.getSubjectDN());
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

	}
	
	@Test
	public void retrieveKeyAndSubjectDN_CA_BySubTenant() throws Exception {

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt",
				"dsm-KeyRecoveryOfficer2.p12", CertificateProfiles.X509_CA, null, false);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		kernelX509Certificate2.setNotBefore(cal.getTime());
		em.getTransaction().begin();
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		KeySubjectInfo keySubjectInfo = x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA);

		assertEquals("PKCS12", keySubjectInfo.getKeyType().name());
		assertEquals("CN=KeyRecoveryOfficer2, UID=aCr0vxxZfe, O=Internal testing, C=DE", keySubjectInfo.getSubjectDN());
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

	}

	@Test
	public void retrieveCertificate_CertificateDoesNotExist() throws Exception {

		try {
			x509CertificateLogic.retrieveCertificate(CertificateProfiles.X509_ROOT);
			fail("Exception expected.");
		} catch (LogicLayerInternalErrorException e) {
			assertEquals("No certificate found for profile-X509_ROOT", e.getMessage());
		}
	}

	@Test
	public void retrieveCertificate() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_ROOT;

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		kernelX509Certificate.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		byte[] certFound = x509CertificateLogic.retrieveCertificate(profile);
		assertNotNull("wrong byte array", certFound);
	}
	
	@Test
	public void retrieveRootCertificateBySubTenant() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_ROOT;

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		kernelX509Certificate.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		byte[] certFound = x509CertificateLogic.retrieveCertificate(profile);
		assertNotNull("wrong byte array", certFound);
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

		
	}
	
	
	@Test
	public void retrieveCACertificateBySubTenant() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_CA;

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		kernelX509Certificate.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		byte[] certFound = x509CertificateLogic.retrieveCertificate(profile);
		assertNotNull("wrong byte array", certFound);
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

		
	}
	
	@Test
	public void retrieveSSL_CLIENT_CertificateBySubTenant_Failure() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_SSL_CLIENT;

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, "name", true);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		kernelX509Certificate.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		try {
			x509CertificateLogic.retrieveCertificate(profile);
			fail("Expected exception");
		} catch (LogicLayerInternalErrorException e) {
			assertEquals("No certificate found for profile-" + profile.name(), e.getMessage());
		}

		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());
	}

	@Test
	public void retrieveKernelX509Certificate_CertificateDoesNotExist() throws Exception {

		try {
			x509CertificateLogic.retrieveKernelX509Certificate(CertificateProfiles.X509_ROOT);
			fail("Exception expected.");
		} catch (LogicLayerInternalErrorException e) {
			assertEquals("No certificates found for X509_ROOT.", e.getMessage());
		}
	}

	@Test
	public void retrieveKernelX509Certificate_MultipleCertificates() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_ROOT;

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, null, false);
		KernelX509Certificate kernelX509Certificate1 = container.getKernelX509Certificate();
		kernelX509Certificate1.setNotBefore(cal.getTime());

		container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt", "dsm-KeyRecoveryOfficer2.p12",
				profile, null, false);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		cal.set(Calendar.YEAR, 2014);
		kernelX509Certificate2.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate1);
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();

		try {
			x509CertificateLogic.retrieveKernelX509Certificate(profile);
			fail("Exception expected.");
		} catch (LogicLayerInternalErrorException e) {
			assertEquals("Multiple certificates found for X509_ROOT.", e.getMessage());
		}
	}

	@Test
	public void retrieveKernelX509Certificate() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_ROOT;

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		kernelX509Certificate.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		KernelX509Certificate certFound = x509CertificateLogic.retrieveKernelX509Certificate(profile);
		validateCert(kernelX509Certificate, certFound);
	}

	@Test
	public void getKernelX509Certificates_CertificateDoesNotExist() throws Exception {

		List<KernelX509Certificate> list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_ROOT);
		assertEquals(0, list.size());
	}

	@Test
	public void getKernelX509Certificates() throws Exception {
		
		List<KernelX509Certificate> list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_SSL_CLIENT);
		assertEquals("wrong list size", 0, list.size());
		list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_ROOT);
		assertEquals("wrong list size", 0, list.size());
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_SSL_CLIENT, "name", true);
		KernelX509Certificate kernelX509Certificate1 = container.getKernelX509Certificate();
		kernelX509Certificate1.setNotBefore(cal.getTime());

		container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt", "dsm-KeyRecoveryOfficer2.p12",
				CertificateProfiles.X509_ROOT, null, false);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		cal.set(Calendar.YEAR, 2014);
		kernelX509Certificate2.setNotBefore(cal.getTime());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate1);
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();

		list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_SSL_CLIENT);
		assertEquals("wrong list size", 1, list.size());
		validateCert(kernelX509Certificate1, list.get(0));

		list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_ROOT);
		assertEquals("wrong list size", 1, list.size());
		validateCert(kernelX509Certificate2, list.get(0));
	}
	
	
	@Test
	public void getKernelX509CertificatesBySubtenant() throws Exception {
		
		List<KernelX509Certificate> list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_CA);
		assertEquals("wrong list size", 0, list.size());
		list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_ROOT);
		assertEquals("wrong list size", 0, list.size());
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_CA, null, false);
		KernelX509Certificate kernelX509Certificate1 = container.getKernelX509Certificate();
		kernelX509Certificate1.setNotBefore(cal.getTime());

		container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt", "dsm-KeyRecoveryOfficer2.p12",
				CertificateProfiles.X509_ROOT, null, false);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		cal.set(Calendar.YEAR, 2014);
		kernelX509Certificate2.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate1);
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_CA);
		assertEquals("wrong list size", 1, list.size());
		validateCert(kernelX509Certificate1, list.get(0));

		list = x509CertificateLogic.getKernelX509Certificates(CertificateProfiles.X509_ROOT);
		assertEquals("wrong list size", 1, list.size());
		validateCert(kernelX509Certificate2, list.get(0));
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());
	}

	@Test
	public void isKernelX509CertificateAvailable_CertificateDoesNotExist() {

		String issuerDN = "notExisting";
		String certSerial = "notExisting";

		assertNull("Certificate should not be available", x509CertificateLogic.getKernelX509Certificate(issuerDN, certSerial));
	}

	@Test
	public void isKernelX509CertificateAvailable_success() throws Exception {

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_SSL_CLIENT, "name", true);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		String issuerDN = container.getX509Certificate().getIssuerDN().getName();
		String certSerial = container.getX509Certificate().getSerialNumber().toString();
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);
		kernelX509Certificate.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		assertNotNull("Certificate should be available", x509CertificateLogic.getKernelX509Certificate(issuerDN, certSerial));
	}

	@Test
	public void isCertificateAvailable_CertificateDoesNotExist() throws Exception {

		assertFalse("Certificate should not be available", x509CertificateLogic.isCertificateAvailable(CertificateProfiles.X509_ROOT));
	}

	@Test
	public void isCertificateAvailable() throws Exception {

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_SSL_CLIENT, "name", true);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);
		kernelX509Certificate.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		assertTrue("Certificate should be available", x509CertificateLogic.isCertificateAvailable(CertificateProfiles.X509_SSL_CLIENT));
	}
	
	
	@Test
	public void is_X509_ROOT_CertificateAvailable_ForSubTenant() throws Exception {

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_ROOT, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);
		kernelX509Certificate.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		assertTrue("Certificate should be available", x509CertificateLogic.isCertificateAvailable(CertificateProfiles.X509_ROOT));
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

		
	}
	
	@Test
	public void is_X509_CA_CertificateAvailable_ForSubTenant() throws Exception {

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_CA, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);
		kernelX509Certificate.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		assertTrue("Certificate should be available", x509CertificateLogic.isCertificateAvailable(CertificateProfiles.X509_CA));
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

		
	}
	
	@Test
	public void is_X509_ASM_CA_CertificateAvailable_ForSubTenant_NOT() throws Exception {

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_ASM_CA, null, false);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);
		kernelX509Certificate.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();
		
		tenantCtx.switchTenant(subTenantUuid);
		assertEquals("Was not switched to sub tenant", TENANT_ID, tenantCtx.getTenantId());

		assertFalse("Certificate should NOT be available for sub-tenant", x509CertificateLogic.isCertificateAvailable(CertificateProfiles.X509_ASM_CA));
		
		tenantCtx.switchToMasterTenant();
		assertEquals("Was not switched to MASTER", "MASTER", tenantCtx.getTenantId());

		
	}
	

	@Test
	public void getX509Certificate_CertDoesNotExist() throws Exception {

		assertNull("Certificate should not exist", x509CertificateLogic.getX509Certificate("notExistingIssuerDN", new BigInteger("1")));
	}

	@Test
	public void getX509Certificate_success() throws Exception {

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_SSL_CLIENT, "name", true);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		String issuerDN = container.getX509Certificate().getIssuerDN().getName();
		String certSerial = container.getX509Certificate().getSerialNumber().toString();
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);
		kernelX509Certificate.setNotBefore(cal.getTime());
		
		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		KernelX509Certificate foundCert = x509CertificateLogic.getX509Certificate(issuerDN, new BigInteger(certSerial));
		validateCert(kernelX509Certificate, foundCert);
	}

	@Test
	public void getSuperAdminCertificate_NoSuperAdminCertificate() {

		// No super admin cert exists
		assertNull("expected null", x509CertificateLogic.getSuperAdminCertificate(true));
	}

	/**
	 * ##52158: The certificate should be fetched even if the password is not set.
	 */
	@Test
	public void getSuperAdminCertificate_CertWithoutPw()
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleSuperAdmin = kernelRoles.get(0);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DAY_OF_YEAR, -5);
		Date notBefore = calendar.getTime();
		calendar.add(Calendar.DAY_OF_YEAR, 10);
		Date notAfter = calendar.getTime();

		KernelX509Certificate certWithoutPw = KernelTestHelper.createFakeKernelX509Certificate("issuerDN", "certSN",
				"subjectDN", "name", null, "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBefore, notAfter, kernelRoleSuperAdmin.getRole());

		KernelX509Certificate superAdminCert = x509CertificateLogic.getSuperAdminCertificate(true);
		validateCert(certWithoutPw, superAdminCert);
	}

	@Test
	public void getSuperAdminCertificate()
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleSuperAdmin = kernelRoles.get(0);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DAY_OF_YEAR, -5);
		Date notBefore = calendar.getTime();
		calendar.add(Calendar.DAY_OF_YEAR, 10);
		Date notAfter = calendar.getTime();

		KernelX509Certificate cert = KernelTestHelper.createFakeKernelX509Certificate("issuerDN", "certSN", "subjectDN",
				"name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBefore, notAfter, kernelRoleSuperAdmin.getRole());

		KernelX509Certificate superAdminCert = x509CertificateLogic.getSuperAdminCertificate(true);
		validateCert(cert, superAdminCert);
	}

	/** getSuperAdminCertificate returns the oldest a not expired superadmin certificate.
	 *
	 */
	@Test
	public void getSuperAdminCertificate_OtherRoleIsOlder()
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleSuperAdmin = kernelRoles.get(0);

		kernelRoles = kernelRoleLogic.getKernelRolesByName("HELPDESK");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleHelpdesk = kernelRoles.get(0);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DAY_OF_YEAR, -5);
		Date notBefore = calendar.getTime();
		calendar.add(Calendar.DAY_OF_YEAR, 10);
		Date notAfter = calendar.getTime();

		Calendar calendarHelpdesk = (Calendar) GregorianCalendar.getInstance().clone();
		calendarHelpdesk.add(Calendar.DAY_OF_YEAR, -15);
		Date notBeforeHelpdesk = calendarHelpdesk.getTime();
		calendarHelpdesk.add(Calendar.DAY_OF_YEAR, 5);
		Date notAfterHelpdesk= calendarHelpdesk.getTime();

		KernelX509Certificate certSuperAdmin = KernelTestHelper.createFakeKernelX509Certificate("issuerDN", "certSN",
				"subjectDN", "name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBefore, notAfter, kernelRoleSuperAdmin.getRole());

		KernelX509Certificate certHelpdesk = KernelTestHelper.createFakeKernelX509Certificate("userDN", "userSN",
				"userSubjectDN", "name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBeforeHelpdesk, notAfterHelpdesk, kernelRoleHelpdesk.getRole());

		KernelX509Certificate superAdminCert = x509CertificateLogic.getSuperAdminCertificate(true);
		validateCert(certSuperAdmin, superAdminCert);
	}

	/** getSuperAdminCertificate returns the oldest a not expired superadmin certificate.
	 *
	 */
	@Test
	public void getSuperAdminCertificate_TwoSuperAdminCerts()
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleSuperAdmin = kernelRoles.get(0);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DAY_OF_YEAR, -5);
		Date notBefore = calendar.getTime();
		calendar.add(Calendar.DAY_OF_YEAR, 10);
		Date notAfter = calendar.getTime();

		Calendar calendarOlder = (Calendar) GregorianCalendar.getInstance().clone();
		calendarOlder.add(Calendar.DAY_OF_YEAR, -15);
		Date notBeforeOlder = calendarOlder.getTime();

		KernelX509Certificate certSuperAdmin = KernelTestHelper.createFakeKernelX509Certificate("issuerDN", "certSN",
				"subjectDN", "name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBefore, notAfter, kernelRoleSuperAdmin.getRole());

		KernelX509Certificate certSuperAdminOlder = KernelTestHelper.createFakeKernelX509Certificate("olderDN",
				"olderSN", "olderSubjectDN", "name", "123456".getBytes(), "name@kobil.com",
				CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, em, notBeforeOlder, notAfter,
				kernelRoleSuperAdmin.getRole());

		KernelX509Certificate foundSuperAdminCert = x509CertificateLogic.getSuperAdminCertificate(true);
		validateCert(certSuperAdminOlder, foundSuperAdminCert);
	}

	@Test
	public void getSuperAdminCertificatePrivateKey_TwoSuperAdminCerts()
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleSuperAdmin = kernelRoles.get(0);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();

		calendar.add(Calendar.DAY_OF_YEAR, -5);
		Date notBefore = calendar.getTime();
		calendar.add(Calendar.DAY_OF_YEAR, 10);
		Date notAfter = calendar.getTime();

		Calendar calendarOlder = (Calendar) GregorianCalendar.getInstance().clone();
		calendarOlder.add(Calendar.DAY_OF_YEAR, -15);
		Date notBeforeOlder = calendarOlder.getTime();

		KernelX509Certificate certSuperAdmin = KernelTestHelper.createFakeKernelX509Certificate("issuerDN", "certSN",
				"subjectDN", "name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBefore, notAfter, kernelRoleSuperAdmin.getRole());

		KernelX509Certificate certSuperAdminOlder = KernelTestHelper.createFakeKernelX509Certificate("olderDN",
				"olderSN", "olderSubjectDN", "name", "123456".getBytes(), "name@kobil.com",
				CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, em, notBeforeOlder, notAfter,
				kernelRoleSuperAdmin.getRole());

		KernelX509Certificate certSuperAdminOlderDifferentProfile = KernelTestHelper.createFakeKernelX509Certificate(
				"olderDN1", "olderSN1", "olderSubjectDN1", "name", "123456".getBytes(), "name@kobil.com",
				CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, em, notBeforeOlder, notAfter,
				kernelRoleSuperAdmin.getRole());

		Optional<byte[]> foundSuperAdminCert = x509CertificateLogic.getSuperAdminCertificatePrivateKey(masterTenant.getKsTenantId());
		if (! foundSuperAdminCert.isPresent()) {
			fail("there must be a found privateKey");
		}
		assertArrayEquals(certSuperAdminOlder.getPrivateKey(), foundSuperAdminCert.get());

		em.getTransaction().begin();

		em.remove(certSuperAdmin);
		em.remove(certSuperAdminOlderDifferentProfile);
		em.remove(certSuperAdminOlder);
		certSuperAdminOlder.setProfile("testProfile");
		em.persist(certSuperAdminOlder);
		em.getTransaction().commit();

		Optional<byte[]> noFoundSuperAdminCert = x509CertificateLogic.getSuperAdminCertificatePrivateKey(masterTenant.getKsTenantId());
		if (noFoundSuperAdminCert.isPresent()) {
			fail("there must NOT be a found privateKey");
		}

	}

	/** getSuperAdminCertificate returns the oldest a not expired superadmin certificate.
	 *
	 */
	@Test
	public void getSuperAdminCertificate_TwoSuperAdminCerts_OlderOneIsExpired()
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleSuperAdmin = kernelRoles.get(0);

		kernelRoles = kernelRoleLogic.getKernelRolesByName("HELPDESK");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole kernelRoleHelpdesk = kernelRoles.get(0);

		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DAY_OF_YEAR, -5);
		Date notBefore = calendar.getTime();
		calendar.add(Calendar.DAY_OF_YEAR, 10);
		Date notAfter = calendar.getTime();

		Calendar calendarOlder = (Calendar) GregorianCalendar.getInstance().clone();
		calendarOlder.add(Calendar.DAY_OF_YEAR, -15);
		Date notBeforeOlder = calendarOlder.getTime();
		calendarOlder.add(Calendar.DAY_OF_YEAR, 5);
		Date notAfterOlder = calendarOlder.getTime();

		KernelX509Certificate certSuperAdmin = KernelTestHelper.createFakeKernelX509Certificate("issuerDN", "certSN",
				"subjectDN", "name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBefore, notAfter, kernelRoleSuperAdmin.getRole());

		KernelX509Certificate certSuperAdminOlder = KernelTestHelper.createFakeKernelX509Certificate("userDN", "userSN",
				"userSubjectDN", "name", "123456".getBytes(), "name@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em, notBeforeOlder, notAfterOlder, kernelRoleHelpdesk.getRole());

		KernelX509Certificate foundSuperAdminCert = x509CertificateLogic.getSuperAdminCertificate(true);
		validateCert(certSuperAdmin, foundSuperAdminCert);
	}

	@Test
	public void getOperatorCertificate_OperatorIsNull() throws Exception {

		assertNull("wrong return", x509CertificateLogic.getOperatorCertificate(null));
	}


	@Test
	public void getOperatorCertificate_CertificateDoesNotExist() throws Exception {

		assertNull("wrong return", x509CertificateLogic.getOperatorCertificate("NotExistingOperator"));
	}

	@Test
	public void getOperatorCertificate_MultipleCertificates() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_SSL_CLIENT;
		String operatorName = "operatorName";

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, "name", true);
		KernelX509Certificate kernelX509Certificate1 = container.getKernelX509Certificate();
		kernelX509Certificate1.setNotBefore(cal.getTime());
		kernelX509Certificate1.setName(operatorName);

		container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt", "dsm-KeyRecoveryOfficer2.p12",
				profile, "name", true);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		cal.set(Calendar.YEAR, 2012);
		kernelX509Certificate2.setNotBefore(cal.getTime());
		kernelX509Certificate2.setName(operatorName);

		em.getTransaction().begin();
		em.persist(kernelX509Certificate1);
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();

		KernelX509Certificate certFound = x509CertificateLogic.getOperatorCertificate(operatorName);
		validateCert(kernelX509Certificate2, certFound);
	}

	@Test
	public void getOperatorCertificate() throws Exception {
		CertificateProfiles profile = CertificateProfiles.X509_SSL_CLIENT;
		String operatorName = "operatorName";

		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", profile, "name", true);
		KernelX509Certificate kernelX509Certificate = container.getKernelX509Certificate();
		kernelX509Certificate.setNotBefore(cal.getTime());
		kernelX509Certificate.setName(operatorName);

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		KernelX509Certificate certFound = x509CertificateLogic.getOperatorCertificate(operatorName);
		validateCert(kernelX509Certificate, certFound);
	}

	@Test
	public void retrieveOperatorCerts_CertificateDoesNotExist() throws Exception {

		List<KernelX509Certificate> list = x509CertificateLogic.retrieveOperatorCerts("NotExistingOperator");
		assertEquals(0, list.size());
	}

	@Test
	public void retrieveOperatorCerts() throws Exception {
		String operatorName = "operatorName";
		
		List<KernelX509Certificate> list = x509CertificateLogic.retrieveOperatorCerts(operatorName);
		assertEquals("wrong list size", 0, list.size());
		
		GregorianCalendar cal = (GregorianCalendar) Calendar.getInstance();
		cal.set(Calendar.YEAR, 2013);
		cal.set(Calendar.MONTH, 1);

		Container container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer1.crt",
				"dsm-KeyRecoveryOfficer1.p12", CertificateProfiles.X509_SSL_CLIENT, "name", true);
		KernelX509Certificate kernelX509Certificate1 = container.getKernelX509Certificate();
		kernelX509Certificate1.setNotBefore(cal.getTime());
		kernelX509Certificate1.setName(operatorName);

		container = createKernelX509CertificateFromFile("dsm-KeyRecoveryOfficer2.crt", "dsm-KeyRecoveryOfficer2.p12",
				CertificateProfiles.X509_ROOT, null, false);
		KernelX509Certificate kernelX509Certificate2 = container.getKernelX509Certificate();
		cal.set(Calendar.YEAR, 2014);
		kernelX509Certificate2.setNotBefore(cal.getTime());
		kernelX509Certificate2.setName(operatorName);

		em.getTransaction().begin();
		em.persist(kernelX509Certificate1);
		em.persist(kernelX509Certificate2);
		em.getTransaction().commit();

		list = x509CertificateLogic.retrieveOperatorCerts(operatorName);
		assertEquals("wrong list size", 2, list.size());
		if (list.get(0).getProfile().equals(CertificateProfiles.X509_SSL_CLIENT.name())) {
			validateCert(kernelX509Certificate1, list.get(0));
			validateCert(kernelX509Certificate2, list.get(1));
		} else if (list.get(0).getProfile().equals(CertificateProfiles.X509_ROOT.name())) {
			validateCert(kernelX509Certificate1, list.get(1));
			validateCert(kernelX509Certificate2, list.get(0));
		} else {
			fail("Unexpected profile= " + list.get(0).getProfile());
		}
		
	}

	private Container createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, String operatorName, boolean setSuperadminRole) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate x509Certificate = (X509Certificate) cf.generateCertificate(new FileInputStream(TESTDATA_FOLDER
				+ certFilename));
		PKCS12 p12 = new PKCS12(new FileInputStream(TESTDATA_FOLDER + p12Filename));

		KernelX509Certificate kernelX509Certificate = KernelTestHelper.createKernelX509Certificate(x509Certificate, p12,
				em, operatorName, null, profile, CertificateStates.PRODUCED, setSuperadminRole, false);

		Container container = new Container(kernelX509Certificate, p12, x509Certificate);

		return container;
	}

	private void validateCert(KernelX509Certificate cert1, KernelX509Certificate cert2) {
		assertNotNull(cert1);
		assertNotNull(cert2);
		assertEquals("wrong issuerDn", cert1.getId().getIssuerDN(), cert2.getId().getIssuerDN());
		assertEquals("wrong certSn", cert1.getId().getCertSN(), cert2.getId().getCertSN().trim()); // the trim() is necessary for HSql, where the certSN reads "201202151458280705065103        " instead of "201202151458280705065103"
		assertEquals("wrong NotAfter", cert1.getNotAfter().getTime()/1000, cert2.getNotAfter().getTime()/1000); // .getTime()/1000 is necessary for MsSql; problems with milliseconds
		assertEquals("wrong NotBefore", cert1.getNotBefore().getTime()/1000, cert2.getNotBefore().getTime()/1000);
	}
	
	private UUID addTenant(String tenantLoginId) throws KernelTenantException {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
		
		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(false);
		kernelTenant.setFullName("KOBIL Systems GmbH");
		kernelTenant.setContactEmail("testEmail@kobil.de");
		kernelTenant.setContactPhone("123456789");
		
		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName("commonName");
		operator.setOrganization("organization");
	    operator.setCountryCode("TR");
	    operator.setPassPhrase("123456");
	    operator.setConfirmPassPhrase("123456");
	    operator.setCaKeyStorePassphrase("123456");

	    return kernelTenantLogic.addTenant(kernelTenantOperator);
    }
}
