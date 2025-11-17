package com.kobil.ssms.kernel.presentation.jsf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.List;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingBuffer;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.filter.FilterItem;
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
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.MultiTenantInjects;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelGroupHelperAbstract {
	
	protected static JavaArchive addGenericDependencies(JavaArchive archive) {
		
		return archive
				.addClasses(
						EntityTransactionInterceptor.class, TransactionMethodStackProducer.class, KernelNodeLogic.class,
						UserSession.class, RoleCertificateManager.class, KernelAuthorizationRequirements.class,
						X509CertificateLogic.class, RolePermissionAssignment.class, PermissionEscape.class,
						DatabaseEncryption.class, RolePermissionLogic.class, KernelRoleLogic.class,
						InformationManager.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
						KernelConfigLogic.class, KernelAuditingLogic.class, KernelCommunicationLogic.class,
						MembershipLogic.class, KernelSettingsProducer.class, LocalConfigProvider.class,
						CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
						LicenceService.class, ServerLogic.class, UpdateLoginDate.class, KernelGroupLogic.class,
						KernelMgtAuditingLogic.class, KernelAuditingBuffer.class,  KernelAuditingAssignment.class, KernelUserGroupLogic.class,
						TraceTestHandler.class, TestTraceManager.class, SpanInformationLogicKernel.class,
						KernelGroupHelper.class, LocaleBean.class, KernelCVCertificateLogic.class,
						IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
						IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class
						, IamConfigHolder.class, TokenVerifier.class)
				.addClasses(MultiTenantInjects.INJECTIONS)
				.addAsManifestResource(new StringAsset(("<beans><interceptors><class>"
						+ EntityTransactionInterceptor.class.getName() + "</class></interceptors></beans>")),
						ArchivePaths.create("beans.xml"));
	}

	@Inject
	private KernelGroupHelper kernelGroupHelper;

	@Inject
	private EntityManager em;

	@Inject
	private KernelGroupLogic kernelGroupLogic;
	
	@Inject
	private TenantContext tenantContext;
	
	@Inject 
	private MasterTenant masterTenant;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	UserSession userSession;

	private static final int operatorRoleId = 1;
	private static final String operatorName = "IT-test";

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Before
	public void setup() throws KernelTenantException, RolePermissionLogicException {
		tenantContext.initTenantByKsTenantId(masterTenant.getKsTenantId());
		
		userSession.setCommonName(operatorName);
		KernelRole sysRole = kernelRoleLogic.getKernelRoleById(operatorRoleId);
		userSession.setRole(sysRole);
	}

	@Test
	public void getGroupsDropdownData() throws Exception {
		String groupName = "groupname";

		try {
			addGroupToDatabase(groupName);
			List<FilterItem> groups = kernelGroupHelper.getGroupsDropdownData();
			assertNotNull(groups);
			assertEquals(1, groups.size());
			FilterItem item = groups.get(0);
			assertEquals("wrong label", groupName, item.getLabel());
			assertEquals("wrong value", groupName, item.getValue());
		} finally {
			// cleanup
			removeGroup(groupName);
		}
	}

	@Test
	public void getGroupsDropdownData_GroupNameWithBackslash() throws Exception {
		String groupNameWithBackslash = "group\\WithBackslash";
		String groupNameWithBackslash_escaped = "group\\\\WithBackslash";

		try {
			addGroupToDatabase(groupNameWithBackslash);
			List<FilterItem> groups = kernelGroupHelper.getGroupsDropdownData();
			assertNotNull(groups);
			assertEquals(1, groups.size());
			FilterItem item = groups.get(0);
			assertEquals("wrong label", groupNameWithBackslash, item.getLabel());
			assertEquals("wrong value", groupNameWithBackslash_escaped, item.getValue());
		} finally {
			// cleanup
			removeGroup(groupNameWithBackslash);
		}
	}

	private KernelGroup validateGroupExists(String groupName) throws Exception {
		KernelGroup group = kernelGroupLogic.getGroup(groupName);
		assertNotNull("Group must exist", group);
		assertEquals("wrong groupName", groupName, group.getGroupName());
		return group;
	}

	private String addGroupToDatabase(String groupName) throws Exception {
		kernelGroupLogic.addGroup(groupName);
		KernelGroup kernelGroup = validateGroupExists(groupName);
		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD,
				groupName,
				String.format("Group id: %d, Group name: %s, Auto grouping: false, tenantId: %s", kernelGroup.getGroupId(), groupName, tenantContext.getKsTenantId()),
				KernelModuleControl.ID, operatorName, operatorRoleId, null);
		return groupName;
	}

	private void removeGroup(String groupName) throws Exception {
		kernelGroupLogic.removeGroup(groupName);
		assertNull("Group must not exist", kernelGroupLogic.getGroup(groupName));
	}
}
