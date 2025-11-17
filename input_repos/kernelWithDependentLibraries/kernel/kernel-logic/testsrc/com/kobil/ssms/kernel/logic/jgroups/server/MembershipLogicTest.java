package com.kobil.ssms.kernel.logic.jgroups.server;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.EntityManager;

import org.jgroups.Address;
import org.jgroups.util.UUID;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.entity.KernelNodePK;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.data.MembershipData;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 *
 * @author Simon Kulessa
 *
 */
public class MembershipLogicTest {

	@Test
	public void testUpdateClusterInformations() throws Exception {

		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();

		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC);
		createKernelNode(kernelNodes, "nodeD", SsmsNodeType.SVC);
		
		MembershipLogic logic = new MembershipLogic();
		logic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(logic.emp.getUnmanagedEntitymanagerWithoutFilter()).thenReturn(em);

		logic.kernelNodeLogic = mock(KernelNodeLogic.class);
		when(logic.kernelNodeLogic.getKernelNodes(em)).thenReturn(kernelNodes);
		
		logic.configLogic = mock(KernelConfigLogic.class);
		
		ConnectionConfig connectionConfig = new ConnectionConfig();
		when(logic.configLogic.retrieveConnectionConfig(any(EntityManager.class), any(String.class))).thenReturn(connectionConfig);

		Map<String, Address> localMemberMap = new HashMap<String, Address>();
		localMemberMap.put(CommunicationManager.constructMemberName(kernelNodes.get(0).getId()), new UUID(1, 1));
		localMemberMap.put(CommunicationManager.constructMemberName(kernelNodes.get(1).getId()), new UUID(2, 2));
		localMemberMap.put(CommunicationManager.constructMemberName(kernelNodes.get(2).getId()), new UUID(12, 12));
		localMemberMap.put(CommunicationManager.constructMemberName(kernelNodes.get(3).getId()), new UUID(3, 3));
		localMemberMap.put(CommunicationManager.constructMemberName(kernelNodes.get(4).getId()), new UUID(14, 14));

		MembershipData membershipData = logic.updateClusterInformations("MGT_nodeA", localMemberMap);
		assertNotNull(membershipData);

		compare(kernelNodes, connectionConfig, membershipData.getRegisteredNodes());
		compareNodeState(localMemberMap.keySet(), membershipData.getRegisteredNodes());

		assertEquals(localMemberMap, membershipData.getLocalMemberMap());

		assertEquals(3, membershipData.getServicesAddresses().size());
		assertTrue(membershipData.getServicesAddresses().contains(new UUID(2, 2)));
		assertTrue(membershipData.getServicesAddresses().contains(new UUID(3, 3)));
		assertTrue(membershipData.getServicesAddresses().contains(new UUID(14, 14)));

		assertEquals(3, membershipData.getServicesAddressesWithoutMe().size());
		assertTrue(membershipData.getServicesAddressesWithoutMe().contains(new UUID(2, 2)));
		assertTrue(membershipData.getServicesAddressesWithoutMe().contains(new UUID(3, 3)));
		assertTrue(membershipData.getServicesAddressesWithoutMe().contains(new UUID(14, 14)));

		assertEquals(2, membershipData.getManagementAddresses().size());
		assertTrue(membershipData.getManagementAddresses().contains(new UUID(1, 1)));
		assertTrue(membershipData.getManagementAddresses().contains(new UUID(12, 12)));
		
