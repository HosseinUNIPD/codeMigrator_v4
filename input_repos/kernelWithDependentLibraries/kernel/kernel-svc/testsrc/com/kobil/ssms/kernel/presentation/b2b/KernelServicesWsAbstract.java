package com.kobil.ssms.kernel.presentation.b2b;

import com.google.common.collect.Lists;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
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
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic;
import com.kobil.ssms.kernel.logic.property.*;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.*;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.KernelServicesWSFault;
import com.kobil.ssms.kernel.presentation.b2b.PropertySearchResultcode.PropertySearchResultCode;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ConversionUtils;
import com.kobil.utils.ReflectionUtils;

import org.jboss.arquillian.junit.Arquillian;
import org.jboss.weld.interceptor.util.proxy.TargetInstanceProxy;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.ws.Holder;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.Assert.*;


@RunWith(Arquillian.class)
public abstract class KernelServicesWsAbstract {
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelConfigLogic.class, KernelNodeLogic.class,
				EntityTransactionInterceptor.class, KernelSettingsProducer.class, UserSession.class, ServerLogic.class,
				CommunicationManager.class, KernelCommunicationLogic.class, MembershipLogic.class,
				KernelRemoteLogic.class, LicenceService.class, ModuleManager.class, PathProvider.class,
				LocalConfigProvider.class, TransactionMethodStackProducer.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, KernelSettings.class, UserPropertyLogic.class,
				KernelGroupLogic.class, GroupPropertyLogic.class, TransactionLogic.class, RolePermissionLogic.class,
				KernelRoleLogic.class, LicenceLogic.class, InformationManager.class, KernelAuditingLogic.class,
				UserRoleMgtLogic.class, UserManager.class, SsmsAudit.class, KernelJunitTestAuditingLogic.class,
				UpdateLoginDate.class, KernelSvcPropertyLogic.class, KernelUserGroupLogic.class,
				MasterTenant.class, KernelTenantLogic.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				LocaleBean.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class, TestTraceManager.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private KernelGroupLogic kernelGroupLogic;

	@Inject
	private GroupPropertyLogic groupPropertyLogic;

	@Inject
	UserPropertyLogic userPropertyLogic;

	@Inject
	UserManager userManager;
	
	@Inject
	KernelSvcPropertyLogic kernelPropertyLogic;

	@Inject
	EntityManager em;
	
	@Inject
	TenantContext tenantCtx;

	private final static String[] userNames = { "user0", "user1", "user2", "user3", "user4" };
	private final static String[] groupNames = { "group0", "group1", "group2", "group3", "group4" };
	private final static String[] keys = { "key0", "key1", "key2", "key3", "key4", "key5" };
	private static boolean firstTest = true;
	
	private final static String strValue1 = "property1";
	private static byte[] strValue1AsBytes;
	private final static String strValue2 = "property2";
	private final static byte[] int0x11223344AsBytes = new byte[] { 0x11, 0x22, 0x33, 0x44}; // 0x11223344 = 287454020
	private final static String dateString = "2056-11-23 17:42:09";
	private final static Boolean boolValue = Boolean.TRUE;
	private static byte[] dateStringAsBytes;
	
	private static Date expirationDate;

	protected static void setupBeforeDatabaseInitialization(DatabaseTypes dbType) {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		EntityManagerProducer emp = CDIUtils.getReference(EntityManagerProducer.class);
		emp.setDbtype(dbType);
	}

	 @BeforeClass
     public static void setupClass() {
         firstTest = true;
     }
	
