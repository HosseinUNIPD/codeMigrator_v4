package com.kobil.ssms.kernel.logic.licencing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.security.auth.x500.X500Principal;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.KeystoreType;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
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
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.MultiTenantInjects;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tracing.SpanContextLogic;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestSpanInformationLogic;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.FileUtils;

import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.x509.X509Certificate;

/**
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
@RunWith(Arquillian.class)
public abstract class LicenceServiceAbstract {

	private static final File LICENCE_FILE_PATH = new File("testdata/licenceService/licence_294.xml");

	private static final File CA_CERT_PATH = new File("testdata/licenceService/ca-cert.crt");

	private static final File CA_P12_PATH = new File("testdata/licenceService/ssms-ca-test-pv.bin");

	// Certificate does not match to license.
	private static final File NOT_MATCHING_CA_CERT_PATH = new File("testdata/licenceService/test-ssms-ca.crt");

	// P12 does not match to license.
	private static final File NOT_MATCHING_CA_P12_PATH = new File("testdata/licenceService/test-ssms-ca.p12");

	private static final String CA_PWD = "123456";

	@Inject
	private EntityManager em;

	@Inject
	private LicenceService licenceService;

	@Inject
	private LicenceManagementLogic licenceManagementLogic;

	@Inject
	private UserSession userSession;

	@Inject
	private TenantContext tenantCtx;
	
	@Inject
	private MasterTenant masterTenant;
	
	protected static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive
				.addClasses(KernelSettingsProducer.class, KernelConfigLogic.class, EntityTransactionInterceptor.class,
						TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
						RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,KernelCVCertificateLogic.class,
						RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
						TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class,
						InformationManager.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
						KernelCommunicationLogicFake.class, MembershipLogic.class, LocalConfigProvider.class,
						CommunicationManager.class, PathProvider.class, KernelRemoteLogic.class, ModuleManager.class,
						ServerLogic.class, LicenceService.class, KernelAuditingLogic.class, LocaleBean.class,
						KernelSettingsProducer.class, ITTestAuditingLogic.class, UpdateLoginDate.class,
						LicenceManagementLogic.class, ReadonlyEntityManager.class, IamSettingsProducer.class, IamLogin.class,
						SsmsMonitorManager.class, EventRequestLogic.class, KernelGroupLogic.class,
						KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
						TestTraceManager.class, TestSpanInformationLogic.class, SpanInformationLogicKernel.class,
						SpanContextLogic.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class)
				.addClasses(MultiTenantInjects.INJECTIONS)
				.addAsManifestResource(new StringAsset("<beans><interceptors><class>"
						+ EntityTransactionInterceptor.class.getName() + "</class></interceptors></beans>"),
						ArchivePaths.create("beans.xml"));
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Before
	public void setUp() throws Exception {
		userSession.setLoggedIn(true);
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void isLicenceMatchingCustomer_noCustomerCaCertExist() throws FileNotFoundException {

		FileInputStream licenceInputStream = null;
		try {
			licenceInputStream = new FileInputStream(LICENCE_FILE_PATH);
			licenceService.isLicenceMatchingCustomer(licenceInputStream);
			fail("Exception expected");
		} catch (LicenceException e) {
			assertNotNull(e);
			assertEquals(LicenceService.CANNOT_FIND_A_MATCHING_CA_CERTIFICATE_IN_DATABASE, e.getMessage());
		} finally {
			StreamUtils.close(licenceInputStream);
		}
		// Validation of audit data not needed here
	}

	@Test
	@Ignore("There is a deadlock when using ITTestAuditing Logic. It uses injected em to implement writing audits with unmanaged EntityManager")
	public void isLicenceMatchingCustomer_licenceAndCustomerDoNotMatch()
			throws IOException, CertificateException, PKCSException {

		KernelX509Certificate caCertEntity = null;
		try {
			byte[] licenceFileBytes = FileUtils.readBinaryFromFile(LICENCE_FILE_PATH);
			licenceManagementLogic.writeLicenceToDB(new String(licenceFileBytes));

			X509Certificate caCert = PKIUtils.loadX509CertificateFromFile(NOT_MATCHING_CA_CERT_PATH);

			FileInputStream p12InputStream = null;
			PKCS12 p12;
			try {
				p12InputStream = new FileInputStream(NOT_MATCHING_CA_P12_PATH);
				p12 = new PKCS12(p12InputStream);
				caCertEntity = createCaCertEntity(caCert, p12, CA_PWD);
			} finally {
				StreamUtils.close(p12InputStream);
			}

			storeCert(caCertEntity);

			FileInputStream licenceInputStream = null;
			try {
				licenceInputStream = new FileInputStream(LICENCE_FILE_PATH);
				assertFalse(licenceService.isLicenceMatchingCustomer(licenceInputStream));
			} finally {
				StreamUtils.close(licenceInputStream);
			}
		} finally {
			// Only one X509_CA certificate is allowed.
			removeCert(caCertEntity);
		}

		//checked audit here because I did not found tests for licenceManagementLogic.writeLicenceToDB
		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSLICENCE, KernelAuditingAction.SSMSIMPORT,
				null,
				"Licence updated successfully.",
				KernelModuleControl.ID);
	}

	@Test
	@Ignore("There is a deadlock when using ITTestAuditing Logic. It uses injected em to implement writing audits with unmanaged EntityManager")
	public void isLicenceMatchingCustomer_successfull() throws IOException, CertificateException, PKCSException {

		KernelX509Certificate caCertEntity = null;
		try {
			byte[] licenceFileBytes = FileUtils.readBinaryFromFile(LICENCE_FILE_PATH);
			licenceManagementLogic.writeLicenceToDB(new String(licenceFileBytes));

			X509Certificate caCert = PKIUtils.loadX509CertificateFromFile(CA_CERT_PATH);

			FileInputStream p12InputStream = null;
			PKCS12 p12;
			try {
				p12InputStream = new FileInputStream(CA_P12_PATH);
				p12 = new PKCS12(p12InputStream);
				caCertEntity = createCaCertEntity(caCert, p12, CA_PWD);
			} finally {
				StreamUtils.close(p12InputStream);
			}
			caCertEntity.setKsTid(tenantCtx.getKsTenantId());
			storeCert(caCertEntity);

			FileInputStream licenceInputStream = null;
			try {
				licenceInputStream = new FileInputStream(LICENCE_FILE_PATH);
				assertTrue(licenceService.isLicenceMatchingCustomer(licenceInputStream));
			} finally {
				StreamUtils.close(licenceInputStream);
			}
		} finally {// Only one X509_CA certificate is allowed.
			removeCert(caCertEntity);
		}

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSLICENCE, KernelAuditingAction.SSMSIMPORT, null,
				"New licence file imported.", KernelModuleControl.ID);
	}

	private static KernelX509Certificate createCaCertEntity(final X509Certificate caCert, final PKCS12 caP12,
			final String caPwd) throws PKCSException, CertificateEncodingException {

		KernelX509Certificate caCertEntity = new KernelX509Certificate();
		caCertEntity.setId(new KernelX509CertificatePK(caCert.getIssuerX500Principal().getName(X500Principal.RFC2253),
				caCert.getSerialNumber().toString() ));
		caCertEntity.setSubjectDN(caCert.getSubjectX500Principal().getName(X500Principal.RFC2253));
		caCertEntity.setNotBefore(caCert.getNotBefore());
		caCertEntity.setNotAfter(caCert.getNotAfter());
		caCertEntity.setProfile(CertificateProfiles.X509_CA.name());
		caCertEntity.setState(CertificateStates.PRODUCED.name());
		caCertEntity.setCert(caCert.getEncoded());
		caCertEntity.setPrivateKey(DerCoder.encode(caP12.toASN1Object()));
		caCertEntity.setPrivateKeyType(KeystoreType.PKCS12.name());
		return caCertEntity;

	}

	private void storeCert(final KernelX509Certificate caCertEntity) {
		em.getTransaction().begin();
		em.persist(caCertEntity);
		em.getTransaction().commit();
	}

	private void removeCert(final KernelX509Certificate caCertEntity) {
		em.getTransaction().begin();
		em.remove(caCertEntity);
		em.getTransaction().commit();
	}

}