		assertEquals(1, membershipData.getManagementAddressesWithoutMe().size());
		assertTrue(membershipData.getManagementAddressesWithoutMe().contains(new UUID(12, 12)));
	}

	private void compareNodeState(Set<String> onlineMembers, Map<String, SsmsNode> registeredNodes) {

		for (SsmsNode ssmsNode : registeredNodes.values()) {

			if (onlineMembers.contains(
					CommunicationManager.constructMemberName(ssmsNode.getNodeID(),
							                                 ssmsNode.getNodeType())
				)) {

				assertTrue(ssmsNode.isOnline());
			} else {
				assertFalse(ssmsNode.isOnline());
			}
		}
	}

	@Test
	public void testGetRegisteredNodes() throws Exception {
		
		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();

		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC);
		createKernelNode(kernelNodes, "nodeD", SsmsNodeType.SVC);
		
		MembershipLogic logic = new MembershipLogic();
		logic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(logic.emp.getUnmanagedEntitymanager()).thenReturn(em);

		logic.kernelNodeLogic = mock(KernelNodeLogic.class);
		when(logic.kernelNodeLogic.getKernelNodes(em)).thenReturn(kernelNodes);
		
		logic.configLogic = mock(KernelConfigLogic.class);
		
		ConnectionConfig connectionConfig = new ConnectionConfig();
		when(logic.configLogic.retrieveConnectionConfig(any(EntityManager.class), any(String.class))).thenReturn(connectionConfig);

		Map<String, SsmsNode> registeredNodes = logic.getRegisteredNodes();
		
		compare(kernelNodes, connectionConfig, registeredNodes);
		compareNodeState(Collections.EMPTY_SET, registeredNodes);
	}

	private void compare(List<KernelNode> kernelNodes,
			ConnectionConfig connectionConfig,
			Map<String, SsmsNode> registeredNodes) {
		assertEquals(kernelNodes.size(), registeredNodes.size());

		for (KernelNode node : kernelNodes) {

			assertTrue(registeredNodes.containsKey(CommunicationManager.constructMemberName(node.getId())));

			SsmsNode ssmsNode = registeredNodes.get((CommunicationManager.constructMemberName(node.getId())));
			assertNotNull(ssmsNode);

			assertEquals(node.getId().getNodeID(), ssmsNode.getNodeID());
			assertEquals(node.getId().getNodeType(), ssmsNode.getNodeType());
			assertEquals(node.getNodeState(), ssmsNode.getNodeState());
			
			if (ssmsNode.getNodeType() == SsmsNodeType.MGT) {
				assertEquals("https://" + node.getInternalHostName() + ":" + connectionConfig.getMgtWebAppPort() + "/" + connectionConfig.getMgtWebAppName(), ssmsNode.getInternalUrl().toString());
				assertEquals("https://" + node.getExternalHostName() + ":" + connectionConfig.getExternalServicesSecurePort() + "/" + connectionConfig.getMgtWebAppName(), ssmsNode.getExternalUrl().toString());
			} else {
				assertEquals("https://" + node.getInternalHostName() + ":" + connectionConfig.getSvcWebAppPort() + "/" + connectionConfig.getSvcWebAppName(), ssmsNode.getInternalUrl().toString());
				assertEquals("https://" + node.getExternalHostName() + ":" + connectionConfig.getExternalServicesSecurePort() + "/" + connectionConfig.getSvcWebAppName(), ssmsNode.getExternalUrl().toString());
			}
		}
	}

	@Test
	public void testGetRegisteredNodes_NoConnectionConfig() throws Exception {
		
		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();

		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT);

		MembershipLogic logic = new MembershipLogic();
		logic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(logic.emp.getUnmanagedEntitymanager()).thenReturn(em);

		logic.kernelNodeLogic = mock(KernelNodeLogic.class);
		when(logic.kernelNodeLogic.getKernelNodes(em)).thenReturn(kernelNodes);

		logic.configLogic = mock(KernelConfigLogic.class);

		when(logic.configLogic.retrieveConnectionConfig(em, "nodeA")).thenThrow(new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "failed"));

		try {
			logic.getRegisteredNodes();

		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.INTERNAL_SERVER_ERROR, e.getErrorCode());
		}	
	}
	
	private void createKernelNode(List<KernelNode> kernelNodes, String nodeID, SsmsNodeType nodeType) {
		KernelNode node = new KernelNode();
		node.setId(new KernelNodePK(nodeID, nodeType));
		node.setInternalHostName(nodeID + ".intern");
		node.setExternalHostName(nodeID + ".extern");
		kernelNodes.add(node);
	}

	private void createKernelNode(List<KernelNode> kernelNodes, String nodeID, SsmsNodeType nodeType, boolean hasGossipRouter, int priority) {
		
		assert (priority >= 0 && priority <= 10);

		KernelNode node = new KernelNode();
		node.setId(new KernelNodePK(nodeID, nodeType));
		node.setInternalHostName(nodeID + ".intern");
		node.setExternalHostName(nodeID + ".extern");
		node.setHasGossipRouter(hasGossipRouter);
		node.setPriority((byte)priority);
		kernelNodes.add(node);
	}

	@Test
	public void testRetrieveRegistrationNodes_1() throws Exception {

		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT, true, 1);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 1);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 2);

		MembershipLogic logic = new MembershipLogic();
		logic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(logic.emp.getUnmanagedEntitymanager()).thenReturn(em);
		
		

		logic.kernelNodeLogic = mock(KernelNodeLogic.class);
		when(logic.kernelNodeLogic.getKernelNodes(any(EntityManager.class))).thenReturn(kernelNodes);

		logic.configLogic = mock(KernelConfigLogic.class);
		when(logic.configLogic.retrieveConnectionConfig(any(EntityManager.class), any(String.class))).thenReturn(new ConnectionConfig());
		
		LinkedHashMap<String, SsmsNode> map = logic.retrieveRegistrationNodes();
		assertNotNull(map);
		assertEquals(2, map.size());

		Iterator<SsmsNode> ssmsNodeIt = map.values().iterator();
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.MGT);
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);

		assertFalse(ssmsNodeIt.hasNext());
	}
	
	@Test
	public void testRetrieveRegistrationNodes_2() throws Exception {

		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT, true, 2);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 2);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 2);
		createKernelNode(kernelNodes, "nodeE", SsmsNodeType.SVC, true, 4);
		createKernelNode(kernelNodes, "nodeE", SsmsNodeType.MGT, true, 4);
		createKernelNode(kernelNodes, "nodeZ", SsmsNodeType.MGT, false, 10);

		MembershipLogic logic = new MembershipLogic();
		logic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(logic.emp.getUnmanagedEntitymanager()).thenReturn(em);

		logic.kernelNodeLogic = mock(KernelNodeLogic.class);
		when(logic.kernelNodeLogic.getKernelNodes(any(EntityManager.class))).thenReturn(kernelNodes);

		logic.configLogic = mock(KernelConfigLogic.class);
		when(logic.configLogic.retrieveConnectionConfig(any(EntityManager.class), any(String.class))).thenReturn(new ConnectionConfig());
		
		LinkedHashMap<String, SsmsNode> map = logic.retrieveRegistrationNodes();
		assertNotNull(map);
		assertEquals(3, map.size());
		
		Iterator<SsmsNode> ssmsNodeIt = map.values().iterator();
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.MGT);
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeE", SsmsNodeType.MGT);

		assertFalse(ssmsNodeIt.hasNext());
	}
	
	private void checkNode(Iterator<SsmsNode> ssmsNodeIt, String nodeId, SsmsNodeType nodeType) {
		
		assertTrue(ssmsNodeIt.hasNext());

		SsmsNode node1 = ssmsNodeIt.next();
		assertNotNull(node1);

		assertEquals(nodeId, node1.getNodeID());
		assertEquals(nodeType, node1.getNodeType());
	}
}
