package com.kobil.ssms.kernel.logic.dbresources;

import com.kobil.ssms.kernel.entity.KernelTextResource;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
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
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.Assert.*;

@RunWith(Arquillian.class)
public abstract class DbTextResourcesAbstract {

	@Inject
	private DbTextResources dbTextResources;

	@Inject
	private EntityManager em;

	@Inject
	private TenantContext tenantCtx;

	private static final String MODULE = "TESTMODULE";

	static final String MODULE_ID = KernelModuleControl.ID;

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelConfigLogic.class, KernelNodeLogic.class,
				EntityTransactionInterceptor.class, KernelSettingsProducer.class, UserSession.class, ServerLogic.class,
				CommunicationManager.class, KernelCommunicationLogicFake.class, MembershipLogic.class,
				LicenceService.class, ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
				TransactionMethodStackProducer.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, DbTextResources.class, RolePermissionLogic.class,
				KernelRoleLogic.class, LicenceLogic.class, KernelAuditingLogic.class, InformationManager.class,
				KernelRoleLogic.class, UserRoleMgtLogic.class, UserManager.class, SsmsAudit.class,
				ITTestAuditingLogic.class, TestTraceManager.class, UpdateLoginDate.class, TenantSessionContext.class,
				MasterTenant.class, KernelTenantLogic.class, ReadonlyEntityManager.class,
				KernelCVCertificateLogic.class, LocaleBean.class, SpanInformationLogicKernel.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				SsmsMonitorManager.class, EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@BeforeClass
	public static void setup() {
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();
	}

