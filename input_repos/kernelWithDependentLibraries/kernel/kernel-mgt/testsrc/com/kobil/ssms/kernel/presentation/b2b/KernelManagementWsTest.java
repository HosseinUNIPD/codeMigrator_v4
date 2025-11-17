package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.jws.WebMethod;
import javax.persistence.PersistenceException;
import javax.persistence.metamodel.ManagedType;
import javax.persistence.metamodel.SingularAttribute;
import javax.xml.ws.Holder;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTextResource;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificateExtension;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.AdvancedSettingsWsProxy;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException.TextResourceErrorCode;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * This class contains test cases for {@link KernelManagementWs}.
 * 
 * @author Markus Alberstadt / Joachim Frank
 *
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(com.mchange.io.FileUtils.class)
public class KernelManagementWsTest {

	private static final String SETTING_ROWS_PER_PAGE = "Rows Per Page";

	private static final String SETTING_CLUSTER_COMMUNICATION_PORT = "Cluster Communication Port";

	private static final String NEW_ROLE_NAME = "newRoleName";

	private static final String OLD_ROLE_NAME = "oldRoleName";

	private static final String EMAIL = "operator@kobil.com";

	private static final String PASSWORD = "123456";

	private static final String ROLE_NAME = RoleType.HELPDESK.getName();

	private static final String NAME = "testOperator";

	private static final String SSMS_CA_PASSWORD = "123456";

