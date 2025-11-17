package com.kobil.ssms.kernel.logic.property;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.text.ParseException;
import java.util.Date;
import java.util.GregorianCalendar;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelGroupProperty;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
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
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.property.PropertyLogicException.ErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

@RunWith(Arquillian.class)
public abstract class GroupPropertyAbstract {

	@Inject
	private KernelGroupLogic kernelGroupLogic;

	@Inject
	private GroupPropertyLogic groupPropertyLogic;
	
	@Inject
	EntityManager entityManager;
	
	private static boolean firstTest = true;

	String[] groupNames = { "group1", "group2", "group3" };
	String[] keys = { "key1", "key2", "key3", "key4", "key5" };

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelConfigLogic.class, KernelNodeLogic.class,
				EntityTransactionInterceptor.class, KernelSettingsProducer.class, UserSession.class, ServerLogic.class,
				CommunicationManager.class, KernelCommunicationLogic.class, MembershipLogic.class,
				KernelRemoteLogic.class, LicenceService.class, ModuleManager.class, PathProvider.class,
				LocalConfigProvider.class, TransactionMethodStackProducer.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, KernelSettings.class, KernelGroupLogic.class,
				GroupPropertyLogic.class, TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class,
				LicenceLogic.class, InformationManager.class, KernelAuditingLogic.class, UserRoleMgtLogic.class,
				UserManager.class, SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class,
				KernelUserGroupLogic.class, TestTraceManager.class, TenantSessionContext.class, MasterTenant.class,
				ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class,LocaleBean.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@BeforeClass
    public static void setupClass() {
        firstTest = true;
    }
	
	@Before
	public void setup() throws Exception {
		if (firstTest == true) {			
			firstTest = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			for (String groupName : groupNames) {
				kernelGroupLogic.addGroup(groupName);
			}
		}
	}

	@Test
	public void testProperty() throws PropertyLogicException, LogicLayerException, ParseException {
		String strValue1 = "property1";
		String strValue2 = "property2";
		String intValue = "123";
		Date dateValue = GregorianCalendar.getInstance().getTime();
		Boolean boolValue = Boolean.TRUE;

		// store some data
		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId()), keys[0], null,
				PropertyFlags.NONE.getKey(), (short) PropertyType.UTF8STRING.getKey(), strValue1.getBytes(), strValue1);

		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId()), keys[1], null,
				PropertyFlags.CONFIDENTIAL.getKey(), (short) PropertyType.INTEGER.getKey(), intValue.getBytes(),
				intValue);

		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId()), keys[2], null,
				PropertyFlags.VALUE_ENCRYPTED.getKey(), (short) PropertyType.DATE.getKey(), dateValue.toString()
						.getBytes(), dateValue.toString());

		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId()), keys[3], null,
				PropertyFlags.READ_ONLY.getKey(), (short) PropertyType.BOOLEAN.getKey(), boolValue.toString()
						.getBytes(), boolValue.toString());

		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId()), keys[4], null,
				PropertyFlags.UNIQUE_TO_USER.getKey(), (short) PropertyType.OCTETSTRING.getKey(), strValue1.getBytes(),
				strValue1);

		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[1]).getGroupId()), keys[0], null,
				PropertyFlags.NONE.getKey(), (short) PropertyType.UTF8STRING.getKey(), strValue2.getBytes(), strValue2);

		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[1]).getGroupId()), keys[2], null,
				PropertyFlags.NONE.getKey(), (short) PropertyType.DATE.getKey(), dateValue.toString().getBytes(),
				dateValue.toString());

		// test reading of non encrypted data
		KernelGroupProperty property = groupPropertyLogic.getProperty(kernelGroupLogic.getGroup(groupNames[1])
				.getGroupId(), keys[2]);
		assertNotNull("No property stored.", property);
		assertEquals("Wrong property data string stored.", dateValue.toString(), property.getStrValue());
		assertEquals("Wrong property data binary stored.", dateValue.toString(), new String(property.getBinaryValue()));

		// test encrypted data
		property = groupPropertyLogic.getProperty(kernelGroupLogic.getGroup(groupNames[0]).getGroupId(), keys[2]);
		assertNotNull("No property stored.", property);
		// encrypted data is never stored as string, so we check null
		assertEquals("Wrong encrypted property data string stored.", null, property.getStrValue());
		assertEquals("Wrong encrypted property data binary stored.", dateValue.toString(),
				new String(property.getDecryptedBinaryValue()));

		// test whether two different group ids are mixed up
		property = groupPropertyLogic.getProperty(kernelGroupLogic.getGroup(groupNames[0]).getGroupId(), keys[0]);
		assertNotNull("No property stored.", property);
		assertEquals("Wrong property data string returned.", strValue1, property.getStrValue());
		assertEquals("Wrong property data binary returned.", strValue1, new String(property.getBinaryValue()));

		property = groupPropertyLogic.getProperty(kernelGroupLogic.getGroup(groupNames[1]).getGroupId(), keys[0]);
		assertNotNull("No property stored.", property);
		assertEquals("Wrong property data string returned.", strValue2, property.getStrValue());
		assertEquals("Wrong property data binary returned.", strValue2, new String(property.getBinaryValue()));

		// test changing property
		String strValue3 = "property3";
		groupPropertyLogic.storeOrUpdateProperty(
				Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId()), keys[0], null,
				PropertyFlags.NONE.getKey(), (short) PropertyType.UTF8STRING.getKey(), strValue3.getBytes(), strValue3);

		property = groupPropertyLogic.getProperty(kernelGroupLogic.getGroup(groupNames[0]).getGroupId(), keys[0]);
		assertNotNull("Property deleted instead of changed.", property);
		assertEquals("Wrong property data string stored.", strValue3, property.getStrValue());
		assertEquals("Wrong property data binary stored.", strValue3, new String(property.getBinaryValue()));

		// test removing property
		groupPropertyLogic.removeProperty(kernelGroupLogic.getGroup(groupNames[0]).getGroupId(), keys[0]);
		try {
			groupPropertyLogic.getProperty(kernelGroupLogic.getGroup(groupNames[0]).getGroupId(), keys[0]);
			fail("Exception expected.");
		} catch (PropertyLogicException e) {
			assertEquals("Wrong error code.", ErrorCode.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
		}
		// remove a second time
		try {
			groupPropertyLogic.removeProperty(kernelGroupLogic.getGroup(groupNames[0]).getGroupId(), keys[0]);
			fail("Exception expected.");
		} catch (PropertyLogicException e) {
			assertEquals("Wrong error code.", ErrorCode.REQUESTED_PROPERTY_NOT_FOUND, e.getErrorCode());
		}
	}
	
	@Test
	public void doesPropertyExists_propertyDoesNotExist() throws PropertyLogicException, LogicLayerException {
		Integer groupId = Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId());
		assertFalse(groupPropertyLogic.doesPropertyExists(groupId, "notExistingKey"));
	}

	@Test
	public void doesPropertyExists_propertyExist() throws PropertyLogicException, LogicLayerException {
		Integer groupId = Integer.valueOf(kernelGroupLogic.getGroup(groupNames[0]).getGroupId());
		String key = "myKey";
		String strValue = "myValue";

		assertFalse(groupPropertyLogic.doesPropertyExists(groupId, key));

		groupPropertyLogic.storeOrUpdateProperty(groupId, key, null, PropertyFlags.NONE.getKey(),
				(short) PropertyType.UTF8STRING.getKey(), strValue.getBytes(), strValue);

		assertTrue(groupPropertyLogic.doesPropertyExists(groupId, key));
	}
	
}