	@Test
	public void testSaveDbTextResource() {
		String moduleId = "TESTMODULE2";
		Locale locale = Locale.ITALIAN;
		String country = null;
		String variant = null;

		saveDbTextResource(moduleId, locale, country, variant);

		//second save needs for test KernelAuditingAction.SSMSMODIFY audit record
		saveDbTextResource(moduleId, locale, country, variant);

		KernelTextResource kernelTextResource = getTextResource(moduleId, locale.getLanguage(), country);

		AuditingTestUtils.verifyLastButOneAudit(em,
				KernelAuditingSubject.SSMSTEXTRESOURCE,
				KernelAuditingAction.SSMSADD,
				String.valueOf(kernelTextResource.getId()),
				String.format("TextResource changed: for moduleid: %s, language: %s", moduleId, locale.getLanguage()),
				KernelModuleControl.ID);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSTEXTRESOURCE,
				KernelAuditingAction.SSMSMODIFY,
				String.valueOf(kernelTextResource.getId()),
				String.format("TextResource changed: for moduleid: %s, language: %s", moduleId, locale.getLanguage()),
				KernelModuleControl.ID);
	}

	private ResourceBundle saveDbTextResource(String moduleId, Locale locale, String country, String variant) {
		boolean saved = false;

		ResourceBundle resourceBundle = ResourceBundle.getBundle(TestMessages.class.getName(), locale);

		try {
			saved = dbTextResources.saveDbTextResource(moduleId, locale.getLanguage(), country, variant, resourceBundle);
			assertTrue("Could not save resource bundle", saved);
		} catch (TextResourceLogicException e) {
			fail("Got exception while saving resource bundle to database." + e);
		}

		if (saved == false) {
			return null;
		}

		return resourceBundle;
	}

	private ResourceBundle getDbTextResource(String moduleId, Locale locale, String country) {
		ResourceBundle resourceBundle = null;

		try {
			resourceBundle = dbTextResources.getDbTextResource(moduleId, locale.getLanguage(), country);
		} catch (TextResourceLogicException e) {
			fail("Got exception while getting resource bundle from database." + e);
		}

		return resourceBundle;
	}

	@Test
	public void testGetDbTextResource() {
		String moduleId = MODULE;
		Locale locale = Locale.ENGLISH;
		String country = null;
		String variant = null;

		// first add a bundle to the database
		ResourceBundle resourceBundle = saveDbTextResource(moduleId, locale, country, variant);

		// then try to read it

		// both resource bundles have to be equal
		ResourceBundle mergedBundle = getDbTextResource(moduleId, locale, country);
		assertEquals("Loaded bundle does not equal the saved bundle", DbTextResources.getProperties(resourceBundle), DbTextResources.getProperties(mergedBundle));

		// test the values 
		assertEquals("Loaded bundle does not contain key1", "Value 1", mergedBundle.getString("key1"));
		assertEquals("Loaded bundle does not contain key2", "Default 2", mergedBundle.getString("key2"));

		// try to read a non existing resource bundle
		// we expect the resource bundle to be null
		assertNull("Could load non existent bundle", getDbTextResource(moduleId, Locale.FRENCH, country));

		// Validation of audit data not needed here
	}

	@Test
	public void testRemoveDbTextResource() {
		String moduleId = MODULE;
		Locale locale = Locale.ENGLISH;
		String country = null;
		String variant = null;

		// first add a bundle to the database
		ResourceBundle resourceBundle = saveDbTextResource(moduleId, locale, country, variant);

		// check whether it was saved (it should not be null)
		assertNotNull("Loaded bundle is null", resourceBundle);

		// now delete the bundle
		try {
			assertTrue("Resource bundle could not be deleted", dbTextResources.removeDbTextResource(moduleId, locale.getLanguage(), country, variant));
		} catch (TextResourceLogicException e) {
			fail("Got exception while deleting resource bundle." + e);
		}

		// try to read the now not existing resource bundle

		// we expect the resource bundle to be null
		assertNull("Could load non existent bundle", getDbTextResource(moduleId, locale, country));

		// now delete a bundle which does not exist
		try {
			assertFalse("Non existent resource bundle could be deleted", dbTextResources.removeDbTextResource(moduleId, locale.getLanguage(), country, variant));
		} catch (TextResourceLogicException e) {
			fail("Got exception while deleting resource bundle." + e);
		}

		// Validation of audit data not needed here
	}

	@Test
	public void testGetDbTextResourceList() {
		String moduleId = MODULE;
		Locale locale = Locale.ENGLISH;
		String country = null;
		String variant = null;

		// first add a bundle to the database
		saveDbTextResource(moduleId, locale, country, variant);

		// then try to read it
		// the loaded list has to have some entries
		try {
			assertTrue("Loaded bundle is empty", dbTextResources.getDbTextResourceList(moduleId, locale.getLanguage(), country, variant).size() > 0);
		} catch (TextResourceLogicException e) {
			fail("Got exception while getting resource bundle from database." + e);
		}

		// try to read a non existing resource bundle
		// we expect the resource bundle to be null

		try {
			assertNull("Could load non existent bundle", dbTextResources.getDbTextResourceList(moduleId, Locale.FRENCH.getLanguage(), country, variant));
		} catch (TextResourceLogicException e) {
			fail("Got exception while getting resource bundle from database." + e);
		}

		// Validation of audit data not needed here
	}

	@Test
	public void testGetAvailableLanguages() {
		String moduleId = MODULE;
		Locale locale = Locale.ENGLISH;
		String country = null;
		String variant = null;

		// first add a bundle to the database
		saveDbTextResource(moduleId, locale, country, variant);
		saveDbTextResource(moduleId, Locale.GERMAN, country, variant);

		assertEquals("Got wrong number of available languages", 2, dbTextResources.getAvailableLanguages(moduleId).size());

		// Validation of audit data not needed here
	}

	private KernelTextResource getTextResource(String moduleId, String language, String country) {
		KernelTextResource result = null;
		try {
			ReflectionUtils.setSuperclassPrivateField(DbTextResources.class, dbTextResources, "tenantCtx", tenantCtx);
			dbTextResources.entityManager = em;
			Object[] objs = { moduleId, language, country};
			Class<?>[] types = {String.class, String.class, String.class};
			result = (KernelTextResource) ReflectionUtils.invokeMethod(dbTextResources, "getTextResource", objs, types);
		} catch (Exception ignore) {}
		return result;
	}
}
