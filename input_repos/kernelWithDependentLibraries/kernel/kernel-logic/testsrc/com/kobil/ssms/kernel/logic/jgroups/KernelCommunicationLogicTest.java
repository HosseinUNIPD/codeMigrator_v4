package com.kobil.ssms.kernel.logic.jgroups;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jgroups.Address;
import org.jgroups.util.NameCache;
import org.jgroups.util.Rsp;
import org.jgroups.util.RspList;
import org.jgroups.util.UUID;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.jgroups.communicator.ClusterMembershipManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeClusterState;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleInformation;
import com.kobil.ssms.kernel.logic.settings.config.module.ModuleManifest;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

public class KernelCommunicationLogicTest {
	
	@Test
	public void test_GetNodes() throws Exception {
		
		KernelCommunicationLogic commLogic = new KernelCommunicationLogic();
		
		commLogic.communicationManager = mock(CommunicationManager.class);
		
		Communicator communicator = mock(Communicator.class); 
		when(commLogic.communicationManager.retrieveCommunicator()).thenReturn(communicator);

		ClusterMembershipManager manager = mock(ClusterMembershipManager.class);
		when(communicator.getClusterMembershipManager()).thenReturn(manager);
		
		Set<SsmsNode> ssmsNodes = Collections.emptySet();
		when(manager.getSsmsNodes()).thenReturn(ssmsNodes);

		Set<SsmsNode> result = commLogic.getNodes();
		assertSame(ssmsNodes, result);
		assertEquals(ssmsNodes.size(), result.size());
	}

	@Test
	public void test_GetNodeSystemInformations() throws Exception {
		
		KernelCommunicationLogic commLogic = new KernelCommunicationLogic();
		
		commLogic.communicationManager = mock(CommunicationManager.class);
		
		Communicator communicator = mock(Communicator.class); 
		when(commLogic.communicationManager.retrieveCommunicator()).thenReturn(communicator);

		ClusterMembershipManager membershipManager = mock(ClusterMembershipManager.class);
		when(communicator.getClusterMembershipManager()).thenReturn(membershipManager);

		LinkedHashMap<String, SsmsNode> registeredNodes = new LinkedHashMap<String, SsmsNode>();
		
		addRegisteredNode(registeredNodes, createSsmsNode("nodeA", SsmsNodeType.MGT));
		addRegisteredNode(registeredNodes, createSsmsNode("nodeB", SsmsNodeType.MGT));
		addRegisteredNode(registeredNodes, createSsmsNode("nodeA", SsmsNodeType.SVC));
		addRegisteredNode(registeredNodes, createSsmsNode("nodeB", SsmsNodeType.SVC));
		addRegisteredNode(registeredNodes, createSsmsNode("nodeC", SsmsNodeType.SVC));
		addRegisteredNode(registeredNodes, createSsmsNode("nodeD", SsmsNodeType.SVC));

		when(membershipManager.getRegisteredNodes()).thenReturn(registeredNodes);
		
		RspList<Object> rspList = mock(RspList.class);
	
		List<NodeResponse<SsmsNodeSystemInfo>> expectedAnswer = new ArrayList<NodeResponse<SsmsNodeSystemInfo>>();
		RspList<Object> multicastAnswer = new RspList<Object>();
		when(rspList.keySet()).thenReturn(multicastAnswer.keySet());
		
		expectedAnswer.add(addAnswer("nodeA", SsmsNodeType.MGT, 1, createSsmsNodeSystemInfo("nodeA"), communicator, multicastAnswer));
		expectedAnswer.add(addException(registeredNodes.get(CommunicationManager.constructMemberName("nodeB", SsmsNodeType.MGT)), 2, communicator, multicastAnswer));
		expectedAnswer.add(addAnswer("nodeA", SsmsNodeType.SVC, 3, createSsmsNodeSystemInfo("nodeA"), communicator, multicastAnswer));
		expectedAnswer.add(addNotReceivedAnswer(registeredNodes.get(CommunicationManager.constructMemberName("nodeB", SsmsNodeType.SVC)), 4, communicator, multicastAnswer));
		expectedAnswer.add(addAnswer("nodeC", SsmsNodeType.SVC, 5, createSsmsNodeSystemInfo("nodeC"), communicator, multicastAnswer));
		
		for (Address address : rspList.keySet()) {
			when(rspList.get(address)).thenReturn(multicastAnswer.get(address));
		}
		
		{ // Offline node
		NodeResponse<SsmsNodeSystemInfo> response = new NodeResponse<SsmsNodeSystemInfo>("nodeD", SsmsNodeType.SVC, SsmsNodeClusterState.OFFLINE);
		SsmsNodeSystemInfo sysInfo = new SsmsNodeSystemInfo();
		sysInfo.setSsmsNode(registeredNodes.get(CommunicationManager.constructMemberName("nodeD", SsmsNodeType.SVC)));
		response.setData(sysInfo);
		expectedAnswer.add(response);
		}

		// Unregistered Node, answer should be ignored
		addAnswer("nodeX", SsmsNodeType.SVC, 6, createSsmsNodeSystemInfo("nodeX"), communicator, multicastAnswer);
		
		when(communicator.multicast(any(SsmsRpcMethodCall.class))).thenReturn(rspList);

		List<NodeResponse<SsmsNodeSystemInfo>> response = commLogic.getNodeSystemInformations();
		compareNodeSystemInformations(expectedAnswer, response);
		
	}