	private static final String ISSUER_DN = "CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE";

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		addJPAAttribute();
	}

	private static KernelManagementWs prepareKernelManagementWs(Permission permission) {
		return prepareKernelManagementWs(permission, true);
	}

	private static KernelManagementWs prepareKernelManagementWs(Permission permission, boolean userHasPermission) {
		
		KernelManagementWs kernelManagementWs = new KernelManagementWs();		

		kernelManagementWs.userSession = mock(UserSession.class);
		when(kernelManagementWs.userSession.isUserinRole(permission)).thenReturn(userHasPermission);
		KernelX509Certificate fakeCertificate = new KernelX509Certificate();
		KernelX509CertificatePK pk = new KernelX509CertificatePK("DoesNotMatter", "DoesNotMatter");
		fakeCertificate.setId(pk);
		when(kernelManagementWs.userSession.getOperator()).thenReturn(fakeCertificate);
		
		UserManager userManager = new UserManager();
		kernelManagementWs.userManager = userManager;
		
		kernelManagementWs.kernelCommunicationInterface = mock(KernelCommunicationInterface.class);

		kernelManagementWs.roleCertificateManager = mock(RoleCertificateManager.class);

		kernelManagementWs.advancedSettingsWsProxy = new AdvancedSettingsWsProxy();
		kernelManagementWs.advancedSettingsWsProxy = new AdvancedSettingsWsProxy();

		kernelManagementWs.kernelConfigLogic = mock(KernelConfigLogic.class);
		kernelManagementWs.kernelTenantLogic = mock(KernelTenantLogic.class);
		kernelManagementWs.kernelRoleLogic = mock(KernelRoleLogic.class);
		kernelManagementWs.eventRequestLogic = mock(EventRequestLogic.class);
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		kernelManagementWs.dbTextResources = mock(DbTextResources.class);

        TenantContext tenantCtx = mock(TenantContext.class);
        when(tenantCtx.getKsTenantId()).thenReturn(UUID.randomUUID());

        DefaultTenant defaultTenant = mock(DefaultTenant.class);
        when(defaultTenant.get()).thenReturn(new KernelTenant());
        
        kernelManagementWs.tenantCtx = tenantCtx;

		SingularAttribute<KernelEventRequest, EventRequestStatus> role = Mockito.mock(SingularAttribute.class);
		JPAFilterColumnInfo REQUEST_ROLE = new JPAFilterColumnInfo(role, FilterType.STRING);
		kernelManagementWs.allowedOperatorSortColumns.put("role", REQUEST_ROLE);

		SingularAttribute<KernelEventRequest, EventRequestStatus> subjectDN = Mockito.mock(SingularAttribute.class);
		JPAFilterColumnInfo REQUEST_SUBJECT_DN = new JPAFilterColumnInfo(subjectDN, FilterType.STRING);
		kernelManagementWs.allowedOperatorSortColumns.put("subjectDN", REQUEST_SUBJECT_DN);

		kernelManagementWs.allowedRoleSortColumns.put("subjectDN", REQUEST_SUBJECT_DN);
		kernelManagementWs.allowedRoleSortColumns.put("role", REQUEST_ROLE);
        
		return kernelManagementWs;
	}

	private static SsmsNode createSsmsNode(final String nodeID, final URL internalUrl, final URL externalUrl,
			final SsmsNodeState nodeState, final SsmsNodeType nodeType, final boolean online) {

		SsmsNode node = new SsmsNode();
		node.setNodeID(nodeID);
		node.setInternalUrl(internalUrl);
		node.setExternalUrl(externalUrl);
		node.setNodeState(nodeState);
		node.setNodeType(nodeType);
		node.setOnline(online);

		return node;
	}

	@Test
	public void getNodes_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_VIEW, false);

		try {
			kernelManagementWs.getNodes();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getNodes_unsuccessfully() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_VIEW);

		/**
		 * error, COMMUNICATOR_IS_NOT_ACTIVE
		 */
		when(kernelManagementWs.kernelCommunicationInterface.getNodes()).thenThrow(
				new LogicLayerException(CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE, "unimportant"));

		try {
			kernelManagementWs.getNodes();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot retrieve node list. ", e.getMessage());
		}

		/**
		 * error, runtime error
		 */
		doThrow(new RuntimeException("unimportant")).when(kernelManagementWs.kernelCommunicationInterface).getNodes();

		try {
			kernelManagementWs.getNodes();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot retrieve node list. ", e.getMessage());
		}

	}

	@Test
	public void getNodes_success() throws Exception {

		String nodeID = "1";
		URL internalUrl = new URL("https://internalUrl");
		URL externalUrl = new URL("https://externalUrl");
		SsmsNodeState nodeState = SsmsNodeState.ENABLED;
		SsmsNodeType nodeType = SsmsNodeType.MGT;

		Set<SsmsNode> internalNodes = new HashSet<SsmsNode>();
		SsmsNode internalNode = createSsmsNode(nodeID, internalUrl, externalUrl, nodeState, nodeType, false);
		internalNodes.add(internalNode);

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_VIEW);

		when(kernelManagementWs.kernelCommunicationInterface.getNodes()).thenReturn(internalNodes);

		/**
		 * success
		 */
		List<SsmsNode> result = kernelManagementWs.getNodes();
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(internalUrl + KernelManagementWs.MGT_URL_PATTERN, result.get(0).getInternalUrl().toString());
		assertEquals(externalUrl + KernelManagementWs.MGT_URL_PATTERN, result.get(0).getExternalUrl().toString());
		assertEquals(false, result.get(0).isOnline());
		assertEquals(SsmsNodeType.MGT, result.get(0).getNodeType());

	}

	@Test
	public void removeUser_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_USER_MANAGE, false);

		try {
			kernelManagementWs.removeUser(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void removeUser_Null() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_USER_MANAGE);

		/**
		 * null user
		 */
		try {
			kernelManagementWs.removeUser(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, the userID is null or empty.", e.getMessage());
		}

		/**
		 * empty user
		 */
		try {
			kernelManagementWs.removeUser("");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, the userID is null or empty.", e.getMessage());
		}
	}

	@Test
	public void addUrlSuffix_successfully() throws Exception {

		String nodeID = "1";
		URL internalUrl = new URL("https://internal.localhost:8444/webapp-mgt");
		URL externalUrl = new URL("https://external.localhost:8444/webapp-mgt");
		SsmsNodeState nodeState = SsmsNodeState.ENABLED;
		SsmsNodeType nodeType = SsmsNodeType.MGT;

		List<SsmsNode> internalNodes = new ArrayList<SsmsNode>();
		SsmsNode internalNode = createSsmsNode(nodeID, internalUrl, externalUrl, nodeState, nodeType, false);
		internalNodes.add(internalNode);

		List<SsmsNode> result = KernelManagementWs.addUrlSuffix(internalNodes);
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(nodeID, result.get(0).getNodeID());
		assertEquals(internalUrl + KernelManagementWs.MGT_URL_PATTERN, result.get(0).getInternalUrl().toString());
		assertEquals(externalUrl + KernelManagementWs.MGT_URL_PATTERN, result.get(0).getExternalUrl().toString());
		assertEquals(false, result.get(0).isOnline());
		assertEquals(SsmsNodeType.MGT, result.get(0).getNodeType());

	}

	@Test
	public void addUser_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_USER_MANAGE, false);

		try {
			kernelManagementWs.addUser(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addUser_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_USER_MANAGE);

		// case : user-ID is null.
		try {
			kernelManagementWs.addUser(null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add user [userId: null].", e.getMessage());
		}

		// case : user-ID is empty.
		try {
			kernelManagementWs.addUser("");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add user [userId: ].", e.getMessage());
		}

		// case : user-ID with spaces.
		try {
			kernelManagementWs.addUser("  ");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add user [userId:   ].", e.getMessage());
		}

		// case : user-ID more than 64 character.
		try {
			kernelManagementWs.addUser("01234567890123456789012345678901234567890123456789012345678901234");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add user [userId: 01234567890123456789012345678901234567890123456789012345678901234].", e.getMessage());
		}
	}

	@Test
	public void getGroups_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_VIEW, false);

		try {
			kernelManagementWs.getGroups(null, null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getGroups_wrongUsage() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_VIEW);

		// case : filter is null.
		try {
			kernelManagementWs.getGroups(null, null, null, null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("getGroups: Error, the filter is null or empty.", e.getMessage());
		}

		// case : filter is empty.
		try {
			kernelManagementWs.getGroups("", null, null, null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("getGroups: Error, the filter is null or empty.", e.getMessage());
		}

		// case : filter with spaces.
		try {
			kernelManagementWs.getGroups("  ", null, null, null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("getGroups: Error, the filter is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAuditingItems_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_AUDITING_VIEW, false);

		try {
			kernelManagementWs.getAuditingItems(null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getAuditingItems_wrongUsage() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_AUDITING_VIEW);

		try {
			kernelManagementWs.getAuditingItems(null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("auditingFilter must not be null.", e.getMessage());
		}
		
		KernelAuditingFilter kernelAuditingFilter = new KernelAuditingFilter();
		try {
			kernelManagementWs.getAuditingItems(kernelAuditingFilter, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("auditingFilter: either 'from date' or 'to date' (or both) must be set.", e.getMessage());
		}
	}

	@Test
	public void getMonitoring_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_MONITORING_VIEW, false);

		try {
			kernelManagementWs.getMonitoring(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getMonitoring_wrongUsage() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_MONITORING_VIEW);

		try {
			kernelManagementWs.getMonitoring(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("getMonitoring: monitoringParam must not be null.", e.getMessage());
		}
	}

	@Test
	public void getOperators_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_VIEW, false);

		try {
			kernelManagementWs.getOperators(null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getOperators_OrderFieldNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_VIEW);
		String orderFieldNull = null;

		try {
			kernelManagementWs.getOperators(null, new OrderInput(orderFieldNull, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("wrong error message", "Error, the value of order.field is empty", e.getMessage());
		}
	}

	@Test
	public void getOperators_OrderFieldEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_VIEW);
		String orderField = "";

		try {
			kernelManagementWs.getOperators(null, new OrderInput(orderField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("wrong error message", "Error, the value of order.field is empty", e.getMessage());
		}
	}

	@Test
	public void getOperators_OrderFieldWhitespace() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_VIEW);
		String orderField = " ";

		try {
			kernelManagementWs.getOperators(null, new OrderInput(orderField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("wrong error message", "Error, the value of order.field is empty", e.getMessage());
		}
	}

	@Test
	public void getOperators_OrderFieldInvalid() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_VIEW);
		String unknownField = "MyUnknownOrderField";

		try {
			kernelManagementWs.getOperators(null, new OrderInput(unknownField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("wrong error message", "Error, the value of order.field is invalid", e.getMessage());
		}
	}

	@Test
	public void getOperators_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_VIEW);
		kernelManagementWs.roleCertificateManager = null; // forces NPE

		try {
			kernelManagementWs.getOperators(new OperatorFilter(), null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot get operator list.", e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_PermissionDenied() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, false);
		byte[] rolePermissions = "someData".getBytes(StandardCharsets.UTF_8);

		try {
			kernelManagementWs.importRolePermissions(rolePermissions);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_ImportDataAreNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		byte[] rolePermissions = null;

		try {
			kernelManagementWs.importRolePermissions(rolePermissions);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "rolePermissions must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_ImportDataAreEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		byte[] rolePermissions = "".getBytes();

		try {
			kernelManagementWs.importRolePermissions(rolePermissions);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "rolePermissions must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_Exception_FailedParsingData() throws Exception {
		byte[] rolePermissions = "someData".getBytes(StandardCharsets.UTF_8);

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		kernelManagementWs.rolePermissionLogic = mock(RolePermissionLogic.class);
		doThrow(new RolePermissionLogicException(RolePermissionErrorCode.FAILED_LOADING_FILE, "unimportant")).when(kernelManagementWs.rolePermissionLogic).importRolePermissions(rolePermissions);

		try {
			kernelManagementWs.importRolePermissions(rolePermissions);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_PARSING_DATA, e.getErrorCode());
			assertEquals("wrong error message", "Error, parsing of role permission XML data failed.", e.getMessage());
		}
	}

	@Test
	public void importRolePermissions_Exception_RolePermissionImportFailed() throws Exception {
		byte[] rolePermissions = "someData".getBytes(StandardCharsets.UTF_8);

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		kernelManagementWs.rolePermissionLogic = mock(RolePermissionLogic.class);
		doThrow(new RolePermissionLogicException(RolePermissionErrorCode.ROLE_PERMISSION_IMPORT_FAILED, "unimportant")).when(kernelManagementWs.rolePermissionLogic).importRolePermissions(rolePermissions);

		try {
			kernelManagementWs.importRolePermissions(rolePermissions);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ROLE_PERMISSION_IMPORT_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Error, import of role permission XML data failed.", e.getMessage());
		}
	}
	
	@Test
	public void exportRolePermissions_PermissionDenied() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_VIEW, false);
		
		try {
			kernelManagementWs.exportRolePermissions();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}
	
	@Test
	public void exportRolePermissions_RolePermissionLogicException() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_VIEW);
		kernelManagementWs.rolePermissionLogic = mock(RolePermissionLogic.class);
		doThrow(new RolePermissionLogicException(RolePermissionErrorCode.FAILED_CREATING_EXPORT_DATA, "unimportant")).when(kernelManagementWs.rolePermissionLogic).createExportData();

		try {
			kernelManagementWs.exportRolePermissions();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ROLE_PERMISSION_EXPORT_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Error, creating role permission XML data failed.", e.getMessage());
		}
	}

	@Test
	public void exportRolePermissions_success() throws Exception {
		String returnData = "returnData";
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_VIEW);
		kernelManagementWs.rolePermissionLogic = mock(RolePermissionLogic.class);
		when(kernelManagementWs.rolePermissionLogic.createExportData()).thenReturn(returnData);

		byte[] data = kernelManagementWs.exportRolePermissions();
		assertArrayEquals("wrong return data", returnData.getBytes(StandardCharsets.UTF_8), data);
	}

	@Test
	public void getRolesTest() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_VIEW);
		KernelRoleLogic kernelRoleLogic = Mockito.mock(KernelRoleLogic.class);
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		RangeResponse<KernelRole> rangeResponse = new RangeResponse<KernelRole>();
		List<KernelRole> list = new LinkedList<KernelRole>();
		KernelRole role1 = new KernelRole();
		role1.setId(1);
		role1.setRole("Role1");
		list.add(role1);
		
		KernelRole role2 = new KernelRole();
		role2.setId(2);
		role2.setRole("Role2");
		list.add(role2);
		
		rangeResponse.setValues(list );
		
		RangeInput rangeInput = new RangeInput(0, 2);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		
		Mockito.when(kernelRoleLogic.getRoleList(Mockito.<FilterCollection<? extends InternalSearchFilter>> any(),
				Mockito.anyBoolean(), Mockito.any(RangeParams.class), Mockito.any())).thenReturn(rangeResponse);
		List<KernelRoleDto> roleList = kernelManagementWs.getRoles(rangeInput, null, paginationHolder);
		
		assertNotNull(roleList);
		assertEquals(rangeInput.getLimit().intValue(), roleList.size());
		
		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getRange());
		assertTrue(paginationHolder.value.getRange().getLimit() == rangeInput.getLimit());
		assertTrue(paginationHolder.value.getRange().getFrom() == rangeInput.getFrom());
		
		OrderInput orderInput = new OrderInput("role", false);
		
		roleList = kernelManagementWs.getRoles(rangeInput, orderInput, paginationHolder);
		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getOrder());
		assertTrue(paginationHolder.value.getOrder().getField() == orderInput.getField());
		assertTrue(paginationHolder.value.getOrder().isAscending() == orderInput.isAscending());
	}

	@Test
	public void addOperator_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE,
				false);
		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, ROLE_NAME, NAME, SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addOperator_missingParameter() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.addOperator(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "operator must not be null.", e.getMessage());
		}
	}

	@Test
	public void addOperator_eMailIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(null, PASSWORD, null, ROLE_NAME, NAME, SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_EMAIL, e.getErrorCode());
			assertEquals("wrong error message", "Email field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_eMailIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator("", PASSWORD, null, ROLE_NAME, NAME, SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_EMAIL, e.getErrorCode());
			assertEquals("wrong error message", "Email field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_passwordIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(EMAIL, null, null, ROLE_NAME, NAME, SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_PASS_PHRASE, e.getErrorCode());
			assertEquals("wrong error message", "Keypass field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_passwordIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(EMAIL, "", null, ROLE_NAME, NAME, SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_PASS_PHRASE, e.getErrorCode());
			assertEquals("wrong error message", "Keypass field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_nameIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, ROLE_NAME, null, SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_COMMON_NAME, e.getErrorCode());
			assertEquals("wrong error message", "Name field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_nameIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, ROLE_NAME, "", SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_COMMON_NAME, e.getErrorCode());
			assertEquals("wrong error message", "Name field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_caPasswordIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, ROLE_NAME, NAME, null);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_CA_KEY_STORE, e.getErrorCode());
			assertEquals("wrong error message", "SignerKeyPass field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_caPasswordIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, ROLE_NAME, NAME, "");

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_CA_KEY_STORE, e.getErrorCode());
			assertEquals("wrong error message", "SignerKeyPass field could not be empty.", e.getMessage());
		}
	}

	@Test
	public void addOperator_addOperatorFailed() throws RoleCertificateLogicException {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		List<KernelRole> roleList = new ArrayList<>();
		KernelRole role = new KernelRole();
		role.setId(RoleType.HELPDESK.getValue());
		role.setRole(RoleType.HELPDESK.getName());
		roleList.add(role);

		doReturn(roleList).when(kernelManagementWs.kernelRoleLogic).getKernelRolesByName(RoleType.HELPDESK.getName());
		doThrow(new RoleCertificateLogicException("unimportant")).when(kernelManagementWs.roleCertificateManager)
				.addCertificate((CertificateDataObject) any());

		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, RoleType.HELPDESK.getName(), NAME,
				SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ADD_OPERATOR_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "Error, creating operator failed: unimportant", e.getMessage());
		}
	}

	@Test
	public void addOperator_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		kernelManagementWs.roleCertificateManager = null; // forces a NPE

		List<KernelRole> roleList = new ArrayList<>();
		KernelRole role = new KernelRole();
		role.setId(RoleType.HELPDESK.getValue());
		role.setRole(RoleType.HELPDESK.getName());
		roleList.add(role);

		doReturn(roleList).when(kernelManagementWs.kernelRoleLogic).getKernelRolesByName(RoleType.HELPDESK.getName());

		KernelOperator operator = new KernelOperator(EMAIL, PASSWORD, null, RoleType.HELPDESK.getName(), NAME,
				SSMS_CA_PASSWORD);

		try {
			kernelManagementWs.addOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, creating operator failed.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE, false);
		try {
			kernelManagementWs.deleteOperator(ISSUER_DN, BigInteger.valueOf(5));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_IssuerDnIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		try {
			kernelManagementWs.deleteOperator(null, BigInteger.valueOf(5));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_IssuerDnIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		try {
			kernelManagementWs.deleteOperator("", BigInteger.valueOf(5));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_SerialNumberIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		try {
			kernelManagementWs.deleteOperator(ISSUER_DN, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "certSN must not be null.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_failedToRemoveOperator() throws RoleCertificateLogicException {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		PersistenceException exp = new PersistenceException("This is a problem.");
		doThrow(exp).when(kernelManagementWs.roleCertificateManager).removeCertificate(Mockito.anyObject(),
				Mockito.anyObject());

		try {
			kernelManagementWs.deleteOperator(ISSUER_DN, BigInteger.valueOf(5));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.FAILED_OPERATOR_REMOVE, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to delete operator.", e.getMessage());
		}
	}

	@Test
	public void deleteOperator_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		kernelManagementWs.roleCertificateManager = null; // forces a NPE
		try {
			kernelManagementWs.deleteOperator(ISSUER_DN, BigInteger.valueOf(5));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, failed to delete operator.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs_WithoutPermission = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE, false);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs_WithoutPermission.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_settingParamIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(null);
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingParam is null.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_moduleIdIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(null, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_moduleIdIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam("", SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_settingNameIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, null));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_settingNameIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, ""));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_valueIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue(null);

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, value is null for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
	}

	@Test
	public void setAdvancedSetting_missing_parameter() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		try {
			kernelManagementWs.setAdvancedSetting(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("setAdvancedSetting: setAdvancedSettingParam must not be null.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs_WithoutPermission = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE, false);

		String newRowsPerPage = "999";
		String newPort = "9999";

		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue(newRowsPerPage);
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue(newPort);

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs_WithoutPermission.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_settingParamIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(null);
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingParam is null.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_moduleIdIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(null, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_moduleIdIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam("", SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_settingNameIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, null));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_settingNameIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, ""));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_valueIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue(null);

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, value is null for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
	}

	@Test
	public void setAdvancedSettings_missing_parameter() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);

		try {
			kernelManagementWs.setAdvancedSettings(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("setAdvancedSettings: setAdvancedSettingParams must not be null.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSetting_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs_WithoutPermission = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW, false);
		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE);

		try {
			kernelManagementWs_WithoutPermission.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSetting_settingParamIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = null;

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingParam is null.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSetting_moduleIdIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam(null, SETTING_ROWS_PER_PAGE);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSetting_moduleIdIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam("", SETTING_ROWS_PER_PAGE);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSetting_settingNameIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, null);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSetting_settingNameIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, "");

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs_WithoutPermission = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW, false);

		List<SettingParam> params = Arrays.asList(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE),
				new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));

		try {
			kernelManagementWs_WithoutPermission.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_settingParamIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = null;
		List<SettingParam> params = Arrays.asList(settingParam);

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingParam is null.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_moduleIdIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam(null, SETTING_ROWS_PER_PAGE);
		List<SettingParam> params = Arrays.asList(settingParam);

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_moduleIdIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam("", SETTING_ROWS_PER_PAGE);
		List<SettingParam> params = Arrays.asList(settingParam);

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.moduleId is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_settingNameIsNull() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, null);
		List<SettingParam> params = Arrays.asList(settingParam);

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_settingNameIsEmpty() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, "");
		List<SettingParam> params = Arrays.asList(settingParam);

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, settingsParam.SettingName is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getAdvancedSettings_missingParameter() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);

		try {
			kernelManagementWs.getAdvancedSettings(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Error, settingParams must not be null..", e.getMessage());
		}
	}

	private void verifyGetOperatorResult(List<KernelX509Certificate> expected, List<OperatorDto> result) {
		assertEquals(expected.size(), result.size());
		for (int i = 0; i < result.size(); i++) {
			assertEquals(expected.get(i).getId().getCertSN(), result.get(i).getCertSN());
			assertEquals(expected.get(i).getFailedLogins(), result.get(i).getFailedLogins());
			assertEquals(expected.get(i).getLastUsed(), result.get(i).getLastLogin());
			assertEquals(expected.get(i).getName(), result.get(i).getName());
			assertEquals(expected.get(i).getNotAfter(), result.get(i).getNotAfter());
			assertEquals(expected.get(i).getNotBefore(), result.get(i).getNotBefore());
			assertEquals(expected.get(i).getRole().getRole(), result.get(i).getRole());
			assertEquals(expected.get(i).getState(), result.get(i).getState());
			assertEquals(expected.get(i).getSubjectDN(), result.get(i).getSubjectDN());
		}
	}

	@Test
	public void getUsers_NoPermission() throws Exception {
		String filter = "getUsers_NoPermission";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW, false);

		try {
			kernelManagementWs.getUsers(filter, null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getUsers_FilterIsNull() {
		String filter = null;
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);

		try {
			kernelManagementWs.getUsers(filter, null, null, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "getUsers: Error, the filter is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getUsers_FilterIsEmpty() {
		String filter = "";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);

		try {
			kernelManagementWs.getUsers(filter, null, null, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "getUsers: Error, the filter is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getUsers_FilterIsWhitespace() {
		String filter = " ";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);

		try {
			kernelManagementWs.getUsers(filter, null, null, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "getUsers: Error, the filter is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getUsers_FilterIsNotAllowed() {
		String filter = "(unknownFilter=doesNotMatter)";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);

		try {
			kernelManagementWs.getUsers(filter, null, null, null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, cannot get users for filter (unknownFilter=doesNotMatter). ", e.getMessage());
		}
	}

	@Test
	public void getUsers_OrderFieldNull() {
		String filter = "(userID=OrderFieldInvalid)";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);
		String orderField = null;

		try {
			kernelManagementWs.getUsers(filter, new RangeInput(2, 3), new OrderInput(orderField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("Error, the value of order.field is empty", e.getMessage());
		}
	}

	@Test
	public void getUsers_OrderFieldEmpty() {
		String filter = "(userID=OrderFieldEmpty)";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);
		String orderField = "";

		try {
			kernelManagementWs.getUsers(filter, new RangeInput(2, 3), new OrderInput(orderField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("Error, the value of order.field is empty", e.getMessage());
		}
	}

	@Test
	public void getUsers_OrderFieldWhitespace() {
		String filter = "(userID=OrderFieldWhitespace)";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);
		String orderField = " ";

		try {
			kernelManagementWs.getUsers(filter, new RangeInput(2, 3), new OrderInput(orderField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("Error, the value of order.field is empty", e.getMessage());
		}
	}

	@Test
	public void getUsers_OrderFieldInvalid() {
		String filter = "(userID=OrderFieldInvalid)";
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW);
		String unknownField = "String field";

		try {
			kernelManagementWs.getUsers(filter, new RangeInput(2, 3), new OrderInput(unknownField, true), null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORDER, e.getErrorCode());
			assertEquals("Error, the value of order.field is invalid", e.getMessage());
		}
	}

	@Test
    public void getTenants() throws Exception {
        KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_VIEW);
        kernelManagementWs.kernelTenantLogic = Mockito.mock(KernelTenantLogic.class);

        List<KernelTenant> result = java.util.Collections.singletonList(new KernelTenant());
        RangeResponse<KernelTenant> tenantsRangeResult = new RangeResponse<KernelTenant>();
        tenantsRangeResult.setValues(result);
        
        when(kernelManagementWs.kernelTenantLogic.getAllKernelTenantsWithoutFilter(Mockito.any(), Mockito.any(RangeParams.class), Mockito.any())).thenReturn(tenantsRangeResult);
        List<KernelTenantDto> tenants = kernelManagementWs.getTenants(null, null, null);

        assertNotNull(tenants);
        assertEquals(result.size(), tenants.size());
  	}

	@Test
	public void getPortalService_Exception() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_PORTAL_SERVICES_VIEW);
		kernelManagementWs.kernelConfigLogic = null; // will lead to NPE

		try {
			kernelManagementWs.getPortalService("doesNotMatter");
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, retrieving Portal Service.", e.getMessage());
		}
	}

  	@Test
  	public void getDiagnostic_noPermission() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_VIEW, false);
  		
		try {
			kernelManagementWs.getDiagnostic();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
  	}

  	@Test
  	public void deleteTextResourcesLanguage_success() throws Exception {
  		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE); 		
  		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(mock(KernelTextResource.class));
		
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));
		when(kernelManagementWs.dbTextResources
				.removeDbTextResource(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(),
						Mockito.anyString())).thenReturn(true);
		
  		boolean result = kernelManagementWs.deleteTextResourcesLanguage("secovid", "tr");
  		assertEquals(result, true);
  	}
  	
	@Test
  	public void deleteTextResourcesLanguage_fail() throws Exception {
  		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
  		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
  		
  		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(mock(KernelTextResource.class));
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));
		
  		try {
  			kernelManagementWs.deleteTextResourcesLanguage("kernel", "tr");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Error, invalid moduleId kernel", e.getMessage());
		}
  	}

	@Test
	public void storeTextResources_NoPermission() throws Exception {
		KernelManagementWs kernelManagementWs_WithoutPermission = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, false);

		try {
			kernelManagementWs_WithoutPermission.storeTextResources(KernelModuleControl.ID, "language", null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void storeTextResources_InvalidModuleId() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		try {
			kernelManagementWs.storeTextResources("InvalidModuleId", "de", null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, invalid moduleId InvalidModuleId", e.getMessage());
		}
	}

	@Test
	public void storeTextResources_languageEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));

		try {
			kernelManagementWs.storeTextResources(KernelModuleControl.ID, "", null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.LANGUAGE_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "language must not be empty", e.getMessage());
		}
	}

	@Test
	public void storeTextResources_invalidLanguage() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));

		try {
			kernelManagementWs.storeTextResources(KernelModuleControl.ID, "language", null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.LANGUAGE_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "unknown language: language", e.getMessage());
		}
	}

	@Test
	public void storeTextResources_ContentIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));

		byte[] content = null;
		try {
			kernelManagementWs.storeTextResources(KernelModuleControl.ID, "de", content);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.CONTENTS_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "contents must not be null or empty or too short", e.getMessage());
		}
	}

	@Test
	public void storeTextResources_ContentIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));

		byte[] content = "".getBytes();
		try {
			kernelManagementWs.storeTextResources(KernelModuleControl.ID, "de", content);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.CONTENTS_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "contents must not be null or empty or too short", e.getMessage());
		}
	}

	@Test
	public void storeTextResources_ContentIsTooShort() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));

		byte[] content = "a".getBytes();
		try {
			kernelManagementWs.storeTextResources(KernelModuleControl.ID, "de", content);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.CONTENTS_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "contents must not be null or empty or too short", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, false);

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", "key", "value");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_KeyIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String key = null;

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", key, "value");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_KEY_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, key is null or empty", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_KeyIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String key = "";

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", key, "value");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_KEY_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, key is null or empty", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_KeyIsWhitespace() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String key = " ";

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", key, "value");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_KEY_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, key is null or empty", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_ValueIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String value = null;

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", "myKey", value);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_VALUE_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, value mustn't be empty.", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_ValueIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String value = "";

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", "myKey", value);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_VALUE_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, value mustn't be empty.", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_ValueIsWhitespace() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String value = " ";

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", "myKey", value);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TEXT_RESOURCE_VALUE_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, value mustn't be empty.", e.getMessage());
		}
	}

	// Note: language is allowed to be null. Then DbTextResources.LANGUAGE_DEFAULT will be used.

	@Test
	public void addTextResourcesKey_LanguageIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String language = "";

		try {
			kernelManagementWs.addTextResourcesKey("kernel", language, "myKey", "myValue");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.LANGUAGE_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "language must not be empty", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_LanguageIsWhitespace() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		String language = " ";

		try {
			kernelManagementWs.addTextResourcesKey("kernel", language, "myKey", "myValue");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.LANGUAGE_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "language must not be empty", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_LanguageIsNotIso639() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));

		try {
			kernelManagementWs.storeTextResources(KernelModuleControl.ID, "language", null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.LANGUAGE_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "unknown language: language", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		kernelManagementWs.moduleManager = null; // forces NPE

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", "key", "value");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot add key for text resources (language=de).", e.getMessage());
		}
	}

	@Test
	public void addTextResourcesKey_TextResourceLogicException() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		when(kernelManagementWs.moduleManager.getModuleControl("kernel")).thenReturn(mock(ModuleControl.class));
		when(kernelManagementWs.dbTextResources.getTextResource("kernel", "de", null)).thenThrow(
				new TextResourceLogicException(TextResourceErrorCode.GENERAL_ERROR, "unimportant"));

		try {
			kernelManagementWs.addTextResourcesKey("kernel", "de", "key", "value");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot add key for text resources (language=de).", e.getMessage());
		}
	}
	
	@Test
  	public void deleteTextResourcesKey_success() throws Exception {
  		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
  		KernelTextResource kernelTextResource = new KernelTextResource();
		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
  		
  		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(mock(KernelTextResource.class));
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));
		
  		byte [] temp = {(byte)31, (byte) 32, (byte)33, (byte)34};
  		kernelTextResource.setContent(temp);
		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(kernelTextResource);
		
  		boolean result = kernelManagementWs.deleteTextResourcesKey("secovid", "tr", " !\"");
  		assertEquals(result, true);
  	}
	
	@Test
  	public void deleteTextResourcesKey_fail() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
  		
  		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(mock(KernelTextResource.class));
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));
		
  		try {
  			kernelManagementWs.deleteTextResourcesKey("secovid", "tr", null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
  			assertEquals("Wrong error code", ErrorCodes.TEXT_RESOURCE_KEY_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, key is null or empty", e.getMessage());
		}
  	}
	
	@Test
	public void exportTextResources_success() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
		KernelTextResource kernelTextResource = new KernelTextResource();
		byte [] temp = {(byte)31, (byte) 32, (byte)33, (byte)34};
  		kernelTextResource.setContent(temp);
  		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(kernelTextResource);
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));

		
		byte [] result = kernelManagementWs.exportTextResources("secovid", "tr");
  		assertNotNull(result);
  		assertArrayEquals(temp, result);
	}
	
	@Test
	public void exportTextResources_notEqual() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
		KernelTextResource kernelTextResource = new KernelTextResource();
		byte [] temp = {(byte)31, (byte) 32, (byte)33, (byte)34};
		byte [] temp2 = {(byte)31, (byte) 32, (byte)33, (byte)35};
  		kernelTextResource.setContent(temp);
  		when(kernelManagementWs.dbTextResources.getTextResource("secovid", "tr", null)).thenReturn(kernelTextResource);
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));

		
		byte [] result = kernelManagementWs.exportTextResources("secovid", "tr");
  		assertNotNull(result);
  		assertNotEquals(temp2, result);
	}
	
	@Test
	public void exportTextResources_fail() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
		kernelManagementWs.dbTextResources = mock(DbTextResources.class);
  		
		kernelManagementWs.moduleManager = mock(ModuleManager.class);
		when(kernelManagementWs.moduleManager.getModuleControl("secovid")).thenReturn(mock(ModuleControl.class));
		
  		try {
  			kernelManagementWs.exportTextResources("secovid", "tr");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
  			assertEquals("Wrong error code", ErrorCodes.TEXT_RESOURCE_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the text resource for given module ID and language not found", e.getMessage());
		}
	}

	@Test
	public void addTenant_AddKernelTenantParamIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE);
		try {
			kernelManagementWs.addTenant(null);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "AddKernelTenantParam must not be null.", e.getMessage());
		}
	}

	@Test
	public void editTenant_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE, false);

		try {
			kernelManagementWs.editTenant(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void editTenant_EditKernelTenantParamIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE);

		try {
			kernelManagementWs.editTenant(null);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "EditKernelTenantParam must not be null.", e.getMessage());
		}
	}

	@Test
	public void editTenant_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE);
		kernelManagementWs.kernelTenantLogic = null; // forces a NPE

		try {
			kernelManagementWs.editTenant(new EditKernelTenantParam());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, editing tenant failed.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE,
				false);

		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW, RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_permissionIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.addRolePermissions(null, RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, permission must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_permissionIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.addRolePermissions("", RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, permission must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_roleIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, role must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRolePermissions_roleIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.addRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW, "");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, role must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRolePermission_success() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		kernelManagementWs.rolePermissionLogic = mock(RolePermissionLogic.class);
		List<String> rolePermissionList = new ArrayList<String>();
		rolePermissionList.add("ASM_APP_BUNDLE");
		when(kernelManagementWs.rolePermissionLogic.getPermissionNames("kernel")).thenReturn(rolePermissionList);
		List<KernelRole> roleList = new ArrayList<KernelRole>();
		KernelRole role = new KernelRole();
		role.setActive(true);
		role.setRole("helpdesk");
		role.setId(3);
		roleList.add(role);
		
		KernelRoleLogic kernelRoleLogic = Mockito.mock(KernelRoleLogic.class);
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		RangeResponse<KernelRole> rangeResponse = new RangeResponse<KernelRole>();
		rangeResponse.setValues(roleList);
		Mockito.when(kernelRoleLogic.getRoleList(Mockito.<FilterCollection<? extends InternalSearchFilter>> any(),
				Mockito.anyBoolean(), Mockito.any(RangeParams.class), Mockito.any())).thenReturn(rangeResponse);
		
		boolean result = kernelManagementWs.addRolePermissions("ASM_APP_BUNDLE","helpdesk");
		assertTrue(result);
	}

  	@Test
  	public void activateRole_RoleNameIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
  		
		try {
			kernelManagementWs.activateRole(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Parameter roleName is missing.", e.getMessage());
		}
  	}

  	@Test
  	public void activateRole_RoleNameIsEmpty() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
  		
		try {
			kernelManagementWs.activateRole("");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ROLE_NAME, e.getErrorCode());
			assertEquals("wrong error message", "Parameter roleName must not be empty.", e.getMessage());
		}
  	}

  	@Test
  	public void activateRole_RoleNameIsWhitespace() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
  		
		try {
			kernelManagementWs.activateRole(" ");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ROLE_NAME, e.getErrorCode());
			assertEquals("wrong error message", "Parameter roleName must not be empty.", e.getMessage());
		}
  	}

  	@Test
	public void activateRole_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
		kernelManagementWs.kernelRoleLogic = null; // forces a NPE

		try {
			kernelManagementWs.activateRole("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, activating role failed.", e.getMessage());
		}
	}

  	@Test
  	public void deactivateRole_RoleNameIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
  		
		try {
			kernelManagementWs.deactivateRole(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Parameter roleName is missing.", e.getMessage());
		}
  	}

  	@Test
  	public void deactivateRole_RoleNameIsEmpty() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
  		
		try {
			kernelManagementWs.deactivateRole("");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ROLE_NAME, e.getErrorCode());
			assertEquals("wrong error message", "Parameter roleName must not be empty.", e.getMessage());
		}
  	}

  	@Test
  	public void deactivateRole_RoleNameIsWhitespace() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
  		
		try {
			kernelManagementWs.deactivateRole(" ");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_ROLE_NAME, e.getErrorCode());
			assertEquals("wrong error message", "Parameter roleName must not be empty.", e.getMessage());
		}
  	}

  	@Test
	public void deactivateRole_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLE_MANAGE);
		kernelManagementWs.kernelRoleLogic = null; // forces a NPE

		try {
			kernelManagementWs.deactivateRole("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, deactivating role failed.", e.getMessage());
		}
	}

  	@Test
	public void activateTenant_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE);
		kernelManagementWs.kernelTenantLogic = null; // forces a NPE

		try {
			kernelManagementWs.activateTenant("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, activating tenant failed.", e.getMessage());
		}
	}

  	@Test
	public void deactivateTenant_EventRequestException() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE);
		when(kernelManagementWs.kernelTenantLogic.getKernelTenantByTenantId(any())).thenReturn(new KernelTenant());
		kernelManagementWs.tenantManager = mock(TenantManager.class);
		
		EventRequestException exp = new EventRequestException(EventRequestException.ErrorCode.NOT_FOUND, "This is a problem.");
		doThrow(exp).when(kernelManagementWs.tenantManager).createTenantDeactivationRequest(Mockito.anyObject());

		try {
			kernelManagementWs.deactivateTenant("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, deactivating tenant failed: This is a problem.", e.getMessage());
		}
	}

  	@Test
	public void deactivateTenant_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_MANAGE);
		kernelManagementWs.kernelTenantLogic = null; // forces a NPE

		try {
			kernelManagementWs.deactivateTenant("DoesNotMatter");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, deactivating tenant failed.", e.getMessage());
		}
	}

	@Test
	public void acceptTenantDeactivation_permissionDenied() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, false);

		try {
			kernelManagementWs.acceptTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}

		// there is another permission required: SSMS_EVENT_REQUEST_MANAGE
		kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, true);
		when(kernelManagementWs.userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)).thenReturn(false);

		try {
			kernelManagementWs.acceptTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

  	@Test
	public void acceptTenantDeactivation_EventRequestException() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, true);
		when(kernelManagementWs.userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)).thenReturn(true);

		kernelManagementWs.requestManager = mock(EventRequestManager.class);
		when(kernelManagementWs.requestManager.getPendingDeactivationEventRequest()).thenReturn(null);
		EventRequestException exp = new EventRequestException(EventRequestException.ErrorCode.GENERAL_ERROR, "This is a problem.");
		doThrow(exp).when(kernelManagementWs.requestManager).convertToModel(Mockito.anyObject());

		try {
			kernelManagementWs.acceptTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.UPDATE_EVENT_REQUEST_STATUS_FAILED, e.getErrorCode());
			assertEquals("Wrong error message", "Error, updating status of tenant deactivation request failed: This is a problem.", e.getMessage());
		}
	}

  	@Test
	public void acceptTenantDeactivation_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, true);
		when(kernelManagementWs.userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)).thenReturn(true);
		kernelManagementWs.requestManager = null; // forces a NPE

		try {
			kernelManagementWs.acceptTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, accepting tenant deactivation failed.", e.getMessage());
		}
	}

	@Test
	public void rejectTenantDeactivation_permissionDenied() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, false);

		try {
			kernelManagementWs.rejectTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}

		// there is another permission required: SSMS_EVENT_REQUEST_MANAGE
		kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, true);
		when(kernelManagementWs.userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)).thenReturn(false);

		try {
			kernelManagementWs.rejectTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

  	@Test
	public void rejectTenantDeactivation_EventRequestException() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, true);
		when(kernelManagementWs.userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)).thenReturn(true);

		kernelManagementWs.requestManager = mock(EventRequestManager.class);
		when(kernelManagementWs.requestManager.getPendingDeactivationEventRequest()).thenReturn(new KernelEventRequest());
		kernelManagementWs.eventRequestLogic = mock(EventRequestLogic.class);
		EventRequestException exp = new EventRequestException(EventRequestException.ErrorCode.GENERAL_ERROR, "This is a problem.");
		doThrow(exp).when(kernelManagementWs.eventRequestLogic).updateRequest(Mockito.anyObject(), Mockito.anyObject(), Mockito.anyObject());

		try {
			kernelManagementWs.rejectTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.UPDATE_EVENT_REQUEST_STATUS_FAILED, e.getErrorCode());
			assertEquals("Wrong error message", "Error, rejecting tenant deactivation request failed: This is a problem.", e.getMessage());
		}
	}

  	@Test
	public void rejectTenantDeactivation_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, true);
		when(kernelManagementWs.userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)).thenReturn(true);
		kernelManagementWs.requestManager = null; // forces a NPE

		try {
			kernelManagementWs.rejectTenantDeactivation();
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, rejecting tenant deactivation failed.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_permissionDenied() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE,
				false);

		try {
			kernelManagementWs.deleteRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW,
					RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_permissionIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.deleteRolePermissions(null, RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, permission must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_permissionIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.deleteRolePermissions("", RoleType.SUPER_ADMIN.getName());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, permission must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_roleNameIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.deleteRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, role must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermissions_roleNameIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.deleteRolePermissions(KernelPermissions.S_SSMS_TENANT_VIEW, "");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, role must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void deleteRolePermission_success() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		kernelManagementWs.rolePermissionLogic = mock(RolePermissionLogic.class);
		List<String> rolePermissionList = new ArrayList<String>();
		rolePermissionList.add("ASM_APP_BUNDLE");
		when(kernelManagementWs.rolePermissionLogic.getPermissionNames("kernel")).thenReturn(rolePermissionList);
		List<KernelRole> roleList = new ArrayList<KernelRole>();
		KernelRole role = new KernelRole();
		role.setActive(true);
		role.setRole("helpdesk");
		role.setId(3);
		roleList.add(role);

		KernelRoleLogic kernelRoleLogic = Mockito.mock(KernelRoleLogic.class);
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		RangeResponse<KernelRole> rangeResponse = new RangeResponse<KernelRole>();
		rangeResponse.setValues(roleList);
		Mockito.when(kernelRoleLogic.getRoleList(Mockito.<FilterCollection<? extends InternalSearchFilter>> any(),
				Mockito.anyBoolean(), Mockito.any(RangeParams.class), Mockito.any())).thenReturn(rangeResponse);

		boolean result = kernelManagementWs.deleteRolePermissions("ASM_APP_BUNDLE","helpdesk");
		assertTrue(result);
	}

	@Test
	public void editOperator_noPermission() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE,
				false);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", BigInteger.valueOf(35),
				"emrahemremm@gmail.com", "3", "111111", "222222", "222222");

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void editOperator_editOperatorParamIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.editOperator(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "operator must not be null.", e.getMessage());
		}
	}

	@Test
	public void editOperator_issuerDnIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam(null, BigInteger.valueOf(35), "emrahemremm@gmail.com", "3",
				"111111", "222222", "222222");

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void editOperator_issuerDnIsEmpty() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam("", BigInteger.valueOf(35), "emrahemremm@gmail.com", "3",
				"111111", "222222", "222222");

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void editOperator_certSerialIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", null, "emrahemremm@gmail.com", "3",
				"111111", "222222", "222222");

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "certSN must not be null.", e.getMessage());
		}
	}

	@Test
	public void editOperator_newPasswordAndConfirmPasswordNotEqual() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", BigInteger.valueOf(35),
				"emrahemremm@gmail.com", "3", "111111", "222222", "333333");

		when(kernelManagementWs.roleCertificateManager.getOperatorCertificate(operator.getIssuerDn().toString(),
				operator.getCertSN())).thenReturn(mock(KernelX509Certificate.class));

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Either newPassword and confirmNewPassword are different or the password minimum length of 6 is not maintained.",
					e.getMessage());
		}
	}

	@Test
	public void editOperator_oldPasswordTooShort() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", BigInteger.valueOf(35),
				"emrahemremm@gmail.com", "3", "11111", "222222", "222222");

		when(kernelManagementWs.roleCertificateManager.getOperatorCertificate(operator.getIssuerDn().toString(),
				operator.getCertSN())).thenReturn(mock(KernelX509Certificate.class));

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Either newPassword and confirmNewPassword are different or the password minimum length of 6 is not maintained.",
					e.getMessage());
		}
	}

	@Test
	public void editOperator_newPasswordTooShort() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", BigInteger.valueOf(35),
				"emrahemremm@gmail.com", "3", "111111", "22222", "22222");

		when(kernelManagementWs.roleCertificateManager.getOperatorCertificate(operator.getIssuerDn().toString(),
				operator.getCertSN())).thenReturn(mock(KernelX509Certificate.class));

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Either newPassword and confirmNewPassword are different or the password minimum length of 6 is not maintained.",
					e.getMessage());
		}
	}

	@Test
	public void editOperator_emailFormatInvalid() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", BigInteger.valueOf(35),
				"emrahemremmgmail.com", "3", "111111", "222222", "222222");

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "email format not suitable.", e.getMessage());
		}
	}

	@Test
	public void editOperator_roleDoesNotExist() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);
		kernelManagementWs.kernelRoleLogic = mock(KernelRoleLogic.class);
		kernelManagementWs.roleCertificateManager = mock(RoleCertificateManager.class);

		EditOperatorParam operator = createEditOperatorParam(
				"CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", BigInteger.valueOf(35),
				"emrahemremm@gmail.com", "3", "111111", "222222", "222222");

		KernelX509Certificate kernelX509Certificate = new KernelX509Certificate();
		kernelX509Certificate.setPassword("123456".getBytes());
		when(kernelManagementWs.roleCertificateManager.getOperatorCertificate(operator.getIssuerDn().toString(), operator.getCertSN()))
			.thenReturn(kernelX509Certificate);
		List<KernelRole> kernelRoleList = new ArrayList<KernelRole>();

		KernelRoleLogic kernelRoleLogic = Mockito.mock(KernelRoleLogic.class);
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		RangeResponse<KernelRole> rangeResponse = new RangeResponse<KernelRole>();
		rangeResponse.setValues(kernelRoleList);
		Mockito.when(kernelRoleLogic.getRoleList(Mockito.<FilterCollection<? extends InternalSearchFilter>> any(),
				Mockito.anyBoolean(), Mockito.any(RangeParams.class), Mockito.any())).thenReturn(rangeResponse);

		try {
			kernelManagementWs.editOperator(operator);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Role information not found.", e.getMessage());
		}
	}

	@Test
	public void lockOperator_noPermission() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE,
				false);

		try {
			kernelManagementWs.lockOperator("CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE",
					BigInteger.valueOf(35));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void lockOperator_issuerDnIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.lockOperator(null, BigInteger.valueOf(35));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void lockOperator_issuerDnIsEmpty() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.lockOperator("", BigInteger.valueOf(35));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void lockOperator_certSNIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.lockOperator("CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "certSN must not be null.", e.getMessage());
		}
	}

	@Test
	public void unlockOperator_noPermission() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE,
				false);

		try {
			kernelManagementWs.unLockOperator("CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE",
					BigInteger.valueOf(35));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void unlockOperator_issuerDnIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.unLockOperator(null, BigInteger.valueOf(35));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void unlockOperator_issuerDnIsEmpty() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.unLockOperator("", BigInteger.valueOf(35));
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void unlockOperator_certSNIsNull() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_OPERATOR_MANAGE);

		try {
			kernelManagementWs.unLockOperator("CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE", null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "certSN must not be null.", e.getMessage());
		}
	}

	@Test
	public void addRole_NoPermission() throws Exception {
		KernelManagementWs kernelManagementWs_WithoutPermission = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE,
				false);
		AddRoleParam kernelAddRole = createAddKernelRoleParam("role123");

		try {
			kernelManagementWs_WithoutPermission.addRole(kernelAddRole);
			fail("KernelManagementWSFault expected: permission denied");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addRole_ParamIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.addRole(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong message", "Parameter 'AddRoleParam' is missing.", e.getMessage());
		}
	}

	@Test
	public void addRole_PermissionRoleNotFound() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		AddRoleParam addRoleParam = new AddRoleParam();
		addRoleParam.setPermissionsOfRole("notExistingRole");

		try {
			kernelManagementWs.addRole(addRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_ROLE_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong message", "The role specified by AddRoleParam.permissionsOfRole does not exist.", e.getMessage());
		}
	}

	@Test
	public void addRole_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
		kernelManagementWs.kernelRoleLogic = null; // forces a NPE

		try {
			kernelManagementWs.addRole(new AddRoleParam());
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong message", "Error, adding role failed.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_success() throws KernelManagementWSFault {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		List<KernelRole> kernelRoleList = createKernelRolesByNameResult();

		ModifyRoleParam modifyRoleParam = createModifyRoleParam(OLD_ROLE_NAME, NEW_ROLE_NAME, true);
		when(kernelManagementWs.kernelRoleLogic.getKernelRolesByName(modifyRoleParam.getOldRoleName()))
				.thenReturn(kernelRoleList);

		boolean result = kernelManagementWs.modifyRole(modifyRoleParam);
		assertTrue("wrong result", result);
	}

	@Test
	public void modifyRole_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE,
				false);

		ModifyRoleParam modifyRoleParam = createModifyRoleParam(OLD_ROLE_NAME, NEW_ROLE_NAME, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_modifyRoleParamIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		try {
			kernelManagementWs.modifyRole(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "Parameter modifyRoleParam is null.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_oldRoleNameIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		ModifyRoleParam modifyRoleParam = createModifyRoleParam(null, NEW_ROLE_NAME, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "OldRoleName must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_oldRoleNameIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		ModifyRoleParam modifyRoleParam = createModifyRoleParam("", NEW_ROLE_NAME, true);
		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "OldRoleName must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_generalError() throws RolePermissionLogicException {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);

		List<KernelRole> kernelRoleList = createKernelRolesByNameResult();

		ModifyRoleParam modifyRoleParam = createModifyRoleParam(OLD_ROLE_NAME, NEW_ROLE_NAME, true);
		when(kernelManagementWs.kernelRoleLogic.getKernelRolesByName(modifyRoleParam.getOldRoleName()))
				.thenReturn(kernelRoleList);

		RolePermissionLogicException exp = new RolePermissionLogicException(RolePermissionErrorCode.GENERAL_ERROR,
				"Could not modify/rename role.");
		doThrow(exp).when(kernelManagementWs.kernelRoleLogic).modifyRole(Mockito.anyObject(), Mockito.anyString(),
				Mockito.anyBoolean());

		try {
			kernelManagementWs.modifyRole(modifyRoleParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Could not modify/rename role.", e.getMessage());
		}
	}

	@Test
	public void addOperatorRequest_inputValidation() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		String operatorName = "addOperatorRequest_inputValidation";
		try {
			kernelManagementWs.addOperatorRequest(null);
			fail("addOperatorRequest with no provided data, exception expected.");
		} catch (KernelManagementWSFault wsFault) {
			assertEquals(ErrorCodes.MISSING_PARAMETER, wsFault.getErrorCode());
		}

		KernelOperatorRequest operatorRequest = new KernelOperatorRequest();
		try {
			kernelManagementWs.addOperatorRequest(operatorRequest);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault wsFault) {
			assertEquals(ErrorCodes.INVALID_EMAIL, wsFault.getErrorCode());
		}

		operatorRequest.setEmail(operatorName);

		try {
			kernelManagementWs.addOperatorRequest(operatorRequest);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault wsFault) {
			assertEquals(ErrorCodes.INVALID_EMAIL, wsFault.getErrorCode());
		}

		operatorRequest.setEmail(operatorName + "@kobil.com");

		try {
			kernelManagementWs.addOperatorRequest(operatorRequest);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault wsFault) {
			assertEquals(ErrorCodes.INVALID_PASS_PHRASE, wsFault.getErrorCode());
		}

		operatorRequest.setKeyPass("123456");

		try {
			kernelManagementWs.addOperatorRequest(operatorRequest);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault wsFault) {
			assertEquals(ErrorCodes.INVALID_COMMON_NAME, wsFault.getErrorCode());
		}
	}

	@Test
	public void getEventRequests_ParamValidation() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_VIEW);

		SingularAttribute<KernelEventRequest, EventRequestStatus> status = Mockito.mock(SingularAttribute.class);
		JPAFilterColumnInfo REQUEST_STATUS = new JPAFilterColumnInfo(status, FilterType.ENUM);
		kernelManagementWs.allowedEventRequestFilters.put("requestStatus", REQUEST_STATUS);

		try {
			kernelManagementWs.getEventRequests(null, null, null, null);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
		}

		try {
			kernelManagementWs.getEventRequests("1=2", null, null, null);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertTrue("Invalid filter string", e.getMessage().startsWith("Syntax error in "));
		}

		//Catch exception
		EventRequestException exp = new EventRequestException("test message");
		Mockito.doThrow(exp).when(kernelManagementWs.eventRequestLogic).getRequestsWithAssociations(Mockito.any(CombinedFilter.class), Mockito.any(), Mockito.any());
		try {
			kernelManagementWs.getEventRequests("(requestStatus=WAITING)", null, null, null);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code",ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}
	}

	@Test
	public void addOperatorRequest_Exception() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		KernelRole role = new KernelRole();
		role.setId(6);
		role.setRole("Admin");
		List<KernelRole> roles = new ArrayList<>();
		roles.add(role);

		KernelOperatorRequest operatorReq = new KernelOperatorRequest();
		operatorReq.setEmail("test1@test.my");
		operatorReq.setRoleId(role.getId());
		operatorReq.setRoleName(role.getRole());
		operatorReq.setName("TestOer1");
		operatorReq.setKeyPass("123456");
		EventRequestException exp = new EventRequestException("test message");
		Mockito.doThrow(exp).when(kernelManagementWs.eventRequestLogic).addRequest(Mockito.any());

		KernelRoleLogic kernelRoleLogic = Mockito.mock(KernelRoleLogic.class);
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		RangeResponse<KernelRole> rangeResponse = new RangeResponse<KernelRole>();
		rangeResponse.setValues(roles);
		Mockito.when(kernelRoleLogic.getRoleList(Mockito.<FilterCollection<? extends InternalSearchFilter>> any(),
				Mockito.anyBoolean(), Mockito.any(RangeParams.class), Mockito.any())).thenReturn(rangeResponse);

		try {
			kernelManagementWs.addOperatorRequest(operatorReq);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.INVALID_ROLE_ID_OR_ROLE_NAME, e.getErrorCode());
			assertEquals("Invalid error message", "Role not found for provided roleName or roleId. RoleId is optional and must be between 1 and 4.", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_NoPermission() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE,
				false);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong error message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_requestParamIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		try {
			kernelManagementWs.addRenewCerticicateRequest(null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "requestParam must not be null", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_issuerDnIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		params.setIssuerDn(null);
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_issuerDnIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		params.setIssuerDn("");
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "issuerDn must not be null or empty", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_certSerialNumberIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		params.setCertSN(null);
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "certSN must not be null", e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_newPasswordIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		params.setNewPassword(null);
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "newPassword must not be null, empty or less than six characters",
					e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_newPasswordIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		params.setNewPassword("");
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "newPassword must not be null, empty or less than six characters",
					e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_newPasswordHasLessThanSixCharacters() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();
		params.setNewPassword("12345");
		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("wrong error message", "newPassword must not be null, empty or less than six characters",
					e.getMessage());
		}
	}

	@Test
	public void addRenewCerticicateRequest_EventRequestException() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		AddRenewEventRequestParams params = createAddRenewEventRequestParams();

		KernelX509Certificate currentRoleCertificate = Mockito.mock(KernelX509Certificate.class);
		Mockito.doReturn(currentRoleCertificate).when(kernelManagementWs.roleCertificateManager)
				.getOperatorCertificate(params.getIssuerDn(), params.getCertSN());

		EventRequestException exp = new EventRequestException("test message");
		Mockito.doThrow(exp).when(kernelManagementWs.eventRequestLogic).addRequest(Mockito.any());

		UUID currTenantUUID = UUID.randomUUID();
		Mockito.doReturn(currTenantUUID).when(currentRoleCertificate).getKsTid();
		Mockito.doReturn(currTenantUUID).when(kernelManagementWs.tenantCtx).getKsTenantId();

		try {
			kernelManagementWs.addRenewCerticicateRequest(params);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.ADD_RENEW_CERTIFICATE_REQUEST_FAILED, e.getErrorCode());
			assertEquals("wrong error message", "test message", e.getMessage());
		}
	}

	@Test
	public void updateEventRequesrStatus_Exception() throws Exception {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		//Invalid UUID
		try {
			kernelManagementWs.updateEventRequestStatus("qqq", EventRequestStatus.REJECTED.toString(), "", null);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}

		WrongArgumentException exp = new WrongArgumentException("test error at getRequest");
		Mockito.doThrow(exp).when( kernelManagementWs.eventRequestLogic).getRequest(Mockito.any());

		try {
			kernelManagementWs.updateEventRequestStatus(UUID.randomUUID().toString(), EventRequestStatus.REJECTED.toString(), "", null);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
		}

		Mockito.doReturn(null).when( kernelManagementWs.eventRequestLogic).getRequest(Mockito.any());

		try {
			kernelManagementWs.updateEventRequestStatus(UUID.randomUUID().toString(), EventRequestStatus.REJECTED.toString(), "", null);
			fail("with no provided data, exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Invalid error code", ErrorCodes.EVENT_REQUEST_NOT_FOUND, e.getErrorCode());
		}
	}

	@Test
	public void webService_Validation() throws Exception {
		List<Method> allPublicMethods = ReflectionUtils.getNotStaticPublicMethods(KernelManagementWs.class);
		assertNotNull(allPublicMethods);
		List<Method> annotatedPublicMethods = ReflectionUtils.getNotStaticPublicMethodsAnnotated(KernelManagementWs.class, WebMethod.class);
		assertNotNull(annotatedPublicMethods);
		
		List<Method> differences = new ArrayList<>(allPublicMethods);
		differences.removeAll(annotatedPublicMethods);
		List<String> diffMethodNames = new ArrayList<String>(); 
		if(differences.size() > 0) {
			diffMethodNames = differences.stream().map(Method::getName).collect(Collectors.toList());
			assertTrue("Method(s) is/are not annotated as WebWethod: " + String.join(",", diffMethodNames), differences.size() == 0);	
		}

		assertEquals("WebService has public methods not Annotatted as @WebMethod. Annottate it or change to private.", annotatedPublicMethods.size(),  allPublicMethods.size());
		
	}

	@Test
	public void updatePortalService_portalServiceParamIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(null);
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "Parameter newPortal must not be null.", e.getMessage());
		}
	}

	@Test
	public void updatePortalService_portalIdIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam(null, "sharedSecret", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message",
					"Portal-ID is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					e.getMessage());
		}
	}

	@Test
	public void updatePortalService_portalIdIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("", "sharedSecret", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message",
					"Portal-ID is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					e.getMessage());
		}
	}

	@Test
	public void updatePortalService_portalIdContainsNoneAsciiCharacters() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("portalId_€", "sharedSecret", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message",
					"Portal-ID is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					e.getMessage());
		}
	}

	@Test
	public void updatePortalService_portalIdContainsColonCharacter() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("portalId_:", "sharedSecret", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "The character ':' is not allowed in Portal-ID.", e.getMessage());
		}
	}

	@Test
	public void updatePortalService_sharedSecretIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("portalId", null, "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message",
					"Shared-Secret is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					e.getMessage());
		}
	}

	@Test
	public void updatePortalService_sharedSecretIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("portalId", "", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message",
					"Shared-Secret is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					e.getMessage());
		}
	}

	@Test
	public void updatePortalService_sharedSecretContainsNoneAsciiCharacters() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(
				KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);

		try {
			kernelManagementWs.updatePortalService(new PortalServiceParam("portalId", "sharedSecret_€", "comments"));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message",
					"Shared-Secret is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					e.getMessage());
		}
	}

	@Test
	public void createRangeParams_RangeInputIsNull() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(KernelManagementWs.class, "createRangeParams", new Class[] { RangeInput.class });

		RangeInput rangeInput = null;

		RangeParams rangeParams = (RangeParams) method.invoke(new KernelManagementWs(), rangeInput);
		assertNull("rangeParams must be null", rangeParams);
	}

	@Test
	public void createRangeParams_RangeInputIsDefault() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(KernelManagementWs.class, "createRangeParams", new Class[] { RangeInput.class });

		RangeInput rangeInput = new RangeInput();

		RangeParams rangeParams = (RangeParams) method.invoke(new KernelManagementWs(), rangeInput);
		// default values must be set:
		assertEquals("Wrong from", Constants.DEFAULT_FROM_FOR_RANGE_REQUESTS, rangeParams.getFrom().intValue());
		assertEquals("Wrong limit", Constants.DEFAULT_LIMIT_FOR_RANGE_REQUESTS, rangeParams.getLimit().intValue());
	}

	@Test
	public void createRangeParams_FromIsNegative() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(KernelManagementWs.class, "createRangeParams", new Class[] { RangeInput.class });

		int negativeFrom = -1;
		RangeInput rangeInput = new RangeInput(negativeFrom, 3);
		
		try {
			method.invoke(new KernelManagementWs(), rangeInput);
			fail("Exception expected");
		} catch (InvocationTargetException e) {
			Throwable target = e.getTargetException();
			if ((target instanceof KernelManagementWSFault) == false) {
				fail("KernelManagementWSFault expected, but got " + target);
			}
			KernelManagementWSFault f = (KernelManagementWSFault)target;
			assertEquals("Wrong error code", ErrorCodes.INVALID_RANGE, f.getErrorCode());
			assertEquals("Wrong error message", "Error, the from range value is less than 0.", f.getMessage());
		}
	}

	@Test
	public void createRangeParams_LimitIsTooSmall() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(KernelManagementWs.class, "createRangeParams", new Class[] { RangeInput.class });

		int invalidLimit = 0;
		RangeInput rangeInput = new RangeInput(2, invalidLimit);
		
		try {
			method.invoke(new KernelManagementWs(), rangeInput);
			fail("Exception expected");
		} catch (InvocationTargetException e) {
			Throwable target = e.getTargetException();
			if ((target instanceof KernelManagementWSFault) == false) {
				fail("KernelManagementWSFault expected, but got " + target);
			}
			KernelManagementWSFault f = (KernelManagementWSFault)target;
			assertEquals("Wrong error code", ErrorCodes.INVALID_RANGE, f.getErrorCode());
			assertEquals("Wrong error message", "Error, the limit range value is less than 1.", f.getMessage());
		}
	}

	@Test
	public void createRangeParams_LimitIsTooBig() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(KernelManagementWs.class, "createRangeParams", new Class[] { RangeInput.class });

		int invalidLimit = Constants.MAX_LIMIT_FOR_RANGE_REQUESTS + 1;
		RangeInput rangeInput = new RangeInput(2, invalidLimit);
		
		try {
			method.invoke(new KernelManagementWs(), rangeInput);
			fail("Exception expected");
		} catch (InvocationTargetException e) {
			Throwable target = e.getTargetException();
			if ((target instanceof KernelManagementWSFault) == false) {
				fail("KernelManagementWSFault expected, but got " + target);
			}
			KernelManagementWSFault f = (KernelManagementWSFault)target;
			assertEquals("Wrong error code", ErrorCodes.INVALID_RANGE, f.getErrorCode());
			assertEquals("Wrong error message", "Error, the limit range value is more than [10000].", f.getMessage());
		}
	}

	@Test
	public void createRangeParams_success() throws Exception {
		Method method = ReflectionUtils.makeMethodVisible(KernelManagementWs.class, "createRangeParams", new Class[] { RangeInput.class });

		int from = 2;
		int limit = 3;
		RangeInput rangeInput = new RangeInput(from, limit);
		
		RangeParams rangeParams = (RangeParams) method.invoke(new KernelManagementWs(), rangeInput);
		assertEquals("Wrong from", from, rangeParams.getFrom().intValue());
		assertEquals("Wrong limit", limit, rangeParams.getLimit().intValue());
	}

	@Test
	public void getIamSettings_parameterIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		try {
			kernelManagementWs.getIamSettings(null);
			fail("No error for missing parameter.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.MISSING_PARAMETER, e.getErrorCode());
			assertEquals("Wrong error message", "getIamSettings: settingNames must not be null.", e.getMessage());
		}
	}

	@Test
	public void getIamSettings_settingNameIsNull() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		List<String> params = Arrays.asList(null, "scope");
		try {
			kernelManagementWs.getIamSettings(params);
			fail("No error for missing settingName.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, settingName is null or blank.", e.getMessage());
		}
	}

	@Test
	public void getIamSettings_settingNameIsEmpty() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		List<String> params = Arrays.asList("", "scope");
		try {
			kernelManagementWs.getIamSettings(params);
			fail("No error for empty settingName.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, settingName is null or blank.", e.getMessage());
		}
	}

	@Test
	public void getIamSettings_RuntimeException() {
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		kernelManagementWs.advancedSettingsWsProxy = null; // forces a NPE
		List<String> params = Arrays.asList("scope");
		try {
			kernelManagementWs.getIamSettings(params);
			fail("No error for runtime exception.");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("wrong error message", "Error, Failed to get IAM settings: null", e.getMessage());
		}
	}

	private void addJPAAttribute() {
		KernelRole_.role = Mockito.mock(SingularAttribute.class);
		ManagedType namagedType =  Mockito.mock(ManagedType.class);
		Mockito.when(namagedType.getJavaType()).thenReturn(String.class );
		Mockito.when(KernelRole_.role.getDeclaringType()).thenReturn(namagedType);
		Mockito.when(KernelRole_.role.getName()).thenReturn("role");
	}

	static EditOperatorParam createEditOperatorParam(String issuerDn, BigInteger serial, String mail, String roleId,
			String oldPwd, String newPwd, String confirmedNewPwd) {
		EditOperatorParam operator = new EditOperatorParam();
		operator.setIssuerDn(issuerDn);
		operator.setCertSN(serial);
		operator.setEmail(mail);
		operator.setRoleId(roleId);
		operator.setOldPassword(oldPwd);
		operator.setNewPassword(newPwd);
		operator.setConfirmNewPassword(confirmedNewPwd);
		return operator;
	}

	private static List<KernelRole> createKernelRolesByNameResult() {
		KernelRole kernelRole = new KernelRole();
		kernelRole.setId(1);
		kernelRole.setRole(OLD_ROLE_NAME);
		kernelRole.setActive(true);
		kernelRole.setSystemRole(false);
		kernelRole.setAccessToAllUsers(true);
		List<KernelRole> kernelRoleList = new ArrayList<>();
		kernelRoleList.add(kernelRole);
		return kernelRoleList;
	}

	static ModifyRoleParam createModifyRoleParam(final String oldRoleName, final String newRoleName,
			final boolean accessToAllUsers) {
		ModifyRoleParam modifyRoleParam = new ModifyRoleParam();
		modifyRoleParam.setOldRoleName(oldRoleName);
		modifyRoleParam.setNewRoleName(newRoleName);
		modifyRoleParam.setAccessToAllUsers(accessToAllUsers);
		return modifyRoleParam;
	}

	private static AddRenewEventRequestParams createAddRenewEventRequestParams() {
		AddRenewEventRequestParams params = new AddRenewEventRequestParams();
		params.setCertSN(new BigInteger("12345"));
		params.setIssuerDn("issuerDn");
		params.setLockOldCertificate(true);
		params.setNewPassword("123456");
		return params;
	}

	private AddRoleParam createAddKernelRoleParam(String role) {
		AddRoleParam kernelRole = new AddRoleParam();
		kernelRole.setPermissionsOfRole(KernelRoles.SUPER_ADMIN);
		kernelRole.setNewRoleName(role);
		kernelRole.setAccessToAllUsers(true);
		return kernelRole;
	}
}
