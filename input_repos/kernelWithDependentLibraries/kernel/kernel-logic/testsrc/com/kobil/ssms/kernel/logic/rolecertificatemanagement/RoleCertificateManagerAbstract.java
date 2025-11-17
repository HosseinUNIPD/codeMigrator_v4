package com.kobil.ssms.kernel.logic.rolecertificatemanagement;

import static com.kobil.ssms.kernel.logic.util.CertificateTestUtils.assertCorrectValidityEncoding;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificateExtension;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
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
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantTestHelper;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class RoleCertificateManagerAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityTransactionInterceptor.class, TransactionMethodStackProducer.class,
				RoleCertificateManager.class, ITTestAuditingLogic.class, KernelRoleLogic.class,
				RolePermissionLogic.class, KernelCommunicationLogicFake.class, RolePermissionAssignment.class,
				UserSession.class, MembershipLogic.class, UserRoleMgtLogic.class, KernelAuditingLogic.class,
				KernelAuthorizationRequirements.class, KernelSettingsProducer.class, LocalConfigProvider.class,
				UserManager.class, KernelNodeLogic.class, CommunicationManager.class, KernelConfigLogic.class,
				PathProvider.class, ServerLogic.class, KernelRemoteLogic.class, InformationManager.class,
				ModuleManager.class, LicenceService.class, LicenceLogic.class, X509CertificateLogic.class,
				UpdateLoginDate.class, TestTraceManager.class, TenantSessionContext.class, MasterTenant.class,
				KernelTenantLogic.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class, LocaleBean.class,
				SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}
	
	private static final String ISSUER_DN 	= "CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE";
	private static final String SUBJECT_DN 	= "CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE";
	private static final String SERIAL_NO_1 	= "00000000201202151458261980356627";
	private static final String SERIAL_NO_2 	= "00000000201202151458261980356628";
	private static final String SERIAL_NO_3 	= "00000000201202151458261980356629";

	@Inject
	private RoleCertificateManager roleCertificateManager;

	@Inject
	private KernelRoleLogic kernelRoleLogic;
	
	@Inject
	private X509CertificateLogic certificateLogic;
	
	@Inject
	private TenantContext tenantContext;
	
	@Inject 
	private MasterTenant masterTenant;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	@Named("iamSettings")
	IamSettings iamSettings;

	@Inject
	private EntityManager em;
		
	@Inject
	private RolePermissionLogic rolePermissionLogic;

	@Inject
	private RolePermissionAssignment rolePermissionAssignment;
	
	@Inject
	private X509CertificateLogic x509CertificateLogic;

	@Inject
	private IamConfigHolder iamConfigHolder;

	X509Certificate superadmin;
	X509Certificate superadmin2;
	X509Certificate superadmin3;

	KernelX509Certificate superadmin_kernel;
	KernelX509Certificate superadmin2_kernel;
	KernelX509Certificate superadmin3_kernel;
	
	String operatorName1 = "operator1";
	String operatorName2 = "operator2";
	String operatorName3 = "operator3";
	
	byte[] passPhrase1 = "pass1".getBytes();
	byte[] passPhrase2 = "pass2".getBytes();
	byte[] passPhrase3 = "pass3".getBytes();
	
	private static boolean firstTest = true;
	
	private static UUID subTenantUUID;
	private static String subTenantLoginId;

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@BeforeClass
    public static void setupClass() {
        firstTest = true;
    }
	
	@Before
	public void setup() throws Exception {
		
		tenantContext.initTenantByKsTenantId(masterTenant.getKsTenantId());
		
		if (firstTest == true) {
			firstTest = false;
			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
			
			KernelTenant subTenant = KernelTenantTestHelper.createSubTenant();
			
			em.getTransaction().begin();
			em.persist(subTenant);
			em.flush();
			em.getTransaction().commit();
			
			subTenantUUID = subTenant.getId();
			subTenantLoginId = subTenant.getTenantId();
		}

		superadmin_kernel = KernelTestHelper.createFakeKernelX509Certificate(ISSUER_DN, SERIAL_NO_1, SUBJECT_DN,
				operatorName1, passPhrase1, "email1@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em);
		superadmin2_kernel = KernelTestHelper.createFakeKernelX509Certificate(ISSUER_DN, SERIAL_NO_2, SUBJECT_DN,
				operatorName2, passPhrase2, "email2@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
				CertificateStates.PRODUCED, em);
		superadmin3_kernel = KernelTestHelper.createFakeKernelX509Certificate(ISSUER_DN, SERIAL_NO_3, SUBJECT_DN,
				operatorName3, passPhrase3, "email3@kobil.com", CertificateProfiles.X509_ROOT,
				CertificateStates.PRODUCED, em);

		superadmin = new DummyCert(superadmin_kernel.getSubjectDN(), superadmin_kernel.getId().getIssuerDN(),
				new BigInteger(superadmin_kernel.getId().getCertSN()));

		superadmin2 = new DummyCert(superadmin2_kernel.getSubjectDN(), superadmin2_kernel.getId().getIssuerDN(),
				new BigInteger(superadmin2_kernel.getId().getCertSN()));
		
		superadmin3 = new DummyCert(superadmin3_kernel.getSubjectDN(), superadmin3_kernel.getId().getIssuerDN(),
				new BigInteger(superadmin3_kernel.getId().getCertSN()));

		iamConfigHolder.init(iamSettings);
	}

	@After
	public void tearDown() throws Exception {
		
		x509CertificateLogic.deleteAllX509Certificates();

		EntityManagerHelper.close(em);
	}

	/**
	 * Logins twice to see login is successful
	 */

	@Test
	public void verifyManagementLoginWithUserCert_successful_LastUsedUpdated() {
		
		ManagementLoginResult result = roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false);
		assertTrue("Login must succeed", result.isSuccessfulLogin());

		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN,
				SERIAL_NO_1));


		Date lastLoginFistTry = new Date(certInDb.getCertificateExtension().getLastUsed().getTime() - 1);

		// login again

		result = roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false);

		assertTrue("Login must succeed second time", result.isSuccessfulLogin());

		certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));

		assertTrue("Last used timestamp must be updated and newer",
				certInDb.getCertificateExtension().getLastUsed().compareTo(lastLoginFistTry) > 0);

		// Validation of audit data not needed here
	}
	
	/**
	 * Logins twice with Operator Credential to see login is successful
	 */
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_successful_LastUsedUpdated() {
		Date currentDate = new Date(new Date().getTime() - 1);
		
		ManagementLoginResult result = roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true);

		assertTrue(result.isSuccessfulLogin());

		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN,
				SERIAL_NO_1));

		assertTrue(certInDb.getCertificateExtension().getLastUsed().compareTo(currentDate) > 0);

		currentDate = new Date(certInDb.getCertificateExtension().getLastUsed().getTime() - 1);

		// login again

		result = roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true);

		assertTrue(result.isSuccessfulLogin());

		certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));

		assertTrue(certInDb.getCertificateExtension().getLastUsed().compareTo(currentDate) > 0);

		// Validation of audit data not needed here
	}
	
	/**
	 * Tests whether last used fields updated when login fails
	 */
	@Test
	public void verifyManagementLoginWithUserCert_LoginFails_LastUsedNotUpdated() {
		ManagementLoginResult result = roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false);
		
		assertTrue(result.isSuccessfulLogin());
		
		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		
		Date dateLastUsedOld = certInDb.getLastUsed();
		
		assertNotNull("LastLogin must be defined after login", dateLastUsedOld);
		
		em.getTransaction().begin();
		
		certInDb.setBlocked(true);
		
		em.getTransaction().commit();
		
		result = roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false);
		
		assertFalse(result.isSuccessfulLogin());
		
		certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		
		assertNotNull(certInDb.getCertificateExtension());
		assertEquals(dateLastUsedOld, certInDb.getLastUsed());

		// Validation of audit data not needed here
	}
	
	/**
	 * Tests with kernelx509Certificate, whether last used fields updated when login fails
	 */
	@Test
	public void verifyManagementLoginWithOperatorCredentials_LoginFails_LastUsedNotUpdated() {
		ManagementLoginResult result = roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true);
		
		assertTrue(result.isSuccessfulLogin());
		
		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		
		Date dateLastUsedOld = certInDb.getLastUsed();
		
		assertNotNull(dateLastUsedOld);
		
		em.getTransaction().begin();
		
		certInDb.setBlocked(true);
		
		em.getTransaction().commit();
		
		result = roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true);
		
		assertFalse(result.isSuccessfulLogin());
		
		certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		
		assertNotNull(certInDb.getCertificateExtension());
		assertEquals(dateLastUsedOld, certInDb.getLastUsed());

		// Validation of audit data not needed here
	}
	
	/**
	 * Tests if extension record exists after login and it is also removed after certificate row is deleted
	 */
	@Test
	public void removeCertificate_with_extension() {
		DummyCert dummyCert = new DummyCert(superadmin_kernel.getSubjectDN(),
				superadmin_kernel.getId().getIssuerDN(), new BigInteger(superadmin_kernel.getId().getCertSN()));
		
		ManagementLoginResult result = roleCertificateManager.verifyManagementLoginWithUserCert(dummyCert, false);
		assertTrue(result.isSuccessfulLogin());
		
		KernelX509CertificateExtension certExtInDb = em.find(KernelX509CertificateExtension.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		assertNotNull(certExtInDb);
				
		try {
			roleCertificateManager.removeCertificate(dummyCert.getIssuerX500Principal(), new BigInteger(superadmin_kernel.getId().getCertSN()));
		} catch (RoleCertificateLogicException e) {
			throw new RuntimeException(e);
		}

		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		assertNull(certInDb);
		
		certExtInDb = em.find(KernelX509CertificateExtension.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		assertNull(certExtInDb);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSREMOVE,
				operatorName1,
				ISSUER_DN + ", " + SERIAL_NO_1.replaceFirst("^0+", ""),
				KernelModuleControl.ID);
	}
	
	/**
	* Returns operator list based on last login date
	*/
	@Test
	public void getCertificateEntries_filterCorrect() {
		roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false);

		roleCertificateManager.verifyManagementLoginWithUserCert(superadmin2, false);

		long baseTimePoint = superadmin_kernel.getCertificateExtension().getLastUsed().getTime();

		// intentionally change last login date
		em.getTransaction().begin();
		superadmin2_kernel.getCertificateExtension().setLastUsed(new Date(baseTimePoint + 10000));
		em.getTransaction().commit();

		Date dateThreshold = new Date(baseTimePoint + 5000);
		RangeParams rangeParams = new RangeParams(0, 10);
		RangeResponse<KernelX509Certificate> certList = roleCertificateManager.getCertificateEntriesByProfileAndLastUsedBefore(
				CertificateProfiles.X509_SSL_CLIENT, dateThreshold, rangeParams, null);

		assertEquals(1, certList.getValues().size());

		assertEquals(superadmin_kernel.getId().getCertSN(), certList.getValues().get(0).getId().getCertSN());

		dateThreshold = new Date(baseTimePoint + 15000);

		certList = roleCertificateManager.getCertificateEntriesByProfileAndLastUsedBefore(
				CertificateProfiles.X509_SSL_CLIENT, dateThreshold, rangeParams, null);

		assertEquals(2, certList.getValues().size());
		
		certList = roleCertificateManager.getCertificateEntriesByProfileAndLastUsedBefore(
				CertificateProfiles.X509_ROOT, dateThreshold, rangeParams, null);
		assertEquals(0, certList.getValues().size());

		// Validation of audit data not needed here
	}
	
	@Test
	public void getCertificateEntries_BySubTenant() {
		
		roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false);
		roleCertificateManager.verifyManagementLoginWithUserCert(superadmin2, false );
		roleCertificateManager.verifyManagementLoginWithUserCert(superadmin3, false);

		long baseTimePoint = superadmin_kernel.getCertificateExtension().getLastUsed().getTime();

		// intentionally change last login date
		em.getTransaction().begin();
		superadmin3_kernel.getCertificateExtension().setLastUsed(new Date(baseTimePoint - 10000));
		em.getTransaction().commit();

		Date dateThreshold = new Date(baseTimePoint + 5000);
		
		tenantContext.switchTenant(subTenantUUID);
		assertEquals("Was not switched to sub tenant", subTenantLoginId, tenantContext.getTenantId());
		RangeParams rangeParams = new RangeParams(0, 10);
		RangeResponse<KernelX509Certificate> certList = roleCertificateManager.getCertificateEntriesByProfileAndLastUsedBefore(
				CertificateProfiles.X509_SSL_CLIENT, dateThreshold, rangeParams, null);

		assertEquals(0, certList.getValues().size()); //sub-tenant will NOT see not root certs

		certList = roleCertificateManager.getCertificateEntriesByProfileAndLastUsedBefore(
				CertificateProfiles.X509_ROOT, dateThreshold, rangeParams, null);
		
		assertEquals(1, certList.getValues().size()); //sub-tenant WILL see root cert
		assertEquals(superadmin3_kernel.getId().getCertSN(), certList.getValues().get(0).getId().getCertSN());
		
		tenantContext.switchToMasterTenant();
		assertTrue("Was not switched to MASTER", tenantContext.isCurrentTenantMaster() );

	}

	@Test
	public void addOperator_BySubTenant() throws Exception {

		createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
				CertificateStates.PRODUCED);
		createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
				CertificateStates.PRODUCED);

		tenantContext.switchTenant(subTenantUUID);
		assertEquals("Was not switched to sub tenant", subTenantLoginId, tenantContext.getTenantId());
		
