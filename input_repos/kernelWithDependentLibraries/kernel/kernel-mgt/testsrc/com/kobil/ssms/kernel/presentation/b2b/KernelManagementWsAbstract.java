package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigInteger;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Permission;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.security.auth.x500.X500Principal;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.ws.Holder;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.reflect.FieldUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.codec.asn1.cv.CVKeyContainerTypes;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;
import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTextResource;
import com.kobil.ssms.kernel.entity.KernelUserBase_;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificateExtension;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.AdvancedSettingsWsProxy;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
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
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.internalpki.x509.KeyStoreCreator;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceManagementLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RoleAssignmentXml;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionAssignmentXml;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionsXml;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantTestHelper;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantRoleHelper;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.utils.FileUtils;
import com.kobil.utils.ReflectionUtils;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;

/**
 * @author Tarana Desai, Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelManagementWsAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingAssignment.class,
				KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
				LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class,
				PathProvider.class, LicenceService.class, ServerLogic.class, UpdateLoginDate.class,
				KernelAuditingLogic.class, KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class,
				KernelModuleControlMgt.class, SsmsSyncServiceBuffer.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class, AdvancedSettingsWsProxy.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, KernelCVCertificateLogic.class,
				LocaleBean.class, KernelCVCertificateLogic.class, LocaleBean.class, KernelTenantRoleHelper.class,
				KernelRoleLogic.class, JSFKernelBean.class, TenantContextMock.class, DefaultTenant.class,
				TenantManager.class, IamSettingsProducer.class, IamLogin.class, SsmsTasksManager.class,
				SsmsMonitorManager.class, KernelModuleMonitor.class, RequestsStatisticsManager.class,
				EventRequestLogic.class, EventRequestManager.class, LicenceManagementLogic.class,
				KernelAuditingBuffer.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	private static final String FAKE_MODULE = "FAKE MODULE";

	private static final String SETTING_ROWS_PER_PAGE = "Rows Per Page";
	private static final String SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE = "rows  PER_Page ";

	private static final String SETTING_CLUSTER_COMMUNICATION_PORT = "Cluster Communication Port";
	private static final String SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE = "clUster communication_PORT";

	private static final int DEFAULT_ROWS_PER_PAGE = 25;

	private static final int DEFAULT_CLUSTER_COMMUNICATION_PORT = 7600;

	@Inject
	private UserManager userManager;
	
	@Inject
	private EntityManager em;

	@Inject
	private UserSession userSession;

	@Inject
	private KernelGroupLogic kernelGroupLogic;

	@Inject
	private RenameUserLogic renameUserLogic;

	@Inject
	private KernelSettings kernelSettings;

	@Inject
	private MonitorLogic monitorLogic;

	@Inject
	private ModuleManager moduleManager;

	@Inject
	private DbTextResources dbTextResources;
	
	@Inject
	private LicenceService licenceService;
	
	@Inject
	private LicenceManagementLogic licenceManagementLogic;

	@Inject
	private KernelAuditingWSLogicWrapper kernelAuditingWSLogicWrapper;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private TenantManager tenantManager;
	
	@Inject
	private MasterTenant masterTenant;

	@Inject
	private AdvancedSettingsWsProxy advancedSettingsWsProxy;

	@Inject
	private KernelConfigLogic kernelConfigLogic;

	@Inject
	private KernelTenantRoleHelper kernelTenantRoleHelper;

	@Inject
	private KernelTenantLogic kernelTenantLogic;

	@Inject
	private KernelCommunicationInterface kernelCommunication;

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	@Named("iamSettings")
	private IamSettings iamSettings;

	@Inject
	private IamSettingsProducer iamSettingsProducer;

	@Inject
	private RolePermissionAssignment rolePermissionAssignment;

	@Inject
	private EventRequestLogic eventRequestLogic;

	@Inject
	private EventRequestManager requestManager;

	@Inject
	private RolePermissionLogic rolePermissionLogic;

	private KernelManagementWs kernelManagementWs;

	private static DatabaseTypes databaseType;

	private static final String CRLF = "\r\n";

	private static final int OPERATOR_ROLE_ID = 1;
	private static final String OPERATOR_NAME = AuditingTestUtils.operatorName;

	private static byte[] caPass = "123456".getBytes();

	private static byte[] testData1_DER;
	private static byte[] testData1_PEM;
	private static byte[] testData1_B64;
	private static byte[] iPv4_CN_DER;
	private static byte[] requestInvalidSignature_PEM;
	private static byte[] requestInvalidNoSubjectCN_DER;
	private static byte[] requestInvalidNoPKCS10;

	private final String iamUrl = "https://blah";
	private final String iamAuthorizationCodeEndpoint = "/endpoint";
	private final String iamTokenEndpoint = "/endpoint";
	private final String iamClientId = "clientId";
	private final String iamScope = "scope";
	private final String iamClientSecret = "secret";

	private static boolean firstRun = true;

	@Inject
	private X509CertificateLogic x509CertificateLogic;

	@Inject
	private RoleCertificateManager roleCertificateManager;

	private static KernelTenant subTenant;

	private static KernelX509Certificate superadmin_kernel;

	protected static void setupBeforeDatabaseInitialization(DatabaseTypes databaseType1) throws Exception {
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);

		testData1_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.der"));
		testData1_PEM = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.pem"));
		testData1_B64 = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.b64"));
		iPv4_CN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/iPv4_CN.der"));
		requestInvalidSignature_PEM = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/invalidSignature.pem"));
		requestInvalidNoSubjectCN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/noSubjectCN.der"));
		requestInvalidNoPKCS10 = "This is an invalid request".getBytes(StandardCharsets.UTF_8);

		databaseType = databaseType1;
		EntityManagerProducer emp = CDIUtils.getReference(EntityManagerProducer.class);
		emp.setDbtype(databaseType1);
	}
	
	@BeforeClass
	public static void setupClass() {
		firstRun = true;
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
					CertificateStates.PRODUCED);
			createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
					CertificateStates.PRODUCED);

			KernelCvcertificate cvCertificate = createCVCACertificate();
			KernelTenant subTenant = KernelTenantTestHelper.createSubTenant();
			em.getTransaction().begin();
			em.persist(cvCertificate);
			em.persist(subTenant);
			em.getTransaction().commit();

			KernelManagementWsAbstract.subTenant = subTenant;

			KernelX509Certificate x509CaCertificateSubtenantEntity = createKernelX509CertificateFromFile(
					"test-ssms-asmca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA, CertificateStates.PRODUCED);
			x509CaCertificateSubtenantEntity.setKsTid(subTenant.getId());
			x509CaCertificateSubtenantEntity.setName("subTenant");

			superadmin_kernel = KernelTestHelper.createFakeKernelX509Certificate(
					"CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE", "00000000000000000000000000012345",
					"SUBJECT_DN", "test1", "111111".getBytes(), "test1@kobil.com", CertificateProfiles.X509_SSL_CLIENT,
					CertificateStates.PRODUCED, em);
			userSession.setOperator(superadmin_kernel);

			em.getTransaction().begin();
			em.persist(x509CaCertificateSubtenantEntity);
			em.getTransaction().commit();
			
			byte[] licenceFileBytes = FileUtils.readBinaryFromFile(new File("testdata/licence/licence_294.xml"));
			licenceManagementLogic.writeLicenceToDB(new String(licenceFileBytes));
		}
		SettingsProducer.setMgtRunning(true);

		kernelManagementWs = setupKernelManagementWs();
		
		cleanupPortalServices();
	}

	private void cleanupPortalServices() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelConfig kc where kc.key=:key").setParameter("key", "KernelPortalServices").executeUpdate();
		transaction.commit();
	}

	@After
	public void tearDown() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelUser").executeUpdate();
		transaction.commit();

		EntityManagerHelper.close(em);
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addRole_newRoleNameIsNull() {
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, null);

		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Role name must not be null or empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addRole_newRoleNameIsEmpty() {
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, "");

		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Role name must not be null or empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addRole_RoleNameContainsInvalidChar() {
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, "role???123");

		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("Wrong message", "Role name contains invalid characters: role???123", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addRole_RoleNameIsTooShort() {
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, "Ee");

		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("Wrong message", "Role name is too short: Ee", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addRole_RoleNameIsTooLong() {
		int length = 129;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append('A');
        }
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, sb.toString());

		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("Wrong message", "Role name is too long: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", e.getMessage());
		}
	}

	@Test
	public void addRole_RoleAlreadyExists() {
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, KernelRoles.SUPER_ADMIN);

		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("Wrong message", "Role already exists: SUPER_ADMIN", e.getMessage());
		}
	}

	@Test
	public void addRole_templateRoleDoesNotHavePermissions() throws KernelManagementWSFault {
		String templateRoleName = "myTemplate";
		AddRoleParam templateKernelAddRole = createAddKernelRoleParam(null, templateRoleName);

		assertTrue("failed to add role", kernelManagementWs.addRole(templateKernelAddRole));
		rolePermissionAssignment.updateRolePermissionCache();
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD,
				templateRoleName, Pattern.compile("^role name: " + templateRoleName + ", access to all users:true, system role: false, active: true, tenantId:"),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		List<KernelRole> templateRoleFromDb = kernelRoleLogic.getKernelRolesByName(templateRoleName);
		verifyRole(templateRoleName, true, templateRoleFromDb);
		assertTrue("added role must not have any permissions",
				rolePermissionLogic.getAssignedPermissionsOfRole(templateRoleFromDb.get(0).getId()).isEmpty());

		String roleName = "addRole_templateRoleDoesNotHavePermissions";
		AddRoleParam kernelAddRole = createAddKernelRoleParam(templateRoleName, roleName);
		try {
			kernelManagementWs.addRole(kernelAddRole);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ADD_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Failed to copy permissions. The source role "
					+ templateRoleFromDb.get(0).getRole() + " has no permissions.", e.getMessage());
		}
		rolePermissionAssignment.updateRolePermissionCache();
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD,
				roleName, Pattern.compile("^role name: " + roleName + ", access to all users:true, system role: false, active: true, tenantId:"),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, true, roleFromDb);
		assertTrue("added role must not have any permissions",
				rolePermissionLogic.getAssignedPermissionsOfRole(roleFromDb.get(0).getId()).isEmpty());
	}

	@Test
	public void addRole_copyNoPermissions_success() throws KernelManagementWSFault {
		String roleName = "addRole_copyNoPermissions_success";
		AddRoleParam kernelAddRole = createAddKernelRoleParam(null, roleName);

		assertTrue("failed to add role", kernelManagementWs.addRole(kernelAddRole));
		rolePermissionAssignment.updateRolePermissionCache();

		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, true, roleFromDb);
		assertTrue("added role must not have any permissions",
				rolePermissionLogic.getAssignedPermissionsOfRole(roleFromDb.get(0).getId()).isEmpty());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD,
				roleName, Pattern.compile("^role name: " + roleName + ", access to all users:true, system role: false, active: true, tenantId:"),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void addRole_copyPermissions_success() throws Exception {
		rolePermissionAssignment.updateRolePermissionCache();

		String roleName = "addRole_copyPermissions_success";
		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, roleName);

		assertTrue("failed to add role", kernelManagementWs.addRole(kernelAddRole));

		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, true, roleFromDb);
		String expectedPermissions = verifyAndGetRolePermissions(roleFromDb.get(0).getId(),	kernelAddRole.getPermissionsOfRole());

		AuditingTestUtils.verifyLastButOneAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD,
				roleName, Pattern.compile("^role name: " + roleName + ", access to all users:true, system role: false, active: true, tenantId:"),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSADD,
				roleName, expectedPermissions, KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void modifyRole_success() throws RolePermissionLogicException, KernelManagementWSFault {
		String roleName = "modifyRole_success";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, false, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "modifyRole_success_new";
		boolean newAccessToAllUsers = false;
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName,
				newAccessToAllUsers);
		assertTrue("wrong result", kernelManagementWs.modifyRole(modifyRoleParam));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSMODIFY, roleName,
				"role: new=modifyRole_success_new, old=modifyRole_success;  accessToAllUsers: new=false, old=true;  ",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		roleFromDb = kernelRoleLogic.getKernelRolesByName(newRoleName);
		verifyRole(newRoleName, newAccessToAllUsers, roleFromDb);
	}

	@Test
	public void modifyRole_roleDoesNotExist() {
		String roleName = "modifyRole_roleDoesNotExist";
		String newRoleName = "modifyRole_roleDoesNotExist_new";
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ROLE_NAME_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "Role does not exist.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_notAllowedToChangeSystemRole() throws RolePermissionLogicException {
		String roleName = "modifyRole_notAllowedToChangeSystemRole";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, true, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "modifyRole_notAllowedToChangeSystemRole_new";
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.EDIT_ROLE_HAS_NOT_CHANGE_SYSTEM_ROLE, e.getErrorCode());
			assertEquals("wrong error message", "System roles must not be changed.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_newRoleNameAlreadyExist() throws RolePermissionLogicException {
		String roleName = "modifyRole_newRoleNameAlreadyExist";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, false, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "modifyRole_newRoleNameAlreadyExist_new";
		kernelRoleLogic.addRole(newRoleName, true, false, accessToAllUsers);
		roleFromDb = kernelRoleLogic.getKernelRolesByName(newRoleName);
		verifyRole(newRoleName, accessToAllUsers, roleFromDb);

		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.EDIT_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "A role with a name equal to new role name already exists.",
					e.getMessage());
		}
	}

	@Test
	public void modifyRole_newRoleNameWithInvalidCharacter() throws RolePermissionLogicException {
		String roleName = "modifyRole_newRoleNameWithInvalidCharacter";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, false, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "inv@lidRoleN@me";
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.EDIT_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Role name could not be specific character", e.getMessage());
		}
	}

	@Test
	public void modifyRole_newRoleNameTooShort() throws RolePermissionLogicException {
		String roleName = "modifyRole_newRoleNameTooShort";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, false, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "a";
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.EDIT_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Role name is too short", e.getMessage());
		}
	}

	@Test
	public void modifyRole_newRoleNameTooLong() throws RolePermissionLogicException {
		String roleName = "modifyRole_newRoleNameTooLong";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, false, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789";
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.EDIT_ROLE_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Role name is too long", e.getMessage());
		}
	}

	@Test
	public void modifyRole_runtimeException() throws RolePermissionLogicException {
		String roleName = "modifyRole_runtimeException";
		boolean accessToAllUsers = true;
		kernelRoleLogic.addRole(roleName, true, false, accessToAllUsers);
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		verifyRole(roleName, accessToAllUsers, roleFromDb);

		String newRoleName = "modifyRole_runtimeException_new";
		ModifyRoleParam modifyRoleParam = KernelManagementWsTest.createModifyRoleParam(roleName, newRoleName, true);
		kernelManagementWs.kernelRoleLogic = null; // this provokes a NullPointerException
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to modify role.", e.getMessage());
		}
	}

	@Test
	public void removeRole_success() throws  KernelManagementWSFault {

		AddRoleParam kernelAddRole = createAddKernelRoleParam(KernelRoles.SUPER_ADMIN, "removeRole_success");

		assertEquals(true, kernelManagementWs.addRole(kernelAddRole));

		try {
			assertEquals(true, kernelManagementWs.removeRole("removeRole_success"));
		} catch (KernelManagementWSFault e) {
			fail("Error, adding role failed.");
		}

	}

	@Test
	public void removeRole_error() {

		try {
			assertEquals(true, kernelManagementWs.removeRole(null));
			fail("Error, adding role failed.");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
		}
	}

	@Test
	public void addUser_NoPermission() throws Exception {
		String userLoginId = "addUser_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.addUser(null);
			fail("KernelManagementWSFault expected: permission denied");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void addUser_success() throws Exception {
		String userLoginId = "addUser_success";

		boolean added = kernelManagementWs.addUser(userLoginId);
		assertTrue("User must be added", added);
		assertNotNull("KernelUser must be created", userManager.getUserByLoginId(userLoginId));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD, userLoginId,
				userLoginId, KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// no report is written
	}

	@Test
	public void addUser_userLoginIdWithUnicodeCharacters_success() throws Exception {
		String userLoginId = "addUser_ÄÇßàáâäçèéêëôû_success";

		boolean added = kernelManagementWs.addUser(userLoginId);
		assertTrue("User must be added", added);
		assertNotNull("KernelUser must be created", userManager.getUserByLoginId(userLoginId));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD, userLoginId,
				userLoginId, KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// no report is written
	}

	/**see https://documentation.kobil.com/jira/browse/SSMSMAINT-1198
	 * @throws Exception
	 */
	@Test
	public void addUser_SSMSMAINT_1198() throws Exception {
		String userLoginId = "addUser_Test0§1";

		boolean added = kernelManagementWs.addUser(userLoginId);
		assertTrue("User must be added", added);
		assertNotNull("KernelUser must be created", userManager.getUserByLoginId(userLoginId));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD, userLoginId,
				userLoginId, KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// no report is written
	}

	@Test
	public void addUser_UserLoginIdTooLong() throws Exception {
		String userLoginId = "12345678901234567890123456789012345678901234567890123456789012345"; // 64 chars are allowed in database

		try {
			kernelManagementWs.addUser(userLoginId);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot add user [userId: 12345678901234567890123456789012345678901234567890123456789012345].", e.getMessage());
		}

		assertNull("KernelUser must not be created", userManager.getUserByLoginId(userLoginId));

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void addUser_UserLoginIdWithIsoControlCharacter() throws Exception {
		String userLoginId = "addUser_UserLoginIdWithIsoControlCharacter" + "\t" + "abc";

		try {
			kernelManagementWs.addUser(userLoginId);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot add user [userId: addUser_UserLoginIdWithIsoControlCharacter	abc].", e.getMessage());
		}

		assertNull("KernelUser must not be created", userManager.getUserByLoginId(userLoginId));

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void addUser_KernelUserExists() throws Exception {
		String userLoginId = "addUser_KernelUserExists";

		String uid = userManager.addUser(userLoginId);
		assertNotNull("KernelUser was not created" , uid);

		boolean added = kernelManagementWs.addUser(userLoginId);
		assertFalse("User must not be added, because he already existed.", added);

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void renameUser_NoPermission() throws Exception {
		String userLoginId = "renameUser_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.renameUser(userLoginId, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void renameUser_UserDoesNotExist() throws Exception {
		String userLoginId = "renameUser_UserDoesNotExist";

		try {
			kernelManagementWs.renameUser(userLoginId, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot modify user renameUser_UserDoesNotExist. ", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void renameUser_NewUserNameAlreadyExists() throws Exception {
		String userLoginId = "renameUser_NewUserNameAlreadyExists";
		String uid = userManager.addUser(userLoginId);
		assertNotNull("KernelUser was not created" , uid);

		String newUserName = "newUserName1";
		String uidNew = userManager.addUser(newUserName);
		assertNotNull("KernelUser was not created" , uidNew);

		kernelSettings.setAllowToChangeUserID(true);

		try {
			kernelManagementWs.renameUser(userLoginId, newUserName);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.USER_ALREADY_EXISTS, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot modify user renameUser_NewUserNameAlreadyExists. ", e.getMessage());
		} finally {
			kernelSettings.setAllowToChangeUserID(false);
		}
		// Validation of audit data not needed here
	}

	@Test
	public void renameUser_NotAllowed() throws Exception {
		String userLoginId = "renameUser_NotAllowed";
		String newUserName = "newUser_NotAllowed";

		String uid = userManager.addUser(userLoginId);
		assertNotNull("KernelUser was not created" , uid);

		try {
			kernelManagementWs.renameUser(userLoginId, newUserName);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.USERID_CHANGE_NOT_ALLOWED, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot modify user renameUser_NotAllowed. ", e.getMessage());
		}

		// no report is written, if there is no DeletionVeto !
		// Validation of audit data not needed here
	}

	@Test
	public void renameUser_success() throws Exception {
		String userLoginId = "renameUser_succes";
		String newUserName = "newUserName_succes";

		String uid = userManager.addUser(userLoginId);
		assertNotNull("KernelUser was not created" , uid);

		kernelSettings.setAllowToChangeUserID(true);

		try {
			kernelManagementWs.renameUser(userLoginId, newUserName);
			assertNotNull(userManager.getUser(uid));
			assertNull(userManager.getUserByLoginId(userLoginId));
			assertNotNull(userManager.getUserByLoginId(newUserName));
		} finally {
			kernelSettings.setAllowToChangeUserID(false);
		}

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSMODIFY, newUserName,
				"userLoginId: new=newUserName_succes, old=renameUser_succes;  ", KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// no report is written, if there is no DeletionVeto !
	}

	@Test
	public void removeUser_NoPermission() throws Exception {
		String userLoginId = "removeUser_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.removeUser(userLoginId);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void removeUser_UserDoesNotExist() throws Exception {
		String userLoginId = "removeUser_UserDoesNotExist";

		boolean userGotRemoved = kernelManagementWs.removeUser(userLoginId);
		assertFalse("returned value must be false, because user did not exist", userGotRemoved);

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void removeUser_succes() throws Exception {
		String userLoginId = "removeUser_succes";

		String uid = userManager.addUser(userLoginId);
		assertNotNull("KernelUser was not created" , uid);

		boolean userWasRemoved = kernelManagementWs.removeUser(userLoginId);
		assertTrue("User must be removed", userWasRemoved);

		assertNull(userManager.getUser(uid));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE, userLoginId,
				userLoginId, KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// no report is written, if there is no DeletionVeto !
	}

	@Test
	public void getUsersPageable_FilterIsNotAllowed() {
		String filter = "(userIDWrong=getUsersPageable_FilterIsNotAllowed)";

		try {
			kernelManagementWs.getUsersPageable(filter, 5, 100);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot get users for filter (userIDWrong=getUsersPageable_FilterIsNotAllowed). ", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getUsersPageable_FilterNullOrEmpty() {

		String filter = "";

		try {
			kernelManagementWs.getUsersPageable(filter, 5, 100);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "getUsersPageable: Error, the filter is null or empty.", e.getMessage());
		}

		try {
			kernelManagementWs.getUsersPageable(null, 5, 100);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "getUsersPageable: Error, the filter is null or empty.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getUsersPageable_InvalidPaginationParams() {
		String filter = "(userID=getUsersPageable_InvalidPaginationParams)";

		try {
			kernelManagementWs.getUsersPageable(filter, null, 100);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Invalid pagination parameters: No currentPage is given or currentPageNo is 0 or negative number.", e.getMessage());
		}

		try {
			kernelManagementWs.getUsersPageable(filter, -1, 100);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Invalid pagination parameters: No currentPage is given or currentPageNo is 0 or negative number.", e.getMessage());
		}

		try {
			kernelManagementWs.getUsersPageable(filter, 2, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Invalid pagination parameters: No elementsPerPage is given or elementsPerPage is 0 or negative number.", e.getMessage());
		}

		try {
			kernelManagementWs.getUsersPageable(filter, 2, 0);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Invalid pagination parameters: No elementsPerPage is given or elementsPerPage is 0 or negative number.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getUsers() throws Exception {
		String userLoginId1 = "userLoginId1";
		String userLoginId2 = "userLoginId2";
		String userLoginId3 = "userLoginId3";

		String filter = "(userID=userLoginId2)";

		// empty list
		List<String> list = kernelManagementWs.getUsers(filter, null, null, null);
		assertEquals("List must be empty, because user does not exist.", 0, list.size());

		// filled list
		userManager.addUser(userLoginId1);
		userManager.addUser(userLoginId2);
		userManager.addUser(userLoginId3);
		list = kernelManagementWs.getUsers(filter, null, null, null);
		assertEquals("List must not be empty, because user exists.", 1, list.size());
		assertEquals("Wrong userLoginId", userLoginId2, list.get(0));

		filter = "(userID=*)";
		list = kernelManagementWs.getUsers(filter, null, null, null);
		assertTrue("Wrong list size", 3 <= list.size()); // >=3, because users of other tests may exist, too
		assertTrue("Wrong userLoginId in List", list.contains(userLoginId1));
		assertTrue("Wrong userLoginId in List", list.contains(userLoginId2));
		assertTrue("Wrong userLoginId in List", list.contains(userLoginId3));

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getUsers_wrongRange() throws Exception {
		String userLoginId0 = "wrongRange0";
		String userLoginId1 = "wrongRange1";
		String userLoginId2 = "wrongRange2";
		userManager.addUser(userLoginId0);
		userManager.addUser(userLoginId1);
		userManager.addUser(userLoginId2);

		String filter = "(userID=wrongRange*)";

		int wrongFrom = 4; // no users exist for this starting point
		RangeInput rangeInput = new RangeInput(wrongFrom, 2);
		OrderInput orderInput = new OrderInput("userID", true);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		List<String> list = kernelManagementWs.getUsers(filter, rangeInput, orderInput, paginationHolder);

		assertEquals("Wrong list size", 0, list.size());
		assertNotNull("paginationHolder.value must not be null", paginationHolder.value);
		RangeResult returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null", returnedRange);
		assertFalse("returned isMoreExist is wrong", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong", rangeInput.getLimit(), returnedRange.getLimit());
		assertEquals("returned from is wrong", rangeInput.getFrom(), returnedRange.getFrom());
	}

	@Test
	public void getUsers_Range_all() throws Exception {
		String userLoginId0 = "userRange0";
		String userLoginId1 = "userRange1";
		String userLoginId2 = "userRange2";

		String filter = "(userID=userRange*)";

		// empty list
		List<String> list = kernelManagementWs.getUsers(filter, null, null, null);
		assertEquals("List must be empty", 0, list.size());

		// filled list
		userManager.addUser(userLoginId0);
		userManager.addUser(userLoginId1);
		userManager.addUser(userLoginId2);
		RangeInput rangeInput = new RangeInput(0, 3);
		OrderInput orderInput = new OrderInput("userID", true);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		list = kernelManagementWs.getUsers(filter, rangeInput, orderInput, paginationHolder);

		assertEquals("Wrong list size", rangeInput.getLimit().intValue(), list.size());
		assertEquals("Wrong first userLoginId", userLoginId0, list.get(0));
		assertEquals("Wrong second userLoginId", userLoginId1, list.get(1));
		assertEquals("Wrong third userLoginId", userLoginId2, list.get(2));
		assertNotNull("paginationHolder.value must not be null", paginationHolder.value);
		RangeResult returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null", returnedRange);
		assertFalse("returned isMoreExist is wrong", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong", rangeInput.getLimit(), returnedRange.getLimit());
		assertEquals("returned from is wrong", rangeInput.getFrom(), returnedRange.getFrom());
		
		orderInput = new OrderInput("userID", false);
		list = kernelManagementWs.getUsers(filter, rangeInput, orderInput, paginationHolder);

		assertEquals("List must not be empty, because user exists.", rangeInput.getLimit().intValue(), list.size());
		assertEquals("Wrong first userLoginId", userLoginId2, list.get(0));
		assertEquals("Wrong second userLoginId", userLoginId1, list.get(1));
		assertEquals("Wrong third userLoginId", userLoginId0, list.get(2));
		assertNotNull("paginationHolder.value must not be null", paginationHolder.value);

		returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null", returnedRange);
		assertFalse("returned isMoreExist is wrong", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong", rangeInput.getLimit(), returnedRange.getLimit());
		assertEquals("returned from is wrong", rangeInput.getFrom(), returnedRange.getFrom());

		assertNotNull(paginationHolder.value.getOrder());
		assertTrue(paginationHolder.value.getOrder().getField() == orderInput.getField());
		assertTrue(paginationHolder.value.getOrder().isAscending() == orderInput.isAscending());
	}

	@Test
	public void getUsers_Range_pagination() throws Exception {
		String userLoginId0 = "pagination0";
		String userLoginId1 = "pagination1";
		String userLoginId2 = "pagination2";
		String userLoginId3 = "pagination3";
		String userLoginId4 = "pagination4";
		userManager.addUser(userLoginId0);
		userManager.addUser(userLoginId1);
		userManager.addUser(userLoginId2);
		userManager.addUser(userLoginId3);
		userManager.addUser(userLoginId4);

		String filter = "(userID=pagination*)";

		// fetch first page (contains 2 items)
		RangeInput rangeInput = new RangeInput(0, 2);
		OrderInput orderInput = new OrderInput("userID", true);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		List<String> list = kernelManagementWs.getUsers(filter, rangeInput, orderInput, paginationHolder);
		assertEquals("Wrong list size on page1", 2, list.size());
		assertEquals("Wrong first userLoginId on page1", userLoginId0, list.get(0));
		assertEquals("Wrong second userLoginId on page1", userLoginId1, list.get(1));
		assertNotNull("paginationHolder.value must not be null on page1", paginationHolder.value);
		RangeResult returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null on page1", returnedRange);
		assertTrue("returned isMoreExist is wrong on page1", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong on page1", rangeInput.getLimit(), returnedRange.getLimit());
		assertEquals("returned from is wrong on page1", rangeInput.getFrom(), returnedRange.getFrom());

		// fetch second page (contains 2 items)
		rangeInput = new RangeInput(2, 2);
		list = kernelManagementWs.getUsers(filter, rangeInput, orderInput, paginationHolder);
		assertEquals("Wrong list size on page2", 2, list.size());
		assertEquals("Wrong first userLoginId on page2", userLoginId2, list.get(0));
		assertEquals("Wrong second userLoginId on page2", userLoginId3, list.get(1));
		assertNotNull("paginationHolder.value must not be null on page2", paginationHolder.value);
		returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null on page2", returnedRange);
		assertTrue("returned isMoreExist is wrong on page2", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong on page2", rangeInput.getLimit(), returnedRange.getLimit());
		assertEquals("returned from is wrong on page2", rangeInput.getFrom(), returnedRange.getFrom());

		// fetch third page (contains 1 item)
		rangeInput = new RangeInput(4, 2);
		list = kernelManagementWs.getUsers(filter, rangeInput, orderInput, paginationHolder);
		assertEquals("Wrong list size on page3", 1, list.size());
		assertEquals("Wrong first userLoginId on page3", userLoginId4, list.get(0));
		assertNotNull("paginationHolder.value must not be null on page3", paginationHolder.value);
		returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null on page3", returnedRange);
		assertFalse("returned isMoreExist is wrong on page3", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong on page3", rangeInput.getLimit(), returnedRange.getLimit());
		assertEquals("returned from is wrong on page3", rangeInput.getFrom(), returnedRange.getFrom());
	}

	@Test
	public void getUsersPageable() throws Exception {
		List<String> list;

		// empty list
		String filter = "(userID=getUsersPageable*)";
		RangeResponse<String> usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 0, 10);
		assertEquals("List must be empty, because user does not exist.", 0, usersPageableResponse.getValues().size());


		for (int i = 0; i<100; i++) {
			userManager.addUser("getUsersPageable" + i);
		}

		filter = "(userID=getUsersPageable0)";
		usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 0, 10);
		assertEquals("List must not be empty, because user exists.", 1, usersPageableResponse.getValues().size());
		assertEquals("Wrong userLoginId", "getUsersPageable0", usersPageableResponse.getValues().get(0));

		filter = "(userID=getUsersPageable*)";
		usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 0, 10);
		list = usersPageableResponse.getValues();
		assertEquals("Wrong list size", 10, list.size());

		filter = "(userID=getUsersPageable*)";
		usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 10, 10);
		list = usersPageableResponse.getValues();
		assertEquals("Wrong list size", 10, list.size());

		filter = "(userID=getUsersPageable*)";
		usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 0, 50);
		list = usersPageableResponse.getValues();
		assertEquals("Wrong list size", 50, list.size());

		filter = "(userID=getUsersPageable*)";
		usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 60, 60);
		list = usersPageableResponse.getValues();
		assertEquals("Wrong list size", 40, list.size());

		filter = "(userID=getUsersPageable*)";
		usersPageableResponse = kernelManagementWs.getUsersPageable(filter, 100, 50);
		list = usersPageableResponse.getValues();
		assertEquals("Wrong list size", 0, list.size());

		// no report is written
		// Validation of audit data not needed here
	}

  	@Test
  	public void activateRole_NoPermission() throws Exception {
		String userLoginId = "activateRole_NoPermission";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);
  		
		try {
			kernelManagementWs_WithoutPermission.activateRole("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
  	}

	@Test
	public void activateRole_RoleNameNotFound() {
		try {
			kernelManagementWs.activateRole("UnknownRoleName");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ROLE_NAME_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message", "Specified role does not exist.", e.getMessage());
		}
	}

	@Test
	public void activateRole_RoleIsAlreadyActive() throws Exception {
		String roleName = "myRoleIsActive";
		addRoleToDb(roleName, true);

		try {
			kernelManagementWs.activateRole(roleName);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ROLE_ACTIVATE_FAILED, e.getErrorCode());
			assertEquals("Wrong error message", "Role is already active: myRoleIsActive", e.getMessage());
		}

		// Role in database must not be changed.
		verifyRoleEx(kernelRoleLogic, roleName, true, true);
	}

	@Test
	public void activateRole_success() throws Exception {
		String roleName = "activateRole_success";
		addRoleToDb(roleName, false);

		assertTrue("activateRole must return true", kernelManagementWs.activateRole(roleName));
		verifyRoleEx(kernelRoleLogic, roleName, true, true);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSACTIVATE,
				roleName, "Role activated", KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

  	@Test
  	public void deactivateRole_NoPermission() throws Exception {
		String userLoginId = "deactivateRole_NoPermission";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.deactivateRole("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
  	}

	@Test
	public void deactivateRole_RoleNameNotFound() {
		try {
			kernelManagementWs.deactivateRole("UnknownRoleName");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ROLE_NAME_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message", "Specified role does not exist.", e.getMessage());
		}
	}

	@Test
	public void deactivateRole_RoleIsAlreadyInactive() throws Exception {
		String roleName = "myRoleIsInactive";
		addRoleToDb(roleName, false);

		try {
			kernelManagementWs.deactivateRole(roleName);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ROLE_DEACTIVATE_FAILED, e.getErrorCode());
			assertEquals("Wrong error message", "Role is already deactivated: myRoleIsInactive", e.getMessage());
		}

		// Role in database must not be changed.
		verifyRoleEx(kernelRoleLogic, roleName, true, false);
	}

	/** Roles, which are assigned to a certificate, must not be deactivated.
	 * @throws Exception
	 */
	@Test
	public void deactivateRole_RoleIsAssigned() throws Exception {
		String roleName = KernelRoles.SUPER_ADMIN; // This role exists and is assigned to an operator certificate
		verifyRoleEx(kernelRoleLogic, roleName, true, true);

		try {
			kernelManagementWs.deactivateRole(roleName);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.ROLE_DEACTIVATE_FAILED, e.getErrorCode());
			assertEquals("Wrong error message", "Role is assigned to certificate(s): SUPER_ADMIN", e.getMessage());
		}

		// Role in database must not be changed.
		verifyRoleEx(kernelRoleLogic, roleName, true, true);
	}

	@Test
	public void deactivateRole_success() throws Exception {
		String roleName = "deactivateRole_success";
		addRoleToDb(roleName, true);

		assertTrue("deactivateRole must return true", kernelManagementWs.deactivateRole(roleName));
		verifyRoleEx(kernelRoleLogic, roleName, true, false);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSDEACTIVATE,
				roleName, "Role deactivated", KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void addGroup_NoPermission() throws Exception {
		String userLoginId = "addGroup_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		String groupName = "groupName";
		try {
			kernelManagementWs_WithoutPermission.addGroup(groupName);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void addGroup_success() throws Exception {
		String groupName = "addGroup_success";
		kernelManagementWs.addGroup(groupName);

		KernelGroup kernelGroup = kernelGroupLogic.getGroup(groupName);
		assertNotNull("kernelGroup must not be null", kernelGroup);
		assertEquals("Wrong groupName", groupName, kernelGroup.getGroupName());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD,
				groupName,
				String.format("Group id: %d, Group name: %s, Auto grouping: false, tenantId: %s", kernelGroup.getGroupId(), groupName, tenantCtx.getKsTenantId()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void getNodes_NoPermission() throws Exception {
		String userLoginId = "getNodes_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getNodes();
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getNodes_success() throws Exception {
		KernelManagementWs kernelManagementWs1 = setupKernelManagementWs();

		String nodeId1 = "nodeId1";
		SsmsNodeType ssmsNodeType1 = SsmsNodeType.SVC;
		SsmsNodeState ssmsNodeState1 = SsmsNodeState.ENABLED;
		boolean online1 = true;
		URL internalUrl1 = new URL("http://internalUrl1");
		URL externalUrl1 = new URL("http://externalUrl1");
		SsmsNode ssmsNode1 = createSsmsNode(nodeId1, ssmsNodeType1, ssmsNodeState1, online1, internalUrl1, externalUrl1);

		String nodeId2 = "nodeId2";
		SsmsNodeType ssmsNodeType2 = SsmsNodeType.MGT;
		SsmsNodeState ssmsNodeState2 = SsmsNodeState.DISABLED;
		boolean online2 = false;
		URL internalUrl2 = new URL("http://internalUrl2");
		URL externalUrl2 = new URL("http://externalUrl2");
		SsmsNode ssmsNode2 = createSsmsNode(nodeId2, ssmsNodeType2, ssmsNodeState2, online2, internalUrl2, externalUrl2);

		kernelManagementWs1 = mock_getNodes(kernelManagementWs1, ssmsNode1, ssmsNode2);

		List<SsmsNode> ssmsNodes = kernelManagementWs1.getNodes();
		assertEquals("Wrong size", 2, ssmsNodes.size());

		SsmsNode returned0 = ssmsNodes.get(0);
		SsmsNode returned1 = ssmsNodes.get(1);
		if (returned0.getNodeID().equals(nodeId1) && returned1.getNodeID().equals(nodeId2)) {
			validateSsmsNode(returned0, ssmsNode1, "/soap/svc/kernel/KernelServicesWs?wsdl");
			validateSsmsNode(returned1, ssmsNode2, "/soap/mgt/kernel/KernelManagementWs?wsdl");
		} else if (returned0.getNodeID().equals(nodeId2) && returned1.getNodeID().equals(nodeId1)) {
			validateSsmsNode(returned0, ssmsNode2, "/soap/mgt/kernel/KernelManagementWs?wsdl");
			validateSsmsNode(returned1, ssmsNode1, "/soap/svc/kernel/KernelServicesWs?wsdl");
		} else {
			fail("invalid response");
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getDiagnostic_LogicLayerException() throws Exception {
		KernelManagementWs kernelManagementWs1 = setupKernelManagementWs();

		// com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager.retrieveCommunicator()
		// throws LogicLayerException because communicator is null.

		try {
			kernelManagementWs1.getDiagnostic();
			fail("KernelManagementWSFault expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong message", "Failed to create diagnostic data.", e.getMessage());
		}

		// no report or audit is written
	}

	@Test
	public void getDiagnostic_RuntimeException() throws Exception {
		KernelManagementWs kernelManagementWs1 = setupKernelManagementWs();

		kernelManagementWs1.kernelCommunicationInterface = mock(KernelCommunicationInterface.class);
		doThrow(new RuntimeException("Test")).when(kernelManagementWs1.kernelCommunicationInterface).getDiagnostics(any(), any());

		try {
			kernelManagementWs1.getDiagnostic();
			fail("KernelManagementWSFault expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong message", "Failed to create diagnostic data.", e.getMessage());
		}

		// no report or audit is written
	}

	/**Note: This test does not collect data form several nodes and then create diagnostics file, but only delivers the content 
	 * of the file /ssms/testdata/config/diagnostics/diagnostics_test.zip
	 * @throws Exception
	 */
	@Test
	public void getDiagnostic_success() throws Exception {
		KernelManagementWs kernelManagementWs1 = setupKernelManagementWs();

		// This will skip the call to kernelCommunicationInterface.getDiagnostics in KernelManagementWs1.getDiagnostic()
		kernelManagementWs1.kernelCommunicationInterface = mock(KernelCommunicationInterface.class);
		doNothing().when(kernelManagementWs1.kernelCommunicationInterface).getDiagnostics(any(), any());

		byte[] zipFileBytes = kernelManagementWs1.getDiagnostic();
		List<ZipEntry> zipEntries = KernelTestHelper.extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", 4, zipEntries.size());
		assertEquals("wrong name of zipEntry0", "MGT_NodeMT.zip", zipEntries.get(0).getName());
		assertEquals("wrong name of zipEntry1", "MGT_NodeMT2.zip", zipEntries.get(1).getName());
		assertEquals("wrong name of zipEntry2", "SVC_NodeMT.zip", zipEntries.get(2).getName());
		assertEquals("wrong name of zipEntry3", "SVC_NodeMT2.zip", zipEntries.get(3).getName());

		// no report or audit is written
	}

	@Test
	public void getMonitoring_NoPermission() throws Exception {
		String userLoginId = "getMonitoring_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getMonitoring(null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getMonitoring_NoEntriesExist() throws Exception {
		MonitoringParam monitoringParam = new MonitoringParam();
		MonitoringResult monitoringResult = kernelManagementWs.getMonitoring(monitoringParam);
		assertEquals("Wrong size", 0, monitoringResult.getMotoringDTOs().size());
		assertFalse("Wrong MoreDateAvailable", monitoringResult.isMoreDateAvailable());

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getAuditingItems_NoPermission() throws Exception {
		String userLoginId = "getAuditingItems_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getAuditingItems(null, null, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getAuditingItems_NoEntriesExist() throws Exception {
		KernelAuditingFilter kernelAuditingFilter = new KernelAuditingFilter();
		Date tomorrow = new Date(System.currentTimeMillis() + 86400000);
		kernelAuditingFilter.setFrom(tomorrow); // Note: Accuracy of this date is days.
		KernelAuditingInfo kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter, null, null);
		assertEquals("Wrong size", 0, kernelAuditingInfo.getAuditingInfoItems().size());
		assertFalse("Wrong MoreResultsAvailable", kernelAuditingInfo.isMoreResultsAvailable());

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getAuditingItems_EntriesMatch() throws Exception {
		String userLoginId1 = "getsAuditingItems_EntriesMatch_1";
		String userLoginId2 = "getsAuditingItems_EntriesMatch_2";
		kernelManagementWs.addUser(userLoginId1);
		kernelManagementWs.addUser(userLoginId2);

		// 1 matching entry
		KernelAuditingFilter kernelAuditingFilter = new KernelAuditingFilter();
		kernelAuditingFilter.setSubjectId(userLoginId1);
		kernelAuditingFilter.setFrom(new Date()); // Note: Accuracy of this date is days.
		Holder<Pagination> pagination = new Holder<>();
		String orderFieldName = "auditDetails";
		OrderInput orderInput = new OrderInput(orderFieldName, true);
		KernelAuditingInfo kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter, orderInput, pagination);

		assertEquals("Wrong size", 1, kernelAuditingInfo.getAuditingInfoItems().size());
		assertFalse("Wrong MoreResultsAvailable", kernelAuditingInfo.isMoreResultsAvailable());
		assertNotNull("Pagination value is null", pagination.value);
		assertNotNull("Pagination order is null", pagination.value.getOrder());
		assertEquals("Field of order is invalid", orderFieldName, pagination.value.getOrder().getField());
		assertTrue("Direction of order is wrong", pagination.value.getOrder().isAscending());
		assertNotNull("Pagination range is null", pagination.value.getRange());
		assertEquals("From of range is wrong", new Integer(0), pagination.value.getRange().getFrom());
		assertNull("Limit of range is not null", pagination.value.getRange().getLimit());
		assertFalse("Wrong MoreExist", pagination.value.getRange().isMoreExist());

		validateKernelAuditingInfo(kernelAuditingInfo.getAuditingInfoItems().get(0), KernelModuleControl.ID,
				KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId1,
				userLoginId1, OPERATOR_NAME);

		// 2 matching entries
		kernelAuditingFilter = new KernelAuditingFilter();
		kernelAuditingFilter.setSubjectId("getsAuditingItems_EntriesMatch_" + "*"); // note the wildcard !
		kernelAuditingFilter.setAuditAction(KernelAuditingAction.SSMSADD.getKey());
		kernelAuditingFilter.setFrom(new Date()); // Note: Accuracy of this date is days.
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter, null, null);
		assertEquals("Wrong size", 2, kernelAuditingInfo.getAuditingInfoItems().size());
		assertFalse("Wrong MoreResultsAvailable", kernelAuditingInfo.isMoreResultsAvailable());

		KernelAuditingInfoItem item0 = kernelAuditingInfo.getAuditingInfoItems().get(0);
		KernelAuditingInfoItem item1 = kernelAuditingInfo.getAuditingInfoItems().get(1);
		if (userLoginId1.equals(item0.getAuditSubjectId())) {
			validateKernelAuditingInfo(item0, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId1,
					userLoginId1, OPERATOR_NAME);
			validateKernelAuditingInfo(item1, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId2,
					userLoginId2, OPERATOR_NAME);
		} else if (userLoginId1.equals(item1.getAuditSubjectId())) {
			validateKernelAuditingInfo(item0, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId2,
					userLoginId2, OPERATOR_NAME);
			validateKernelAuditingInfo(item1, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId1,
					userLoginId1, OPERATOR_NAME);
		} else {
			fail("returned items are wrong: " + item0.getAuditSubjectId() + "||" + item1.getAuditSubjectId());
		}

		//Validate all allowed sorting fields
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter,  new OrderInput("auditAction", true), pagination);
		assertEquals("Field of order is invalid", "auditAction", pagination.value.getOrder().getField());
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter,  new OrderInput("auditOperatorRoleId", true), pagination);
		assertEquals("Field of order is invalid", "auditOperatorRoleId", pagination.value.getOrder().getField());
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter,  new OrderInput("auditOperatorName", true), pagination);
		assertEquals("Field of order is invalid", "auditOperatorName", pagination.value.getOrder().getField());
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter,  new OrderInput("auditSubject", true), pagination);
		assertEquals("Field of order is invalid", "auditSubject", pagination.value.getOrder().getField());
		
		// no report is written
		// Validation of audit data not needed here
	}

	/**This test searches using the column 'details'.
	 * <br>This leads to an exception in Oracle, because in Oracle you cannot search with a CLOB-column.
	 * @throws Exception
	 */
	@Test
	public void getAuditingItems_EntriesMatch_SearchWithColumnDetails() throws Exception {
		String userLoginId1 = "getAuditingItems_EntriesMatch_1";
		String userLoginId2 = "getAuditingItems_EntriesMatch_2";
		kernelManagementWs.addUser(userLoginId1);
		kernelManagementWs.addUser(userLoginId2);

		KernelAuditingFilter kernelAuditingFilter = new KernelAuditingFilter();
		kernelAuditingFilter.setDetails(userLoginId1);
		kernelAuditingFilter.setFrom(new Date()); // Note: Accuracy of this date is days.

		if (DatabaseTypes.ORACLE.equals(databaseType)) {
			// Oracle will give an exception, when we search with filter 'details'.
			try {
				kernelManagementWs.getAuditingItems(kernelAuditingFilter, null, null);
				fail("Exception expected");
			} catch (KernelManagementWSFault e) {
				assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
				assertEquals("wrong message", "An error occurred, while getting the auditing entries. Detail: Failed to select auditing entries from database.", e.getMessage());
			}
			return;
		}

		// 1 matching entry
		KernelAuditingInfo kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter, null, null);
		assertEquals("Wrong size", 1, kernelAuditingInfo.getAuditingInfoItems().size());
		assertFalse("Wrong MoreResultsAvailable", kernelAuditingInfo.isMoreResultsAvailable());
		validateKernelAuditingInfo(kernelAuditingInfo.getAuditingInfoItems().get(0), KernelModuleControl.ID,
				KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId1,
				userLoginId1, OPERATOR_NAME);

		// 2 matching entries
		kernelAuditingFilter = new KernelAuditingFilter();
		kernelAuditingFilter.setDetails("getAuditingItems_EntriesMatch_" + "*"); // note the wildcard !
		kernelAuditingFilter.setAuditAction(KernelAuditingAction.SSMSADD.getKey());
		kernelAuditingFilter.setFrom(new Date()); // Note: Accuracy of this date is days.
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter, null, null);
		assertEquals("Wrong size", 2, kernelAuditingInfo.getAuditingInfoItems().size());
		assertFalse("Wrong MoreResultsAvailable", kernelAuditingInfo.isMoreResultsAvailable());

		KernelAuditingInfoItem item0 = kernelAuditingInfo.getAuditingInfoItems().get(0);
		KernelAuditingInfoItem item1 = kernelAuditingInfo.getAuditingInfoItems().get(1);
		if (userLoginId1.equals(item0.getAuditDetails())) {
			validateKernelAuditingInfo(item0, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId1,
					userLoginId1, OPERATOR_NAME);
			validateKernelAuditingInfo(item1, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId2,
					userLoginId2, OPERATOR_NAME);
		} else if (userLoginId1.equals(item1.getAuditDetails())) {
			validateKernelAuditingInfo(item0, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId2,
					userLoginId2, OPERATOR_NAME);
			validateKernelAuditingInfo(item1, KernelModuleControl.ID,
					KernelAuditingAction.SSMSADD.getKey(), KernelAuditingSubject.SSMSUSER.getKey(), userLoginId1,
					userLoginId1, OPERATOR_NAME);
		} else {
			fail("returned items are wrong: " + item0.getAuditDetails() + "||" + item1.getAuditDetails());
		}

		// no report is written
		// Validation of audit data not needed here
		//test orderInput
		OrderInput orderInput = new OrderInput("auditDetails", false);
		Holder<Pagination> paginationHolder = new Holder<>();
		kernelAuditingInfo = kernelManagementWs.getAuditingItems(kernelAuditingFilter, orderInput, paginationHolder);
		assertEquals("Wrong size", 2, kernelAuditingInfo.getAuditingInfoItems().size());
		assertEquals(userLoginId2, kernelAuditingInfo.getAuditingInfoItems().get(0).getAuditDetails() );
	}

	@Test

	public void setAdvancedSetting_invalid_format() throws Exception {

//		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("XYZ");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Error, wrong parameter value for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSetting_invalid_module_id() throws Exception {
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSetting_setting_does_not_exists() throws Exception {
		String notExistingVariableName = "Not Exisiting Adv Setting";
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, notExistingVariableName));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSetting_success() throws Exception {

		try {
			assertEquals("Incorrect Advanced setting's default value", DEFAULT_ROWS_PER_PAGE,
					kernelSettings.getRowsPerPage());

			String newRowsPerPage = "999";

			SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
			setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam.setValue(newRowsPerPage);

			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);

			assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newRowsPerPage),
					kernelSettings.getRowsPerPage());

			String newRowsPerPageFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
			assertEquals("Incorrect Advanced setting's value at database", newRowsPerPage, newRowsPerPageFromDatabase);

			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSADVANCEDSETTINGS, KernelAuditingAction.SSMSMODIFY,
					null, "rowsPerPage: new=999, old=25;  ", KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
		} finally {
			// Restore default
			kernelSettings.setRowsPerPage(DEFAULT_ROWS_PER_PAGE);
		}
	}

	@Test
	public void setAdvancedSettings_invalid_format() throws Exception {
		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue("invalid format");
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue("9999");
		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Error, wrong parameter value for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettings_ServerTimeZoneInvalid() throws Exception {

		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		String invalidTimeZone = "test";

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam
				.setSettingParam(new SettingParam(KernelModuleControl.ID, "serverTimeZone"));
		setAdvancedSettingParam.setValue(invalidTimeZone);
		List<SetAdvancedSettingParam> params = Collections.singletonList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect error message", "Invalid Time Zone: " + invalidTimeZone, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettings_invalid_module_id() throws Exception {
		String newRowsPerPage = "999";
		String newPort = "9999";

		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue(newRowsPerPage);
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue(newPort);

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettings_setting_does_not_exists() throws Exception {
		String notExistingVariableName = "Not Exisiting Adv Setting";
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, notExistingVariableName));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettings_success() throws Exception {

		try {
			assertEquals("Incorrect Advanced setting's default value", DEFAULT_ROWS_PER_PAGE,
					kernelSettings.getRowsPerPage());
			assertEquals("Incorrect Advanced setting's default value", DEFAULT_CLUSTER_COMMUNICATION_PORT,
					kernelSettings.getClusterCommunicationPort());

			String newRowsPerPage = "999";
			String newPort = "9999";

			SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
			setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam1.setValue(newRowsPerPage);
			SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
			setAdvancedSettingParam2
					.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam2.setValue(newPort);

			List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

			kernelManagementWs.setAdvancedSettings(params);

			assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newRowsPerPage),
					kernelSettings.getRowsPerPage());
			assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newPort),
					kernelSettings.getClusterCommunicationPort());

			String newRowsPerPageFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
			assertEquals("Incorrect Advanced setting's value at database", newRowsPerPage, newRowsPerPageFromDatabase);

			String newPortFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
			assertEquals("Incorrect Advanced setting's value at database", newPort, newPortFromDatabase);
		} finally {
			// Restore default
			kernelSettings.setRowsPerPage(DEFAULT_ROWS_PER_PAGE);
			kernelSettings.setClusterCommunicationPort(DEFAULT_CLUSTER_COMMUNICATION_PORT);
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setIamSettings_IamUrl_HttpNotRequired() throws Exception {
		initIamSettings();
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		List<SetIamSettingParam> parameters = Arrays.asList(createSetIamSettingParam("enableIAM", "true"),
				createSetIamSettingParam("iam_url", "test"),
				createSetIamSettingParam("authorizationCode_endpoint", "https://endpoint.com"),
				createSetIamSettingParam("token_endpoint", "https://endpoint.com"),
				createSetIamSettingParam("logout_Endpoint", "https://protocol/openid-connect/logout"),
				createSetIamSettingParam("jwk_set_url", "https://jwk_set_url.com"));

		kernelManagementWs.setIamSettings(parameters);
	}

	@Test
	public void setIamSettings_IamUrl_HttpRequired() throws Exception {
		initIamSettings();
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		List<SetIamSettingParam> parameters = Arrays.asList(createSetIamSettingParam("enableIAM","true"), createSetIamSettingParam("iam_url", "test"),
				createSetIamSettingParam("token_endpoint", "/test"));

		try {
			kernelManagementWs.setIamSettings(parameters);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "When either IAM Setting [Authorization Code Endpoint], IAM Setting [Token Endpoint] or IAM Setting [Logout Endpoint] starts with '/', IAM Setting [Iam Url] must start with 'http://' or 'https://'.", e.getMessage());
		}
	}

	@Test
	public void setIamSettings_TokenEndpoint_InvalidStart() throws Exception {
		initIamSettings();
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		List<SetIamSettingParam> parameters = Arrays.asList(createSetIamSettingParam("enableIAM","true"), createSetIamSettingParam("token_endpoint", "test"));

		try {
			kernelManagementWs.setIamSettings(parameters);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "IAM Setting [Token Endpoint] has to start with a slash or 'http://' or 'https://'.", e.getMessage());
		}
	}

	@Test
	public void setIamSettings_AuthorizationCodeEndpoint_InvalidStart() throws Exception {
		initIamSettings();
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		List<SetIamSettingParam> parameters = Arrays.asList(createSetIamSettingParam("enableIAM","true"), createSetIamSettingParam("authorizationCode_endpoint", "test"));

		try {
			kernelManagementWs.setIamSettings(parameters);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "IAM Setting [Authorization Code Endpoint] has to start with a slash or 'http://' or 'https://'.", e.getMessage());
		}
	}
	
	@Test
	public void setIamSettings_success() throws Exception {
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		String scope = "testScope";
		String clientId = "testClientId";
		String iamUrl = "https://testUrl.com";
		String clientSecret = "testClientSecret";
		String authorizationCodeEndpoint = "/authorizationCodeEndpoint";
		String tokenEndpoint = "/tokenEndpoint";
		String jwkSetUrl = "https://jwk_set_url.com";
		String connectTimeout = "2";
		String socketTimeout = "3";
		String useNonce = "false";
		String enableIAM = "true";
		String enableOperatorLogin = "true";

		String scopeField = "sCoPe";
		String clientIdField = "client_id";
		String iamUrlField = "iamUrl";
		String clientSecretField = "client secret";
		String authorizationCodeEndpointField = "AUTHORIZATION_CODE_ENDPOINT";
		String tokenEndpointField = "TOKEN_endPOINT";
		String jwkSetUrlField = "JWK Set Url";
		String connectTimeoutField = "Connect timeout";
		String socketTimeoutField = "socket Time out";
		String useNonceField = " use   nonce  ";
		String enableIAMField = "en_able IAM";
		String enableOperatorLoginField = "enable_Operator Login";

		List<SetIamSettingParam> params = Arrays
				.asList(createSetIamSettingParam(scopeField, scope),
						createSetIamSettingParam(clientIdField, clientId),
						createSetIamSettingParam(iamUrlField, iamUrl),
						createSetIamSettingParam(clientSecretField, clientSecret),
						createSetIamSettingParam(authorizationCodeEndpointField, authorizationCodeEndpoint),
						createSetIamSettingParam(tokenEndpointField, tokenEndpoint),
						createSetIamSettingParam(jwkSetUrlField, jwkSetUrl),
						createSetIamSettingParam(connectTimeoutField, connectTimeout),
						createSetIamSettingParam(socketTimeoutField, socketTimeout),
						createSetIamSettingParam(useNonceField, useNonce),
						createSetIamSettingParam(enableIAMField, enableIAM),
						createSetIamSettingParam(enableOperatorLoginField, enableOperatorLogin));


		kernelManagementWs.setIamSettings(params);

		assertEquals("Incorrect IAM setting value for scope", scope, iamSettings.getScope());
		assertEquals("Incorrect IAM setting value for clientId", clientId, iamSettings.getClientId());
		assertEquals("Incorrect IAM setting value for iamUrl", iamUrl, iamSettings.getIamUrl());
		assertEquals("Incorrect IAM setting value for clientSecret", clientSecret, iamSettings.getClientSecret());
		assertEquals("Incorrect IAM setting value for authorizationCodeEndpoint", authorizationCodeEndpoint, iamSettings.getAuthorizationCodeEndpoint());
		assertEquals("Incorrect IAM setting value for tokenEndpoint", tokenEndpoint, iamSettings.getTokenEndpoint());
		assertEquals("Incorrect IAM setting value for jwkSetUrl", jwkSetUrl, iamSettings.getJwkSetUrl());
		assertEquals("Incorrect IAM setting value for connectTimeout", Integer.parseInt(connectTimeout), iamSettings.getConnectTimeout());
		assertEquals("Incorrect IAM setting value for socketTimeout", Integer.parseInt(socketTimeout), iamSettings.getSocketTimeout());
		assertEquals("Incorrect IAM setting value for useNonce", Boolean.parseBoolean(useNonce), iamSettings.isUseNonce());
		assertEquals("Incorrect IAM setting value for enableIAM", Boolean.parseBoolean(enableIAM), iamSettings.isEnableIAM());
		assertEquals("Incorrect IAM setting value for enableOperatorLogin", Boolean.parseBoolean(enableOperatorLogin), iamSettings.isEnableOperatorLogin());
	}

	@Test
	public void setIamSettings_success_subTenant() throws Exception {
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();
		String subTenant = "subTenant";
		UUID subTenantUUID = addTenant(subTenant);

		String scope = "testScope";
		String clientId = "testClientId";
		String iamUrl = "https://testUrl";
		String clientSecret = "testClientSecret";
		String authorizationCodeEndpoint = "/authorizationCodeEndpoint";
		String tokenEndpoint = "/tokenEndpoint";
		String connectTimeout = "2";
		String socketTimeout = "3";
		String useNonce = "true";
		String enableIAM = "false";
		String enableOperatorLogin = "true";

		String scopeField = "sCoPe";
		String clientIdField = "client_id";
		String iamUrlField = "iamUrl";
		String clientSecretField = "client secret";
		String authorizationCodeEndpointField = "AUTHORIZATION_CODE_ENDPOINT";
		String tokenEndpointField = "TOKEN_endPOINT";
		String jwkSetUrlField = "JWK Set Url";
		String connectTimeoutField = "Connect timeout";
		String socketTimeoutField = "socket Time out";
		String useNonceField = " use   nonce  ";
		String enableIAMField = "en_able IAM";
		String enableOperatorLoginField = "enable_Operator Login";

		List<SetIamSettingParam> params = Arrays
				.asList(createSetIamSettingParam(scopeField, scope),
						createSetIamSettingParam(clientIdField, clientId),
						createSetIamSettingParam(iamUrlField, iamUrl),
						createSetIamSettingParam(clientSecretField, clientSecret),
						createSetIamSettingParam(authorizationCodeEndpointField, authorizationCodeEndpoint),
						createSetIamSettingParam(tokenEndpointField, tokenEndpoint),
						createSetIamSettingParam(connectTimeoutField, connectTimeout),
						createSetIamSettingParam(socketTimeoutField, socketTimeout),
						createSetIamSettingParam(useNonceField, useNonce),
						createSetIamSettingParam(enableIAMField, enableIAM),
						createSetIamSettingParam(enableOperatorLoginField, enableOperatorLogin));

		kernelManagementWs.setIamSettings(params);

		tenantCtx.switchTenant(subTenantUUID);

		String scopeTenant = "testScopeTenant";
		String clientIdTenant = "testClientIdTenant";
		String iamUrlTenant = "https://testUrlTenant";
		String clientSecretTenant = "testClientSecretTenant";
		String authorizationCodeEndpointTenant = "/authorizationCodeEndpointTenant";
		String tokenEndpointTenant = "/tokenEndpointTenant";
		String jwkSetUrlTenant = "https://jwk_set_url.tenant.com";
		String connectTimeoutTenant = "5";
		String socketTimeoutTenant = "6";
		String useNonceTenant = "false";
		String enableIAMTenant = "true";
		String enableOperatorLoginTenant = "true";

		params = Arrays
				.asList(createSetIamSettingParam(scopeField, scopeTenant),
						createSetIamSettingParam(clientIdField, clientIdTenant),
						createSetIamSettingParam(iamUrlField, iamUrlTenant),
						createSetIamSettingParam(clientSecretField, clientSecretTenant),
						createSetIamSettingParam(authorizationCodeEndpointField, authorizationCodeEndpointTenant),
						createSetIamSettingParam(tokenEndpointField, tokenEndpointTenant),
						createSetIamSettingParam(jwkSetUrlField, jwkSetUrlTenant),
						createSetIamSettingParam(connectTimeoutField, connectTimeoutTenant),
						createSetIamSettingParam(socketTimeoutField, socketTimeoutTenant),
						createSetIamSettingParam(useNonceField, useNonceTenant),
						createSetIamSettingParam(enableIAMField, enableIAMTenant),
						createSetIamSettingParam(enableOperatorLoginField, enableOperatorLoginTenant));

		kernelManagementWs.setIamSettings(params);

		assertEquals("Incorrect IAM setting value for scope", scopeTenant, iamSettings.getScope());
		assertEquals("Incorrect IAM setting value for clientId", clientIdTenant, iamSettings.getClientId());
		assertEquals("Incorrect IAM setting value for iamUrl", iamUrlTenant, iamSettings.getIamUrl());
		assertEquals("Incorrect IAM setting value for authorizationCodeEndpoint", authorizationCodeEndpointTenant, iamSettings.getAuthorizationCodeEndpoint());
		assertEquals("Incorrect IAM setting value for clientSecret", clientSecretTenant, iamSettings.getClientSecret());
		assertEquals("Incorrect IAM setting value for tokenEndpoint", tokenEndpointTenant, iamSettings.getTokenEndpoint());
		assertEquals("Incorrect IAM setting value for jwkSetUrl", jwkSetUrlTenant, iamSettings.getJwkSetUrl());
		assertEquals("Incorrect IAM setting value for connectTimeout", Integer.parseInt(connectTimeoutTenant), iamSettings.getConnectTimeout());
		assertEquals("Incorrect IAM setting value for socketTimeout", Integer.parseInt(socketTimeoutTenant), iamSettings.getSocketTimeout());
		assertEquals("Incorrect IAM setting value for useNonce", Boolean.parseBoolean(useNonceTenant), iamSettings.isUseNonce());
		assertEquals("Incorrect IAM setting value for enableIAM", Boolean.parseBoolean(enableIAMTenant), iamSettings.isEnableIAM());
		assertEquals("Incorrect IAM setting value for enableOperatorLogin", Boolean.parseBoolean(enableOperatorLoginTenant), iamSettings.isEnableOperatorLogin());


		tenantCtx.switchBackToCurrentTenant();

		iamSettings = iamSettingsProducer.getIamSettings();

		assertEquals("Incorrect IAM setting value for scope", scope, iamSettings.getScope());
		assertEquals("Incorrect IAM setting value for clientId", clientId, iamSettings.getClientId());
		assertEquals("Incorrect IAM setting value for iamUrl", iamUrl, iamSettings.getIamUrl());
		assertEquals("Incorrect IAM setting value for authorizationCodeEndpoint", authorizationCodeEndpoint, iamSettings.getAuthorizationCodeEndpoint());
		assertEquals("Incorrect IAM setting value for clientSecret", clientSecret, iamSettings.getClientSecret());
		assertEquals("Incorrect IAM setting value for tokenEndpoint", tokenEndpoint, iamSettings.getTokenEndpoint());
		assertEquals("Incorrect IAM setting value for connectTimeout", Integer.parseInt(connectTimeout), iamSettings.getConnectTimeout());
		assertEquals("Incorrect IAM setting value for socketTimeout", Integer.parseInt(socketTimeout), iamSettings.getSocketTimeout());
		assertEquals("Incorrect IAM setting value for useNonce", Boolean.parseBoolean(useNonce), iamSettings.isUseNonce());
		assertEquals("Incorrect IAM setting value for enableIAM", Boolean.parseBoolean(enableIAM), iamSettings.isEnableIAM());
		assertEquals("Incorrect IAM setting value for enableOperatorLogin", Boolean.parseBoolean(enableOperatorLogin), iamSettings.isEnableOperatorLogin());

	}
	
	@Test
	public void setIamSettings_settingName_null() throws Exception {
		initIamSettings();

		String scope = "myTestScope";
		
		List<SetIamSettingParam> params = Collections.singletonList(createSetIamSettingParam(null, scope));

		try {
			kernelManagementWs.setIamSettings(params);
			fail("No error for missing settingName.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect error message", "Error, settingsParam.SettingName is null or blank.", e.getMessage());
		}
	}
	
	@Test
	public void setIamSettings_settingName_empty() throws Exception {
		initIamSettings();

		String scope = "myTestScope";
		
		List<SetIamSettingParam> params = Collections.singletonList(createSetIamSettingParam("", scope));

		try {
			kernelManagementWs.setIamSettings(params);
			fail("No error for empty settingName.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect error message", "Error, settingsParam.SettingName is null or blank.", e.getMessage());
		}
	}
	
	@Test
	public void setIamSettings_value_null() throws Exception {
		initIamSettings();

		String paramName = "scope";

		List<SetIamSettingParam> params = Collections.singletonList(createSetIamSettingParam(paramName, null));

		try {
			kernelManagementWs.setIamSettings(params);
			fail("No error for missing value.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect error message", "Error, value is null for " + paramName, e.getMessage());
		}
	}

	@Test
	public void setIamSettings_parameter_null() throws Exception {
		initIamSettings();

		try {
			kernelManagementWs.setIamSettings(null);
			fail("No error for missing parameter.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Incorrect error message", "setIamSettings: setIamSettingParams must not be null.", e.getMessage());
		}
	}

	@Test
	public void setIamSettings_ParameterInvalid() throws Exception {
		initIamSettings();
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		List<SetIamSettingParam> parameters = Arrays.asList(createSetIamSettingParam("connectTimeout", "-1"));

		try {
			kernelManagementWs.setIamSettings(parameters);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Connect Timeout - Cannot be less than 1. ", e.getMessage());
		}
	}

	@Test
	public void setIamSettings_InvalidFormat() throws Exception {
		initIamSettings();
		KernelManagementWs kernelManagementWs = setupKernelManagementWs();

		List<SetIamSettingParam> parameters = Arrays.asList(createSetIamSettingParam("connectTimeout", "abc"));

		try {
			kernelManagementWs.setIamSettings(parameters);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Wrong error message", "Error, wrong parameter value for connectTimeout", e.getMessage());
		}
	}
	
	@Test
	public void setIamSettings_notExisting_settingName() throws Exception {
		initIamSettings();
		
		String notExistingSettingName = "notExistingSettingName";

		List<SetIamSettingParam> params = Collections.singletonList(createSetIamSettingParam(notExistingSettingName, "myTestScope"));

		try {
			kernelManagementWs.setIamSettings(params);
			fail("No error for not existing setting name.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect error message", "Error, setting name does not exist: " + notExistingSettingName, e.getMessage());
		}
	}
	
	@Test
	public void setIamSettings_noPermission() throws Exception {
		String userLoginId = "setIamSettings_noPermission";
		
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.setIamSettings(null);
			fail("No error for missing premission");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
	}
	
	@Test
	public void getIamSettings_success() throws KernelManagementWSFault {
		initIamSettings();

		String clientId = "clientId";
		String scope = "sCop_e"; // Note: The searched setting reads 'scope'. We intentionally search for a miss-spelled name to verify that method 
								 //	      SettingsUtil.getFieldFromObject(Object, String) will take care, that we find the correct setting. 
		String clientSecret = "cl ient_SECRET"; // Note: The searched setting reads 'clientSecret'. We intentionally search for a miss-spelled name to verify that method 
		 										//	     SettingsUtil.getFieldFromObject(Object, String) will take care, that we find the correct setting.
		List<String> params = Arrays.asList(scope, clientId, clientSecret);

		List<IamSettingDto> resultList = kernelManagementWs.getIamSettings(params);
		assertNotNull("resultList must not be null", resultList);
		assertEquals("Invalid number of returned settings", 3, resultList.size());

		boolean scopeFound = false;
		boolean clientIdFound = false;
		boolean clientSecretFound = false;
		for (IamSettingDto result : resultList) {
			if (scope.equals(result.getSettingName())) {
				scopeFound = true;
				assertEquals("Wrong value for setting \"" + scope + "\"", iamScope, result.getValue());
			}

			if (clientId.equals(result.getSettingName())) {
				clientIdFound = true;
				assertEquals("Wrong value for setting \"" + clientId + "\"", iamClientId, result.getValue());
			}

			if (clientSecret.equals(result.getSettingName())) {
				clientSecretFound = true;
				assertEquals("Wrong value for setting \"" + clientSecret + "\"", iamClientSecret, result.getValue());
			}
		}

		assertTrue("Missing setting \"" + scope + "\"", scopeFound);
		assertTrue("Missing setting \"" + clientId + "\"", clientIdFound);
		assertTrue("Missing setting \"" + clientSecret + "\"", clientSecretFound);
	}
	
	@Test
	public void getIamSettings_settingNameDoesNotExist() {
		initIamSettings();

		String notExistingSettingName = "notExistingSettingName";
		List<String> params = Collections.singletonList(notExistingSettingName);
		try {
			kernelManagementWs.getIamSettings(params);
			fail("No error for not existing settingName.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, setting name does not exist: " + notExistingSettingName, e.getMessage());
		}
	}

	@Test
	public void getIamSettings_noPermission() throws Exception {
		String userLoginId = "getIamSettings_noPermission";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);
		try {
			kernelManagementWs_WithoutPermission.getIamSettings(null);
			fail("No error for missing premission.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
	}
	
	private void initIamSettings() {
		iamSettings.setIamUrl(iamUrl);
		iamSettings.setAuthorizationCodeEndpoint(iamAuthorizationCodeEndpoint);
		iamSettings.setTokenEndpoint(iamTokenEndpoint);
		iamSettings.setClientId(iamClientId);
		iamSettings.setScope(iamScope);
		iamSettings.setClientSecret(iamClientSecret);
	}

	@Test
	public void testCreateServerSSLCertificate_noAccessPermission() throws Exception {
		String userLoginId = "createServerSSLCertificate_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.createServerSSLCertificate(testData1_B64, caPass);
			fail("KernelManagementWSFault expected: permission denied");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void testCreateServerSSLCertificate_wrongUsage() throws Exception {

		try {
			kernelManagementWs.createServerSSLCertificate(null, caPass);
			fail("KernelManagementWSFault expected: request null");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the 'certificateRequest' is null or empty.", e.getMessage());
		}

		try {
			kernelManagementWs.createServerSSLCertificate(new byte[] {} , caPass);
			fail("KernelManagementWSFault expected: request empty");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the 'certificateRequest' is null or empty.", e.getMessage());
		}

		try {
			kernelManagementWs.createServerSSLCertificate(testData1_DER, null);
			fail("KernelManagementWSFault expected: caPassphrase empty");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the 'caPassphrase' is null or empty.", e.getMessage());
		}

		try {
			kernelManagementWs.createServerSSLCertificate(testData1_DER, new byte[] {});
			fail("KernelManagementWSFault expected: caPassphrase empty");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the 'caPassphrase' is null or empty.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void testCreateServerSSLCertificate_wrongCAPassphrase() throws Exception {

		try {
			kernelManagementWs.createServerSSLCertificate(testData1_DER, "xyz".getBytes());
			fail("KernelManagementWSFault expected: caPassphrase empty");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_PIN_FOR_CA, e.getErrorCode());
			assertEquals("Wrong error message", "Failed to create Server SSL certificate", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void testCreateServerSSLCertificate_invalidRequest() throws Exception {

		try {
			kernelManagementWs.createServerSSLCertificate(requestInvalidNoPKCS10, caPass);
			fail("KernelManagementWSFault expected: request invalid");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Failed to create Server SSL certificate", e.getMessage());
		}

		try {
			kernelManagementWs.createServerSSLCertificate(requestInvalidSignature_PEM, caPass);
			fail("KernelManagementWSFault expected: request signature invalid");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE, e.getErrorCode());
			assertEquals("Wrong error message", "Failed to create Server SSL certificate", e.getMessage());
		}


		try {
			kernelManagementWs.createServerSSLCertificate(requestInvalidNoSubjectCN_DER, caPass);
			fail("KernelManagementWSFault expected: subjectCN invalid");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_SUBJECT_CN, e.getErrorCode());
			assertEquals("Wrong error message", "Failed to create Server SSL certificate", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSetting_invalid_module_id() throws Exception {
		SettingParam settingParam = new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSetting_setting_does_not_exists() throws Exception {
		String notExistingVariableName = "Not Exisiting Adv Setting";
		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, notExistingVariableName);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSetting_success() throws Exception {
		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE);
		String advancedSettingValue = kernelManagementWs.getAdvancedSetting(settingParam);

		assertEquals("Incorrect Advanced setting's value", kernelSettings.getRowsPerPage(),
				Integer.parseInt(advancedSettingValue));

		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSettings_invalid_module_id() throws Exception {
		List<SettingParam> params = Arrays.asList(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE),
				new SettingParam(FAKE_MODULE, SETTING_CLUSTER_COMMUNICATION_PORT));
		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSettings_setting_does_not_exists() throws Exception {
		String notExistingVariableName = "Not Exisiting Adv Setting";
		List<SettingParam> params = Arrays.asList(new SettingParam(KernelModuleControl.ID, notExistingVariableName));

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSettings_success() throws Exception {
		List<SettingParam> params = Arrays.asList(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE),
				new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));

		List<AdvancedSettingDto> advancedSettingValues = kernelManagementWs.getAdvancedSettings(params);

		assertEquals("Incorrect Advanced setting's length", params.size(), advancedSettingValues.size());
		assertTrue("Does NOT contain expected setting", advancedSettingValues.stream()
				.anyMatch(setting -> setting.getSettingName().equals(SETTING_ROWS_PER_PAGE)));
		assertTrue("Does NOT contain expected setting", advancedSettingValues.stream()
				.anyMatch(setting -> setting.getSettingName().equals(SETTING_CLUSTER_COMMUNICATION_PORT)));

		for (AdvancedSettingDto dto : advancedSettingValues) {
			if (dto.getSettingName().equals(SETTING_ROWS_PER_PAGE)) {
				assertEquals("Incorrect Advanced setting's value", kernelSettings.getRowsPerPage(),
						Integer.valueOf(dto.getValue()).intValue());
			}
			if (dto.getSettingName().equals(SETTING_CLUSTER_COMMUNICATION_PORT)) {
				assertEquals("Incorrect Advanced setting's value", kernelSettings.getClusterCommunicationPort(),
						Integer.valueOf(dto.getValue()).intValue());
			}
		}
		// Validation of audit data not needed here
	}

	public void testCreateServerSSLCertificate_Positive() throws Exception {

		byte[] encodedCert =  kernelManagementWs.createServerSSLCertificate(testData1_DER, caPass);
		assertNotNull(encodedCert);

		encodedCert =  kernelManagementWs.createServerSSLCertificate(testData1_PEM, caPass);
		assertNotNull(encodedCert);

		encodedCert =  kernelManagementWs.createServerSSLCertificate(testData1_B64, caPass);
		assertNotNull(encodedCert);

		encodedCert =  kernelManagementWs.createServerSSLCertificate(iPv4_CN_DER, caPass);
		assertNotNull(encodedCert);

		// Validation of audit data not needed here
	}

	@Test
	public void getTextResources_NoPermission() throws Exception {
		String userLoginId = "getTextResources_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(
				userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getTextResources(KernelModuleControl.ID, "language");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getTextResources_InvalidModuleId() throws Exception {
		try {
			kernelManagementWs.getTextResources("InvalidModuleId", "de");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, invalid moduleId InvalidModuleId", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getTextResources_InvalidLanguage() throws Exception {
		try {
			kernelManagementWs.getTextResources(KernelModuleControl.ID, "language");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.LANGUAGE_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "unknown language: language", e.getMessage());
		}

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getTextResources_TextResourcesDontExist() throws Exception {
		String language = "de";
		String language_en = "en";
		byte[] contents = "NeuerKey=NeuerDeutscherText".getBytes();

		removeKernelTextResourceFromDb(language);
		removeKernelTextResourceFromDb(language_en);

		// store German resources
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);
		byte[] resources = kernelManagementWs.getTextResources(KernelModuleControl.ID, language);
		Properties properties = new Properties();
		ByteArrayInputStream baos = new ByteArrayInputStream(resources);
		properties.load(baos);
		assertEquals("resources do not match", "{NeuerKey=NeuerDeutscherText}", properties.toString());

		// read English resources
		resources = kernelManagementWs.getTextResources(KernelModuleControl.ID, language_en);
		assertNull("resources must be null", resources);

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getTextResources() throws Exception {
		String language = "de";
		byte[] contents = "aKey=DeutscherText".getBytes();
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);

		removeKernelTextResourceFromDb(null);

		byte[] resources = kernelManagementWs.getTextResources(KernelModuleControl.ID, language);

		Properties properties = new Properties();
		ByteArrayInputStream baos = new ByteArrayInputStream(resources);
		properties.load(baos);
		assertEquals("resources do not match", "{aKey=DeutscherText}", properties.toString());

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void getTextResources_GetDefaultResources() throws Exception {
		String language = "de";
		byte[] contents = "aKey=DeutscherText".getBytes();
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);

		// prepare default language in db; that means: language=null in db
		String language_default = null;
		byte[] contents_en = "aKey=EnglishText".getBytes();
		kernelManagementWs.dbTextResources.saveDbTextResource(KernelModuleControl.ID, language_default, null, null, contents_en);

		// if no language is specified, the default (=English) will be returned.
		byte[] resources = kernelManagementWs.getTextResources(KernelModuleControl.ID, null);

		Properties properties = new Properties();
		ByteArrayInputStream baos = new ByteArrayInputStream(resources);
		properties.load(baos);
		assertEquals("resources do not match", "{aKey=EnglishText}", properties.toString());

		// no report is written
		// Validation of audit data not needed here
	}

	@Test
	public void storeTextResources_TextResourcesAdd() throws Exception {
		String language = "en";
		byte[] contents = "aKeyToAdd=Message to add".getBytes();
		byte[] contentsWithCrLf = "aKeyToAdd=Message to add\r\n".getBytes();

		removeKernelTextResourceFromDb(language);

		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);
		int idTxtres = verifyTextResourcesInDb(language, contentsWithCrLf);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSADD,
				String.valueOf(idTxtres), "TextResource changed: for moduleid: kernel, language: en",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void storeTextResources_TextResourcesDefaultLanguageAdd() throws Exception {
		String language = null;
		byte[] contents = "aKeyToAdd=Message to add\r\n".getBytes();

		removeKernelTextResourceFromDb(language);

		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);
		int idTxtres = verifyTextResourcesInDb(language, contents);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSADD,
				String.valueOf(idTxtres), "TextResource changed: for moduleid: kernel, language: null",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void storeTextResources_TextResourcesDefaultLanguageOverwrite() throws Exception {
		String language = null;
		byte[] contents = "aKey1=DeutscherText\r\n".getBytes();
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);
		verifyTextResourcesInDb(language, contents);

		// now overwrite the text
		byte[] newContents = "aKey=Das ist neuer Text\r\n".getBytes();
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, newContents);
		int idTxtres = verifyTextResourcesInDb(language, newContents);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSMODIFY,
				String.valueOf(idTxtres), "TextResource changed: for moduleid: kernel, language: null",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The test should not leave any traces in the database
		// kernelManagementWs.deleteTextResourcesLanguage(KernelModuleControl.ID, language);  is not allowed for language=null
		assertTrue("failed to delete text resource",
				dbTextResources.removeDbTextResource(KernelModuleControl.ID, language, null, null));
	}

	@Test
	public void storeTextResources_TextResourcesOverwrite() throws Exception {
		String language = "de";
		byte[] contents = "aKey1=DeutscherText\r\n".getBytes();
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);
		verifyTextResourcesInDb(language, contents);

		// now overwrite the text
		byte[] newContents = "aKey=Das ist neuer Text\r\n".getBytes();
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, newContents);
		int idTxtres = verifyTextResourcesInDb(language, newContents);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSMODIFY,
				String.valueOf(idTxtres), "TextResource changed: for moduleid: kernel, language: de",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The test should not leave any traces in the database
		assertTrue("failed to delete text resource language",
				kernelManagementWs.deleteTextResourcesLanguage(KernelModuleControl.ID, language));
	}

	@Test
	public void deleteOperator_success() throws KernelManagementWSFault {

		String operatorName = "deleteOperator_success";
		KernelOperator operator = createOperator(operatorName, null, RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));

		em.clear();
		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operator, operatorCertificate);

		assertTrue("failed to delete operator", kernelManagementWs.deleteOperator(
				operatorCertificate.getId().getIssuerDN(), new BigInteger(operatorCertificate.getId().getCertSN())));

		assertNull("operator certificate must not exist", x509CertificateLogic.getOperatorCertificate(operatorName));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSREMOVE,
				operatorCertificate.getName(), operatorCertificate.getId().getIssuerDN() + ", "
				// the leading zeros of the serial number are not written to the audit details
						+ operatorCertificate.getId().getCertSN().replaceFirst("^0+(?!$)", ""),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void deleteOperator_operatorNotFoundBecauseOfInvalidIssuerDn() {
		try {
			kernelManagementWs.deleteOperator("notExistingIssuerDn", BigInteger.valueOf(1));
			fail("exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "Operator not found.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_operatorNotFound() {
		try {
			kernelManagementWs.deleteOperator("CN=NOT EXISTING CN,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE",
					BigInteger.valueOf(1));
			fail("exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "Operator not found.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_operatorIsNotAllowedToRemoveHisOwnCertificate() {
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());
		UUID masterTenantId = masterTenant.getKsTenantId();
		KernelRole sysRole = getKernelRoleForTenant(KernelRoles.SUPER_ADMIN, masterTenantId);
		KernelX509Certificate operator = superadmin_kernel;
		kernelManagementWs.userSession = setUserSessionData(sysRole, operator);
		kernelManagementWs.userSession.setCommonName(operator.getName());
		try {
			kernelManagementWs.deleteOperator(userSession.getOperator().getId().getIssuerDN(),
					new BigInteger(userSession.getOperator().getId().getCertSN()));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Operator cannot delete his own certificate.", e.getMessage());
		}
	}

	/**Will succeed, because getOperators will create a new OperatorFilter.
	 * @throws KernelManagementWSFault
	 */
	@Test
	public void getOperators_OperatorFilterIsNull() throws KernelManagementWSFault {
		String operatorName = "OperatorFilterIsNull";
		KernelOperator operator = createOperator(operatorName, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));
		em.clear();

		OperatorFilter operatorFilterIsNull = null;
		List<OperatorDto> operators = kernelManagementWs.getOperators(operatorFilterIsNull, null, null);
		
		// Validate operators. At least the just created operator must be returned.
		assertTrue("Too less operators returned", operators.size() >= 1);
		for (OperatorDto operatorDto : operators) {
			if (operatorDto.getName().equals(operatorName)) {
				return;
			}
		}
		fail("operator not returned: " + operatorName);
	}

	@Test
	public void getOperators_OffsetIsNegative() throws KernelManagementWSFault {
		String operatorName = "OffsetIsNegative";
		KernelOperator operator = createOperator(operatorName, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));
		em.clear();

		OperatorFilter operatorFilter = new OperatorFilter();
		operatorFilter.setOffset(-1);

		try {
			kernelManagementWs.getOperators(operatorFilter, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot get operator list.", e.getMessage());
		}
	}

	/**Will succeed, because operatorFilter.setFetchLimit() only take over positive values.
	 * @throws KernelManagementWSFault
	 */
	@Test
	public void getOperators_FetchLimitIsNegative() throws KernelManagementWSFault {
		String operatorName = "FetchLimitIsNegative";
		KernelOperator operator = createOperator(operatorName, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));
		em.clear();

		OperatorFilter operatorFilter = new OperatorFilter();
		operatorFilter.setFetchLimit(-1);
		List<OperatorDto> operators = kernelManagementWs.getOperators(operatorFilter, null, null);

		// Validate operators. At least the just created operator must be returned.
		assertTrue("Too less operators returned", operators.size() >= 1);
		for (OperatorDto operatorDto : operators) {
			if (operatorDto.getName().equals(operatorName)) {
				return;
			}
		}
		fail("operator not returned: " + operatorName);
	}

	/**Will succeed, because operatorFilter.setFetchLimit() only take over positive values.
	 * @throws KernelManagementWSFault
	 */
	@Test
	public void getOperators_FetchLimitIsZero() throws KernelManagementWSFault {
		String operatorName = "FetchLimitIsZero";
		KernelOperator operator = createOperator(operatorName, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));
		em.clear();

		OperatorFilter operatorFilter = new OperatorFilter();
		operatorFilter.setFetchLimit(0);
		List<OperatorDto> operators = kernelManagementWs.getOperators(operatorFilter, null, null);

		// Validate operators. At least the just created operator must be returned.
		assertTrue("Too less operators returned", operators.size() >= 1);
		for (OperatorDto operatorDto : operators) {
			if (operatorDto.getName().equals(operatorName)) {
				return;
			}
		}
		fail("operator not returned: " + operatorName);
	}

	/**Test a limit that exceeds Constants.MAX_LIMIT_FOR_RANGE_REQUESTS
	 * @throws KernelManagementWSFault
	 */
	@Test
	public void getOperators_FetchLimitIsHugh() throws KernelManagementWSFault {
		String operatorName = "FetchLimitIsHugh";
		KernelOperator operator = createOperator(operatorName, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));
		em.clear();

		OperatorFilter operatorFilter = new OperatorFilter();
		operatorFilter.setFetchLimit(Constants.MAX_LIMIT_FOR_RANGE_REQUESTS + 1);

		try {
			kernelManagementWs.getOperators(operatorFilter, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot get operator list.", e.getMessage());
		}
	}

	@Test
	public void getOperators_success_withOperatorFilter_LastLoginBefore() throws KernelManagementWSFault {
		String operatorName1 = "getOperators_success_1";
		String operatorNameLastloginMoreThanYearAgo = "lastloginMoreThanYearAgo";
		KernelOperator operator1 = createOperator(operatorName1, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		KernelOperator operatorLastloginMoreThanYearAgo = createOperator(operatorNameLastloginMoreThanYearAgo, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator1", kernelManagementWs.addOperator(operator1));
		assertTrue("failed to add operatorLastloginMoreThanYearAgo", kernelManagementWs.addOperator(operatorLastloginMoreThanYearAgo));

		// set in database the last usage date of this operator to a date more than a year in the past
		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorNameLastloginMoreThanYearAgo);
		KernelX509CertificateExtension extension = new KernelX509CertificateExtension();
		extension.setId(operatorCertificate.getId());
		extension.setLastUsed(KernelTestHelper.yearsAndDaysInPast(1, 2));
		em.getTransaction().begin();
		em.persist(extension);
		operatorCertificate.setCertificateExtension(extension);
		em.getTransaction().commit();

		em.clear();

		// retrieve only operators, who logged in more than a year ago
		OperatorFilter operatorFilter = new OperatorFilter();
		operatorFilter.setLastLoginBefore(KernelTestHelper.yearsAndDaysInPast(1, 0));
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		List<OperatorDto> operators = kernelManagementWs.getOperators(operatorFilter, null, paginationHolder);

		// only one operator must be returned. Validate him.
		assertEquals("Wrong number of operators returned", 1, operators.size());
		assertEquals("Wrong operator returned", operatorNameLastloginMoreThanYearAgo, operators.get(0).getName());

		assertNotNull("paginationHolder.value must not be null", paginationHolder.value);
		RangeResult returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null", returnedRange);
		assertFalse("returned isMoreExist is wrong", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong", operatorFilter.getOffset(), returnedRange.getFrom().intValue());
		assertEquals("returned from is wrong", operatorFilter.getFetchLimit(), returnedRange.getLimit().intValue());

		// to avoid collisions with test "getOperators_withPagination" we set the last_used of this certificate to a value which does not disturb.
		extension.setLastUsed(new Date());
		em.getTransaction().begin();
		em.merge(extension);
		operatorCertificate.setCertificateExtension(extension);
		em.getTransaction().commit();
	}

	@Test
	public void getOperators_withPagination() throws Exception {
		Date lastUsed = KernelTestHelper.yearsAndDaysInPast(1, 2);

		String operatorName0 = "getOpPag0";
		String operatorName1 = "getOpPag1";
		String operatorName2 = "getOpPag2";
		String operatorName3 = "getOpPag3";
		String operatorName4 = "getOpPag4";
		createOperatorInDb(operatorName0, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName(), lastUsed);
		createOperatorInDb(operatorName1, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName(), lastUsed);
		createOperatorInDb(operatorName2, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName(), lastUsed);
		createOperatorInDb(operatorName3, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName(), lastUsed);
		createOperatorInDb(operatorName4, RoleType.SUPER_ADMIN.getValue(), RoleType.SUPER_ADMIN.getName(), lastUsed);

		// retrieve only operators, who logged in more than a year ago
		OperatorFilter operatorFilter = new OperatorFilter();
		operatorFilter.setLastLoginBefore(KernelTestHelper.yearsAndDaysInPast(1, 0));
		operatorFilter.setOffset(0);
		operatorFilter.setFetchLimit(2);

		// fetch first page (contains 2 items)
		OrderInput orderInput = new OrderInput("certSN", true);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		List<OperatorDto> operators = kernelManagementWs.getOperators(operatorFilter, orderInput, paginationHolder);
		assertEquals("Wrong list size on page1", 2, operators.size());
		assertEquals("Wrong first operator on page1", operatorName0, operators.get(0).getName());
		assertEquals("Wrong second operator on page1", operatorName1, operators.get(1).getName());
		assertNotNull("paginationHolder.value must not be null on page1", paginationHolder.value);
		RangeResult returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null on page1", returnedRange);
		assertTrue("returned isMoreExist is wrong on page1", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong on page1", operatorFilter.getOffset(), returnedRange.getFrom().intValue());
		assertEquals("returned from is wrong on page1", operatorFilter.getFetchLimit(), returnedRange.getLimit().intValue());

		// fetch second page (contains 2 items)
		operatorFilter.setOffset(2);
		operatorFilter.setFetchLimit(2);
		operators = kernelManagementWs.getOperators(operatorFilter, orderInput, paginationHolder);
		assertEquals("Wrong list size on page2", 2, operators.size());
		assertEquals("Wrong first operator on page2", operatorName2, operators.get(0).getName());
		assertEquals("Wrong second operator on page2", operatorName3, operators.get(1).getName());
		assertNotNull("paginationHolder.value must not be null on page2", paginationHolder.value);
		returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null on page2", returnedRange);
		assertTrue("returned isMoreExist is wrong on page2", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong on page2", operatorFilter.getOffset(), returnedRange.getFrom().intValue());
		assertEquals("returned from is wrong on page2", operatorFilter.getFetchLimit(), returnedRange.getLimit().intValue());

		// fetch third page (contains 1 item)
		operatorFilter.setOffset(4);
		operatorFilter.setFetchLimit(2);
		operators = kernelManagementWs.getOperators(operatorFilter, orderInput, paginationHolder);
		assertEquals("Wrong list size on page3", 1, operators.size());
		assertEquals("Wrong first operator on page3", operatorName4, operators.get(0).getName());
		assertNotNull("paginationHolder.value must not be null on page3", paginationHolder.value);
		returnedRange = paginationHolder.value.getRange();
		assertNotNull("returnedRange must not be null on page3", returnedRange);
		assertFalse("returned isMoreExist is wrong on page3", returnedRange.isMoreExist());
		assertEquals("returned limit is wrong on page3", operatorFilter.getOffset(), returnedRange.getFrom().intValue());
		assertEquals("returned from is wrong on page3", operatorFilter.getFetchLimit(), returnedRange.getLimit().intValue());
	}

	@Test
	public void addTextResourcesKey_ModuleIdInvalid() {
		String moduleId = "unknownModuleId";
		try {
			kernelManagementWs.addTextResourcesKey(moduleId, "de", "myKey", "myValue");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid moduleId: unknownModuleId", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_TextResourceNotFound() throws Exception {
		String language = "en";
		addKernelTextResourceToDb("myKey", "myValue", language);

		String textResourceDoesNotExistForThisLanguage = "de";
		try {
			kernelManagementWs.addTextResourcesKey(KernelModuleControl.ID, textResourceDoesNotExistForThisLanguage, "meinKey", "meinValue");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "Error, the text resource for given module ID and language was not found", e.getMessage());
		}

		// The test should not leave any traces in the database
		assertTrue("failed to delete text resource language",
				kernelManagementWs.deleteTextResourcesLanguage(KernelModuleControl.ID, language));
	}

	@Test
	public void addTextResourcesKey_success() throws Exception {
		String language = "en";
		addKernelTextResourceToDb("myKey", "myValue", language);

		assertTrue("failed to add text resource key",
				kernelManagementWs.addTextResourcesKey(KernelModuleControl.ID, language, "secondKey", "secondValue"));

		KernelTextResource textResourceInDb = dbTextResources.getTextResource(KernelModuleControl.ID, language, null);
		byte[] content = textResourceInDb.getContent();
		String expected = "myKey=myValue\r\nsecondKey=secondValue\r\n";
		assertEquals("content is wrong", expected, new String(content, StandardCharsets.UTF_8));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSMODIFY,
				String.valueOf(textResourceInDb.getId()), "TextResource changed: for moduleid: kernel, language: en",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// add another key-value pair
		assertTrue("failed to add text resource key",
				kernelManagementWs.addTextResourcesKey(KernelModuleControl.ID, language, "thirdKey", "thirdValue"));
		textResourceInDb = dbTextResources.getTextResource(KernelModuleControl.ID, language, null);
		content = textResourceInDb.getContent();
		expected = "myKey=myValue\r\nsecondKey=secondValue\r\nthirdKey=thirdValue\r\n";
		assertEquals("content is wrong", expected, new String(content, StandardCharsets.UTF_8));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSMODIFY,
				String.valueOf(textResourceInDb.getId()), "TextResource changed: for moduleid: kernel, language: en",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The test should not leave any traces in the database
		assertTrue("failed to delete text resource language",
				kernelManagementWs.deleteTextResourcesLanguage(KernelModuleControl.ID, language));
	}

	@Test
	public void addTextResourcesKey_success_LanguageIsNull() throws Exception {
		String language = null;
		addKernelTextResourceToDb("myKey", "myValue", language);

		assertTrue("failed to add text resource key",
				kernelManagementWs.addTextResourcesKey(KernelModuleControl.ID, language, "secondKey", "secondValue"));

		KernelTextResource textResourceInDb = dbTextResources.getTextResource(KernelModuleControl.ID, language, null);
		byte[] content = textResourceInDb.getContent();
		String expected = "myKey=myValue\r\nsecondKey=secondValue\r\n";
		assertEquals("content is wrong", expected, new String(content, StandardCharsets.UTF_8));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSMODIFY,
				String.valueOf(textResourceInDb.getId()), "TextResource changed: for moduleid: kernel, language: null",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// add another key-value pair
		assertTrue("failed to add text resource key",
				kernelManagementWs.addTextResourcesKey(KernelModuleControl.ID, language, "thirdKey", "thirdValue"));
		textResourceInDb = dbTextResources.getTextResource(KernelModuleControl.ID, language, null);
		content = textResourceInDb.getContent();
		expected = "myKey=myValue\r\nsecondKey=secondValue\r\nthirdKey=thirdValue\r\n";
		assertEquals("content is wrong", expected, new String(content, StandardCharsets.UTF_8));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSMODIFY,
				String.valueOf(textResourceInDb.getId()), "TextResource changed: for moduleid: kernel, language: null",
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The test should not leave any traces in the database
		// This call does not allow language=null (unknown reason!): kernelManagementWs.deleteTextResourcesLanguage(KernelModuleControl.ID, language);
		assertTrue("failed to delete text resource language",
				dbTextResources.removeDbTextResource(KernelModuleControl.ID, language, null, null));
	}

	@Test
	public void addOperator_masterTenant_withRoleId_success() throws KernelManagementWSFault {

		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		String operatorName = "addOperator_masterTenant_withRoleId";
		KernelOperator masterOperator = createOperator(operatorName, RoleType.SUPER_ADMIN.getValue(), null);
		assertTrue("failed to add operator", kernelManagementWs.addOperator(masterOperator));

		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		em.clear();

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(masterOperator, operatorCertificate);

		tenantCtx.switchTenant(subTenant.getId());
		KernelX509Certificate certResultForSubTenant = x509CertificateLogic.getOperatorCertificate(operatorName);
		assertNull("sub-tenant must not be able to access operator certificate from master-tenant",
				certResultForSubTenant);

		// let other test to use master-tenant as initial version
		tenantCtx.switchTenant(masterTenant.getKsTenantId());

		// Verify the audit. The cert's serial number is a timestamp (yyMMddhhmmss). We will only verify the date part.
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSADD,
				operatorName, Pattern.compile("certSN=" + currentDate + "\\d*,issuerDN=CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE,subjectDN=CN=" + operatorName + ",UID="),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void addOperator_masterTenant_withRoleName_success() throws KernelManagementWSFault {

		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		String operatorName = "addOperator_masterTenant_withRoleName";
		KernelOperator masterOperator = createOperator(operatorName, null, RoleType.SUPER_ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(masterOperator));

		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		em.clear();

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(masterOperator, operatorCertificate);

		tenantCtx.switchTenant(subTenant.getId());
		KernelX509Certificate certResultForSubTenant = x509CertificateLogic.getOperatorCertificate(operatorName);
		assertNull("sub-tenant must not be able to access operator certificate from master-tenant",
				certResultForSubTenant);

		// let other test to use master-tenant as initial version
		tenantCtx.switchTenant(masterTenant.getKsTenantId());

		// Verify the audit. The cert's serial number is a timestamp (yyMMddhhmmss). We will only verify the date part.
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSADD,
				operatorName, Pattern.compile("certSN=" + currentDate + "\\d*,issuerDN=CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE,subjectDN=CN=" + operatorName + ",UID="),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void addOperator_subTenant_withRoleId_success() throws KernelTenantException, KernelManagementWSFault {

		tenantCtx.initTenantLight((UUID) null);
		assertTrue("only master-tenant is able to create a new tenant", tenantCtx.isCurrentTenantMaster());

		String tenantLoginId = "subTenantWithRoleIdSuccess";
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		assertTrue("add tenant failed", kernelManagementWs.addTenant(kernelTenantParam));
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		UUID ks_tenantId = kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId);
		tenantCtx.switchTenant(ks_tenantId);
		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		String operatorName = "subTenantWithRoleIdSuccessOperator";
		KernelOperator operator = createOperator(operatorName, RoleType.ADMIN.getValue(), null);
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));

		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		em.clear();

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operator, operatorCertificate);

        // Verify the audit. The cert's serial number is a timestamp (yyMMddhhmmss). We will only verify the date part.
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSADD,
				operatorName, Pattern.compile("certSN=" + currentDate + "\\d*,issuerDN=CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE,subjectDN=CN=" + operatorName + ",UID="),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		tenantCtx.switchTenant(masterTenant.getKsTenantId());
		KernelX509Certificate certResultForMasterTenant = x509CertificateLogic.getOperatorCertificate(operatorName);
		assertNull("master-tenant must not be able to access operator certificate from sub-tenant",
				certResultForMasterTenant);
	}

	@Test
	public void addOperator_subTenant_withRoleName_success() throws KernelTenantException, KernelManagementWSFault {

		tenantCtx.initTenantLight((UUID) null);
		assertTrue("only master-tenant is able to create a new tenant", tenantCtx.isCurrentTenantMaster());

		String tenantLoginId = "subTenantWithRoleNameSuccess";
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		assertTrue("add tenant failed", kernelManagementWs.addTenant(kernelTenantParam));
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		UUID ks_tenantId = kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId);
		tenantCtx.switchTenant(ks_tenantId);
		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		String operatorName = "subTenantWithRoleNameSuccessOperator";
		KernelOperator operator = createOperator(operatorName, null, RoleType.ADMIN.getName());
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));

		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		em.clear();

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operator, operatorCertificate);

        // Verify the audit. The cert's serial number is a timestamp (yyMMddhhmmss). We will only verify the date part.
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSADD,
				operatorName, Pattern.compile("certSN=" + currentDate + "\\d*,issuerDN=CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE,subjectDN=CN=" + operatorName + ",UID="),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		tenantCtx.switchTenant(masterTenant.getKsTenantId());
		KernelX509Certificate certResultForMasterTenant = x509CertificateLogic.getOperatorCertificate(operatorName);
		assertNull("master-tenant must not be able to access operator certificate from sub-tenant",
				certResultForMasterTenant);
	}

	@Test
	public void addOperator_masterTenant_withRoleName_wrongSignerKey() {

		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		String operatorName = "addOperator_masterTenant_withRoleName_wrongSignerKey";
		KernelOperator operatorWithWrongSignerKey = createOperator(operatorName, null, RoleType.SUPER_ADMIN.getName());
		operatorWithWrongSignerKey.setSignerKeyPass("wrongSignerPass");
		try {
			kernelManagementWs.addOperator(operatorWithWrongSignerKey);
			fail("exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ADD_OPERATOR_FAILED, e.getErrorCode());
			assertEquals("wrong error message",
					"Error, creating operator failed: Failed to create ssl client certificate: Unable to decrypt PrivateKey! iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo$1: Error decrypting private key: javax.crypto.BadPaddingException: Invalid PKCS#5 padding length: 83",
					e.getMessage());
		}
	}

	@Test
	public void addOperator_subTenant_invalidRoleId() throws KernelTenantException, KernelManagementWSFault {

		tenantCtx.initTenantLight((UUID) null);
		assertTrue("only master-tenant is able to create a new tenant", tenantCtx.isCurrentTenantMaster());

		String tenantLoginId = "subTenantInvalidRoleId";
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		assertTrue("add tenant failed", kernelManagementWs.addTenant(kernelTenantParam));
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		UUID ks_tenantId = kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId);
		tenantCtx.switchTenant(ks_tenantId);
		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		Integer notExistingRoleId = 5;
		KernelOperator operator = createOperator(OPERATOR_NAME, notExistingRoleId, null);

		try {
			kernelManagementWs.addOperator(operator);
			fail("exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ROLE_ID_OR_ROLE_NAME, e.getErrorCode());
			assertEquals("wrong error message",
					"Role not found for provided roleName or roleId. RoleId is optional and must be between 1 and 4.",
					e.getMessage());
		} finally {
			tenantCtx.switchTenant(masterTenant.getKsTenantId());
		}
	}

	@Test
	public void addOperator_subTenant_invalidRoleName() throws KernelTenantException, KernelManagementWSFault {

		tenantCtx.initTenantLight((UUID) null);
		assertTrue("only master-tenant is able to create a new tenant", tenantCtx.isCurrentTenantMaster());

		String tenantLoginId = "subTenantInvalidRoleName";
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		assertTrue("add tenant failed", kernelManagementWs.addTenant(kernelTenantParam));
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		UUID ks_tenantId = kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId);
		tenantCtx.switchTenant(ks_tenantId);
		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		String notExistingRoleName = "unknownRoleName";
		KernelOperator operator = createOperator(OPERATOR_NAME, null, notExistingRoleName);

		try {
			kernelManagementWs.addOperator(operator);
			fail("exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ROLE_ID_OR_ROLE_NAME, e.getErrorCode());
			assertEquals("wrong error message",
					"Role not found for provided roleName or roleId. RoleId is optional and must be between 1 and 4.",
					e.getMessage());
		} finally {
			tenantCtx.switchTenant(masterTenant.getKsTenantId());
		}
	}

	@Test
	public void addOperatorRequest_EmptyParam() throws Exception {
		try {
			kernelManagementWs.addOperatorRequest(null);
			fail("An exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code of exception", ErrorCodes.MISSING_PARAMETER, e.getErrorCode() );
		} catch (Exception e) {
			fail("KernelManagementWSFault exception expected");
		}
	}

	@Test
	public void addOperatorRequest() throws Exception {

		final String currSubTenantOperatorName = "testSubTenantOperator";
		String newSubTenantOperatorName = "testSubTenantOperatorFromRequest";
		String newSubTenantOperatorName2 = "testSubTenantOperatorFromRequest2";

		tenantCtx.initTenantLight((UUID)null);

		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(currSubTenantOperatorName, composeEmail(currSubTenantOperatorName));
		UUID subTenantId = kernelTenantRoleHelper.addTenant(kernelTenantOperator);
		assertTrue("after addTenant() tenant changed.", tenantCtx.isCurrentTenantMaster());

		KernelRole sysRole = null;
		String roleName = "ADMIN";

		tenantCtx.switchTenant(subTenantId);

		List<KernelRole> kernelRoleList = kernelRoleLogic.getKernelRolesByName(roleName);
		for(KernelRole role: kernelRoleList) {
			if(role.getKsTid().equals(subTenantId)) {
				sysRole = role;
				break;
			}
		}
		assertNotNull("Admin Role does not exist", sysRole);

		KernelX509Certificate operator = x509CertificateLogic.getOperatorCertificate(currSubTenantOperatorName);
		assertNotNull("KernelX509Certificate does not exist for the operator.", operator);
		kernelManagementWs.userSession = setUserSessionData(sysRole, operator);

		updateRolePermission(sysRole);

		KernelOperatorRequest operatorRequest = new KernelOperatorRequest();
		operatorRequest.setName(newSubTenantOperatorName);
		operatorRequest.setEmail(composeEmail(newSubTenantOperatorName));
		operatorRequest.setKeyPass("123456");
		operatorRequest.setRoleName(roleName);

		KernelOperatorRequest operatorRequest2 = new KernelOperatorRequest();
		operatorRequest2.setName(newSubTenantOperatorName2);
		operatorRequest2.setEmail(composeEmail(newSubTenantOperatorName2));
		operatorRequest2.setKeyPass("123456");
		operatorRequest2.setRoleName(roleName);
		
		//=== Add new Operator request ====
		assertTrue("current tenant must be sub-tenant.", tenantCtx.isSubTenant());
		try {
			boolean result = kernelManagementWs.addOperatorRequest(operatorRequest);
			assertTrue("test is still failing", result);
		}catch (Exception e) {
			fail("addOperatorRequest failed on sub-tenant scope: " + e.getMessage());
		}

		try {
			boolean result = kernelManagementWs.addOperatorRequest(operatorRequest2);
			assertTrue("test is still failing", result);
		}catch (Exception e) {
			fail("addOperatorRequest failed on sub-tenant scope: " + e.getMessage());
		}

		assertTrue("tenant switched!!", tenantCtx.isSubTenant());

		String filterWaiting = "(requestStatus=WAITING) and (ownerName=testSubTenantOperator*)";
		List<EventRequestDTO> resultList = null;
		try {
			resultList  = kernelManagementWs.getEventRequests(filterWaiting, null, null, null);
			assertNotNull("certificate can not found!", resultList);
		} catch (KernelManagementWSFault e) {
			fail("KernelEventRequest table does not have a data: " + e.getMessage());
		}
		EventRequestDTO eventRequestDTO = resultList.get(0);
		EventRequestDTO eventRequestDTO2 = resultList.get(1);
		
		List<String> emails = resultList.stream().map(EventRequestDTO::getDetails).map(EventRequestDetails::getEmail).collect(Collectors.toList());
	
		assertTrue("E-mail does not match.", emails.contains(composeEmail(newSubTenantOperatorName2)));
		assertTrue("E-mail does not match.", emails.contains(composeEmail(newSubTenantOperatorName)));
		
		assertEquals("Operator Name does not match.",currSubTenantOperatorName, eventRequestDTO.getOwnerName());

		//=== Reject Operator request ====
		tenantCtx.initTenantLight((UUID)null);
		assertTrue("current tenant must be master tenant.", !tenantCtx.isSubTenant());
		String rejectReason = "Test reject reason 123";
		try {
			boolean result = kernelManagementWs.updateEventRequestStatus(eventRequestDTO.getId().toString(),
					EventRequestStatus.REJECTED.toString(), "123456", rejectReason);
			assertTrue("test is still failing", result);
		} catch (Exception e) {
			fail("updateEventRequesrStatus failed on sub-tenant scope: " + e.getMessage());
		}

		try {
			resultList  = kernelManagementWs.getEventRequests("(requestId="+eventRequestDTO.getId().toString()+")", null, null, null);
			assertNotNull("certificate can not found!", resultList);
		} catch (KernelManagementWSFault e) {
			fail("KernelEventRequest table does not have a data: " + e.getMessage());
		}
		eventRequestDTO = resultList.get(0);
		assertEquals("Kernel Event Request status is invalid", EventRequestStatus.REJECTED, eventRequestDTO.getStatus());
		assertEquals("Reject reason of Kernel Event Request status is invalid", rejectReason, eventRequestDTO.getDetails().getRejectReason());

		//=== Approve Operator request ====
		tenantCtx.initTenantLight((UUID)null);
		assertTrue("current tenant must be master tenant.", !tenantCtx.isSubTenant());

		try {
			boolean result = kernelManagementWs.updateEventRequestStatus(eventRequestDTO.getId().toString(),
					EventRequestStatus.APPROVED.toString(), "123456", null);
			assertTrue("test is still failing", result);
		} catch (Exception e) {
			fail("updateEventRequesrStatus failed on sub-tenant scope: " + e.getMessage());
		}

		try {
			boolean result = kernelManagementWs.updateEventRequestStatus(eventRequestDTO2.getId().toString(),
					EventRequestStatus.APPROVED.toString(), "123456", null);
			assertTrue("test is still failing", result);
		} catch (Exception e) {
			fail("updateEventRequesrStatus failed on sub-tenant scope: " + e.getMessage());
		}
		
		try {
			resultList  = kernelManagementWs.getEventRequests("(requestId="+eventRequestDTO.getId().toString()+")", null, null, null);
			assertNotNull("certificate can not found!", resultList);
		} catch (KernelManagementWSFault e) {
			fail("KernelEventRequest table does not have a data: " + e.getMessage());
		}
		eventRequestDTO = resultList.get(0);
		assertEquals("Kernel Event Request status is invalid", EventRequestStatus.APPROVED, eventRequestDTO.getStatus());
		assertNull(eventRequestDTO.getDetails().getRejectReason());

		KernelX509Certificate cert  = x509CertificateLogic.getOperatorCertificate(newSubTenantOperatorName);
		assertNull(cert);

		tenantCtx.switchTenant(subTenantId);
		cert  = x509CertificateLogic.getOperatorCertificate(newSubTenantOperatorName);
		assertNotNull(cert);
		assertEquals("New Operator was not created from Event Request",  newSubTenantOperatorName, cert.getName());
		
		// == Test Range/Order ==
		RangeInput rangeInput = new RangeInput(0, 2);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		try {
			resultList  = kernelManagementWs.getEventRequests("(requestStatus=APPROVED)", rangeInput, null, paginationHolder);
			assertNotNull("certificate can not found!", resultList);
			assertNotNull(resultList);
			assertEquals(rangeInput.getLimit().intValue(), resultList.size());
			
			assertNotNull(paginationHolder.value);
			assertNotNull(paginationHolder.value.getRange());
			assertTrue(paginationHolder.value.getRange().getLimit() == rangeInput.getLimit());
			assertTrue(paginationHolder.value.getRange().getFrom() == rangeInput.getFrom());
		} catch (KernelManagementWSFault e) {
			fail("KernelEventRequest table does not have a data: " + e.getMessage());
		}
		
		OrderInput orderInput = new OrderInput("requestId", false);
		try {
			resultList  = kernelManagementWs.getEventRequests("(requestStatus=APPROVED)", rangeInput, orderInput, paginationHolder);
			assertNotNull(resultList);
			assertEquals(rangeInput.getLimit().intValue(), resultList.size());
			
			assertNotNull(paginationHolder.value);
			assertNotNull(paginationHolder.value.getOrder());
			assertTrue(paginationHolder.value.getOrder().getField() == orderInput.getField());
			assertTrue(paginationHolder.value.getOrder().isAscending() == orderInput.isAscending());
		} catch (KernelManagementWSFault e) {
			fail("KernelEventRequest table does not have a data: " + e.getMessage());
		}
	}

	protected String composeEmail(String operatorName) {
		return operatorName+"@kobil.com";
	};

	private UserSession setUserSessionData(KernelRole sysRole, KernelX509Certificate subTenantOperator) {
		userSession.setCommonName(sysRole.getRole());
		userSession.setRole(sysRole);
		//Set operatorNmae to find certificate
		userSession.setOperator(subTenantOperator);
		return userSession;
	}

	@Test
	public void addRenewCerticicateRequest_master_success() throws Exception {
		UUID masterTenantId = masterTenant.getKsTenantId();
		tenantCtx.switchTenant(masterTenantId);

		KernelRole sysRole = getKernelRoleForTenant(KernelRoles.SUPER_ADMIN, masterTenantId);

		KernelX509Certificate operator = superadmin_kernel;
		assertNotNull("operator must not be null", operator);
		kernelManagementWs.userSession = setUserSessionData(sysRole, operator);

		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());
		boolean lockOldCertificate = true;
		AddRenewEventRequestParams requestParams = createAddRenewEventRequestParams(operator, lockOldCertificate);
		assertTrue("SOAP method failed", kernelManagementWs.addRenewCerticicateRequest(requestParams));
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());

		EventRequestDTO eventRequestDTO = getMatchingEventRequest("(ownerName=" + operator.getName() + ")");

		verifyAddRenewCerticicateRequestResult(operator.getName(), masterTenantId, operator, lockOldCertificate,
				eventRequestDTO);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				eventRequestDTO.getType().name(), String.format("Event request[ID=%s,TYPE=%s] was added.",
						eventRequestDTO.getId(), eventRequestDTO.getType()),
				KernelModuleControl.ID, sysRole.getRole(), sysRole.getId(), null);
	}

	@Test
	public void addRenewCerticicateRequest_subTenant_success() throws Exception {
		tenantCtx.initTenantLight((UUID) null);
		final String subTenantOperatorName = "renewCert";
		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(subTenantOperatorName,
				composeEmail(subTenantOperatorName));
		UUID subTenantId = kernelTenantRoleHelper.addTenant(kernelTenantOperator);
		assertTrue("tenant changed after addTenant", tenantCtx.isCurrentTenantMaster());
		UUID masterTenantId = tenantCtx.getKsTenantId();
		tenantCtx.switchTenant(subTenantId);

		KernelRole sysRole = getKernelRoleForTenant(KernelRoles.SUPER_ADMIN, subTenantId);

		KernelX509Certificate operator = x509CertificateLogic.getOperatorCertificate(subTenantOperatorName);
		assertNotNull("operator must not be null", operator);
		kernelManagementWs.userSession = setUserSessionData(sysRole, operator);

		updateRolePermission(sysRole);

		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());
		boolean lockOldCertificate = true;
		AddRenewEventRequestParams requestParams = createAddRenewEventRequestParams(operator, lockOldCertificate);
		assertTrue("SOAP method failed", kernelManagementWs.addRenewCerticicateRequest(requestParams));
		assertTrue("current tenant must be sub-tenant", tenantCtx.isSubTenant());

		EventRequestDTO eventRequestDTO = getMatchingEventRequest("(ownerName=" + operator.getName() + ")");

		verifyAddRenewCerticicateRequestResult(subTenantOperatorName, masterTenantId, operator, lockOldCertificate,
				eventRequestDTO);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				eventRequestDTO.getType().name(), String.format("Event request[ID=%s,TYPE=%s] was added.",
						eventRequestDTO.getId(), eventRequestDTO.getType()),
				KernelModuleControl.ID, sysRole.getRole(), sysRole.getId(), null);
	}

	/**
	 * A tenant can only apply for the renewal of his own certificates.
	 */
	@Test
	public void addRenewCerticicateRequest_permissionDenied() throws Exception {
		tenantCtx.initTenantLight((UUID) null);
		final String subTenantOperatorName = "renewCertNoPermission";
		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(subTenantOperatorName,
				composeEmail(subTenantOperatorName));
		UUID subTenantId = kernelTenantRoleHelper.addTenant(kernelTenantOperator);
		assertTrue("tenant changed after addTenant", tenantCtx.isCurrentTenantMaster());
		UUID masterTenantId = tenantCtx.getKsTenantId();
		tenantCtx.switchTenant(subTenantId);

		KernelRole sysRole = getKernelRoleForTenant(KernelRoles.SUPER_ADMIN, subTenantId);

		KernelX509Certificate operator = x509CertificateLogic.getOperatorCertificate(subTenantOperatorName);
		assertNotNull("operator must not be null", operator);
		kernelManagementWs.userSession = setUserSessionData(sysRole, operator);

		updateRolePermission(sysRole);

		tenantCtx.switchTenant(masterTenantId);
		assertTrue("current tenant must be master", tenantCtx.isCurrentTenantMaster());
		boolean lockOldCertificate = true;
		AddRenewEventRequestParams requestParams = createAddRenewEventRequestParams(operator, lockOldCertificate);
		try {
			kernelManagementWs.addRenewCerticicateRequest(requestParams);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "You don't have permission to renew Certificate from another tenant.",
					e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_certDoesNotExist() {
		// no matching certificate does exist
		KernelX509Certificate operator = new KernelX509Certificate();
		operator.setId(new KernelX509CertificatePK("not existing issuerDN", "123456"));

		boolean lockOldCertificate = true;
		AddRenewEventRequestParams requestParams = createAddRenewEventRequestParams(operator, lockOldCertificate);
		try {
			kernelManagementWs.addRenewCerticicateRequest(requestParams);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Operator certificate to be renewed does not exist.", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_runtimeException() {
		kernelManagementWs.eventRequestLogic = null; // this provokes a NullPointerException

		boolean lockOldCertificate = true;
		AddRenewEventRequestParams requestParams = createAddRenewEventRequestParams(superadmin_kernel,
				lockOldCertificate);
		try {
			kernelManagementWs.addRenewCerticicateRequest(requestParams);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, creating renew certificate request failed.", e.getMessage());
		}
	}

	@Test
	public void getEventRequests_testFilters() throws KernelManagementWSFault {
		kernelManagementWs.getEventRequests("(requestId=" + UUID.randomUUID().toString() + ")", null, null, null);
		kernelManagementWs.getEventRequests("(requestStatus=WAITING)", null, null, null);
		kernelManagementWs.getEventRequests("(requestType=TENANT_DEACTIVATE_REQUEST)", null, null, null);
		kernelManagementWs.getEventRequests("(createDate>2020-12-03 11:12:13)", null, null, null);
		kernelManagementWs.getEventRequests("(lastUpdate<2020-12-03 11:12:13)", null, null, null);
		kernelManagementWs.getEventRequests("(ownerName=spiderman)", null, null, null);
		kernelManagementWs.getEventRequests("(ownerTenantId=" + UUID.randomUUID().toString() + ")", null, null, null);
		kernelManagementWs.getEventRequests("(ownerTenantLoginId=spiderman)", null, null, null);
		kernelManagementWs.getEventRequests("(recipientTenantId=" + UUID.randomUUID().toString() + ")", null, null, null);
		kernelManagementWs.getEventRequests("(recipientTenantLoginId=spiderman)", null, null, null);

		try {
			kernelManagementWs.getEventRequests("(unexpected=whoAreYou?)", null, null, null);
			fail("Unexpected filters should fail...");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertTrue("Invalid filter string", e.getMessage().startsWith("Syntax error in "));
		}
	}
	
	@Test
	public void getPortalServices_NoPermission() throws Exception {
		String userLoginId = "getPortalServices_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getPortalServices();
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

	}
	
	@Test
	public void getPortalServices_success() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		portals = kernelManagementWs.getPortalServices();
		assertEquals("Unexpected portals size", 2, portals.size());
		assertTrue("Portals list does not contain correct data", portals.contains("portalId1"));
		assertTrue("Portals list does not contain correct data", portals.contains("portalId2"));
	}

	@Test
	public void getPortalService_NoPermission() throws Exception {
		String userLoginId = "getPortalService_NoPermission";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.getPortalService("any");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getPortalService_NoKernelConfigExists() throws Exception {
		PortalServiceParam portal = kernelManagementWs.getPortalService("any");
		assertNull("No portal service must be found.", portal);
	}

	@Test
	public void getPortalService_success_NoPermissionToSeeSecret() throws Exception {
		String userLoginId = "getPortalService_NoPermSeeSecret";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermissionToSeeSecret(userLoginId);

		List<String> portals = kernelManagementWs_WithoutPermission.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());

		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);

		PortalServiceParam portal1 = kernelManagementWs_WithoutPermission.getPortalService("portalId1");
		assertNotNull("Portal should NOT be null", portal1);
		assertEquals("Incorrect portal's id", "portalId1", portal1.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "", portal1.getSharedSecret()); // secret must be empty, because required permission is missing !
		assertEquals("Incorrect portal's comments", "comments1", portal1.getComments());

		PortalServiceParam portal2 = kernelManagementWs_WithoutPermission.getPortalService("portalId2");
		assertNotNull("Portal should NOT be null", portal2);
		assertEquals("Incorrect portal's id", "portalId2", portal2.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "", portal2.getSharedSecret()); // secret must be empty, because required permission is missing !
		assertEquals("Incorrect portal's comments", "comments2", portal2.getComments());

		assertNull("Portal MUST be null", kernelManagementWs_WithoutPermission.getPortalService("any"));
	}

	@Test
	public void getPortalService_success() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());

		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);

		PortalServiceParam portal1 = kernelManagementWs.getPortalService("portalId1");
		assertNotNull("Portal should NOT be null", portal1);
		assertEquals("Incorrect portal's id", "portalId1", portal1.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret1", portal1.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments1", portal1.getComments());

		PortalServiceParam portal2 = kernelManagementWs.getPortalService("portalId2");
		assertNotNull("Portal should NOT be null", portal2);
		assertEquals("Incorrect portal's id", "portalId2", portal2.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret2", portal2.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments2", portal2.getComments());

		assertNull("Portal MUST be null", kernelManagementWs.getPortalService("any"));
	}
	
	@Test
	public void addPortalService_NoPermission() throws Exception {
		String userLoginId = "addPortalService_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.addPortalService(new PortalServiceParam());
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

	}
	
	@Test
	public void addPortalService_validationFailed() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam(null, "sharedSecret", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be null.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam("portalId", null, "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be null.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam("", "sharedSercret", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be empty.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam("portalId", "", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be empty.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam(" ", "sharedSercret", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be empty.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam("portalId", "    ", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be empty.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam("?", "sharedSercret", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be empty.", e.getMessage());
		}
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam(" ? ", "sharedSercret", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "addPortalService: portalId and sharedSecret must not be empty.", e.getMessage());
		}
	}
	
	@Test
	public void addPortalService_maxPortals() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		portalServicesConfig.getPortals().put("portalId3", new PortalService("portalId3", "sharedSecret3", "comments3"));
		portalServicesConfig.getPortals().put("portalId4", new PortalService("portalId4", "sharedSecret4", "comments4"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		try {
			kernelManagementWs.addPortalService(new PortalServiceParam("addPortalService1", "sharedSecret", "comments"));
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PORTAL_EXCEEDS_MAX_COUNT_LICENCE, e.getErrorCode());
			assertEquals("Wrong error message", "Error, creating portal service failed cause of Licence max limit.", e.getMessage());
		}
	}
	
	@Test
	public void addPortalService_success() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs: portals=" + portals.toString(), portals.isEmpty());
		
		kernelManagementWs.addPortalService(new PortalServiceParam("addPortalService1", "sharedSecret", "comments"));
		
		PortalServiceParam portal = kernelManagementWs.getPortalService("addPortalService1");
		assertNotNull("Portal should NOT be null", portal);
		assertEquals("Incorrect portal's Id", "addPortalService1", portal.getPortalId());
		assertEquals("Incorrect portal's SharedSecret", "sharedSecret", portal.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments", portal.getComments());
		
	}
	
	@Test
	public void updatePortalService_NoPermission() throws Exception {
		String userLoginId = "updatePortalService_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.updatePortalService(new PortalServiceParam());
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}

	}

	@Test
	public void updatePortalService_nothingToUpdate() throws KernelManagementWSFault {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		String portalId = "notExistingPortalId";
		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam(portalId, "sharedSecret1updated", "comments1updated"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PORTAL_SERVICE_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message", "Portal-Service not found.", e.getMessage());
		}
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService(portalId));
	}
	
	@Test
	public void updatePortalService_notPresent() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		String portalId = "notExistingPortalId";
		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam(portalId, "sharedSecret1updated", "comments1updated"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PORTAL_SERVICE_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message", "Portal-Service not found.", e.getMessage());
		}
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService(portalId));
		assertNotNull("Portal must exist: portalId1", kernelManagementWs.getPortalService("portalId1"));
		assertNotNull("Portal must exist: portalId2", kernelManagementWs.getPortalService("portalId2"));
	}
	
	@Test
	public void updatePortalService_success() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		PortalServiceParam portal1 = kernelManagementWs.getPortalService("portalId1");
		assertNotNull("Portal should NOT be null", portal1);
		assertEquals("Incorrect portal's id", "portalId1", portal1.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret1", portal1.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments1", portal1.getComments());
		
		PortalServiceParam portal2 = kernelManagementWs.getPortalService("portalId2");
		assertNotNull("Portal should NOT be null", portal2);
		assertEquals("Incorrect portal's id", "portalId2", portal2.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret2", portal2.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments2", portal2.getComments());
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService("any"));
		
		kernelManagementWs.updatePortalService(new PortalServiceParam("portalId1", "sharedSecret1updated", "comments1updated"));
		
		PortalServiceParam portal1again = kernelManagementWs.getPortalService("portalId1");
		assertNotNull("Portal should NOT be null", portal1again);
		assertEquals("Incorrect portal's id", "portalId1", portal1again.getPortalId());
		assertEquals("Incorrect portal's sharedSecretUpdated", "sharedSecret1updated", portal1again.getSharedSecret());
		assertEquals("Incorrect portal's commentsUpdated", "comments1updated", portal1again.getComments());
		
		PortalServiceParam portal2again = kernelManagementWs.getPortalService("portalId2");
		assertNotNull("Portal should NOT be null", portal2again);
		assertEquals("Incorrect portal's id", "portalId2", portal2again.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret2", portal2again.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments2", portal2again.getComments());
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService("any"));
	}

	@Test
	public void updatePortalService_generalError() {
		kernelManagementWs.kernelConfigLogic = null; // this leads to a GENERAL_ERROR (NullPointerException)

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("portalId", "sharedSecret", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, updating Portal-Service failed.", e.getMessage());
		}
	}

	@Test
	public void deletePortalService_NoPermission() throws Exception {
		String userLoginId = "deletePortalService_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);

		try {
			kernelManagementWs_WithoutPermission.deletePortalService("any");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
	}
	
	@Test
	public void deletePortalService_nothingToRemove() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		try {
			kernelManagementWs.deletePortalService("any");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, deleting portal service failed.", e.getMessage());
		}
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService("newnewnew1"));
	}
	
	@Test
	public void deletePortalService_notPresent() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		try {
			kernelManagementWs.deletePortalService("other");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, deleting portal service failed.", e.getMessage());
		}
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService("newnewnew1"));
		assertNotNull("Portal must exist: portalId1", kernelManagementWs.getPortalService("portalId1"));
		assertNotNull("Portal must exist: portalId2", kernelManagementWs.getPortalService("portalId2"));
	}
	
	@Test
	public void deletePortalService_success() throws KernelManagementWSFault, JAXBException, DatabaseDecryptionException {
		List<String> portals = kernelManagementWs.getPortalServices();
		assertTrue("Portals should be empty before test runs", portals.isEmpty());
		
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		PortalServiceParam portal1 = kernelManagementWs.getPortalService("portalId1");
		assertNotNull("Portal should NOT be null", portal1);
		assertEquals("Incorrect portal's id", "portalId1", portal1.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret1", portal1.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments1", portal1.getComments());
		
		PortalServiceParam portal2 = kernelManagementWs.getPortalService("portalId2");
		assertNotNull("Portal should NOT be null", portal2);
		assertEquals("Incorrect portal's id", "portalId2", portal2.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret2", portal2.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments2", portal2.getComments());
		
		assertNull("Portal MUST be null", kernelManagementWs.getPortalService("any"));
		
		kernelManagementWs.deletePortalService("portalId1");
		
		assertNull("Portal MUST be null: portalId1", kernelManagementWs.getPortalService("portalId1"));
		assertEquals("Incorrect portals size", 1, kernelManagementWs.getPortalServices().size());
		
		PortalServiceParam portal2again = kernelManagementWs.getPortalService("portalId2");
		assertNotNull("Portal should NOT be null", portal2again);
		assertEquals("Incorrect portal's id", "portalId2", portal2again.getPortalId());
		assertEquals("Incorrect portal's sharedSecret", "sharedSecret2", portal2again.getSharedSecret());
		assertEquals("Incorrect portal's comments", "comments2", portal2again.getComments());
	}

	@Test
	public void editOperator_byRoleIdSuccess() throws KernelManagementWSFault, RoleCertificateLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann";
		String cn = operatorName;
		String email = "mustermann@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Edit Operator
		 */
		String newEmail = "max.mustermann@kobil.com";
		Integer newRoleId = 2;
		String newPwd = "654321";
		String confirmedNewPwd = newPwd;

		assertTrue("editOperator must return true",
				kernelManagementWs.editOperator(
						KernelManagementWsTest.createEditOperatorParam(operatorCertificate.getId().getIssuerDN(),
								new BigInteger(operatorCertificate.getId().getCertSN()), newEmail, newRoleId.toString(),
								keyPass, newPwd, confirmedNewPwd)));

		operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, newEmail, newRoleId, newPwd, false);

		AuditingTestUtils.verifyLastButTwoAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY, operatorName,
				"Old mail: [mustermann@kobil.com], New mail: [max.mustermann@kobil.com]", KernelModuleControl.ID, "IT-test", roleId, null);
		AuditingTestUtils.verifyLastButOneAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY, operatorName,
				"Old role: [null], New role: [ADMIN]", KernelModuleControl.ID, "IT-test", roleId, null);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY, operatorName,
				Pattern.compile("Password changed for Certificate CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE, "),
				KernelModuleControl.ID, "IT-test", roleId, null);
	}

	@Test
	public void editOperator_byRoleNameSuccess()
			throws KernelManagementWSFault, RoleCertificateLogicException, RolePermissionLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann2";
		String cn = operatorName;
		String email = "mustermann2@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Edit Operator
		 */
		String newEmail = "max.mustermann2@kobil.com";
		Integer newRoleId = 2;
		String newRoleName = kernelRoleLogic.getKernelRoleById(newRoleId.intValue()).getRole();
		String newPwd = "654321";
		String confirmedNewPwd = newPwd;

		assertTrue("editOperator must return true",
				kernelManagementWs.editOperator(
						KernelManagementWsTest.createEditOperatorParam(operatorCertificate.getId().getIssuerDN(),
								new BigInteger(operatorCertificate.getId().getCertSN()), newEmail, newRoleName, keyPass,
								newPwd, confirmedNewPwd)));

		operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, newEmail, newRoleId, newPwd, false);

		AuditingTestUtils.verifyLastButTwoAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY, operatorName,
				"Old mail: [mustermann2@kobil.com], New mail: [max.mustermann2@kobil.com]", KernelModuleControl.ID, "IT-test", roleId, null);
		AuditingTestUtils.verifyLastButOneAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY, operatorName,
				"Old role: [null], New role: [ADMIN]", KernelModuleControl.ID, "IT-test", roleId, null);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSMODIFY, operatorName,
				Pattern.compile("Password changed for Certificate CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE, "),
				KernelModuleControl.ID, "IT-test", roleId, null);
	}

	@Test
	public void editOperator_operatorCertificateDoesNotExist() {
		try {
			kernelManagementWs.editOperator(KernelManagementWsTest.createEditOperatorParam("ISSUER DN DOES NOT EXIST",
					new BigInteger("1"), "mustermann@kobil.com", "1", "123456", "654321", "654321"));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "operator certificate does not exist.", e.getMessage());
		}
	}

	@Test
	public void editOperator_operatorIsNotAllowedToUpdateHisOwnRole() {
		Integer newRoleId = 2;

		try {
			kernelManagementWs.editOperator(
					KernelManagementWsTest.createEditOperatorParam(userSession.getOperator().getId().getIssuerDN(),
							new BigInteger(userSession.getOperator().getId().getCertSN()), null, newRoleId.toString(),
							null, null, null));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message",
					"Changing the role of the operator [" + userSession.getCommonName()
							+ "] failed. It is not possible to change the role of your own current operator.",
					e.getMessage());
		}
	}

	@Test
	public void editOperator_roleNameDoesNotExist() throws RoleCertificateLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann3";
		String cn = operatorName;
		String email = "mustermann3@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Edit Operator
		 */
		String notExistingRoleName = "Not existing Role";
		try {
			kernelManagementWs.editOperator(KernelManagementWsTest.createEditOperatorParam(
					operatorCertificate.getId().getIssuerDN(), new BigInteger(operatorCertificate.getId().getCertSN()),
					null, notExistingRoleName, null, null, null));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, roleNumber not found.", e.getMessage());
		}
	}

	@Test
	public void editOperator_roleIdDoesNotExist() throws RoleCertificateLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann31";
		String cn = operatorName;
		String email = "mustermann31@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Edit Operator
		 */
		String notExistingRoleId = "7654";
		try {
			kernelManagementWs.editOperator(KernelManagementWsTest.createEditOperatorParam(
					operatorCertificate.getId().getIssuerDN(), new BigInteger(operatorCertificate.getId().getCertSN()),
					null, notExistingRoleId, null, null, null));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Role information not found.", e.getMessage());
		}
	}

	@Test
	public void editOperator_oldPasswordWrong() throws RoleCertificateLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann4";
		String cn = operatorName;
		String email = "mustermann4@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Edit Operator
		 */
		try {
			kernelManagementWs.editOperator(KernelManagementWsTest.createEditOperatorParam(
					operatorCertificate.getId().getIssuerDN(), new BigInteger(operatorCertificate.getId().getCertSN()),
					null, null, "wrong password", "654321", "654321"));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Could not change the certificates role, old password wrong",
					e.getMessage());
		}
	}

	@Test
	public void lockOperator_success() throws RoleCertificateLogicException, KernelManagementWSFault {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann5";
		String cn = operatorName;
		String email = "mustermann5@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Lock Operator
		 */
		assertTrue("lockOperator must return true", kernelManagementWs.lockOperator(
				operatorCertificate.getId().getIssuerDN(), new BigInteger(operatorCertificate.getId().getCertSN())));

		operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, true);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSLOCK, operatorName,
				Pattern.compile("CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE, "),
				KernelModuleControl.ID, "IT-test", roleId, null);
	}

	@Test
	public void lockOperator_operatorCertificateDoesNotExist() {
		try {
			kernelManagementWs.lockOperator("ISSUER DN DOES NOT EXIST", new BigInteger("1"));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "operator certificate does not exist.", e.getMessage());
		}
	}

	@Test
	public void lockOperator_operatorCertificateIsAlreadyLocked() throws RoleCertificateLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann6";
		String cn = operatorName;
		String email = "mustermann6@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		roleCertificateManager.changeCertificateBlocked(new X500Principal(operatorCertificate.getId().getIssuerDN()),
				new BigInteger(operatorCertificate.getId().getCertSN()), true);

		operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, true);

		/**
		 * Lock Operator
		 */
		try {
			kernelManagementWs.lockOperator(operatorCertificate.getId().getIssuerDN(),
					new BigInteger(operatorCertificate.getId().getCertSN()));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_ALREADY_LOCKED, e.getErrorCode());
			assertEquals(
					"wrong error message", "Operator certificate [issuerDn=" + operatorCertificate.getId().getIssuerDN()
							+ "; certSN=" + operatorCertificate.getId().getCertSN() + "] is already locked",
					e.getMessage());
		}
	}

	@Test
	public void lockOperator_operatorIsNotAllowedToLockHisOwnCertificate() {
		userSession.setCommonName(userSession.getOperator().getName());
		try {
			kernelManagementWs.lockOperator(userSession.getOperator().getId().getIssuerDN(),
					new BigInteger(userSession.getOperator().getId().getCertSN()));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "operator cannot lock his own certificate.", e.getMessage());
		}
	}

	@Test
	public void unlockOperator_success() throws RoleCertificateLogicException, KernelManagementWSFault {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann7";
		String cn = operatorName;
		String email = "mustermann7@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		roleCertificateManager.changeCertificateBlocked(new X500Principal(operatorCertificate.getId().getIssuerDN()),
				new BigInteger(operatorCertificate.getId().getCertSN()), true);

		operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, true);

		/**
		 * Unlock Operator
		 */
		assertTrue("unLockOperator must return true", kernelManagementWs.unLockOperator(
				operatorCertificate.getId().getIssuerDN(), new BigInteger(operatorCertificate.getId().getCertSN())));

		operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSOPERATOR, KernelAuditingAction.SSMSUNLOCK, operatorName,
				Pattern.compile("CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE, "),
				KernelModuleControl.ID, "IT-test", roleId, null);
	}

	@Test
	public void unlockOperator_operatorCertificateDoesNotExist() {
		try {
			kernelManagementWs.unLockOperator("ISSUER DN DOES NOT EXIST", new BigInteger("1"));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "operator certificate does not exist.", e.getMessage());
		}
	}

	@Test
	public void unlockOperator_operatorCertificateIsAlreadyUnlocked() throws RoleCertificateLogicException {
		/**
		 * Add Operator
		 */
		String operatorName = "Mustermann8";
		String cn = operatorName;
		String email = "mustermann8@kobil.com";
		Integer roleId = 1;
		String keyPass = "123456";
		String signerKeyPass = "123456";

		CertificateDataObject cerDataObject = createCertificateDataObject(operatorName, cn, email, roleId, keyPass,
				signerKeyPass);

		roleCertificateManager.addCertificate(cerDataObject);

		KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		verifyOperatorCertificate(operatorCertificate, operatorName, email, roleId, keyPass, false);

		/**
		 * Unlock Operator
		 */
		try {
			kernelManagementWs.unLockOperator(operatorCertificate.getId().getIssuerDN(),
					new BigInteger(operatorCertificate.getId().getCertSN()));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_ALREADY_UNLOCKED, e.getErrorCode());
			assertEquals(
					"wrong error message", "Operator certificate [issuerDn=" + operatorCertificate.getId().getIssuerDN()
							+ "; certSN=" + operatorCertificate.getId().getCertSN() + "] is already unlocked",
					e.getMessage());
		}
	}

	@Test
	public void exportRolePermissions_runtimeException() {
		kernelManagementWs.rolePermissionLogic = null; // this provokes a NullPointerException

		try {
			kernelManagementWs.exportRolePermissions();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, creating role permission XML data failed.", e.getMessage());
		}
	}

	@Test
	public void exportRolePermissions_success() throws KernelManagementWSFault {
		// delete the IAM permissions which are added to the role / permission cache during test setup of this class
		deleteIamPermissionsForOperator();

		byte[] rolePermissions = kernelManagementWs.exportRolePermissions();
		assertNotNull("role permissions must not be null", rolePermissions);

		ByteArrayInputStream rolePermissionIs = new ByteArrayInputStream(rolePermissions);
		Object[] objs = new Object[] { rolePermissionIs };
		Class<?>[] parameterTypes = new Class<?>[] { InputStream.class };
		RolePermissionsXml rolePermissionsXmlFromResult = (RolePermissionsXml) ReflectionUtils
				.invokeMethod(rolePermissionLogic, "readPermissionXml", objs, parameterTypes);

		verifyRolePermissions(rolePermissionsXmlFromResult.getRolePermission());
	}

	@Test
	public void addRolePermissions_permissionDoesNotExist() {
		try {
			kernelManagementWs.addRolePermissions("permissionDoesNotExist", RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, permission hasn't matched any current permission information",
					e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_roleDoesNotExist() {
		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW, "roleDoesNotExist");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, roleName hasn't matched any role number", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_roleIsNotActive() throws RolePermissionLogicException {
		String roleName = "myRole";
		kernelRoleLogic.addRole(roleName, false, false, true);

		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD, roleName);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ROLE_PERMISSION_ADD_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to add role permission.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_rolePermissionAlreadyExist() throws KernelManagementWSFault {
		assertTrue("kernel role permission must be added", kernelManagementWs
				.addRolePermissions(KernelPermissions.S_SSMS_OPERATOR_MANAGE, RoleType.REVIEWER.getName()));

		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_OPERATOR_MANAGE,
					RoleType.REVIEWER.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ROLE_PERMISSION_ADD_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to add role permission.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_runtimeException() {
		kernelManagementWs.rolePermissionLogic = null; // this provokes a NullPointerException

		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD,
					RoleType.REVIEWER.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to add role permission.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_success() throws RolePermissionLogicException, KernelManagementWSFault {
		assertNull("kernel role permission must not exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD));

		assertTrue("kernel role permission must be added", kernelManagementWs
				.addRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD, RoleType.REVIEWER.getName()));

		assertNotNull("kernel role permission must exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD));
	}

	/**
	 * MUL-1464: The permission S_SSMS_USER_VIEW is deprecated. Nevertheless the SOAP method 'addRolePermissions' accepts this permission as a parameter
	 * but put's the new permission S_KERNEL_USER_VIEW to the database.  
	 */
	@Test
	public void addRolePermissions_forDeprecatedPermissionS_SSMS_USER_VIEW_success()
			throws RolePermissionLogicException, KernelManagementWSFault {
		assertNull("kernel role permission must not exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_USER_VIEW));

		assertNull("kernel role permission must not exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_KERNEL_USER_VIEW));

		assertTrue("kernel role permission must be added",
				kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_USER_VIEW, RoleType.REVIEWER.getName()));

		assertNull("kernel role permission must not exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_USER_VIEW));

		assertNotNull("kernel role permission must exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_KERNEL_USER_VIEW));
	}

	/**
	 * MUL-1464: The permission S_SSMS_ADVANCED_SETTINGS_VIEW is deprecated. Nevertheless the SOAP method 'addRolePermissions' accepts this permission as a parameter
	 * but put's the new permissions S_KERNEL_ADVANCED_SETTINGS_VIEW, S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS and S_SOM_ADVANCED_SETTINGS to the database.   
	 */
	@Test
	public void addRolePermissions_forDeprecatedPermissionS_SSMS_ADVANCED_SETTINGS_VIEW_success()
			throws RolePermissionLogicException, KernelManagementWSFault {
		assertNull("kernel role permission must not exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW));

		verifyRolePermissionsDoNotExist(RoleType.REVIEWER.getValue(), KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				KernelManagementWs.S_ASM_ADVANCED_SETTINGS, KernelManagementWs.S_PAM_ADVANCED_SETTINGS,
				KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS, KernelManagementWs.S_SOM_ADVANCED_SETTINGS);

		assertTrue("kernel role permission must be added", kernelManagementWs
				.addRolePermissions(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW, RoleType.REVIEWER.getName()));

		assertNull("kernel role permission must not exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW));

		verifyRolePermissionsDoesExist(RoleType.REVIEWER.getValue(), KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				KernelManagementWs.S_ASM_ADVANCED_SETTINGS, KernelManagementWs.S_PAM_ADVANCED_SETTINGS,
				KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS, KernelManagementWs.S_SOM_ADVANCED_SETTINGS);
	}

	@Test
	public void deleteRolePermissions_permissionDoesNotExist() {
		try {
			kernelManagementWs.deleteRolePermissions("not existing permission", RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, permission hasn't matched any current permission information",
					e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_roleDoesNotExist() {
		try {
			kernelManagementWs.deleteRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD,
					"not existing role");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, roleName hasn't matched any role number", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_runtimeException() {
		kernelManagementWs.rolePermissionLogic = null; // this provokes a NullPointerException

		try {
			kernelManagementWs.deleteRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD,
					RoleType.REVIEWER.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to delete role permission.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_success() throws KernelManagementWSFault, RolePermissionLogicException {
		assertTrue("kernel role permission must be added", kernelManagementWs
				.addRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD, RoleType.REVIEWER.getName()));

		assertNotNull("kernel role permission must exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD));

		assertTrue("kernel role permission must be deleted", kernelManagementWs
				.deleteRolePermissions(KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD, RoleType.REVIEWER.getName()));

		assertNull("kernel role permission must not exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD));
	}

	/**
	 * MUL-1464: The permission S_SSMS_USER_VIEW is deprecated. Nevertheless the SOAP method 'deleteRolePermissions' accepts this permission as a parameter
	 * but deletes the new permission S_KERNEL_USER_VIEW from the database.
	 */
	@Test
	public void deleteRolePermissions_forDeprecatedPermissionS_SSMS_USER_VIEW_success()
			throws RolePermissionLogicException, KernelManagementWSFault {
		List<KernelRolePermissionPK> kernelRolePermissionPKs = Collections.singletonList(
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelPermissions.S_SSMS_USER_VIEW));
		Set<Integer> result = rolePermissionLogic.addRolePermissions(kernelRolePermissionPKs);
		assertNotNull("kernel role permission must be added", result);
		assertTrue("kernel role permission must be added", result.contains(RoleType.HELPDESK.getValue()));

		kernelRolePermissionPKs = Collections.singletonList(
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelPermissions.S_KERNEL_USER_VIEW));
		result = rolePermissionLogic.addRolePermissions(kernelRolePermissionPKs);
		assertNotNull("kernel role permission must be added", result);
		assertTrue("kernel role permission must be added", result.contains(RoleType.HELPDESK.getValue()));

		assertNotNull("kernel role permission must exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.HELPDESK.getValue(), KernelPermissions.S_SSMS_USER_VIEW));

		assertNotNull("kernel role permission must exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.HELPDESK.getValue(), KernelPermissions.S_KERNEL_USER_VIEW));

		assertTrue("kernel role permission must be deleted", kernelManagementWs
				.deleteRolePermissions(KernelPermissions.S_SSMS_USER_VIEW, RoleType.HELPDESK.getName()));

		assertNotNull("kernel role permission must exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.HELPDESK.getValue(), KernelPermissions.S_SSMS_USER_VIEW));

		assertNull("kernel role permission must not exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.HELPDESK.getValue(), KernelPermissions.S_KERNEL_USER_VIEW));
	}

	/**
	 * MUL-1464: The permission S_SSMS_ADVANCED_SETTINGS_VIEW is deprecated. Nevertheless the SOAP method 'deleteRolePermissions' accepts this permission as a parameter
	 * but deletes the new permissions S_KERNEL_ADVANCED_SETTINGS_VIEW, S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS and S_SOM_ADVANCED_SETTINGS from the database.  
	 */
	@Test
	public void deleteRolePermissions_forDeprecatedPermissionS_SSMS_ADVANCED_SETTINGS_VIEW_success()
			throws RolePermissionLogicException, KernelManagementWSFault {
		List<KernelRolePermissionPK> kernelRolePermissionPKs = Arrays.asList(
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW),
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW),
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelManagementWs.S_ASM_ADVANCED_SETTINGS),
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelManagementWs.S_PAM_ADVANCED_SETTINGS),
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS),
				new KernelRolePermissionPK(RoleType.HELPDESK.getValue(), KernelManagementWs.S_SOM_ADVANCED_SETTINGS));
		Set<Integer> result = rolePermissionLogic.addRolePermissions(kernelRolePermissionPKs);
		assertNotNull("kernel role permissions must be added", result);
		assertTrue("kernel role permissions must be added", result.contains(RoleType.HELPDESK.getValue()));

		verifyRolePermissionsDoesExist(RoleType.HELPDESK.getValue(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW,
				KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW, KernelManagementWs.S_ASM_ADVANCED_SETTINGS,
				KernelManagementWs.S_PAM_ADVANCED_SETTINGS, KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS,
				KernelManagementWs.S_SOM_ADVANCED_SETTINGS);

		assertTrue("kernel role permission must be deleted", kernelManagementWs
				.deleteRolePermissions(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW, RoleType.HELPDESK.getName()));

		assertNotNull("kernel role permission must exist", rolePermissionLogic.getKernelRolePermission(
				RoleType.HELPDESK.getValue(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW));

		verifyRolePermissionsDoNotExist(RoleType.HELPDESK.getValue(), KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				KernelManagementWs.S_ASM_ADVANCED_SETTINGS, KernelManagementWs.S_PAM_ADVANCED_SETTINGS,
				KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS, KernelManagementWs.S_SOM_ADVANCED_SETTINGS);
	}

	@Test
	public void importRolePermissions_rolePermissionsWithNullValueForPermission() throws JAXBException {
		RolePermissionAssignmentXml nullPermissionAssignment = prepareRolePermissionAssignmentXml(
				RoleType.REVIEWER.getName(), true, null);

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(nullPermissionAssignment);

		try {
			kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Error, rolePermissions contains invalid permission (null or empty).",
					e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_rolePermissionsWithEmptyValueForPermission() throws JAXBException {
		RolePermissionAssignmentXml nullPermissionAssignment = prepareRolePermissionAssignmentXml(
				RoleType.REVIEWER.getName(), true, "");

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(nullPermissionAssignment);

		try {
			kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Error, rolePermissions contains invalid permission (null or empty).",
					e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_unknownPermission()
			throws JAXBException, KernelManagementWSFault, RolePermissionLogicException {
		String unknownPermission = "UNKNOWN";
		RolePermissionAssignmentXml unknownPermissionAssignmentXml = prepareRolePermissionAssignmentXml(
				RoleType.REVIEWER.getName(), true, unknownPermission);

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(unknownPermissionAssignmentXml);

		kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(RoleType.REVIEWER.getValue(), unknownPermission));
	}

	@Test
	public void importRolePermissions_runtimeException() throws JAXBException {
		kernelManagementWs.rolePermissionLogic = null; // this provokes a NullPointerException

		RolePermissionAssignmentXml licenceUploadPermissionAssignment = prepareRolePermissionAssignmentXml(
				RoleType.REVIEWER.getName(), true, KernelPermissions.S_SSMS_LICENCE_UPLOAD);

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(licenceUploadPermissionAssignment);

		try {
			kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, import of role permission XML data failed.", e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_success()
			throws KernelManagementWSFault, RolePermissionLogicException, JAXBException {
		// ensure permission SSMS_GROUP_VIEW exist for REVIEWER
		assertTrue("kernel role permission must be added", kernelManagementWs
				.addRolePermissions(KernelPermissions.S_SSMS_GROUP_VIEW, RoleType.REVIEWER.getName()));

		assertNotNull("kernel role permission must exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_GROUP_VIEW));

		// ensure permission SSMS_LICENCE_UPLOAD does not exist for REVIEWER
		assertNull("kernel role permission must not exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_LICENCE_UPLOAD));

		// remove permission SSMS_GROUP_VIEW from REVIEWER
		RolePermissionAssignmentXml groupViewPermissionAssignment = prepareRolePermissionAssignmentXml(
				RoleType.REVIEWER.getName(), false, KernelPermissions.S_SSMS_GROUP_VIEW);

		// add permission SSMS_LICENCE_UPLOAD to REVIEWER
		RolePermissionAssignmentXml licenceUploadPermissionAssignment = prepareRolePermissionAssignmentXml(
				RoleType.REVIEWER.getName(), true, KernelPermissions.S_SSMS_LICENCE_UPLOAD);

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(groupViewPermissionAssignment,
				licenceUploadPermissionAssignment);

		kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));

		// ensure permission SSMS_GROUP_VIEW does not exist for REVIEWER
		assertNull("kernel role permission must not exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_GROUP_VIEW));

		// ensure permission SSMS_LICENCE_UPLOAD exist for REVIEWER
		assertNotNull("kernel role permission must exist", rolePermissionLogic
				.getKernelRolePermission(RoleType.REVIEWER.getValue(), KernelPermissions.S_SSMS_LICENCE_UPLOAD));
	}

	/**
	 * MUL-1464: The permission S_SSMS_USER_VIEW is deprecated. Nevertheless the SOAP method 'importRolePermissions' accepts this permission as a parameter
	 * but puts / deletes the new permission S_KERNEL_USER_VIEW to / from the database. 
	 */
	@Test
	public void importRolePermissions_forDeprecatedPermissionS_SSMS_USER_VIEW_success()
			throws RolePermissionLogicException, KernelManagementWSFault, JAXBException {
		String roleName = "SSMS_USER_VIEW";
		kernelRoleLogic.addRole(roleName, true, false, true);
		int roleId = kernelRoleLogic.getRoleIDByName(roleName, true, false);

		/*
		 * verify add role permission
		 */
		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_SSMS_USER_VIEW));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_KERNEL_USER_VIEW));

		RolePermissionAssignmentXml userViewPermissionAssignment = prepareRolePermissionAssignmentXml(roleName, true,
				KernelPermissions.S_SSMS_USER_VIEW);

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(userViewPermissionAssignment);

		kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_SSMS_USER_VIEW));

		assertNotNull("kernel role permission must exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_KERNEL_USER_VIEW));

		/*
		 * verify delete role permission
		 */
		userViewPermissionAssignment = prepareRolePermissionAssignmentXml(roleName, false,
				KernelPermissions.S_SSMS_USER_VIEW);

		rolePermissionsXml = prepareRolePermissionsXml(userViewPermissionAssignment);

		kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_SSMS_USER_VIEW));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_KERNEL_USER_VIEW));
	}

	/**
	 * MUL-1464: The permission S_SSMS_ADVANCED_SETTINGS_VIEW is deprecated. Nevertheless the SOAP method 'importRolePermissions' accepts this permission as a parameter
	 * but puts / deletes the new permissions S_KERNEL_ADVANCED_SETTINGS_VIEW, S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS and S_SOM_ADVANCED_SETTINGS to / from the database.
	 */
	@Test
	public void importRolePermissions_forDeprecatedPermissionS_SSMS_ADVANCED_SETTINGS_VIEW_success()
			throws RolePermissionLogicException, KernelManagementWSFault, JAXBException {
		String roleName = "SSMS_ADVANCED_SETTINGS_VIEW";
		kernelRoleLogic.addRole(roleName, true, false, true);
		int roleId = kernelRoleLogic.getRoleIDByName(roleName, true, false);

		/*
		 * verify add role permission
		 */
		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW));

		verifyRolePermissionsDoNotExist(roleId, KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				KernelManagementWs.S_ASM_ADVANCED_SETTINGS, KernelManagementWs.S_PAM_ADVANCED_SETTINGS,
				KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS, KernelManagementWs.S_SOM_ADVANCED_SETTINGS);

		RolePermissionAssignmentXml advancedSettingsViewPermissionAssignment = prepareRolePermissionAssignmentXml(
				roleName, true, KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW);

		RolePermissionsXml rolePermissionsXml = prepareRolePermissionsXml(advancedSettingsViewPermissionAssignment);

		kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW));

		verifyRolePermissionsDoesExist(roleId, KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				KernelManagementWs.S_ASM_ADVANCED_SETTINGS, KernelManagementWs.S_PAM_ADVANCED_SETTINGS,
				KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS, KernelManagementWs.S_SOM_ADVANCED_SETTINGS);

		/*
		 * verify delete role permission
		 */
		advancedSettingsViewPermissionAssignment = prepareRolePermissionAssignmentXml(roleName, false,
				KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW);

		rolePermissionsXml = prepareRolePermissionsXml(advancedSettingsViewPermissionAssignment);

		kernelManagementWs.importRolePermissions(rolePermissionsXmlToBytes(rolePermissionsXml));

		assertNull("kernel role permission must not exist",
				rolePermissionLogic.getKernelRolePermission(roleId, KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW));

		verifyRolePermissionsDoNotExist(roleId, KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				KernelManagementWs.S_ASM_ADVANCED_SETTINGS, KernelManagementWs.S_PAM_ADVANCED_SETTINGS,
				KernelManagementWs.S_SECOVID_ADVANCED_SETTINGS, KernelManagementWs.S_SOM_ADVANCED_SETTINGS);
	}

	private static Integer getRoleid(final String roleName) {
		for (Map.Entry<Integer, RoleType> entry : RoleType.values.entrySet()) {
			if (roleName.equals(entry.getValue().getName())) {
				return entry.getKey();
			}
		}
		return null;
	}

	private void verifyRolePermissions(final List<RolePermissionAssignmentXml> rolePermissions) {
		List<KernelRolePermission> rolePermissionsFromDatabase = rolePermissionLogic.getKernelRolePermissions();

		// verify that all kernel role permissions from database are included in rolePermissions
		for (KernelRolePermission kernelRolePermission : rolePermissionsFromDatabase) {
			String permission = kernelRolePermission.getId().getPermission();
			Integer roleId = kernelRolePermission.getId().getRoleID();
			boolean found = false;
			for (RolePermissionAssignmentXml rolePermission : rolePermissions) {
				if (permission.equals(rolePermission.getPermission())) {
					for (RoleAssignmentXml role : rolePermission.getRole()) {
						if (roleId.equals(getRoleid(role.getRole()))) {
							found = true;
							System.out.println("Found permission " + permission + " for roleId " + roleId);
							break;
						}
					}
				}
			}
			assertTrue("Could not find permission " + permission + " for roleId " + roleId, found);
		}

		// verify that all assigned kernel role permissions from rolePermissions does exist at database
		for (RolePermissionAssignmentXml rolePermission : rolePermissions) {
			String permission = rolePermission.getPermission();
			for (RoleAssignmentXml role : rolePermission.getRole()) {
				if (role.isAssigned()) {
					boolean found = false;
					Integer roleId = getRoleid(role.getRole());
					for (KernelRolePermission kernelRolePermission : rolePermissionsFromDatabase) {
						if (permission.equals(kernelRolePermission.getId().getPermission())
								&& roleId == kernelRolePermission.getId().getRoleID()) {
							found = true;
							System.out.println("Found permission " + permission + " for roleId " + roleId);
							break;
						}
					}
					assertTrue("Could not find permission " + permission + " for roleId " + roleId, found);
				}
			}
		}
	}

	private void verifyRolePermissionsDoNotExist(final int roleId, final String... permissions)
			throws RolePermissionLogicException {
		for (String permission : permissions) {
			assertNull("kernel role permission must not exist",
					rolePermissionLogic.getKernelRolePermission(roleId, permission));
		}
	}

	private void verifyRolePermissionsDoesExist(final int roleId, final String... permissions)
			throws RolePermissionLogicException {
		for (String permission : permissions) {
			assertNotNull("kernel role permission must exist",
					rolePermissionLogic.getKernelRolePermission(roleId, permission));
		}
	}

	private static RolePermissionAssignmentXml prepareRolePermissionAssignmentXml(final String roleName,
			final boolean assigned, final String permission) {
		RoleAssignmentXml roleAssignmentXml = new RoleAssignmentXml();
		roleAssignmentXml.setRole(roleName);
		roleAssignmentXml.setAssigned(assigned);
		List<RoleAssignmentXml> roleAssignmentXmls = Collections.singletonList(roleAssignmentXml);

		RolePermissionAssignmentXml rolePermissionAssignmentXml = new RolePermissionAssignmentXml();
		rolePermissionAssignmentXml.setPermission(permission);
		rolePermissionAssignmentXml.setRole(roleAssignmentXmls);
		return rolePermissionAssignmentXml;
	}

	private static RolePermissionsXml prepareRolePermissionsXml(
			final RolePermissionAssignmentXml... rolePermissionAssignmentXmls) {
		List<RolePermissionAssignmentXml> rolePermissions = Arrays.asList(rolePermissionAssignmentXmls);

		RolePermissionsXml rolePermissionsXml = new RolePermissionsXml();
		rolePermissionsXml.setRolePermission(rolePermissions);
		return rolePermissionsXml;
	}

	private static byte[] rolePermissionsXmlToBytes(final RolePermissionsXml rolePermissionsXml) throws JAXBException {
		JAXBContext context = JAXBContext.newInstance(RolePermissionsXml.class);
		Marshaller m = context.createMarshaller();
		m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
		StringWriter xmlStringWriter = new StringWriter();
		m.marshal(rolePermissionsXml, xmlStringWriter);
		return xmlStringWriter.toString().getBytes(StandardCharsets.UTF_8);
	}

	@SuppressWarnings("rawtypes")
	private void removeKernelTextResourceFromDb(String language) throws Exception {
		KernelTextResource kernelTextResource = readKernelTextResourceFromDb(language);
		if (kernelTextResource != null) {
			Class[] parameterTypes = new Class[] {String.class, String.class, String.class, String.class};
			ReflectionUtils.setSuperclassPrivateField(DbTextResources.class, kernelManagementWs.dbTextResources, "entityManager", em);
			Object[] objs = new Object[] {KernelModuleControl.ID, language, null, null};
			Boolean removed = (Boolean)
					ReflectionUtils.invokeMethod(kernelManagementWs.dbTextResources, "removeDbTextResource", objs, parameterTypes);
			assertTrue(removed.booleanValue());
		}
	}

	@SuppressWarnings("rawtypes")
	private KernelTextResource readKernelTextResourceFromDb(String language) throws Exception {
		Class[] parameterTypes = new Class[] {String.class, String.class, String.class};
		ReflectionUtils.setSuperclassPrivateField(DbTextResources.class, kernelManagementWs.dbTextResources, "entityManager", em);
		ReflectionUtils.setSuperclassPrivateField(DbTextResources.class, kernelManagementWs.dbTextResources, "tenantCtx", tenantCtx);
		Object[] objs = new Object[] {KernelModuleControl.ID, language, null};
		KernelTextResource kernelTextResource = (KernelTextResource)
				ReflectionUtils.invokeMethod(kernelManagementWs.dbTextResources, "getTextResource", objs, parameterTypes);
		return kernelTextResource;
	}

	private int verifyTextResourcesInDb(String language, byte[] contents) throws Exception {
		KernelTextResource kernelTextResource = readKernelTextResourceFromDb(language);
		assertEquals("ModuleId does not match", KernelModuleControl.ID, kernelTextResource.getModuleId());
		assertEquals("Language does not match", language, kernelTextResource.getLanguage());
		assertArrayEquals("Text does not match", contents, kernelTextResource.getContent());
		return kernelTextResource.getId();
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

	private KernelManagementWs setupKernelManagementWs_WithoutPermission(String userLoginId) throws Exception {
		kernelManagementWs.userSession = mock(UserSession.class);
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		when(kernelManagementWs.userSession.isUserinRole((Permission)any())).thenReturn(false);
		when(kernelManagementWs.userSession.getName()).thenReturn(userLoginId);
		return kernelManagementWs;
	}

	private KernelManagementWs setupKernelManagementWs_WithoutPermissionToSeeSecret(String userLoginId) throws Exception {
		kernelManagementWs.userSession = mock(UserSession.class);
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		when(kernelManagementWs.userSession.isPortalServicesManagePermission()).thenReturn(false); // without this permission the secret is not visible
		when(kernelManagementWs.userSession.isUserinRole((Permission)any())).thenReturn(true);
		when(kernelManagementWs.userSession.getName()).thenReturn(userLoginId);
		return kernelManagementWs;
	}

	private void deleteIamPermissionsForOperator() {
		Map<Integer, Set<Permission>> map = rolePermissionAssignment.getUnifiedRolePermissionMap();
		Set<Permission> permissions = map.get(OPERATOR_ROLE_ID);
		permissions.remove(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		permissions.remove(KernelPermissions.KERNEL_IAM_SETTINGS_MANAGE);
		permissions.remove(KernelPermissions.SSMS_TENANT_SUSPEND);
		permissions.remove(KernelPermissions.SSMS_TENANT_DELETE_MANAGE);
		permissions.remove(KernelPermissions.SSMS_TENANT_RESUME);
		permissions.remove(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);
	}

	private KernelManagementWs setupKernelManagementWs() throws Exception {
		KernelManagementWs kernelManagementWs = new KernelManagementWs();
		kernelManagementWs.userSession = userSession;
		userSession.setCommonName(OPERATOR_NAME);
		KernelRole sysRole = kernelRoleLogic.getKernelRoleById(OPERATOR_ROLE_ID);
		userSession.setRole(sysRole);

		// give required permissions to the operator for IAM-processing
		Map<Integer, Set<Permission>> map = rolePermissionAssignment.getUnifiedRolePermissionMap();
		Set<Permission> permissions = map.get(OPERATOR_ROLE_ID);
		permissions.add(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		permissions.add(KernelPermissions.KERNEL_IAM_SETTINGS_MANAGE);
		permissions.add(KernelPermissions.SSMS_TENANT_SUSPEND);
		permissions.add(KernelPermissions.SSMS_TENANT_DELETE_MANAGE);
		permissions.add(KernelPermissions.SSMS_TENANT_RESUME);
		permissions.add(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		X509CertificateLogic x509CertificateLogic = new X509CertificateLogic();
		ReflectionUtils.setSuperclassPrivateField(X509CertificateLogic.class, x509CertificateLogic, "em", em);
		ReflectionUtils.setPrivateField(x509CertificateLogic, "tenantCtx", tenantCtx);
		KernelCertificateLogic kernelCertificateLogic = new KernelCertificateLogic();
		ReflectionUtils.setPrivateField(kernelCertificateLogic, "x509CertificateLogic", x509CertificateLogic);
		kernelManagementWs.kernelCertificateLogic = kernelCertificateLogic;
		kernelManagementWs.userManager = userManager;
		kernelManagementWs.kernelGroupLogic = kernelGroupLogic;
		kernelManagementWs.renameUserLogic = renameUserLogic;
		kernelManagementWs.monitorLogic = monitorLogic;
		kernelManagementWs.kernelAuditingWSLogicWrapper = kernelAuditingWSLogicWrapper;
		kernelManagementWs.moduleManager = moduleManager;
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		kernelManagementWs.dbTextResources = dbTextResources;
		kernelManagementWs.tenantCtx = tenantCtx;
		kernelManagementWs.kernelConfigLogic = kernelConfigLogic;
		kernelManagementWs.kernelTenantLogic = kernelTenantLogic;
		kernelManagementWs.tenantManager = tenantManager;
		kernelManagementWs.kernelTenantRoleHelper = kernelTenantRoleHelper;
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		kernelManagementWs.eventRequestLogic = eventRequestLogic;
		kernelManagementWs.requestManager = requestManager;
		kernelManagementWs.licenceService = licenceService;
		kernelManagementWs.roleCertificateManager = roleCertificateManager;
		kernelManagementWs.rolePermissionLogic = rolePermissionLogic;

		kernelManagementWs.kernelCommunicationInterface = kernelCommunication;

		//kernelManagementWs.fillAllowedFilters();
		ReflectionUtils.invokeMethod(kernelManagementWs, "fillAllowedFilters", new Object[] {} );

		Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<>();
		allowedFilters.put("userID", new JPAFilterColumnInfo(KernelUserBase_.userLoginId, FilterType.STRING));
		allowedFilters.put("groupName", new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING));

		kernelManagementWs.allowedFilters = allowedFilters;

		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		ReflectionUtils.setPrivateField(kernelManagementWs, "kernelSettings", new KernelSettingsMaster());
		
		return kernelManagementWs;
	}

	private static SsmsNode createSsmsNode(String nodeID, SsmsNodeType ssmsNodeType, SsmsNodeState nodeState, boolean online, URL internalUrl, URL externalUrl) {
		SsmsNode node = new SsmsNode();
		node.setNodeID(nodeID);
		node.setNodeType(ssmsNodeType);
		node.setNodeState(nodeState);
		node.setOnline(online);
		node.setInternalUrl(internalUrl);
		node.setExternalUrl(externalUrl);
		return node;
	}

	private void validateSsmsNode(SsmsNode returned0, SsmsNode expectedSsmsNode, String urlSuffix) {
		assertEquals("wrong NodeID", expectedSsmsNode.getNodeID(), returned0.getNodeID());
		assertEquals("wrong NodeType", expectedSsmsNode.getNodeType(), returned0.getNodeType());
		assertEquals("wrong NodeState", expectedSsmsNode.getNodeState(), returned0.getNodeState());
		assertEquals("wrong Online", expectedSsmsNode.isOnline(), returned0.isOnline());
		assertEquals("wrong InternalUrl", expectedSsmsNode.getInternalUrl() + urlSuffix, returned0.getInternalUrl().toString());
		assertEquals("wrong ExternalUrl", expectedSsmsNode.getExternalUrl() + urlSuffix, returned0.getExternalUrl().toString());
	}

	private void validateKernelAuditingInfo(KernelAuditingInfoItem kernelAuditingInfoItem, String auditModuleId,
			Integer auditAction, Integer auditSubject, String auditSubjectId, String auditDetails, String auditOperatorName) {
		assertEquals("wrong NodeState", auditModuleId, kernelAuditingInfoItem.getAuditModuleId());
		assertEquals("wrong auditAction", auditAction, kernelAuditingInfoItem.getAuditAction());
		assertEquals("wrong auditSubject", auditSubject, kernelAuditingInfoItem.getAuditSubject());
		assertEquals("wrong auditSubjectId", auditSubjectId, kernelAuditingInfoItem.getAuditSubjectId());
		assertEquals("wrong auditDetails", auditDetails, kernelAuditingInfoItem.getAuditDetails());
		assertEquals("wrong auditOperatorName", auditOperatorName, kernelAuditingInfoItem.getAuditOperatorName());
		assertEquals("wrong auditDetails", auditDetails, kernelAuditingInfoItem.getAuditDetails());
	}

	private KernelManagementWs mock_getNodes(KernelManagementWs kernelManagementWs, SsmsNode ssmsNode1, SsmsNode ssmsNode2)
			throws LogicLayerException {
		Set<SsmsNode> nodes = new HashSet<>();
		nodes.add(ssmsNode1);
		nodes.add(ssmsNode2);

		kernelManagementWs.kernelCommunicationInterface = mock(KernelCommunicationInterface.class);
		when(kernelManagementWs.kernelCommunicationInterface.getNodes()).thenReturn(nodes);
		return kernelManagementWs;
	}

	private void addRoleToDb(String roleName, boolean isActive) throws Exception {
		kernelRoleLogic.addRole(roleName, isActive, false, true);
		verifyRoleEx(kernelRoleLogic, roleName, true, isActive);
	}

	private KernelTenantOperator createKernelTenantOperator(String tenantLoginId, String email) {
		String contEmail = email != null? email:  "qq@qq.qq";
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
		kernelTenantOperator.getKernelTenant().setTenantId(tenantLoginId);
		kernelTenantOperator.getKernelTenant().setContactEmail(contEmail);
		kernelTenantOperator.getKernelTenant().setContactPhone("1234456677890");
		kernelTenantOperator.getKernelTenant().setCreateDate(new Date());
		kernelTenantOperator.getKernelTenant().setFullName(tenantLoginId + "FullName");
		kernelTenantOperator.getKernelTenant().setMaster(false);
		kernelTenantOperator.getKernelTenant().setStatus(TenantStatus.ACTIVE);
		kernelTenantOperator.getOperator().setCaKeyStorePassphrase("123456");
		kernelTenantOperator.getOperator().setCommonName(tenantLoginId);
		kernelTenantOperator.getOperator().setConfirmPassPhrase("123456");
		kernelTenantOperator.getOperator().setCountryCode("DE");
		kernelTenantOperator.getOperator().setEmail("operator@qq.qq");
		kernelTenantOperator.getOperator().setOrganization("organization");
		kernelTenantOperator.getOperator().setPassPhrase("123456");
		kernelTenantOperator.getOperator().setPhone("12345678890");
		kernelTenantOperator.getOperator().setTransportKeyPassPhrase("123456");

		return kernelTenantOperator;
	}

	private AddKernelTenantParam createKernelTenantParam(String tenantLoginId) {
		AddKernelTenantParam kernelTenantParam = new AddKernelTenantParam();
		kernelTenantParam.setTenantLoginId(tenantLoginId);
		kernelTenantParam.setContactEmail("test@email.com");
		kernelTenantParam.setContactPhone("1234567890");
		kernelTenantParam.setShared(false);
		kernelTenantParam.setDefaultTenant(false);
		kernelTenantParam.setOrganization("organization");
		kernelTenantParam.setPassPhrase("123456");
		kernelTenantParam.setCountryCode("DE");
		kernelTenantParam.setCaKeyStorePassphrase("123456");
		kernelTenantParam.setCommonName("commonName");
		kernelTenantParam.setConfirmPassPhrase("123456");

		return kernelTenantParam;
	}

	private KernelCvcertificate createCVCACertificate() throws IOException, PKCSException, InvalidKeyException, NoSuchAlgorithmException,
			CodingException {

		EncryptedPrivateKeyInfo cvcaPrivateKey = KeyStoreCreator.generatePKCS8PassphraseEncrypted(
				PKIUtils.extractPrivateKeyFromP12(new PKCS12(new FileInputStream("testdata/asmca/ssms-test-asmca.p12")), "123456"), "123456");

		CVCertificate cvCert = new CVCertificate(new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.cvcrt"));

		KernelCvcertificate kernelCvcertificate = new KernelCvcertificate();
		kernelCvcertificate.setChr(cvCert.getCHRValue());
		kernelCvcertificate.setPrivateKey(DerCoder.encode(cvcaPrivateKey.toASN1Object()));
		kernelCvcertificate.setPrivateKeyType(CVKeyContainerTypes.PKCS8_ENCRYPTED.name());
		kernelCvcertificate.setProfile((short) CVCertificateProfiles.CV_CA.getValue());
		kernelCvcertificate.setCar("car");
		kernelCvcertificate.setCert(cvCert.getEncoded());
		kernelCvcertificate.setCed(new Date());
		kernelCvcertificate.setBlocked((byte) 0x00);
		return kernelCvcertificate;

	}

	private static AddRoleParam createAddKernelRoleParam(final String permissionsOfRole, final String role) {
		AddRoleParam kernelRole = new AddRoleParam();
		kernelRole.setPermissionsOfRole(permissionsOfRole);
		kernelRole.setNewRoleName(role);
		kernelRole.setAccessToAllUsers(true);

		return kernelRole;
	}

	private SetIamSettingParam createSetIamSettingParam(String settingName, String value) {
		SetIamSettingParam setIamSettingParam = new SetIamSettingParam();
		setIamSettingParam.setSettingName(settingName);
		setIamSettingParam.setValue(value);
		return setIamSettingParam;
	}

	private UUID addTenant(String tenantLoginId) throws KernelTenantException {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();

		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(true);
		kernelTenant.setFullName("KOBIL Systems GmbH");
		kernelTenant.setContactEmail("test@kobil.com");
		kernelTenant.setContactPhone("00905554443322");
		kernelTenant.setDefaultTenant(false);

		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName("commonName");
		operator.setOrganization("organization");
		operator.setCountryCode("DE");
		operator.setEmail("test@kobil.com");
		operator.setPassPhrase("123456");
		operator.setConfirmPassPhrase("123456");
		operator.setCaKeyStorePassphrase("123456");

		return kernelTenantLogic.addTenant(kernelTenantOperator);
	}

	private static CertificateDataObject createCertificateDataObject(String operatorname, String cn, String email,
			Integer roleId, String keyPass, String signerKeyPass) {
		CertificateDataObject cerDataObject = new CertificateDataObject();
		cerDataObject.setName(operatorname);
		cerDataObject.setCn(cn);
		cerDataObject.setEmail(email);
		cerDataObject.setRoleId(roleId);
		cerDataObject.setKeyPass(keyPass);
		cerDataObject.setSignerKeyPass(signerKeyPass);
		return cerDataObject;
	}

	private void verifyOperatorCertificate(KernelX509Certificate operatorCertificate, String expectedOperatorName,
			String expectedEmail, Integer expectedRoleId, String expectedKeyPass, boolean expectedLockState)
			throws RoleCertificateLogicException {
		assertNotNull("operator certificate must not be null", operatorCertificate);
		assertEquals("operator name wrong", expectedOperatorName, operatorCertificate.getName());
		assertEquals("email wrong", expectedEmail, operatorCertificate.getEmail());
		assertEquals("role id wrong", expectedRoleId, operatorCertificate.getRoleId());
		String keyPassDecrypted = roleCertificateManager.decryptData(operatorCertificate.getPassword());
		assertEquals("password wrong", expectedKeyPass, keyPassDecrypted);
		assertEquals("lock state wrong", expectedLockState, operatorCertificate.getBlocked());
	}

	private static void verifyRole(final String expectedRoleName, final boolean expectedAccessToAllUsers,
			final List<KernelRole> roleFromDb) {
		assertNotNull("role does not exist at database", roleFromDb);
		assertEquals("wrong number of roles found at database", 1, roleFromDb.size());
		assertEquals("wrong role name", expectedRoleName, roleFromDb.get(0).getRole());
		assertEquals("wrong value for accessToAllUsers", expectedAccessToAllUsers,
				roleFromDb.get(0).isAccessToAllUsers());
	}

	private static void verifyRoleEx(final KernelRoleLogic kernelRoleLogic, final String roleName,
			final boolean expectedAccessToAllUsers, final boolean expectedIsActive) {
		List<KernelRole> roleFromDb = kernelRoleLogic.getKernelRolesByName(roleName);
		assertNotNull("role does not exist at database", roleFromDb);
		assertEquals("wrong number of roles found at database", 1, roleFromDb.size());
		KernelRole kernelRole = roleFromDb.get(0);
		assertEquals("wrong role name", roleName, kernelRole.getRole());
		assertEquals("wrong value for accessToAllUsers", expectedAccessToAllUsers, kernelRole.isAccessToAllUsers());
		assertEquals("wrong value for active", expectedIsActive, kernelRole.isActive());
	}

	private String verifyAndGetRolePermissions(final int newRoleId, final String templateRoleName) {
		rolePermissionAssignment.updateRolePermissionCache();

		List<Permission> newRolePermissions = rolePermissionLogic.getAssignedPermissionsOfRole(newRoleId);

		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName(templateRoleName);
		List<Permission> templateRolePermissions = rolePermissionLogic.getAssignedPermissionsOfRole(kernelRoles.get(0).getId());

		assertTrue("permissions are not equal", templateRolePermissions.equals(newRolePermissions));

		return templateRolePermissions.stream().map(Permission::getName).collect(Collectors.joining(", "));
	}

	private KernelRole getKernelRoleForTenant(final String roleName, final UUID tenantId) {
		List<KernelRole> kernelRoleList = kernelRoleLogic.getKernelRolesByName(roleName);
		assertTrue("kernel role [" + roleName + "] does not exist for the tenant", kernelRoleList.size() > 0);
		KernelRole sysRole = kernelRoleList.stream().filter(role -> role.getKsTid().equals(tenantId)).findFirst().get();
		assertNotNull("kernel role does not exist", sysRole);
		return sysRole;
	}

	private void updateRolePermission(final KernelRole sysRole) {
		List<Integer> roleIds = new ArrayList<>();
		roleIds.add(sysRole.getId());
		rolePermissionLogic.triggerRolePermissionUpdate(roleIds);
		rolePermissionAssignment.updateRolePermissionCache();
	}

	private static AddRenewEventRequestParams createAddRenewEventRequestParams(final KernelX509Certificate operator,
			final boolean lockOldCertificate) {
		AddRenewEventRequestParams requestParams = new AddRenewEventRequestParams();
		requestParams.setNewPassword("123456");
		requestParams.setIssuerDn(operator.getId().getIssuerDN());
		requestParams.setCertSN(new BigInteger(operator.getId().getCertSN()));
		requestParams.setLockOldCertificate(lockOldCertificate);
		return requestParams;
	}

	private EventRequestDTO getMatchingEventRequest(final String filter) throws KernelManagementWSFault {
		List<EventRequestDTO> resultList = kernelManagementWs.getEventRequests(filter, null, null, null);
		assertNotNull("resultList must not be null", resultList);
		assertFalse("resultList must not be empty", resultList.isEmpty());
		assertEquals("resultList must have a size of 1", 1, resultList.size());
		return resultList.get(0);
	}

	private void verifyAddRenewCerticicateRequestResult(final String operatorName, final UUID masterTenantId,
			final KernelX509Certificate operator, final boolean lockOldCertificate,
			final EventRequestDTO eventRequestDTO) throws EventRequestException {
		EventRequestDetails details = (EventRequestDetails) eventRequestDTO.getDetails();
		assertEquals("type wrong", EventRequestType.RENEW_CERTIFICATE_REQUEST, eventRequestDTO.getType());
		assertEquals("status wrong", EventRequestStatus.WAITING, eventRequestDTO.getStatus());
		assertEquals("owner name wrong", operatorName, eventRequestDTO.getOwnerName());
		assertEquals("recipient id wrong", masterTenantId, eventRequestDTO.getRecipientId());
		assertEquals("name wrong", operatorName, details.getName());
		assertEquals("email wrong", composeEmail(operatorName), details.getEmail());
		assertEquals("role name wrong", requestManager.getRoleName(operator.getKsTid(), operator.getRoleId()), details.getRoleName());
		assertNull("password must be null", details.getPassword());
		assertEquals("lock old cert wrong", lockOldCertificate, details.getLockOldCert());
		assertNull("reject reason must be null", details.getRejectReason());
		assertNull("web portal secure url must be null", details.getWebPortalSecureUrl());
		assertNull("secure asm url must be null", details.getSecureAsmUrl());
		assertNull("asm url must be null", details.getAsmUrl());
		assertNull("trust store used must be null", details.getIsTrustStoreUsed());
	}

	private static KernelOperator createOperator(final String operatorName, final Integer roleId,
			final String roleName) {
		KernelOperator operator = new KernelOperator();
		operator.setName(operatorName);
		operator.setEmail(operatorName + "@kobil.com");
		operator.setRoleId(roleId);
		operator.setRoleName(roleName);
		operator.setKeyPass("123456");
		operator.setSignerKeyPass("123456");
		return operator;
	}

	private KernelOperator createOperatorInDb(final String operatorName, final Integer roleId,
			final String roleName, final Date lastUsed) throws Exception {
		KernelOperator operator = new KernelOperator();
		operator.setName(operatorName);
		operator.setEmail(operatorName + "@kobil.com");
		operator.setRoleId(roleId);
		operator.setRoleName(roleName);
		operator.setKeyPass("123456");
		operator.setSignerKeyPass("123456");
		assertTrue("failed to add operator", kernelManagementWs.addOperator(operator));
		
		if (lastUsed != null) {
			// set in database the last usage date of this operator to a date more than a year in the past
			KernelX509Certificate operatorCertificate = x509CertificateLogic.getOperatorCertificate(operatorName);
			KernelX509CertificateExtension extension = new KernelX509CertificateExtension();
			extension.setId(operatorCertificate.getId());
			extension.setLastUsed(KernelTestHelper.yearsAndDaysInPast(1, 2));
			em.getTransaction().begin();
			em.persist(extension);
			operatorCertificate.setCertificateExtension(extension);
			em.getTransaction().commit();
		}

		em.clear();
		return operator;
	}

	private int getRoleIdForCurrentTenant(final String roleName, final Integer roleId) {
		if (StringUtils.isNotBlank(roleName)) {
			List<KernelRole> roles = kernelRoleLogic.getKernelRolesByName(roleName);
			if (roles.isEmpty() == false && roles.get(0) != null) {
				return roles.get(0).getId();
			}
		}

		if (roleId != null && roleId > 0 && roleId < 5) {
			List<KernelRole> roles = kernelRoleLogic.getKernelRolesByName(RoleType.fromValue(roleId).getName());
			if (roles.isEmpty() == false && roles.get(0) != null) {
				return roles.get(0).getId();
			}
		}

		throw new RuntimeException("failed to get roleId for current tenant");
	}

	private void verifyOperatorCertificate(final KernelOperator operator,
			final KernelX509Certificate operatorCertificate) {
		assertNotNull("certificate not found", operatorCertificate);
		assertEquals("name does not match", operator.getName(), operatorCertificate.getName());
		assertEquals("email does not match", operator.getEmail(), operatorCertificate.getEmail());

		Integer expectedRoleId = getRoleIdForCurrentTenant(operator.getRoleName(), operator.getRoleId());
		assertEquals("roleId does not match", expectedRoleId, operatorCertificate.getRoleId());

		if (operator.getRoleId() != null) {
			assertEquals("roleName (from roleId) does not match", RoleType.fromValue(operator.getRoleId()).getName(),
					operatorCertificate.getRole().getRole());
		} else {
			assertEquals("roleName does not match", operator.getRoleName(), operatorCertificate.getRole().getRole());
		}
	}

	/**Create a new text resource with the given key and value in module "kernel".<br>
	 * Note: if a text resource already exists, this text resource will be deleted, before the new one is created.
	 * @param key
	 * @param value
	 * @param language
	 * @return the id of the created text resource in database
	 * @throws Exception
	 */
	private int addKernelTextResourceToDb(String key, String value, String language) throws Exception {
		// ensure that we freshly add
		removeKernelTextResourceFromDb(language);

		byte[] contents = (key + "=" + value + CRLF).getBytes(StandardCharsets.UTF_8);
		kernelManagementWs.storeTextResources(KernelModuleControl.ID, language, contents);
		int id = verifyTextResourcesInDb(language, contents);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTEXTRESOURCE, KernelAuditingAction.SSMSADD,
				String.valueOf(id), "TextResource changed: for moduleid: kernel, language: " + language,
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		return id;
	}
}