	@Test
	public void testIsActive() {
		{
			SsmsNode node = new SsmsNode();
			node.setOnline(false);
			node.setNodeState(SsmsNodeState.ENABLED);
			
			assertFalse(KernelCommunicationLogic.isActive(node));
		}
		{
			SsmsNode node = new SsmsNode();
			node.setOnline(false);
			node.setNodeState(SsmsNodeState.DISABLED);
			
			assertFalse(KernelCommunicationLogic.isActive(node));
		}
		{
			SsmsNode node = new SsmsNode();
			node.setOnline(false);
			node.setNodeState(SsmsNodeState.SHUTDOWN);
			
			assertFalse(KernelCommunicationLogic.isActive(node));
		}
		{
			SsmsNode node = new SsmsNode();
			node.setOnline(true);
			node.setNodeState(SsmsNodeState.DISABLED);
			
			assertFalse(KernelCommunicationLogic.isActive(node));
		}
		{
			SsmsNode node = new SsmsNode();
			node.setOnline(true);
			node.setNodeState(SsmsNodeState.ENABLED);
			
			assertTrue(KernelCommunicationLogic.isActive(node));
		}
		{
			SsmsNode node = new SsmsNode();
			node.setOnline(true);
			node.setNodeState(SsmsNodeState.SHUTDOWN);
			
			assertTrue(KernelCommunicationLogic.isActive(node));
		}
	}

	


	
	/**
	 * @param nodeID
	 * @return
	 */
	private SsmsNodeSystemInfo createSsmsNodeSystemInfo(String nodeID) {

		SsmsNodeSystemInfo systemInfo = new SsmsNodeSystemInfo();

		Collection<ModuleInformation> moduleInformation = new ArrayList<ModuleInformation>();
		systemInfo.setModulesInformation(moduleInformation);

		ModuleManifest manifest = new ModuleManifest();
		ModuleInformation info = new ModuleInformation(manifest, true);
		manifest.setModuleId(KernelModuleControl.ID);
		manifest.setVersion("someVersion_" + nodeID);
		manifest.setSvnVersion("somSCMRevision_" + nodeID);

		moduleInformation.add(info);

		return systemInfo;
	}
		
	private NodeResponse<SsmsNodeSystemInfo> addNotReceivedAnswer(SsmsNode ssmsNode, long addr, Communicator communicator, RspList<Object> multicastAnswer) {

		Address addrNode = new UUID(addr, addr);
		when(communicator.resolveName(addrNode)).thenReturn(CommunicationManager.constructMemberName(ssmsNode.getNodeID(), ssmsNode.getNodeType()));
		NameCache.add(addrNode, CommunicationManager.constructMemberName(ssmsNode.getNodeID(), ssmsNode.getNodeType()));
		Rsp<Object> rsp = new Rsp<>();
		multicastAnswer.put(addrNode, rsp);

		NodeResponse<SsmsNodeSystemInfo> response = new NodeResponse<SsmsNodeSystemInfo>(ssmsNode.getNodeID(), ssmsNode.getNodeType(), SsmsNodeClusterState.UNREACHABLE);
		SsmsNodeSystemInfo sysInfo = new SsmsNodeSystemInfo();
		sysInfo.setSsmsNode(ssmsNode);
		response.setData(sysInfo);



		return response;
	}