//		kernelSettings.isTraceAuditing(); 
		
		CertificateDataObject creationData = new CertificateDataObject();
		creationData.setCn("sub_tenant_cn");
		creationData.setEmail("Email");
		creationData.setKeyPass("123456");
		creationData.setRoleId(superadmin_kernel.getRoleId());
		creationData.setName("myCertName");
		creationData.setSignerKeyPass("123456");
		roleCertificateManager.addCertificate(creationData);

		tenantContext.switchToMasterTenant();
		assertTrue("Was not switched to MASTER", tenantContext.isCurrentTenantMaster() );

	}

	@Test
	public void verifyManagementLoginWithUserCert_nullCert() {
		assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(null, false).isSuccessfulLogin());
		// Validation of audit data not needed here
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_nullInput() {
		assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(null, null,true).isSuccessfulLogin());
		// Validation of audit data not needed here
	}

	@Test
	public void verifyManagementLoginWithUserCert_unknownOp_Gui() {
		boolean isSoapRequest = false;
		em.getTransaction().begin();
		em.remove(superadmin_kernel);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, isSoapRequest).isSuccessfulLogin());

		// no audit is written
	}

	@Test
	public void verifyManagementLoginWithUserCert_unknownOp_Soap() {
		boolean isSoapRequest = true;
		em.getTransaction().begin();
		em.remove(superadmin_kernel);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, isSoapRequest).isSuccessfulLogin());

		// no audit is written
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_unknownOp() {
		em.getTransaction().begin();
		em.remove(superadmin_kernel);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		// Validation of audit data not needed here
	}

	@Test
	public void verifyManagementLoginWithUserCert_noRole() {
		em.getTransaction().begin();
		superadmin_kernel.setRole(null);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);
		// Validation of audit data not needed here
	}

	@Test
	public void verifyManagementLoginWithOperatorCredentialsWhileIAM_enabled_failed() {
		iamSettings.setEnableIAM(true);
		iamSettings.setEnableOperatorLogin(true);
		iamSettings.setIamUrl("https://keycloak.qa:8443/realms/SSMS");
		iamConfigHolder.addTenant(tenantContext.getTenantId());
		em.getTransaction().begin();
		KernelRole kernelRoleSuperAdmin = em
				.createQuery("select kr from KernelRole kr where kr.role=:role", KernelRole.class)
				.setParameter("role", KernelRoles.ADMIN).getSingleResult();
		superadmin_kernel.setRole(kernelRoleSuperAdmin);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);
		// Validation of audit data not needed here
		iamSettings.setEnableIAM(false);
		iamSettings.setEnableOperatorLogin(false);
		iamSettings.setIamUrl("");
	}

	@Test
	public void verifyManagementLoginWithOperatorCredentialsWhileIAM_enabled_success() {
		iamSettings.setEnableIAM(true);
		iamSettings.setEnableOperatorLogin(true);
		iamSettings.setIamUrl("https://keycloak.qa:8443/realms/SSMS");
		iamConfigHolder.addTenant(tenantContext.getTenantId());

		assertTrue(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		// Validation of audit data not needed here
		iamSettings.setEnableIAM(false);
		iamSettings.setEnableOperatorLogin(false);
		iamSettings.setIamUrl("");
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_noRole() {
		em.getTransaction().begin();
		superadmin_kernel.setRole(null);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);
		// Validation of audit data not needed here
	}

	@Test
	public void verifyManagementLoginWithUserCert_NoPermission() throws Exception {
		List<KernelRolePermission> permissions = new ArrayList<KernelRolePermission>();
		KernelRolePermission permission = new KernelRolePermission();
		KernelRolePermissionPK permissionPK = new KernelRolePermissionPK(superadmin_kernel.getRoleId(), "SSMS_VIEW");

		permission.setId(permissionPK);
		permissions.add(permission);
		rolePermissionLogic.removePermissions(permissions, true);
		rolePermissionAssignment.updateRolePermissionCache();

		assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				KernelRoles.SUPER_ADMIN,
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);

		// re-add permission
		List<KernelRolePermissionPK> permissionPKs = new ArrayList<KernelRolePermissionPK>();
		permissionPKs.add(permissionPK);
		Set<Integer> rolesIds = rolePermissionLogic.addRolePermissions(permissionPKs);
		rolePermissionLogic.triggerRolePermissionUpdate(rolesIds);
		rolePermissionAssignment.updateRolePermissionCache();

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSADD,
				KernelRoles.SUPER_ADMIN,
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_noPermission() throws Exception {
		List<KernelRolePermission> permissions = new ArrayList<KernelRolePermission>();
		KernelRolePermission permission = new KernelRolePermission();
		KernelRolePermissionPK permissionPK = new KernelRolePermissionPK(superadmin_kernel.getRoleId(), "SSMS_VIEW");

		permission.setId(permissionPK);
		permissions.add(permission);
		rolePermissionLogic.removePermissions(permissions, true);
		rolePermissionAssignment.updateRolePermissionCache();

		assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				KernelRoles.SUPER_ADMIN,
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);

		// re-add permission
		List<KernelRolePermissionPK> permissionPKs = new ArrayList<KernelRolePermissionPK>();
		permissionPKs.add(permissionPK);
		Set<Integer> rolesIds = rolePermissionLogic.addRolePermissions(permissionPKs);
		rolePermissionLogic.triggerRolePermissionUpdate(rolesIds);
		rolePermissionAssignment.updateRolePermissionCache();

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSADD,
				KernelRoles.SUPER_ADMIN,
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);
	}

	@Test
	public void verifyManagementLoginWithUserCert_blocked() {
		em.getTransaction().begin();
		superadmin_kernel.setBlocked(true);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);
		// Validation of audit data not needed here
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_blocked() {
		em.getTransaction().begin();
		superadmin_kernel.setBlocked(true);
		em.getTransaction().commit();

		assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		verifyFailedLogins(superadmin_kernel);
		// Validation of audit data not needed here
	}

	@Test
	public void verifyManagementLoginWithUserCert_wrongCertProfile() {
		CertificateProfiles[] profiles = CertificateProfiles.values();
		for (CertificateProfiles profile : profiles) {
			if (profile == CertificateProfiles.X509_SSL_CLIENT) {
				continue;
			}
			em.getTransaction().begin();
			superadmin_kernel.setProfile(profile.name());
			em.getTransaction().commit();

			assertFalse(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false).isSuccessfulLogin());
			verifyFailedLogins(superadmin_kernel);
			// reset for possible next verification
			em.getTransaction().begin();
			superadmin_kernel.getCertificateExtension().setFailedLogins((short) 0);
			em.getTransaction().commit();
		}
		// Validation of audit data not needed here
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_wrongCertProfile() {
		CertificateProfiles[] profiles = CertificateProfiles.values();
		for (CertificateProfiles profile : profiles) {
			if (profile == CertificateProfiles.X509_SSL_CLIENT) {
				continue;
			}
			em.getTransaction().begin();
			superadmin_kernel.setProfile(profile.name());
			em.getTransaction().commit();

			assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
			verifyFailedLogins(superadmin_kernel);
			// reset for possible next verification
			em.getTransaction().begin();
			superadmin_kernel.getCertificateExtension().setFailedLogins((short) 0);
			em.getTransaction().commit();
		}
		// Validation of audit data not needed here
	}

	@Test
	public void verifyManagementLoginWithUserCert_resetFailedLogins() {
		KernelX509CertificateExtension extension = new KernelX509CertificateExtension();
		extension.setId(superadmin_kernel.getId());
		extension.setFailedLogins((short) 1);

		em.getTransaction().begin();
		em.persist(extension);
		superadmin_kernel.setCertificateExtension(extension);
		em.getTransaction().commit();

		verifyFailedLogins(superadmin_kernel);
		assertTrue(roleCertificateManager.verifyManagementLoginWithUserCert(superadmin, false).isSuccessfulLogin());
		assertEquals((short) 0, superadmin_kernel.getFailedLogins());
		// Validation of audit data not needed here
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_resetFailedLogins() {
		KernelX509CertificateExtension extension = new KernelX509CertificateExtension();
		extension.setId(superadmin_kernel.getId());
		extension.setFailedLogins((short) 1);

		em.getTransaction().begin();
		em.persist(extension);
		superadmin_kernel.setCertificateExtension(extension);
		em.getTransaction().commit();

		verifyFailedLogins(superadmin_kernel);
		assertTrue(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1,true).isSuccessfulLogin());
		assertEquals((short) 0, superadmin_kernel.getFailedLogins());
		// Validation of audit data not needed here
	}
	
	@Test
	public void verifyManagementLoginWithOperatorCredentials_wrongPassword() {

			assertFalse(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, new byte[]{1,2},true).isSuccessfulLogin());
			verifyFailedLogins(superadmin_kernel);
		assertEquals(1, superadmin_kernel.getCertificateExtension().getFailedLogins());

			assertTrue(roleCertificateManager.verifyManagementLoginWithOperatorCredentials(operatorName1, passPhrase1, true).isSuccessfulLogin());
			assertEquals(0, superadmin_kernel.getCertificateExtension().getFailedLogins());
		// Validation of audit data not needed here
	}

	@Test
	public void changeCertificateRoleAndPassword_CertNotFound() throws Exception {
		BigInteger wrongSnr = new BigInteger("1");
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one

		try {
			roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
					wrongSnr, newRole, "", "", "");
			fail("exception expected");
		} catch (RuntimeException e) {
			assertEquals("wrong message", "Could not change the certificates role and password, certificate not found", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	/**New email is null. The existing email must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangeEmail_NewEmailIsNull() throws Exception {
		String newEmail = null;
		String oldEmail = getEmailOfCert(ISSUER_DN, SERIAL_NO_1);
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one

		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, "", "", newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("email must not be changed", oldEmail, getEmailOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**New email is empty. The existing email must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangeEmail_NewEmailIsEmpty() throws Exception {
		String newEmail = "";
		String oldEmail = getEmailOfCert(ISSUER_DN, SERIAL_NO_1);
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one

		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, "", "", newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("email must not be changed", oldEmail, getEmailOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**New email is the same as the existing. The existing email must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangeEmail_NewEmailIsTheSame() throws Exception {
		String oldEmail = getEmailOfCert(ISSUER_DN, SERIAL_NO_1);
		String newEmail = oldEmail;
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one

		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, "", "", newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("email must not be changed", oldEmail, getEmailOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	@Test
	public void changeCertificateRoleAndPassword_ChangeEmail_success() throws Exception {
		String newEmail = "newEmail";
		String oldEmail = getEmailOfCert(ISSUER_DN, SERIAL_NO_1);
		assertFalse("emails must differ", newEmail.equals(oldEmail));
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one

		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, "", "", newEmail);
		assertEquals("wrong value", true, out);
		assertEquals("email was not updated", newEmail, getEmailOfCert(ISSUER_DN, SERIAL_NO_1));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY,
				operatorName1,
				"Old mail: [email1@kobil.com], New mail: [newEmail]",
				KernelModuleControl.ID);
	}

	/**The passed old password is null. The existing password must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_PassedOldPasswordIsNull() throws Exception {
		String passedOldPassword = null;
		String newPassword = "newPassword";
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null
		String oldPassword = getPasswordOfCert(ISSUER_DN, SERIAL_NO_1);
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, passedOldPassword, newPassword, newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("password must not be changed", oldPassword, getPasswordOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**The passed new password is null. The existing password must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_PassedNewPasswordIsNull() throws Exception {
		String passedOldPassword = "passedOldPassword";
		String newPassword = null;
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null
		String oldPassword = getPasswordOfCert(ISSUER_DN, SERIAL_NO_1);
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, passedOldPassword, newPassword, newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("password must not be changed", oldPassword, getPasswordOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**The passed passwords (old and new) are equal. The existing password must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_PassedPasswordsAreEqual() throws Exception {
		String passedOldPassword = "passedOldPassword";
		String newPassword = passedOldPassword;
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null
		String oldPassword = getPasswordOfCert(ISSUER_DN, SERIAL_NO_1);
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, passedOldPassword, newPassword, newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("password must not be changed", oldPassword, getPasswordOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**The passed old password does not match the one in database. The existing password must remain in certificate.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_PassedOldPasswordIsWrong() throws Exception {
		String oldPassword = getPasswordOfCert(ISSUER_DN, SERIAL_NO_1);
		String passedOldPassword = "passedOldPassword";
		String newPassword = "newPassword";
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null

		try {
			roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
					superadmin.getSerialNumber(), newRole, passedOldPassword, newPassword, newEmail);
			fail("exception expected");
		} catch (RoleCertificateLogicException e) {
			assertEquals("wrong errorCode", RoleCertificateErrorCode.WRONG_PASSWORD, e.getErrorCode());
			assertEquals("wrong message", "Could not change the certificates role, old password wrong", e.getMessage());
		}
		assertEquals("password must not be changed", oldPassword, getPasswordOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**The privateKey of the cert is not set -> leads to exception
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_ReadPrivateKeyFails() throws Exception {
		String newPassword = "newPassword";
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null
		String oldPassword = getPasswordOfCert(ISSUER_DN, SERIAL_NO_1);
		String passedOldPassword = oldPassword;

		try {
			roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
					superadmin.getSerialNumber(), newRole, passedOldPassword, newPassword, newEmail);
			fail("exception expected");
		} catch (RoleCertificateLogicException e) {
			assertEquals("wrong errorCode", RoleCertificateErrorCode.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong message", "Exception while changing the private key part of the certificate.", e.getMessage());
		}
		assertEquals("password must not be changed", oldPassword, getPasswordOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}

	/**The privateKey of the cert cannot be decrypted -> leads to exception
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_DecryptPrivateKeyFails() throws Exception {
		String newPassword = "newPassword";
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null
		String oldPassword = getPasswordOfCert(ISSUER_DN, SERIAL_NO_1);
		String passedOldPassword = oldPassword;

		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		certInDb.setPrivateKey("privateKey".getBytes());
		em.getTransaction().begin();
		em.persist(certInDb);
		em.getTransaction().commit();

		try {
			roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
					superadmin.getSerialNumber(), newRole, passedOldPassword, newPassword, newEmail);
			fail("exception expected");
		} catch (RoleCertificateLogicException e) {
			assertEquals("wrong errorCode", RoleCertificateErrorCode.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong message", "Exception while changing the private key part of the certificate.", e.getMessage());
		}
		assertEquals("password must not be changed", oldPassword, getPasswordOfCert(ISSUER_DN, SERIAL_NO_1));
		// Validation of audit data not needed here
	}
	
	@Test
	public void changeCertificateRoleAndPassword_ChangePassword_success() throws Exception {

		createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
				CertificateStates.PRODUCED);
		createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
				CertificateStates.PRODUCED);

		String newPassword = "newPassword";
		KernelRole newRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1); // no changes will done for role, because it is the existing one
		String newEmail = null; // no changes will done for email, because it is null
		String oldPassword = "oldPassword";
		String passedOldPassword = oldPassword;
		
		String myCertName = "mySuperAdmin";
		CertificateInfoObject caInfo = createSuperAdminCertWithPrivateKey(myCertName, oldPassword);
		String serialNoMySuperAdmin = "00000000000000" + caInfo.getCertSN().toString();
		String issuerDnMySuperAdmin = caInfo.getIssuerDN().getName();
		assertEquals("password wrong", oldPassword, getPasswordOfCert(issuerDnMySuperAdmin, serialNoMySuperAdmin));

		String certificateInfo = caInfo.toString();
		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSADD,
				"joachim",
				Pattern.compile(Pattern.quote(certificateInfo.substring(0, certificateInfo.indexOf("state")))),
				KernelModuleControl.ID);

		byte[] oldPrivateKey = getPrivateKeyOfCert(issuerDnMySuperAdmin, serialNoMySuperAdmin);
		assertNotNull("oldPrivateKey must not be null", oldPrivateKey);
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(caInfo.getIssuerDN(),
				caInfo.getCertSN(), newRole, passedOldPassword, newPassword, newEmail);
		assertEquals("wrong value", true, out);
		assertEquals("password must be changed", newPassword, getPasswordOfCert(issuerDnMySuperAdmin, serialNoMySuperAdmin));
		assertNotEquals("privateKey must be changed", oldPrivateKey, getPrivateKeyOfCert(issuerDnMySuperAdmin, serialNoMySuperAdmin));

		AuditingTestUtils.verifyLastButOneAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY,
				myCertName,
				String.format("Old role: [null], New role: [%s]", KernelRoles.SUPER_ADMIN),
				KernelModuleControl.ID);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY,
				myCertName,
				String.format("Password changed for Certificate %s, %s", caInfo.getIssuerDN().getName(), caInfo.getCertSN()),
				KernelModuleControl.ID);
	}
	
	@Test
	public void createSuperAdminCertificate() throws Exception {
		createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
				CertificateStates.PRODUCED);
		createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
				CertificateStates.PRODUCED);

		CertificateInfoObject caInfo = createSuperAdminCertWithPrivateKey("createSuperAdminCertificate", "123456");
		
		KernelX509Certificate operator = certificateLogic.getOperatorCertificate(caInfo.getName());
		assertNotNull("Operator must have been created.", operator);
		assertNotNull("OperatorId must be set", operator.getId());
		assertEquals("Operator name must be correct", "createSuperAdminCertificate", operator.getName());
		KernelRole roleOfCert = kernelRoleLogic.getKernelRoleById(operator.getRoleId());
		assertEquals("Role must be SUPER_ADMIN", "SUPER_ADMIN", roleOfCert.getRole());
		assertCorrectValidityEncoding("Operator certificate must have correct validity encoding", operator.getCert());

		// Validation of audit data not needed here
	}

	/**The passed role and the cert's role are equal. The cert's role must remain.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangeRole_RolesAreEqual() throws Exception {
		String newPassword = null; // no changes will done for password, because it is null
		String oldPassword = null;
		String newEmail = null; // no changes will done for email, because it is null

		KernelRole oldRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1);
		assertNotNull("oldRole must not be null", oldRole);
		KernelRole newRole = oldRole;
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, oldPassword, newPassword, newEmail);
		assertEquals("wrong value", false, out);
		assertEquals("role must not be changed", oldRole, getRoleOfCert(ISSUER_DN, SERIAL_NO_1));

		// Validation of audit data not needed here
	}

	/**The passed role is not null (ADMIN) and the cert's role is null. The cert's role must be changed.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangeRole_RoleFromNullToSet() throws Exception {
		int newRoleId = 2; // ADMIN
		String newPassword = null; // no changes will done for password, because it is null
		String oldPassword = null;
		String newEmail = null; // no changes will done for email, because it is null

		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(ISSUER_DN, SERIAL_NO_1));
		certInDb.setRole(null);
		certInDb.setRoleId(null);
		em.getTransaction().begin();
		em.persist(certInDb);
		em.getTransaction().commit();
		KernelRole oldRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1);
		assertNull("oldRole must be null", oldRole);

		KernelRole newRole = kernelRoleLogic.getKernelRoleById(newRoleId);
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, oldPassword, newPassword, newEmail);
		assertEquals("wrong value", true, out);
		KernelRole kernelRoleInDb = getRoleOfCert(ISSUER_DN, SERIAL_NO_1);
		assertEquals("wrong updated role name", "ADMIN", kernelRoleInDb.getRole());
		assertEquals("wrong updated role id", 2, kernelRoleInDb.getId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY,
				operatorName1,
				String.format("Old role: [null], New role: [%s]", KernelRoles.ADMIN),
				KernelModuleControl.ID);
	}

	/**Change role from 'SUPER_ADMIN' to 'ADMIN'.
	 * @throws Exception
	 */
	@Test
	public void changeCertificateRoleAndPassword_ChangeRole_success() throws Exception {
		int newRoleId = 2; // ADMIN
		String newPassword = null; // no changes will done for password, because it is null
		String oldPassword = null;
		String newEmail = null; // no changes will done for email, because it is null

		KernelRole oldRole = getRoleOfCert(ISSUER_DN, SERIAL_NO_1);
		assertNotNull("oldRole must not be null", oldRole);
		assertEquals("wrong role name", "SUPER_ADMIN", oldRole.getRole());
		assertEquals("wrong role id", 1, oldRole.getId());
		
		KernelRole newRole = kernelRoleLogic.getKernelRoleById(newRoleId);
		
		boolean out = roleCertificateManager.changeCertificateRoleAndPassword(superadmin.getIssuerX500Principal(),
				superadmin.getSerialNumber(), newRole, oldPassword, newPassword, newEmail);
		assertEquals("wrong value", true, out);
		KernelRole kernelRoleInDb = getRoleOfCert(ISSUER_DN, SERIAL_NO_1);
		assertEquals("wrong updated role name", "ADMIN", kernelRoleInDb.getRole());
		assertEquals("wrong updated role id", 2, kernelRoleInDb.getId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY,
				operatorName1,
				String.format("Old role: [%s], New role: [%s]", KernelRoles.SUPER_ADMIN, KernelRoles.ADMIN),
				KernelModuleControl.ID);
	}

	private CertificateInfoObject createSuperAdminCertWithPrivateKey(String myCertName, String oldPassword) throws Exception {
		CertificateDataObject creationData = new CertificateDataObject();
		creationData.setCn("joachim");
		creationData.setEmail("Email");
		creationData.setKeyPass(oldPassword);
		creationData.setRoleId(superadmin_kernel.getRoleId());
		creationData.setName(myCertName);
		creationData.setSignerKeyPass("123456");
		roleCertificateManager.addCertificate(creationData);

		CertificateInfoObject[] caCertificatesInDatabase = roleCertificateManager.getCertificateEntriesByProfile(CertificateProfiles.X509_SSL_CLIENT);
		for (CertificateInfoObject certificateInfoObject : caCertificatesInDatabase) {
			if (myCertName.equals(certificateInfoObject.getName())) {
				return certificateInfoObject;
			}
		}
		
		fail("no CertificateInfoObject found with ks_name=" + myCertName);
		return null; // to keep compiler happy
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, CertificateStates state) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf.generateCertificate(new FileInputStream(new File(
				SettingsProducer.getSsmsInstall() + "/init/", certFilename)));

		PKCS12 p12 = null;
		if (p12Filename != null) {
			p12 = new PKCS12(new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/",
					p12Filename)));
		}

		return KernelTestHelper.createKernelX509Certificate(certificate, p12, em, null, null, profile, state, false);
	}

	private String getEmailOfCert(String issuerDn, String serialNo) {
		KernelX509Certificate certInDb = getCert(issuerDn, serialNo);
		return certInDb.getEmail();
	}

	private String getPasswordOfCert(String issuerDn, String serialNo) throws Exception {
		KernelX509Certificate certInDb = getCert(issuerDn, serialNo);
		return new String(DatabaseEncryption.decryptDbData(certInDb.getPassword()), StandardCharsets.UTF_8);
	}

	private KernelRole getRoleOfCert(String issuerDn, String serialNo) throws Exception {
		KernelX509Certificate certInDb = getCert(issuerDn, serialNo);
		return certInDb.getRole();
	}

	private byte[] getPrivateKeyOfCert(String issuerDn, String serialNo) {
		KernelX509Certificate certInDb = getCert(issuerDn, serialNo);
		return certInDb.getPrivateKey();
	}

	private KernelX509Certificate getCert(String issuerDn, String serialNo) {
		KernelX509Certificate certInDb = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDn, serialNo));
		assertNotNull("cert not found: issuerDn="+issuerDn + ", serialNo=" + serialNo, certInDb);
		return certInDb;
	}
	
	private void verifyFailedLogins(KernelX509Certificate kernelX509Certificate) {
		assertEquals((short) 1, kernelX509Certificate.getFailedLogins());
	}
}