	@Before
	public void prepareDatabase() throws Exception {
		// set default tenant
		tenantCtx.initTenantByKsTenantId(null);
		
		if (firstTest == true) {
			try {
				DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
			} catch (DatabaseDecryptionException e1) {
				throw new RuntimeException(("Couldn't get the database encryption key"));
			}
			Calendar greg = GregorianCalendar.getInstance();
			greg.add(Calendar.DAY_OF_MONTH, 5);
			expirationDate = new Timestamp(greg.getTime().getTime());
			dateStringAsBytes = dateString.getBytes(StandardCharsets.UTF_8);
			strValue1AsBytes = strValue1.getBytes(StandardCharsets.UTF_8);

			prefillDatabase();
			
			String schema = UnitTestUtils.getDatabaseSchema();
			if (schema != null) {
				ReflectionUtils.setSuperclassPrivateField(PropertyLogic.class, ((TargetInstanceProxy) userPropertyLogic).getTargetInstance(), "schema", schema);
				ReflectionUtils.setSuperclassPrivateField(PropertyLogic.class, ((TargetInstanceProxy) groupPropertyLogic).getTargetInstance(), "schema", schema);
			}
			firstTest = false;
		}
	}
	
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void getProperty_User_UserDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = new PropertyParam(
				MiniPropertyOwner.OWNER_USER,
				"NotExistingUser",
				keys[1],
				null);

		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("User 'NotExistingUser' does not exist.", e.getMessage());
		}
	}

	@Test
	public void getProperty_User_PropertyParam_null() throws Exception {

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		try {
			kernelServicesWs.getProperty(null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_INVALID, e.getErrorCode());
			assertEquals("getProperty: propertyParam must not be null.", e.getMessage());
		}
	}

	@Test
	public void getProperty_User_PropertyDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = setupPropertyParam(MiniPropertyOwner.OWNER_USER, userNames[1], "NotExistingProperty", null);

		checkPropertyNotExist(propertyParam, kernelServicesWs);
	}

	@Test
	public void getProperty_Group_GroupDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = setupPropertyParam(MiniPropertyOwner.OWNER_GROUP, "NotExistingGroup", keys[1], null);

		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GROUP_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Group 'NotExistingGroup' does not exist.", e.getMessage());
		}
	}

	@Test
	public void getProperty_Group_PropertyDoesNotExist() throws Exception {

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = setupPropertyParam(MiniPropertyOwner.OWNER_GROUP, groupNames[1], "NotExistingProperty", null);

		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
			assertEquals("Property 'NotExistingProperty' for group 'group1' does not exist.", e.getMessage());
		}
	}

	@Test
	public void getProperty_User_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "getUserProp_Access_All";
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		getProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void getProperty_User_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "getUserProp_Access_No_Portal";
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		
		String expectedMessage = "Cannot achieve property 'getUserProp_Access_No_Portal' for user 'user4'";
		getProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void getProperty_User_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "getUserProp_Access_No_App";
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		getProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void getProperty_User_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "getUserProp_Access_Ssms_Sdk";
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		
		String expectedMessage = "Cannot achieve property 'getUserProp_Access_Ssms_Sdk' for user 'user4'";
		getProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void getProperty_Group_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "getGrpProp_Access_All";
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		getProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void getProperty_Group_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "getGrpProp_Access_No_Portal";
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		
		String expectedMessage = "Cannot achieve property 'getGrpProp_Access_No_Portal' for group 'group4'";
		getProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void getProperty_Group_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "getGrpProp_Access_Ssms_Sdk";
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		
		String expectedMessage = "Cannot achieve property 'getGrpProp_Access_Ssms_Sdk' for group 'group4'";
		getProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void getProperty_Group_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "getGrpProp_Access_No_App";
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		getProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void getProperty_User() throws Exception {
		
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName1 = userNames[1];
		String userName2 = userNames[2];
		String userName3 = userNames[3];

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		//-----------------user1
		// type UTF8STRING
		PropertyParam propertyParam = setupPropertyParam(owner, userName1, keys[1], null);
		KrnProperty krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName1, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);

		// type INTEGER
		propertyParam = setupPropertyParam(owner, userName1, keys[2], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName1, keys[2], (short) PropertyType.INTEGER.getKey(), PropertyFlags.CONFIDENTIAL.getKey(), int0x11223344AsBytes, null);
		
		// type DATE
		propertyParam = setupPropertyParam(owner, userName1, keys[3], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName1, keys[3], (short) PropertyType.DATE.getKey(), PropertyFlags.READ_ONLY.getKey() | PropertyFlags.CONFIDENTIAL.getKey(), dateStringAsBytes, null);

		// type BOOLEAN (value is encrypted, too)
		propertyParam = setupPropertyParam(owner, userName1, keys[4], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName1, keys[4], (short) PropertyType.BOOLEAN.getKey(), PropertyFlags.VALUE_ENCRYPTED.getKey(), boolValue.toString().getBytes(StandardCharsets.UTF_8), expirationDate);

		// type OCTETSTRING
		propertyParam = setupPropertyParam(owner, userName1, keys[5], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName1, keys[5], (short) PropertyType.OCTETSTRING.getKey(), PropertyFlags.UNIQUE_TO_USER.getKey(), strValue1AsBytes, expirationDate);

		//-----------------user2
		// type UTF8STRING
		propertyParam = setupPropertyParam(owner, userName2, keys[1], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName2, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);

		// type UTF8STRING
		propertyParam = setupPropertyParam(owner, userName2, keys[3], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName2, keys[3], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);
		
		//-----------------user3
		// type UTF8STRING
		propertyParam = setupPropertyParam(owner, userName3, keys[1], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, userName3, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue2.getBytes(StandardCharsets.UTF_8), null);
	}

	@Test
	public void getProperty_Group() throws Exception {

		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName1 = groupNames[1];
		String groupName2 = groupNames[2];
		String groupName3 = groupNames[3];

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		//-----------------group1
		// type UTF8STRING
		PropertyParam propertyParam = setupPropertyParam(owner, groupName1, keys[1], null);
		KrnProperty krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName1, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);

		// type INTEGER
		propertyParam = setupPropertyParam(owner, groupName1, keys[2], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName1, keys[2], (short) PropertyType.INTEGER.getKey(), PropertyFlags.CONFIDENTIAL.getKey(), int0x11223344AsBytes, null);
		
		// type DATE
		propertyParam = setupPropertyParam(owner, groupName1, keys[3], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName1, keys[3], (short) PropertyType.DATE.getKey(), PropertyFlags.READ_ONLY.getKey() | PropertyFlags.CONFIDENTIAL.getKey(), dateStringAsBytes, null);

		// type BOOLEAN (value is encrypted, too)
		propertyParam = setupPropertyParam(owner, groupName1, keys[4], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName1, keys[4], (short) PropertyType.BOOLEAN.getKey(), PropertyFlags.VALUE_ENCRYPTED.getKey(), boolValue.toString().getBytes(StandardCharsets.UTF_8), expirationDate);

		// type OCTETSTRING
		propertyParam = setupPropertyParam(owner, groupName1, keys[5], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName1, keys[5], (short) PropertyType.OCTETSTRING.getKey(), PropertyFlags.UNIQUE_TO_USER.getKey(), strValue1AsBytes, expirationDate);

		//-----------------group2
		// type UTF8STRING
		propertyParam = setupPropertyParam(owner, groupName2, keys[1], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName2, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue2.getBytes(StandardCharsets.UTF_8), null);

		//-----------------group3
		// type DATE
		propertyParam = setupPropertyParam(owner, groupName3, keys[3], null);
		krnProperty = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty, owner, groupName3, keys[3], (short) PropertyType.DATE.getKey(), PropertyFlags.VALUE_ENCRYPTED.getKey(), dateStringAsBytes, null);
	}

	@Test
	public void getProperties_User_UserDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = setupPropertyParam(MiniPropertyOwner.OWNER_USER, "NotExistingUser", null, null);

		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("User 'NotExistingUser' does not exist.", e.getMessage());
		}
	}

	@Test
	public void getProperties_Group_GroupDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = setupPropertyParam(MiniPropertyOwner.OWNER_GROUP, "NotExistingGroup", null, null);

		try {
			kernelServicesWs.getProperties(propertyParam, null, null, null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GROUP_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Group 'NotExistingGroup' does not exist.", e.getMessage());
		}
	}

	@Test
	public void getProperties_User_WithKey() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName1 = userNames[1];
		String key = keys[1];
		PropertyParam propertyParam = setupPropertyParam(owner, userName1, key, null);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(1, list.size());
		KrnProperty krnProperty = list.get(0);
		validateKrnProperty(krnProperty, owner, userName1, key, (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);
	}

	@Test
	public void getProperties_User_Key_is_empty() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName1 = userNames[1];
		PropertyParam propertyParam = setupPropertyParam(owner, userName1, null, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertNotNull(list);
		assertTrue(list.size() > 0);
	}

	@Test
	public void getProperties_Group_WithKey() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName1 = groupNames[1];
		String key = keys[1];
		PropertyParam propertyParam = setupPropertyParam(owner, groupName1, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(1, list.size());
		KrnProperty krnProperty = list.get(0);
		validateKrnProperty(krnProperty, owner, groupName1, key, (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);
	}

	@Test
	public void getProperties_User_WithKey_NoAccess() throws Exception {
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "getPropertiesUsrWithKeyNoAccess";
		String id = "getProperties_User_WithKey_NoAccess";
		byte[] binary = new byte[] {(byte) 1,(byte) 1,(byte) 1,(byte) 1};
		
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);
		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binary);
		
		userManager.addUser(id);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(krnProperty);
		
		// ensure, that property is in database
		try {
			kernelServicesWs.getProperty(propertyParam);
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.NO_ACCESS_TO_PROPERTY, e.getErrorCode());
		}

		// the required property must not be returned!
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(0, list.size());
	}

	@Test
	public void kernelServicesWs_setProperty_null() throws Exception {
		try {
			KernelServicesWs kernelServicesWs = setupKernelServicesWs();
			kernelServicesWs.setProperty(null);
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_INVALID, e.getErrorCode());
			assertEquals("setProperty: property must not be null.", e.getMessage());
		}
	}

	@Test
	public void kernelServicesWs_getProperties_null() throws Exception {
		try {
			KernelServicesWs kernelServicesWs = setupKernelServicesWs();
			kernelServicesWs.getProperties(null, null, null, null);
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("getProperties: propertyParam must not be null.", e.getMessage());
		}
	}

	@Test
	public void getProperties_Group_WithKey_NoAccess() throws Exception {
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "getPropertiesGrpWithKeyNoAccess";
		String id = "getProperties_Grp_WithKey_NoAccess";
		byte[] binary = new byte[] {(byte) 1,(byte) 1,(byte) 1,(byte) 1};
		
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);
		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binary);
		
		kernelGroupLogic.addGroup(id);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(krnProperty);
		
		// ensure, that property is in database
		try {
			kernelServicesWs.getProperty(propertyParam);
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.NO_ACCESS_TO_PROPERTY, e.getErrorCode());
		}

		// the required property must not be returned!
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(0, list.size());
	}

	@Test
	public void getProperties_User_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		String id = "UsrAccAll";
		getProperties_AccessAllowed(flags, owner, id);
	}

	@Test
	public void getProperties_User_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		String id = "UsrAccNoPortal";
		getProperties_AccessDenied(flags, owner, id);
	}

	@Test
	public void getProperties_User_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		String id = "UsrAccNoApp";
		getProperties_AccessAllowed(flags, owner, id);
	}

	@Test
	public void getProperties_User_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		String id = "UsrAccSsmsSdk";
		getProperties_AccessDenied(flags, owner, id);
	}

	@Test
	public void getProperties_Group_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		String id = "GrpAccAll";
		getProperties_AccessAllowed(flags, owner, id);
	}

	@Test
	public void getProperties_Group_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		String id = "GrpAccNoPortal";
		getProperties_AccessDenied(flags, owner, id);
	}

	@Test
	public void getProperties_Group_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		String id = "GrpAccSsmsSdk";
		getProperties_AccessDenied(flags, owner, id);
	}

	@Test
	public void getProperties_Group_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		String id = "GrpAccNoApp";
		getProperties_AccessAllowed(flags, owner, id);
	}

	@Test
	public void getProperties_User() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName1 = userNames[1];
		PropertyParam propertyParam = setupPropertyParam(owner, userName1, null, null);
		
		Holder<Pagination> paginationHolder = new Holder<>();
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, paginationHolder);
		assertEquals(5, list.size());
		boolean[] verified = new boolean[6];
		for (KrnProperty krnProperty : list) {
			if (krnProperty.getKey().equals(keys[1])) {
				validateKrnProperty(krnProperty, owner, userName1, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);
				verified[1] = true;
			}
			else if (krnProperty.getKey().equals(keys[2])) {
				validateKrnProperty(krnProperty, owner, userName1, keys[2], (short) PropertyType.INTEGER.getKey(), PropertyFlags.CONFIDENTIAL.getKey(), int0x11223344AsBytes, null);
				verified[2] = true;
			}
			else if (krnProperty.getKey().equals(keys[3])) {
				validateKrnProperty(krnProperty, owner, userName1, keys[3], (short) PropertyType.DATE.getKey(), PropertyFlags.READ_ONLY.getKey() | PropertyFlags.CONFIDENTIAL.getKey(), dateStringAsBytes, null);
				verified[3] = true;
			}
			else if (krnProperty.getKey().equals(keys[4])) {
				validateKrnProperty(krnProperty, owner, userName1, keys[4], (short) PropertyType.BOOLEAN.getKey(), PropertyFlags.VALUE_ENCRYPTED.getKey(), boolValue.toString().getBytes(StandardCharsets.UTF_8), expirationDate);
				verified[4] = true;
			}
			else if (krnProperty.getKey().equals(keys[5])) {
				validateKrnProperty(krnProperty, owner, userName1, keys[5], (short) PropertyType.OCTETSTRING.getKey(), PropertyFlags.UNIQUE_TO_USER.getKey(), strValue1AsBytes, expirationDate);
				verified[5] = true;
			}
		}
		
		for (int i = 1; i < verified.length; i++) {
			assertTrue(verified[i]);
		}
		
		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getOrder());
		assertNotNull(paginationHolder.value.getRange());
	}

	@Test
	public void getProperties_Group() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName1 = groupNames[1];
		PropertyParam propertyParam = setupPropertyParam(owner, groupName1, null, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(5, list.size());
		boolean[] verified = new boolean[6];
		for (KrnProperty krnProperty : list) {
			if (krnProperty.getKey().equals(keys[1])) {
				validateKrnProperty(krnProperty, owner, groupName1, keys[1], (short) PropertyType.UTF8STRING.getKey(), PropertyFlags.NONE.getKey(), strValue1AsBytes, null);
				verified[1] = true;
			}
			else if (krnProperty.getKey().equals(keys[2])) {
				validateKrnProperty(krnProperty, owner, groupName1, keys[2], (short) PropertyType.INTEGER.getKey(), PropertyFlags.CONFIDENTIAL.getKey(), int0x11223344AsBytes, null);
				verified[2] = true;
			}
			else if (krnProperty.getKey().equals(keys[3])) {
				validateKrnProperty(krnProperty, owner, groupName1, keys[3], (short) PropertyType.DATE.getKey(), PropertyFlags.READ_ONLY.getKey() | PropertyFlags.CONFIDENTIAL.getKey(), dateStringAsBytes, null);
				verified[3] = true;
			}
			else if (krnProperty.getKey().equals(keys[4])) {
				validateKrnProperty(krnProperty, owner, groupName1, keys[4], (short) PropertyType.BOOLEAN.getKey(), PropertyFlags.VALUE_ENCRYPTED.getKey(), boolValue.toString().getBytes(StandardCharsets.UTF_8), expirationDate);
				verified[4] = true;
			}
			else if (krnProperty.getKey().equals(keys[5])) {
				validateKrnProperty(krnProperty, owner, groupName1, keys[5], (short) PropertyType.OCTETSTRING.getKey(), PropertyFlags.UNIQUE_TO_USER.getKey(), strValue1AsBytes, expirationDate);
				verified[5] = true;
			}
		}
		
		for (int i = 1; i < verified.length; i++) {
			assertTrue(verified[i]);
		}
	}

	@Test
	public void setProperty_User_UserDoesNotExist() throws Exception {
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		KrnProperty krnProperty = setupKrnProperty(MiniPropertyOwner.OWNER_USER, "NotExistingUser", keys[1], null, flags, type, binaryValue);

		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("User 'NotExistingUser' does not exist.", e.getMessage());
		}
	}

	@Test
	public void setProperty_Group_GroupDoesNotExist() throws Exception {
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		KrnProperty krnProperty = setupKrnProperty(MiniPropertyOwner.OWNER_GROUP, "NotExistingGroup", keys[1], null, flags, type, binaryValue);

		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GROUP_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Group 'NotExistingGroup' does not exist.", e.getMessage());
		}
	}

	@Test
	public void setProperty_User() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "newProperty";
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, userName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, userName, key, type, flags, binaryValue, expirationDate);
	}

	@Test
	public void setProperty_Group() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "newProperty";
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, groupName, key, type, flags, binaryValue, expirationDate);
	}

	@Test
	public void setProperty_User_Update() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "updateProperty";
		int flags = PropertyFlags.NONE.getKey();
		short type = (short) PropertyType.UTF8STRING.getKey();
		String firstValue = "firstValue";
		byte[] binaryValue = firstValue.getBytes(StandardCharsets.UTF_8);
		PropertyParam propertyParam = setupPropertyParam(owner, userName, key, null);

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, binaryValue);
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, userName, key, type, flags, binaryValue, expirationDate);
		
		//---------------
		// changing the property's value
		byte[] newBinaryValue = "1111".getBytes(StandardCharsets.UTF_8);
		krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, newBinaryValue);
		kernelServicesWs.setProperty(krnProperty);

		krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, userName, key, type, flags, newBinaryValue, expirationDate);
	}

	@Test
	public void setProperty_Group_Update() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "updateProperty";
		int flags = PropertyFlags.NONE.getKey();
		short type = (short) PropertyType.UTF8STRING.getKey();
		String firstValue = "firstValue";
		byte[] binaryValue = firstValue.getBytes(StandardCharsets.UTF_8);
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, groupName, key, type, flags, binaryValue, expirationDate);
		
		//---------------
		// changing the property's value
		byte[] newBinaryValue = "1111".getBytes(StandardCharsets.UTF_8);
		krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, newBinaryValue);
		kernelServicesWs.setProperty(krnProperty);

		krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, groupName, key, type, flags, newBinaryValue, expirationDate);
	}

	@Test
	public void setProperty_User_FlagsMustNotChange() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "FlagsMustNotChange";
		int flags = PropertyFlags.NONE.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, userName, key, null);

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, binaryValue);
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(krnProperty);
		
		//---------------
		// changing the property's value must work; flags must not be changed
		int newFlags = PropertyFlags.CONFIDENTIAL.getKey();
		byte[] newBinaryValue = new byte[] { 1, 1, 1, (byte) 0xff };
		krnProperty = setupKrnProperty(owner, userName, key, expirationDate, newFlags, type, newBinaryValue);
		kernelServicesWs.setProperty(krnProperty);
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty_read, owner, userName, key, type, flags, newBinaryValue, expirationDate);
	}

	@Test
	public void setProperty_Group_FlagsMustNotChange() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "FlagsMustNotChange";
		int flags = PropertyFlags.NONE.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(krnProperty);
		
		//---------------
		// changing the property's value must work; flags must not be changed
		int newFlags = PropertyFlags.CONFIDENTIAL.getKey();
		byte[] newBinaryValue = new byte[] { 1, 1, 1, (byte) 0xff };
		krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, newFlags, type, newBinaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		validateKrnProperty(krnProperty_read, owner, groupName, key, type, flags, newBinaryValue, expirationDate);
	}

	@Test
	public void setProperty_User_ReadOnly() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "readOnlyProperty";
		int flags = PropertyFlags.READ_ONLY.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, userName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, userName, key, type, flags, binaryValue, expirationDate);
		
		//---------------
		// changing the property's value must fail, because property is read-only
		byte[] newBinaryValue = "1111".getBytes(StandardCharsets.UTF_8);
		krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, newBinaryValue);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_READ_ONLY, e.getErrorCode());
			assertEquals("Cannot achieve property 'readOnlyProperty' for user 'user4'", e.getMessage());
		}
	}

	@Test
	public void setProperty_Group_ReadOnly() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "readOnlyProperty";
		int flags = PropertyFlags.READ_ONLY.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, groupName, key, type, flags, binaryValue, expirationDate);
		
		//---------------
		// changing the property's value must fail, because property is read-only
		byte[] newBinaryValue = "1111".getBytes(StandardCharsets.UTF_8);
		krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, newBinaryValue);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_READ_ONLY, e.getErrorCode());
			assertEquals("Cannot achieve property 'readOnlyProperty' for group 'group4'", e.getMessage());
		}
	}

	@Test
	public void setProperty_IntegerWith3bytes() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "IntegerWith5bytes";
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = new byte[] { 11, 22, 33 };

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, null, flags, type, binaryValue);
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
			assertEquals("binary value is invalid.", e.getMessage());
		}
	}

	@Test
	public void setProperty_IntegerWith5bytes() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "IntegerWith5bytes";
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = new byte[] { 11, 22, 33, 44, 55 };

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, null, flags, type, binaryValue);
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.BINARY_VALUE_INVALID, e.getErrorCode());
			assertEquals("binary value is invalid.", e.getMessage());
		}
	}

	@Test
	public void setProperty_User_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "setUserProp_Access_All";
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		setProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void setProperty_User_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "setUserProp_Access_No_Portal";
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		
		String expectedMessage = "Cannot achieve property 'setUserProp_Access_No_Portal' for user 'user4'";
		setProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void setProperty_User_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "setUserProp_Access_No_App";
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		setProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void setProperty_User_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String key = "setUserProp_Access_Ssms_Sdk";
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		
		String expectedMessage = "Cannot achieve property 'setUserProp_Access_Ssms_Sdk' for user 'user4'";
		setProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void setProperty_Group_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "setGrpProp_Access_All";
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		setProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void setProperty_Group_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "setGrpProp_Access_No_Portal";
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		
		String expectedMessage = "Cannot achieve property 'setGrpProp_Access_No_Portal' for group 'group4'";
		setProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void setProperty_Group_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "setGrpProp_Access_Ssms_Sdk";
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		
		String expectedMessage = "Cannot achieve property 'setGrpProp_Access_Ssms_Sdk' for group 'group4'";
		setProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void setProperty_Group_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String key = "setGrpProp_Access_No_App";
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		setProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void removeProperty_User_UserDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		KrnProperty krnPropertyRemove = setupKrnPropertyRemove(MiniPropertyOwner.OWNER_USER, "NotExistingUser", keys[1]);

		try {
			kernelServicesWs.removeProperty(krnPropertyRemove);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("User 'NotExistingUser' does not exist.", e.getMessage());
		}
	}

	@Test
	public void removeProperty_KrnProperty_is_null() throws Exception {

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		try {
			kernelServicesWs.removeProperty(null);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_INVALID, e.getErrorCode());
			assertEquals("removeProperty: property must not be null.", e.getMessage());
		}
	}

	@Test
	public void removeProperty_User_PropertyDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		PropertyParam propertyParam = setupPropertyParam(MiniPropertyOwner.OWNER_USER, userNames[1], "NotExistingProperty", null);

		checkPropertyNotExist(propertyParam, kernelServicesWs);
	}

	@Test
	public void removeProperty_Group_GroupDoesNotExist() throws Exception {
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		KrnProperty krnPropertyRemove = setupKrnPropertyRemove(MiniPropertyOwner.OWNER_GROUP, "NotExistingGroup", keys[1]);

		try {
			kernelServicesWs.removeProperty(krnPropertyRemove);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GROUP_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Group 'NotExistingGroup' does not exist.", e.getMessage());
		}
	}

	@Test
	public void removeProperty_Group_PropertyDoesNotExist() throws Exception {

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		KrnProperty krnPropertyRemove = setupKrnPropertyRemove(MiniPropertyOwner.OWNER_GROUP, groupNames[1], "NotExistingProperty");

		try {
			kernelServicesWs.removeProperty(krnPropertyRemove);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
			assertEquals("Property 'NotExistingProperty' for group 'group1' does not exist.", e.getMessage());
		}
	}

	@Test
	public void removeProperty_User_ReadOnly() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "removeUserPropertyReadOnly";
		int flags = PropertyFlags.READ_ONLY.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);

		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_READ_ONLY, e.getErrorCode());
			assertEquals("Cannot achieve property 'removeUserPropertyReadOnly' for group 'group4'", e.getMessage());
		}
	}

	@Test
	public void removeProperty_User() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		String userName = userNames[4];
		String key = "propertyForRemove";
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, userName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, userName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		
		//--------
		KrnProperty krnPropertyRemove = setupKrnPropertyRemove(owner, userName, key);
		kernelServicesWs.removeProperty(krnPropertyRemove);
		
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist after the test
		
		// remove a second time
		try {
			kernelServicesWs.removeProperty(krnPropertyRemove);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
			assertEquals("Property 'propertyForRemove' for user 'user4' does not exist.", e.getMessage());
		}
	}

	@Test
	public void removeProperty_Group_ReadOnly() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "removeGrpPropertyReadOnly";
		int flags = PropertyFlags.READ_ONLY.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);

		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.PROPERTY_READ_ONLY, e.getErrorCode());
			assertEquals("Cannot achieve property 'removeGrpPropertyReadOnly' for group 'group4'", e.getMessage());
		}
	}

	@Test
	public void removeProperty_Group() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		String groupName = groupNames[4];
		String key = "propertyForRemove";
		int flags = PropertyFlags.CONFIDENTIAL.getKey();
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, groupName, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, groupName, key, expirationDate, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		
		//--------
		KrnProperty krnPropertyRemove = setupKrnPropertyRemove(owner, groupName, key);
		kernelServicesWs.removeProperty(krnPropertyRemove);
		
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist after the test

		// remove a second time
		try {
			kernelServicesWs.removeProperty(krnPropertyRemove);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
			assertEquals("Property 'propertyForRemove' for group 'group4' does not exist.", e.getMessage());
		}
	}

	@Test
	public void removeProperty_User_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		String key = "removeUserProp_Access_All";
		removeProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void removeProperty_User_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		String key = "removeUserProp_Access_No_Portal";
		
		String expectedMessage = "Cannot achieve property 'removeUserProp_Access_No_Portal' for user 'user4'";
		removeProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void removeProperty_User_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		String key = "removeUserProp_Access_No_App";
		removeProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void removeProperty_User_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		String key = "removeUserProp_Access_Ssms_Sdk";
		
		String expectedMessage = "Cannot achieve property 'removeUserProp_Access_Ssms_Sdk' for user 'user4'";
		removeProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void removeProperty_Group_Access_All() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		String key = "removeGrpProp_Access_All";
		removeProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void removeProperty_Group_Access_No_Portal() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		String key = "removeGrpProp_Access_No_Portal";
		
		String expectedMessage = "Cannot achieve property 'removeGrpProp_Access_No_Portal' for group 'group4'";
		removeProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void removeProperty_Group_Access_Ssms_Sdk() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		String key = "removeGrpProp_Access_Ssms_Sdk";
		
		String expectedMessage = "Cannot achieve property 'removeGrpProp_Access_Ssms_Sdk' for group 'group4'";
		removeProperty_AccessDenied(key, flags, owner, expectedMessage);
	}

	@Test
	public void removeProperty_Group_Access_No_APP() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_GROUP;
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		String key = "removeGrpProp_Access_No_App";
		removeProperty_AccessAllowed(key, flags, owner);
	}

	@Test
	public void searchUserPropertyStringValues_Access_All() throws Exception {
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		String key = "searchStringUserProp_AccAll";
		String namePrefix = "searchStringUser_AccAll";
		searchUserPropertyStringValues_AccessAllowed(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyStringValues_Access_No_Portal() throws Exception {
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		String key = "searchStringUserProp_NoPortal";
		String namePrefix = "searchStringUser_NoPortal";
		searchUserPropertyStringValues_AccessDenied(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyStringValues_Access_No_APP() throws Exception {
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		String key = "searchStringUserProp_AccNoApp";
		String namePrefix = "searchStringUser_AccNoApp";
		searchUserPropertyStringValues_AccessAllowed(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyStringValues_Access_Ssms_Sdk() throws Exception {
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		String key = "searchStringUserProp_AccSsmsSdk";
		String namePrefix = "searchStringUser_AccSsmsSdk";
		searchUserPropertyStringValues_AccessDenied(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyValues_Access_All() throws Exception {
		int flags = PropertyFlags.ACCESS_ALL.getKey();
		String key = "searchBinUserProp_AccAll";
		String namePrefix = "searchBinUser_AccAll";
		searchUserPropertyValues_AccessAllowed(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyValues_Access_No_Portal() throws Exception {
		int flags = PropertyFlags.ACCESS_NO_PORTAL.getKey();
		String key = "searchBinUserProp_NoPortal";
		String namePrefix = "searchBinUser_NoPortal";
		searchUserPropertyValues_AccessDenied(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyValues_Access_No_APP() throws Exception {
		int flags = PropertyFlags.ACCESS_NO_APP.getKey();
		String key = "searchBinUserProp_AccNoApp";
		String namePrefix = "searchBinUser_AccNoApp";
		searchUserPropertyValues_AccessAllowed(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyValues_Access_Ssms_Sdk() throws Exception {
		int flags = PropertyFlags.ACCESS_SSMS_SDK.getKey();
		String key = "searchBinUserProp_AccSsmsSdk";
		String namePrefix = "searchBinUser_AccSsmsSdk";
		searchUserPropertyValues_AccessDenied(key, flags, namePrefix);
	}

	@Test
	public void searchUserPropertyStringValues_Type3PropertyEncrypted() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.UTF8STRING.getKey();
		int flags = PropertyFlags.VALUE_ENCRYPTED.getKey();
		String key = "type3Encrypted";
		String value = strValue1;		
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value.getBytes(StandardCharsets.UTF_8)));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, PropertyFlags.NONE.getKey(), type, value.getBytes(StandardCharsets.UTF_8))); // just test a non-encrypted property, too
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value.getBytes(StandardCharsets.UTF_8)));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyStringValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void searchUserPropertyStringValues_NoUserFound() throws Exception {
		String key = "unknownKey";
		String value = strValue1;

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		SearchResult searchResult = kernelServicesWs.searchUserPropertyStringValues(key, value);
		assertEquals(PropertySearchResultCode.NO_USERS_FOUND, searchResult.getResultcode());
		assertNull(searchResult.getList());
	}

	@Test
	public void searchUserPropertyStringValues_TooManyEntries() throws Exception {
		String key = keys[1];
		String value = strValue1;

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		SearchResult searchResult = kernelServicesWs.searchUserPropertyStringValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(2, list.size());
		assertTrue(list.contains(userNames[1]));
		assertTrue(list.contains(userNames[2]));
	}

	@Test
	public void searchUserPropertyValues_NoUserFound() throws Exception {
		String key = "unknownKey";
		byte[] value = "abc".getBytes(StandardCharsets.UTF_8);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.NO_USERS_FOUND, searchResult.getResultcode());
		assertNull(searchResult.getList());
	}

	@Test
	public void searchUserPropertyValues_TooManyEntries() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.OCTETSTRING.getKey();
		int flags = PropertyFlags.NONE.getKey(); // VALUE_ENCRYPTED
		String key = "type0"; // type0Encrypted
		byte[] value = "abc".getBytes(StandardCharsets.UTF_8);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void searchUserPropertyValues_Ok() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.OCTETSTRING.getKey();
		int flags = PropertyFlags.NONE.getKey();
		String key = "type0_single";
		byte[] value = "abc".getBytes(StandardCharsets.UTF_8);
		String userName = userNames[3];
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userName, key, expirationDate, flags, type, value));

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.OK, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(1, list.size());
		assertTrue(list.contains(userName));
	}

	@Test
	public void searchUserPropertyValues_Type0_EncryptedOrNot() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.OCTETSTRING.getKey();
		int flags = PropertyFlags.VALUE_ENCRYPTED.getKey();
		String key = "type0EncryptedOrNot";
		byte[] value = "abc".getBytes(StandardCharsets.UTF_8);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void searchUserPropertyValues_Type1_EncryptedOrNot() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.INTEGER.getKey();
		int flags = PropertyFlags.VALUE_ENCRYPTED.getKey();
		String key = "type1EncryptedOrNot";
		byte[] value = new byte[] { 0x11, 0x22, 0x33, 0x44}; // 0x11223344 = 287454020
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void searchUserPropertyValues_Type2_EncryptedOrNot() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.BOOLEAN.getKey();
		int flags = PropertyFlags.VALUE_ENCRYPTED.getKey();
		String key = "type2EncryptedOrNot";
		byte[] value = new byte[] { 0x00 }; // means false; all other byteArrays will lead to 'true' as stringValue in database
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void searchUserPropertyValues_Type3_EncryptedOrNot() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.UTF8STRING.getKey();
		int flags = PropertyFlags.VALUE_ENCRYPTED.getKey();
		String key = "type3EncryptedOrNot";
		byte[] value = "theString".getBytes(StandardCharsets.UTF_8);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void searchUserPropertyValues_Type4_EncryptedOrNot() throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.DATE.getKey();
		int flags = PropertyFlags.VALUE_ENCRYPTED.getKey();
		String key = "type4EncryptedOrNot";
		String dateString1 = "2097-03-27 12:34:56";
		byte[] value = dateString1.getBytes(StandardCharsets.UTF_8);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[2], key, expirationDate, flags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[3], key, expirationDate, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNames[4], key, expirationDate, flags, type, value));
		List<String> usersWithThisProperty = Lists.newArrayList(userNames[2], userNames[3], userNames[4]);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(3, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	@Test
	public void propertyParam_toString_id_is_null() throws Exception {
		MiniPropertyOwner userOwner = MiniPropertyOwner.OWNER_USER;
		String key = "KEY_1";
		PropertyParam propertyParam = new PropertyParam(userOwner,null, key,null);
		String stringValue = propertyParam.toString();
		assertNotNull(stringValue);
		String expectedValue = String.format("PropertyParam [owner=%s, id=null, key=%s, expiresOn=null]", userOwner, key);
		assertEquals(expectedValue, stringValue);
	}

	@Test
	public void propertyParam_toString_id_is_empty() throws Exception {
		MiniPropertyOwner userOwner = MiniPropertyOwner.OWNER_USER;
		String key = "KEY_1";
		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
		Document document = documentBuilder.newDocument();
		Element element = document.createElement("ELEMENT1");
		PropertyParam propertyParam = new PropertyParam(userOwner, element, key, null);
		String stringValue = propertyParam.toString();
		assertNotNull(stringValue);
		String expectedValue = String.format("PropertyParam [owner=%s, id=empty, key=%s, expiresOn=null]", userOwner, key);
		assertEquals(expectedValue, stringValue);
	}

	@Test
	public void propertyParam_toString_id_node_value() throws Exception {
		MiniPropertyOwner userOwner = MiniPropertyOwner.OWNER_USER;
		String key = "KEY_1";
		String nodeValue = "node_a";

		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
		Document document = documentBuilder.newDocument();
		Element root = document.createElement("root");
		document.appendChild(root);

		Node element = document.createElement("item");
		Element subItem = document.createElement("subitem");
		subItem.appendChild(document.createTextNode(nodeValue));
		element.appendChild(subItem);
		root.appendChild( element);

		PropertyParam propertyParam = new PropertyParam(userOwner, subItem, key, null);
		String stringValue = propertyParam.toString();
		assertNotNull(stringValue);
		String expectedValue = String.format("PropertyParam [owner=%s, id=%s, key=%s, expiresOn=null]", userOwner, nodeValue, key);
		assertEquals(expectedValue, stringValue);
	}

	@Test
	public void propertyParam_toString_id_is_unknown_type() throws Exception {
		MiniPropertyOwner userOwner = MiniPropertyOwner.OWNER_USER;
		String key = "KEY_1";
		PropertyParam propertyParam = new PropertyParam(userOwner, 1, key, null);
		String stringValue = propertyParam.toString();
		assertNotNull(stringValue);
		String expectedValue = String.format("PropertyParam [owner=%s, id=unknown type, key=%s, expiresOn=null]", userOwner, key);
		assertEquals(expectedValue, stringValue);
	}

	@Test
	public void krnProperty_toString() throws Exception {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setOwner(MiniPropertyOwner.OWNER_USER);
		krnProperty.setId("id");
		krnProperty.setKey("key");
		krnProperty.setExpiresOn(null);
		krnProperty.setFlags(1);
		krnProperty.setType((short)1);
		krnProperty.setBinaryValue(null);
		krnProperty.setReportingDetails(null);
		String stringValue = krnProperty.toString();
		assertNotNull(stringValue);
		String expectedValue = String.format("KrnProperty [owner=%s, id=%s, key=%s, expiresOn=%s, flags=%s, type=%s]",
				krnProperty.getOwner(),
				krnProperty.getId(),
				krnProperty.getKey(),
				krnProperty.getExpiresOn(),
				krnProperty.getFlags(),
				krnProperty.getType());
		assertEquals(expectedValue, stringValue);
		assertNull(krnProperty.getReportingDetails());
	}

	@Test
	public void searchUserPropertyValues_parameters_wrong() {
		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		try {
			kernelServicesWs.searchUserPropertyValues("   1   %2   ", new byte[5]);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Searching for user properties with key=   1   %2    and binary value failed.", e.getMessage());
		}
	}

	@Test
	public void searchUserPropertyStringValues_parameters_null() {
		KernelServicesWs kernelServicesWs = new KernelServicesWs();

		try {
			kernelServicesWs.searchUserPropertyStringValues("   1   %2   ", "   1   %3   ");
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Searching for user properties with key=   1   %2    failed.", e.getMessage());
		}
	}

	private void getProperty_AccessAllowed(String key, int flags, MiniPropertyOwner owner) throws Exception {
		String id = (owner == MiniPropertyOwner.OWNER_USER ? userNames[4] : groupNames[4]);
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, id, key, type, flags, binaryValue, null);
		
		//---------------
		// changing the property's value must succeed
		byte[] newBinaryValue = { 0x01, 0x01, 0x01, 0x01 };
		krnProperty = setupKrnProperty(owner, id, key, null, flags, type, newBinaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, id, key, type, flags, newBinaryValue, null);
	}

	private void getProperty_AccessDenied(String key, int flags, MiniPropertyOwner owner, String expectedMessage) throws Exception {
		String id = (owner == MiniPropertyOwner.OWNER_USER ? userNames[4] : groupNames[4]);
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.NO_ACCESS_TO_PROPERTY, e.getErrorCode());
			assertEquals(expectedMessage, e.getMessage());
		}
	}

	private void getProperties_AccessAllowed(int accessFlags, MiniPropertyOwner owner, String id) throws Exception {
		short type = (short) PropertyType.INTEGER.getKey();
		
		if (MiniPropertyOwner.OWNER_USER == owner) {
			userManager.addUser(id);
		} else {
			kernelGroupLogic.addGroup(id);
		}

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		for (int i = 1; i <= 5; i++) {
			String key = "getProp_" + id + "_" + i + "_" + accessFlags;

			PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);
			checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test
	
			int flags = PropertyFlags.NONE.getKey();
			if (i == 1 || i == 3 || i == 5) {
				flags = accessFlags;
			}
			KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, new byte[] {(byte) i,(byte) i,(byte) i,(byte) i});
			kernelServicesWs.setProperty(krnProperty);
		}
		
		PropertyParam propertyParam = setupPropertyParam(owner, id, null, null);
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(5, list.size());
		boolean[] verified = new boolean[5];
		for (int i = 1; i <= 5; i++) {
			String key = "getProp_" + id + "_" + i + "_" + accessFlags;

			KrnProperty krnProperty = retrievePropertyByKey(list, key);
			assertNotNull(krnProperty);
			
			int expectedFlags = PropertyFlags.NONE.getKey();
			if (i == 1 || i == 3 || i == 5) {
				expectedFlags = accessFlags;
			}
			validateKrnProperty(krnProperty, owner, id, key, type, expectedFlags, new byte[] {(byte) i,(byte) i,(byte) i,(byte) i}, null);
			verified[i-1] = true;
		}
		
		for (int i = 0; i < verified.length; i++) {
			assertTrue(verified[i]);
		}
	}

	private void getProperties_AccessDenied(int accessFlags, MiniPropertyOwner owner, String id) throws Exception {
		short type = (short) PropertyType.INTEGER.getKey();
		
		if (MiniPropertyOwner.OWNER_USER == owner) {
			userManager.addUser(id);
		} else {
			kernelGroupLogic.addGroup(id);
		}

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();

		for (int i = 1; i <= 5; i++) {
			String key = "getProp_" + id + "_" + i + "_" + accessFlags;

			PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);
			checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test
	
			int flags = PropertyFlags.NONE.getKey();
			if (i == 1 || i == 3 || i == 5) {
				flags = accessFlags;
			}
			KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, new byte[] {(byte) i,(byte) i,(byte) i,(byte) i});
			kernelServicesWs.setProperty(krnProperty);
		}
		
		PropertyParam propertyParam = setupPropertyParam(owner, id, null, null);
		List<KrnProperty> list = kernelServicesWs.getProperties(propertyParam, null, null, null);
		assertEquals(2, list.size());
		boolean[] verified = new boolean[5];
		for (int i = 1; i <= 5; i++) {
			String key = "getProp_" + id + "_" + i + "_" + accessFlags;
			KrnProperty krnProperty = retrievePropertyByKey(list, key);
			
			if (i == 1 || i == 3 || i == 5) {
				assertNull(krnProperty); // these properties must not be returned by SSMS
				verified[i-1] = true;
				continue;
			}
			
			int expectedFlags = PropertyFlags.NONE.getKey();
			validateKrnProperty(krnProperty, owner, id, key, type, expectedFlags, new byte[] {(byte) i,(byte) i,(byte) i,(byte) i}, null);
			verified[i-1] = true;
		}
		
		for (int i = 0; i < verified.length; i++) {
			assertTrue(verified[i]);
		}
	}

	private KrnProperty retrievePropertyByKey(List<KrnProperty> list, String key) {
		for (int i = 0; i < list.size(); i++) {
			KrnProperty krnProperty = list.get(i);
			if (key.equals(krnProperty.getKey())) {
				return krnProperty;
			}
		}
		return null;
	}

	private void setProperty_AccessAllowed(String key, int flags, MiniPropertyOwner owner) throws Exception {
		String id = (owner == MiniPropertyOwner.OWNER_USER ? userNames[4] : groupNames[4]);
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		byte[] newBinaryValue = { 0x01, 0x01, 0x01, 0x01 };
		krnProperty = setupKrnProperty(owner, id, key, null, flags, type, newBinaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		KrnProperty krnProperty_read = kernelServicesWs.getProperty(propertyParam);
		assertNotNull(krnProperty_read);
		validateKrnProperty(krnProperty_read, owner, id, key, type, flags, newBinaryValue, null);
	}

	private void setProperty_AccessDenied(String key, int flags, MiniPropertyOwner owner, String expectedMessage) throws Exception {
		String id = (owner == MiniPropertyOwner.OWNER_USER ? userNames[4] : groupNames[4]);
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		byte[] newBinaryValue = { 0x01, 0x01, 0x01, 0x01 };
		krnProperty = setupKrnProperty(owner, id, key, null, flags, type, newBinaryValue);
		try {
			kernelServicesWs.setProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.NO_ACCESS_TO_PROPERTY, e.getErrorCode());
			assertEquals(expectedMessage, e.getMessage());
		}
	}

	private void removeProperty_AccessAllowed(String key, int flags, MiniPropertyOwner owner) throws Exception {
		String id = (owner == MiniPropertyOwner.OWNER_USER ? userNames[4] : groupNames[4]);
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		kernelServicesWs.removeProperty(krnProperty);
		checkPropertyNotExist(propertyParam, kernelServicesWs);
	}

	private void removeProperty_AccessDenied(String key, int flags, MiniPropertyOwner owner, String expectedMessage) throws Exception {
		String id = (owner == MiniPropertyOwner.OWNER_USER ? userNames[4] : groupNames[4]);
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] binaryValue = int0x11223344AsBytes;
		PropertyParam propertyParam = setupPropertyParam(owner, id, key, null);

		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		checkPropertyNotExist(propertyParam, kernelServicesWs); // property should not exist before the test

		KrnProperty krnProperty = setupKrnProperty(owner, id, key, null, flags, type, binaryValue);
		kernelServicesWs.setProperty(krnProperty);
		
		try {
			kernelServicesWs.removeProperty(krnProperty);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.NO_ACCESS_TO_PROPERTY, e.getErrorCode());
			assertEquals(expectedMessage, e.getMessage());
		}
	}

	private void searchUserPropertyStringValues_AccessAllowed(String key, int accessFlags, String namePrefix) throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.UTF8STRING.getKey();
		String value = "myString";

		String userNoFlags1 = namePrefix + "NoFlags1";
		String userNoFlags2 = namePrefix + "NoFlags2";
		String userAccessFlags1 = namePrefix + "AccFlags1";
		String userAccessFlags2 = namePrefix + "AccFlags2";

		userManager.addUser(userNoFlags1);
		userManager.addUser(userNoFlags2);
		userManager.addUser(userAccessFlags1);
		userManager.addUser(userAccessFlags2);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags1, key, null, PropertyFlags.NONE.getKey(), type, value.getBytes()));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags2, key, null, PropertyFlags.NONE.getKey(), type, value.getBytes()));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags1, key, null, accessFlags, type, value.getBytes()));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags2, key, null, accessFlags, type, value.getBytes()));

		List<String> usersWithThisProperty = Lists.newArrayList(userNoFlags1, userNoFlags2, userAccessFlags1, userAccessFlags2);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyStringValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(4, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	private void searchUserPropertyStringValues_AccessDenied(String key, int accessFlags, String namePrefix) throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.UTF8STRING.getKey();
		String value = "myString";

		String userNoFlags1 = namePrefix + "NoFlags1";
		String userNoFlags2 = namePrefix + "NoFlags2";
		String userAccessFlags1 = namePrefix + "AccFlags1";
		String userAccessFlags2 = namePrefix + "AccFlags2";

		userManager.addUser(userNoFlags1);
		userManager.addUser(userNoFlags2);
		userManager.addUser(userAccessFlags1);
		userManager.addUser(userAccessFlags2);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags1, key, null, PropertyFlags.NONE.getKey(), type, value.getBytes()));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags2, key, null, PropertyFlags.NONE.getKey(), type, value.getBytes()));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags1, key, null, accessFlags, type, value.getBytes()));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags2, key, null, accessFlags, type, value.getBytes()));

		List<String> usersWithThisProperty = Lists.newArrayList(userNoFlags1, userNoFlags2);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyStringValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(2, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	private void searchUserPropertyValues_AccessAllowed(String key, int accessFlags, String namePrefix) throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] value = new byte[] { 0x11, 0x22, 0x33, 0x44}; // 0x11223344 = 287454020

		String userNoFlags1 = namePrefix + "NoFlags1";
		String userNoFlags2 = namePrefix + "NoFlags2";
		String userAccessFlags1 = namePrefix + "AccFlags1";
		String userAccessFlags2 = namePrefix + "AccFlags2";

		userManager.addUser(userNoFlags1);
		userManager.addUser(userNoFlags2);
		userManager.addUser(userAccessFlags1);
		userManager.addUser(userAccessFlags2);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags1, key, null, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags2, key, null, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags1, key, null, accessFlags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags2, key, null, accessFlags, type, value));

		List<String> usersWithThisProperty = Lists.newArrayList(userNoFlags1, userNoFlags2, userAccessFlags1, userAccessFlags2);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(4, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	private void searchUserPropertyValues_AccessDenied(String key, int accessFlags, String namePrefix) throws Exception {
		MiniPropertyOwner owner = MiniPropertyOwner.OWNER_USER;
		short type = (short) PropertyType.INTEGER.getKey();
		byte[] value = new byte[] { 0x11, 0x22, 0x33, 0x44}; // 0x11223344 = 287454020

		String userNoFlags1 = namePrefix + "NoFlags1";
		String userNoFlags2 = namePrefix + "NoFlags2";
		String userAccessFlags1 = namePrefix + "AccFlags1";
		String userAccessFlags2 = namePrefix + "AccFlags2";

		userManager.addUser(userNoFlags1);
		userManager.addUser(userNoFlags2);
		userManager.addUser(userAccessFlags1);
		userManager.addUser(userAccessFlags2);
		
		KernelServicesWs kernelServicesWs = setupKernelServicesWs();
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags1, key, null, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userNoFlags2, key, null, PropertyFlags.NONE.getKey(), type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags1, key, null, accessFlags, type, value));
		kernelServicesWs.setProperty(setupKrnProperty(owner, userAccessFlags2, key, null, accessFlags, type, value));

		List<String> usersWithThisProperty = Lists.newArrayList(userNoFlags1, userNoFlags2);

		SearchResult searchResult = kernelServicesWs.searchUserPropertyValues(key, value);
		assertEquals(PropertySearchResultCode.TOO_MANY_ENTRIES_FOUND, searchResult.getResultcode());
		List<String> list = searchResult.getList();
		assertNotNull(list);
		assertEquals(2, list.size());
		for (String user : usersWithThisProperty) {
			assertTrue(list.contains(user));
		}
	}

	private void prefillDatabase() throws Exception {

		//-------- users
		String[] uids = new String[userNames.length];
		for (int i = 0; i < userNames.length; i++) {
			uids[i] = userManager.addUser(userNames[i]);
		}
		
		userPropertyLogic.storeProperty(uids[1], keys[1], null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes));

		userPropertyLogic.storeProperty(uids[1], keys[2], null, PropertyFlags.CONFIDENTIAL.getKey(),
				(short) PropertyType.INTEGER.getKey(), int0x11223344AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.INTEGER.getKey(), int0x11223344AsBytes));

		userPropertyLogic.storeProperty(uids[1], keys[3], null,
				PropertyFlags.READ_ONLY.getKey() | PropertyFlags.CONFIDENTIAL.getKey(),
				(short) PropertyType.DATE.getKey(),	dateStringAsBytes, dateString);
		
		userPropertyLogic.storeOrUpdateProperty(uids[1], keys[4], expirationDate,
				PropertyFlags.VALUE_ENCRYPTED.getKey(), (short) PropertyType.BOOLEAN.getKey(),
				boolValue.toString().getBytes(StandardCharsets.UTF_8),
				ConversionUtils.calculateStringValue((short) PropertyType.BOOLEAN.getKey(), boolValue.toString().getBytes(StandardCharsets.UTF_8)));
		
		userPropertyLogic.storeProperty(uids[1], keys[5], expirationDate, PropertyFlags.UNIQUE_TO_USER.getKey(),
				(short) PropertyType.OCTETSTRING.getKey(), strValue1AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.OCTETSTRING.getKey(), strValue1AsBytes));

		userPropertyLogic.storeProperty(uids[2], keys[1], null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes));

		userPropertyLogic.storeProperty(uids[2], keys[3], null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes));

		userPropertyLogic.storeProperty(uids[3], keys[1], null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue2.getBytes(StandardCharsets.UTF_8),
				ConversionUtils.calculateStringValue((short) PropertyType.UTF8STRING.getKey(), strValue2.getBytes(StandardCharsets.UTF_8)));

		//-------- groups
		for (String groupName : groupNames) {
			kernelGroupLogic.addGroup(groupName);
		}

		Integer groupId1 = Integer.valueOf(kernelGroupLogic.getGroup(groupNames[1]).getGroupId());
		Integer groupId2 = Integer.valueOf(kernelGroupLogic.getGroup(groupNames[2]).getGroupId());
		Integer groupId3 = Integer.valueOf(kernelGroupLogic.getGroup(groupNames[3]).getGroupId());
		groupPropertyLogic.storeOrUpdateProperty(groupId1, keys[1], null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue1AsBytes, strValue1);

		groupPropertyLogic.storeOrUpdateProperty(groupId1, keys[2], null,
				PropertyFlags.CONFIDENTIAL.getKey(), (short) PropertyType.INTEGER.getKey(), int0x11223344AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.INTEGER.getKey(), int0x11223344AsBytes));

		groupPropertyLogic.storeOrUpdateProperty(groupId1, keys[3], null,
				PropertyFlags.READ_ONLY.getKey() | PropertyFlags.CONFIDENTIAL.getKey(),
				(short) PropertyType.DATE.getKey(), dateStringAsBytes, dateString);

		groupPropertyLogic.storeOrUpdateProperty(groupId1, keys[4], expirationDate,
				PropertyFlags.VALUE_ENCRYPTED.getKey(), (short) PropertyType.BOOLEAN.getKey(),
				boolValue.toString().getBytes(StandardCharsets.UTF_8),
				ConversionUtils.calculateStringValue((short) PropertyType.BOOLEAN.getKey(),	boolValue.toString().getBytes(StandardCharsets.UTF_8)));

		groupPropertyLogic.storeOrUpdateProperty(groupId1, keys[5], expirationDate,
				PropertyFlags.UNIQUE_TO_USER.getKey(), (short) PropertyType.OCTETSTRING.getKey(), strValue1AsBytes,
				ConversionUtils.calculateStringValue((short) PropertyType.OCTETSTRING.getKey(), strValue1AsBytes));

		groupPropertyLogic.storeOrUpdateProperty(groupId2, keys[1], null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue2.getBytes(StandardCharsets.UTF_8),
				ConversionUtils.calculateStringValue((short) PropertyType.UTF8STRING.getKey(), strValue2.getBytes(StandardCharsets.UTF_8)));

		groupPropertyLogic.storeOrUpdateProperty(groupId3, keys[3], null,
				PropertyFlags.VALUE_ENCRYPTED.getKey(), (short) PropertyType.DATE.getKey(),
				dateStringAsBytes, dateString);
	}

	private KernelServicesWs setupKernelServicesWs() {
		KernelServicesWs kernelServicesWs = new KernelServicesWs();
		kernelServicesWs.kernelSvcPropertyLogic = kernelPropertyLogic;
		return kernelServicesWs;
	}

	private PropertyParam setupPropertyParam(MiniPropertyOwner owner, String id, String key, Date expiresOn) {
		PropertyParam propertyParam = new PropertyParam();
		propertyParam.setOwner(owner);
		propertyParam.setId(id);
		propertyParam.setKey(key);
		propertyParam.setExpiresOn(expiresOn);
		return propertyParam;
	}

	private KrnProperty setupKrnProperty(MiniPropertyOwner owner, String userName, String key, Date expiresOn,
			int flags, short type, byte[] binaryValue) {
		return new KrnProperty(owner, userName, key, expiresOn, flags, type, binaryValue, null);
	}

	private KrnProperty setupKrnPropertyRemove(MiniPropertyOwner owner, String userName, String key) {
		KrnProperty krnProperty = new KrnProperty();
		krnProperty.setId(userName);
		krnProperty.setKey(key);
		krnProperty.setOwner(owner);
		return krnProperty;
	}

	private void checkPropertyNotExist(PropertyParam propertyParam, KernelServicesWs kernelServicesWs) {
		try {
			kernelServicesWs.getProperty(propertyParam);
			fail("Exception expected");
		} catch (KernelServicesWSFault e) {
			assertEquals(ErrorCodes.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
			String owner = propertyParam.getOwner() == MiniPropertyOwner.OWNER_GROUP ? "group" : "user";
			assertEquals("Property '" + propertyParam.getKey() + "' for " + owner + " '" + propertyParam.getId() + "' does not exist.", e.getMessage());
		}
	}

	private void validateKrnProperty(KrnProperty krnProperty, MiniPropertyOwner owner, String id, String key, short type, int flags, byte[] binaryValue, Date expiresOn) {
		assertEquals(owner, krnProperty.getOwner());
		assertEquals(id, krnProperty.getId());
		assertEquals(key, krnProperty.getKey());
		assertEquals(type, krnProperty.getType());
		assertEquals(flags, krnProperty.getFlags());
		assertArrayEquals(binaryValue, krnProperty.getBinaryValue());
		if (expiresOn == null) {
			assertNull(krnProperty.getExpiresOn());
		} else {
			//assertEquals(expiresOn.getTime(), krnProperty.getExpiresOn().getTime());
			if (krnProperty.getExpiresOn() instanceof Timestamp) {
				assertTrue(krnProperty.getExpiresOn().getTime() / 1000 == expiresOn.getTime() / 1000
						|| (krnProperty.getExpiresOn().getTime() / 1000) - 1 == expiresOn.getTime() / 1000);
			} else {
				assertEquals(expiresOn.getTime(), krnProperty.getExpiresOn().getTime());
			}
		}
	}
}