	private NodeResponse<SsmsNodeSystemInfo> addException(SsmsNode ssmsNode, long addr, Communicator communicator, RspList<Object> multicastAnswer) {

		Address addrNode = new UUID(addr, addr);
		when(communicator.resolveName(addrNode)).thenReturn(CommunicationManager.constructMemberName(ssmsNode.getNodeID(), ssmsNode.getNodeType()));
		NameCache.add(addrNode, CommunicationManager.constructMemberName(ssmsNode.getNodeID(), ssmsNode.getNodeType()));
		Rsp<Object> rsp = new Rsp<>(addrNode);
		rsp.setException(new Exception("some error occurred"));
		multicastAnswer.put(addrNode, rsp);

		NodeResponse<SsmsNodeSystemInfo> response = new NodeResponse<SsmsNodeSystemInfo>(ssmsNode.getNodeID(), ssmsNode.getNodeType(), SsmsNodeClusterState.UNREACHABLE);
		SsmsNodeSystemInfo sysInfo = new SsmsNodeSystemInfo();
		sysInfo.setSsmsNode(ssmsNode);
		response.setData(sysInfo);

		return response;
	}
	
	private <T> NodeResponse<T> addAnswer(String nodeID, SsmsNodeType nodeType, long addr, T result, Communicator communicator, RspList<Object> multicastAnswer) {

		Address addrNode = new UUID(addr, addr);
		when(communicator.resolveName(addrNode)).thenReturn(CommunicationManager.constructMemberName(nodeID, nodeType));
		NameCache.add(addrNode, CommunicationManager.constructMemberName(nodeID, nodeType));

		Rsp<Object> rsp = new Rsp<>(addrNode);
		rsp.setValue(result);
		multicastAnswer.put(addrNode, rsp);

		return new NodeResponse<T>(nodeID, nodeType, result);
	}

	private void addRegisteredNode(Map<String, SsmsNode> registeredNodes, SsmsNode ssmsNode) {
		registeredNodes.put(CommunicationManager.constructMemberName(ssmsNode.getNodeID(), ssmsNode.getNodeType()), ssmsNode);
	}

	private SsmsNode createSsmsNode(String nodeID, SsmsNodeType nodeType) {

		SsmsNode node = new SsmsNode();
		node.setNodeID(nodeID);
		node.setNodeType(nodeType);
		node.setNodeState(SsmsNodeState.ENABLED);

		return node;
	}

		
	private void compareNodeSystemInformations(List<NodeResponse<SsmsNodeSystemInfo>> expectedAnswer, List<NodeResponse<SsmsNodeSystemInfo>> receivedAnswers) {

		assertEquals(expectedAnswer.size(), receivedAnswers.size());
		
		Comparator<NodeResponse<SsmsNodeSystemInfo>> comp = new Comparator<NodeResponse<SsmsNodeSystemInfo>>() {

			@Override
			public int compare(NodeResponse<SsmsNodeSystemInfo> o1, NodeResponse<SsmsNodeSystemInfo> o2) {

				return CommunicationManager
						.constructMemberName(o1.getNodeID(), o1.getNodeType())
						.compareTo(CommunicationManager
									.constructMemberName(o2.getNodeID(), o2.getNodeType()));
			}
		};

		Collections.sort(expectedAnswer, comp);
		Collections.sort(receivedAnswers, comp);
		
		
		for (int i = 0; i < expectedAnswer.size(); i++) {

			NodeResponse<SsmsNodeSystemInfo> expected = expectedAnswer.get(i);			
			NodeResponse<SsmsNodeSystemInfo> received = receivedAnswers.get(i);

			assertEquals(expected.getNodeID(), received.getNodeID());
			assertEquals(expected.getNodeType(), received.getNodeType());

			assertEquals(expected.getState(), received.getState());
			
			assertNotNull(received.getData());
			
			assertSame(expected.getData().getSsmsNode(), received.getData().getSsmsNode());
		}
	}

}
