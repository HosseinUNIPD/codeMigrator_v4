package com.kobil.ssms.kernel.logic.jgroups.server.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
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
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 *
 * @author Simon Kulessa
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelNodeLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelNodeLogic.class, DatabaseEncryption.class,
				EntityTransactionInterceptor.class, TransactionMethodStackProducer.class, LocalConfigProvider.class,
				TestTraceManager.class, TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class,
				KernelTenantLogic.class, LocaleBean.class, X509CertificateLogic.class, KernelRoleLogic.class,
				KernelCommunicationLogicFake.class, KernelJunitTestAuditingLogic.class, UserRoleMgtLogic.class,
				RolePermissionLogic.class, RolePermissionAssignment.class, KernelSettings.class,
				KernelSettingsProducer.class, UserManager.class, UserSession.class, RoleCertificateManager.class,
				KernelCVCertificateLogic.class, UpdateLoginDate.class, KernelConfigLogic.class,
				KernelAuditingLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, EventRequestLogic.class, IamDataManager.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private EntityManager em;

	@Inject
	private KernelNodeLogic kernelNodeLogic;

	private static final String REMOVE_ALL_SVC_NODE_ENTRIES_QUERY = "DELETE FROM kernel_node WHERE nodeType = :nodeType";

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void test_addKernelNode() throws Exception {

		String nodeID = "NODE_ID_with_20chars";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		String externalHostname = "externalHostname";
		String internalHostname = "internalHostname";
		boolean hasGossipRouter = true;
		byte priority = 2;

		kernelNodeLogic.addKernelNode(nodeID, nodeType, externalHostname, internalHostname, hasGossipRouter, priority);
		KernelNode node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
		validateKernelNode(nodeID, nodeType, externalHostname, internalHostname, hasGossipRouter, priority, node);

		try {

			kernelNodeLogic.addKernelNode(nodeID, nodeType, externalHostname, internalHostname + "2", true, (byte)2);
			fail("Exception expected");

		} catch (LogicLayerException e) {
			assertEquals(e.getErrorCode(), KernelErrorCodes.NODE_DOES_ALREADY_EXIST);
		}

		try {

			kernelNodeLogic.addKernelNode("otherNodeID", nodeType, externalHostname, internalHostname, true, (byte)2);
			fail("Exception expected");

		} catch (LogicLayerException e) {
			assertEquals(e.getErrorCode(), KernelErrorCodes.INTERNAL_HOSTNAME_ALREADY_EXIST);
		}
	}

	@Test
	public void test_Add_Remove_GetKernelNodes() throws Exception {

		// Add a new node
		String nodeID1 = "NODE_ID_with_20char2";
		SsmsNodeType nodeType1 = SsmsNodeType.MGT;
		String externalHostname1 = "externalHostname2";
		String internalHostname1 = "internalHostname2";

		kernelNodeLogic.addKernelNode(nodeID1, nodeType1, externalHostname1, internalHostname1, true, (byte)1);

		// Add another new node
		String nodeID2 = "NODE_ID_2";
		SsmsNodeType nodeType2 = SsmsNodeType.SVC;
		String externalHostname2 = "externalHostname3";
		String internalHostname2 = "internalHostname3";

		kernelNodeLogic.addKernelNode(nodeID2, nodeType2, externalHostname2, internalHostname2, true, (byte)2);


		List<KernelNode> list = kernelNodeLogic.getKernelNodes();
		assertNotNull(list);
		assertEquals(2, list.size());


		assertTrue(kernelNodeLogic.removeKernelNode(nodeID2, nodeType2));

		list = kernelNodeLogic.getKernelNodes();
		assertNotNull(list);
		assertEquals(1, list.size());


		assertTrue(kernelNodeLogic.removeKernelNode(nodeID1, nodeType1));

		list = kernelNodeLogic.getKernelNodes();
		assertNotNull(list);
		assertTrue(list.isEmpty());
	}

	@Test
	public void test_removeKernelNode_nodeDoesNotExist() throws Exception {
		assertFalse(kernelNodeLogic.removeKernelNode("nonExistingNode", SsmsNodeType.MGT));
	}

	@Test
	public void test_retrieveKernelNode() throws Exception {

		String nodeID = "NODE_ID_with_20char3";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		String externalHostname = "externalHostname5";
		String internalHostname = "internalHostname5";

		// Add new node
		kernelNodeLogic.addKernelNode(nodeID, nodeType, externalHostname, internalHostname, false, (byte)5);

		KernelNode node = kernelNodeLogic.retrieveKernelNode(nodeID, nodeType);
		assertNotNull(node);
		assertEquals(nodeID, node.getId().getNodeID());
		assertEquals(nodeType, node.getId().getNodeType());
		assertEquals(externalHostname, node.getExternalHostName());
		assertEquals(internalHostname, node.getInternalHostName());
		assertEquals(SsmsNodeState.ENABLED, node.getNodeState());
		assertEquals(false, node.isHasGossipRouter());
		assertEquals(5, node.getPriority());
	}

	@Test
	public void test_retrieveKernelNode_WithEm_nodeDoesNotExist() throws Exception {

		try {
			kernelNodeLogic.retrieveKernelNode(em, "nonExistingNode", SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}
	}

	@Test
	public void test_retrieveKernelNode_nodeDoesNotExist() throws Exception {

		try {
			kernelNodeLogic.retrieveKernelNode("nonExistingNode", SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}
	}

	@Test
	public void test_getKernelNodes_nodeDoesNotExist() throws Exception {
		KernelNode node = kernelNodeLogic.getKernelNode("nonExistingNode", SsmsNodeType.MGT);
		assertNull(node);
	}

	@Test
	public void test_updateKernelNodeData() throws Exception {

		// Add new node
		String nodeID = "NODE_ID_with_20char4";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		String externalHostname = "externalHostname7";
		String internalHostname = "internalHostname7";
		boolean hasGossipRouter = true;
		byte priority = 1;

		kernelNodeLogic.addKernelNode(nodeID, nodeType, externalHostname, internalHostname, hasGossipRouter, priority);
		KernelNode node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
		validateKernelNode(nodeID, nodeType, externalHostname, internalHostname, hasGossipRouter, priority, node);

		// Change the data of the node
		String externalHostname2 = "externalHostname8";
		String internalHostname2 = "internalHostname8";
		boolean hasGossipRouter2 = false;
		byte priority2 = 2;

		kernelNodeLogic.updateKernelNodeData(nodeID, nodeType, externalHostname2, internalHostname2, hasGossipRouter2, priority2);
		node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
		validateKernelNode(nodeID, nodeType, externalHostname2, internalHostname2, hasGossipRouter2, priority2, node);

		// Update the node with the same internalHostname should not be denied
		kernelNodeLogic.updateKernelNodeData(nodeID, nodeType, externalHostname2, internalHostname2, hasGossipRouter, priority);
		node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
		validateKernelNode(nodeID, nodeType, externalHostname2, internalHostname2, hasGossipRouter, priority, node);

		// Try to update a non existing node
		try {
			kernelNodeLogic.updateKernelNodeData("X", nodeType, externalHostname, internalHostname, hasGossipRouter, priority);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}

		// Create another node
		String nodeID3 = "NODE_ID3";
		String externalHostname3 = "externalHostname9";
		String internalHostname3 = "internalHostname9";
		boolean hasGossipRouter3 = true;
		byte priority3 = 3;

		kernelNodeLogic.addKernelNode(nodeID3, nodeType, externalHostname3, internalHostname3, hasGossipRouter3, priority3);
		KernelNode node3 = kernelNodeLogic.getKernelNode(nodeID3, nodeType);
		validateKernelNode(nodeID3, nodeType, externalHostname3, internalHostname3, hasGossipRouter3, priority3, node3);

		// Update the node with an already existing internalHostname
		try {
			kernelNodeLogic.updateKernelNodeData(nodeID3, nodeType, externalHostname3, internalHostname2, hasGossipRouter3, priority3);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.INTERNAL_HOSTNAME_ALREADY_EXIST, e.getErrorCode());
		}

	}

	@Test
	public void test_updateKernelNodeRegistrationInfo_NodeDoesNotExist() throws Exception {

		String nodeID = "NODE_ID_1";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		boolean hasGossipRouter = true;
		byte priority = 1;

		try {
			kernelNodeLogic.updateKernelNodeRegistrationInfo(nodeID, nodeType, hasGossipRouter, priority);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}
	}

	@Test
	public void test_updateKernelNodeRegistrationInfo() throws Exception {

		String nodeID = "NODE_ID_with_20char5";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		String externalHostname = "externalHostname10";
		String internalHostname = "internalHostname10";
		boolean hasGossipRouter = true;
		byte priority = 1;

		// Add new node
		kernelNodeLogic.addKernelNode(nodeID, nodeType, externalHostname, internalHostname, hasGossipRouter, priority);
		KernelNode node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
		assertNotNull(node);
		assertEquals(nodeID, node.getId().getNodeID());
		assertEquals(nodeType, node.getId().getNodeType());
		assertEquals(externalHostname, node.getExternalHostName());
		assertEquals(internalHostname, node.getInternalHostName());
		assertEquals(SsmsNodeState.ENABLED, node.getNodeState());
		assertEquals(hasGossipRouter, node.isHasGossipRouter());
		assertEquals(priority, node.getPriority());

		boolean newHasGossipRouter = false;
		byte newPriority = 2;

		// Change the data of the node
		kernelNodeLogic.updateKernelNodeRegistrationInfo(nodeID, nodeType, newHasGossipRouter, newPriority);
		KernelNode node2 = kernelNodeLogic.getKernelNode(nodeID, nodeType);
		assertNotNull(node2);
		assertEquals(nodeID, node2.getId().getNodeID());
		assertEquals(nodeType, node2.getId().getNodeType());
		assertEquals(externalHostname, node2.getExternalHostName());
		assertEquals(internalHostname, node2.getInternalHostName());
		assertEquals(SsmsNodeState.ENABLED, node2.getNodeState());
		assertEquals(newHasGossipRouter, node.isHasGossipRouter());
		assertEquals(newPriority, node.getPriority());
	}

	@Test
	public void test_updateKernelState_nodeDoesNotExist() throws Exception {

		String nodeID = "nonExistingNode";

		try {
			kernelNodeLogic.updateKernelNodeState(em, nodeID, SsmsNodeType.MGT, SsmsNodeState.SHUTDOWN);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}
	}

	@Test
	public void test_updateKernelState() throws Exception {

		String nodeID = "NODE_ID_with_20char6";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		String externalHostname = "externalHostname11";
		String internalHostname = "internalHostname11";

		// Add new node
		kernelNodeLogic.addKernelNode(nodeID, nodeType, externalHostname, internalHostname, true, (byte)1);

		{
			KernelNode node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
			assertNotNull(node);
			assertEquals(nodeID, node.getId().getNodeID());
			assertEquals(nodeType, node.getId().getNodeType());
			assertEquals(externalHostname, node.getExternalHostName());
			assertEquals(internalHostname, node.getInternalHostName());
			assertEquals(SsmsNodeState.ENABLED, node.getNodeState());
			assertEquals(true, node.isHasGossipRouter());
		}
		em.getTransaction().begin();
		kernelNodeLogic.updateKernelNodeState(em, nodeID, nodeType, SsmsNodeState.DISABLED);
		em.getTransaction().commit();

		{
			KernelNode node = kernelNodeLogic.getKernelNode(nodeID, nodeType);
			assertNotNull(node);
			assertEquals(nodeID, node.getId().getNodeID());
			assertEquals(nodeType, node.getId().getNodeType());
			assertEquals(externalHostname, node.getExternalHostName());
			assertEquals(internalHostname, node.getInternalHostName());
			assertEquals(SsmsNodeState.DISABLED, node.getNodeState());
		}
	}

	@Test
	public void test_getAnySvcNode() throws Exception {

		removeAllSvcNodeEntries();

		assertNull(kernelNodeLogic.getAnySvcNode());

		// Add a new node
		String nodeID1 = "NODE_ID_1";
		SsmsNodeType nodeType1 = SsmsNodeType.MGT;
		String externalHostname1 = "externalHostname12";
		String internalHostname1 = "internalHostname12";

		kernelNodeLogic.addKernelNode(nodeID1, nodeType1, externalHostname1, internalHostname1, true, (byte)1);

		assertNull(kernelNodeLogic.getAnySvcNode());

		// Add another new node
		String nodeID2 = "NODE_ID_2";
		SsmsNodeType nodeType2 = SsmsNodeType.SVC;
		String externalHostname2 = "externalHostname13";
		String internalHostname2 = "internalHostname13";

		kernelNodeLogic.addKernelNode(nodeID2, nodeType2, externalHostname2, internalHostname2, true, (byte)1);


		KernelNode node = kernelNodeLogic.getAnySvcNode();
		assertNotNull(node);
		assertEquals(SsmsNodeType.SVC, node.getId().getNodeType());
		assertEquals(nodeID2, node.getId().getNodeID());
		assertEquals(externalHostname2, node.getExternalHostName());
		assertEquals(internalHostname2, node.getInternalHostName());
	}


	@Test
	public void test_doesNodeIDExist() throws Exception {

		String nodeID = "NODE_ID_with_20char7";

		assertFalse(kernelNodeLogic.doesNodeIdExist(nodeID));

		// Add a new node
		SsmsNodeType nodeType1 = SsmsNodeType.MGT;
		String externalHostname1 = "externalHostname14";
		String internalHostname1 = "internalHostname14";

		kernelNodeLogic.addKernelNode(nodeID, nodeType1, externalHostname1, internalHostname1, true, (byte)1);

		KernelNode node1 = kernelNodeLogic.retrieveKernelNode(em, nodeID, nodeType1);
		assertNotNull(node1);
		assertEquals(nodeID, node1.getId().getNodeID());
		assertEquals(nodeType1, node1.getId().getNodeType());


		assertTrue(kernelNodeLogic.doesNodeIdExist(nodeID));

		// Add another new node
		SsmsNodeType nodeType2 = SsmsNodeType.SVC;
		String externalHostname2 = "externalHostname15";
		String internalHostname2 = "internalHostname15";

		kernelNodeLogic.addKernelNode(nodeID, nodeType2, externalHostname2, internalHostname2, true, (byte)1);

		KernelNode node2 = kernelNodeLogic.retrieveKernelNode(em, nodeID, nodeType2);
		assertNotNull(node2);
		assertEquals(nodeID, node2.getId().getNodeID());
		assertEquals(nodeType2, node2.getId().getNodeType());

		assertTrue(kernelNodeLogic.doesNodeIdExist(nodeID));
	}

	private static void validateKernelNode(final String nodeID, final SsmsNodeType nodeType,
			final String externalHostname, final String internalHostname, final boolean hasGossipRouter,
			final byte priority, final KernelNode node) {
		assertNotNull(node);
		assertEquals(nodeID, node.getId().getNodeID());
		assertEquals(nodeType, node.getId().getNodeType());
		assertEquals(externalHostname, node.getExternalHostName());
		assertEquals(internalHostname, node.getInternalHostName());
		assertEquals(SsmsNodeState.ENABLED, node.getNodeState());
		assertEquals(hasGossipRouter, node.isHasGossipRouter());
		assertEquals(priority, node.getPriority());
	}

	private void removeAllSvcNodeEntries() {
		em.getTransaction().begin();
		em.createNativeQuery(REMOVE_ALL_SVC_NODE_ENTRIES_QUERY).setParameter("nodeType", SsmsNodeType.SVC.toString())
				.executeUpdate();
		em.getTransaction().commit();
	}

}
