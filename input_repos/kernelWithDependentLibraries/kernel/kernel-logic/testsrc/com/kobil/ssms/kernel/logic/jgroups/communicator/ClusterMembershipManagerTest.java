package com.kobil.ssms.kernel.logic.jgroups.communicator;

import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.data.MembershipData;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.utils.ReflectionUtils;
import org.jgroups.Address;
import org.jgroups.View;
import org.jgroups.util.UUID;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 
 * @author Simon Kulessa
 *
 */
public class ClusterMembershipManagerTest {

	@Test
	public void testInit_InvalidCalls() throws Exception {

		ClusterMembershipManager manager = new ClusterMembershipManager();
		MembershipLogic membershipLogic = mock(MembershipLogic.class);
		ReflectionUtils.setPrivateField(manager,"membershipLogic", membershipLogic);
		try {
			manager.init(null, null);
			fail("Exception expected");

		} catch (IllegalArgumentException e) {
			assertEquals(ClusterMembershipManager.THE_COMMUNICATOR_MUST_NOT_BE_NULL, e.getMessage());
		}

		Communicator communicator = mock(Communicator.class);

		try {
			manager.init(communicator, null);
			fail("Exception expected");

		} catch (IllegalArgumentException e) {
			assertEquals(ClusterMembershipManager.THE_INITIAL_VIEW_MUST_NOT_BE_NULL, e.getMessage());
		}

		try {
			ReflectionUtils.setPrivateField(manager, "communicator", communicator);
			manager.init(communicator, new View());
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.CLUSTER_MEMBERSHIP_MANAGER_IS_ALREADY_INITIALIZED, e.getErrorCode());
		}
	}
	
	@Test
	public void testInit_MembershipData() throws Exception {

		ClusterMembershipManager manager = new ClusterMembershipManager();
		MembershipLogic membershipLogic = mock(MembershipLogic.class);
		ReflectionUtils.setPrivateField(manager, "membershipLogic", membershipLogic);
		Communicator communicator = mock(Communicator.class);
		View new_view = mock(View.class);
		List<Address> list = new ArrayList<Address>();
		list.add(new UUID(1,1));
		list.add(new UUID(2,2));
		list.add(new UUID(3,3));
		list.add(new UUID(4,4));

		when(new_view.getMembers()).thenReturn(list);
		when(communicator.resolveName(list.get(0))).thenReturn("node1");
		when(communicator.resolveName(list.get(1))).thenReturn("node2");
		when(communicator.resolveName(list.get(2))).thenReturn("node3");
		when(communicator.resolveName(list.get(3))).thenReturn("node4");

		MembershipData data = new MembershipData();
		
		Map<String, Address> localMemberMap = new HashMap<String, Address>();
		localMemberMap.put("SVC_node1",list.get(0));
		localMemberMap.put("SVC_node2",list.get(1));
		localMemberMap.put("SVC_node3",list.get(2));
		localMemberMap.put("SVC_node4",list.get(3));
		data.setLocalMemberMap(localMemberMap);

		LinkedHashMap<String, SsmsNode> registeredNodes = new LinkedHashMap<String, SsmsNode>();
		registeredNodes.put("SVC_node1", new SsmsNode());
		registeredNodes.put("SVC_node2", new SsmsNode());
		registeredNodes.put("SVC_node3", new SsmsNode());
		registeredNodes.put("SVC_node4", new SsmsNode());
		data.setRegisteredNodes(registeredNodes);

		data.setServicesAddresses(list);
		
		when(membershipLogic.updateClusterInformations(any(String.class), Mockito.<Map<String,Address>>any())).thenReturn(data);

		manager.init(communicator, new_view);
		
		// Test the membership data content
		assertSame(data, ReflectionUtils.getPrivateField(manager, "membershipData"));

		Map<String, SsmsNode> receivedRegisteredNodes = manager.getRegisteredNodes();
		assertEquals(registeredNodes, receivedRegisteredNodes);


		Collection<Address> receivedServicesAddresses = manager.getServicesAddresses(); 
		assertEquals(list, receivedServicesAddresses);


		Set<SsmsNode> receivedSet = manager.getSsmsNodes();
		compare(registeredNodes.values(), receivedSet);

		
		Set<String> receivedMemberNames = manager.getMemberNames();
		compare(registeredNodes.keySet(), receivedMemberNames);
		

		// Test that the returned collections are really different lists 		
		assertNotNull(receivedRegisteredNodes.remove("SVC_node3"));
		assertEquals(3, receivedRegisteredNodes.size());

		assertEquals(4, registeredNodes.size());
		assertEquals(registeredNodes, manager.getRegisteredNodes());


		assertTrue(receivedServicesAddresses.remove(list.get(2)));
		assertEquals(3, receivedServicesAddresses.size());

		assertEquals(4, list.size());
		assertEquals(list, manager.getServicesAddresses());


		assertTrue(receivedSet.remove(registeredNodes.get("SVC_node1")));
		assertEquals(3, receivedSet.size());

		assertEquals(4, registeredNodes.values().size());
		compare(registeredNodes.values(), manager.getSsmsNodes());
		
		assertEquals(4, receivedMemberNames.size());
		assertTrue(receivedMemberNames.remove("SVC_node1"));
		assertEquals(3, receivedMemberNames.size());

		assertEquals(4, registeredNodes.keySet().size());
		compare(registeredNodes.keySet(), manager.getMemberNames());
	}

	@Test
	public void testRetrieveMemberAddress() throws Exception {

		ClusterMembershipManager manager = new ClusterMembershipManager();
		
		MembershipData data = mock(MembershipData.class);

		@SuppressWarnings("unchecked")
		Map<String, Address> map = (Map<String, Address>) mock(Map.class);
		when(data.getLocalMemberMap()).thenReturn(map);
		
		Address addr = new UUID(1,1);
		when(map.get("SVC_nodeB")).thenReturn(addr);
		ReflectionUtils.setPrivateField(manager, "membershipData", data);

		try {
			manager.retrieveMemberAddress(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(ClusterMembershipManager.MEMBER_NAME_MUST_NOT_BE_NULL_OR_EMPTY, e.getMessage());
		}
		
		try {
			manager.retrieveMemberAddress("");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(ClusterMembershipManager.MEMBER_NAME_MUST_NOT_BE_NULL_OR_EMPTY, e.getMessage());
		}

		try {
			manager.retrieveMemberAddress("nodeA");
			fail("Exception expected");
		} catch (AssertionError e) {
			assertEquals(ClusterMembershipManager.MEMBER_NAME_IS_MISSING_THE_REQUIRED_PREFIX, e.getMessage());
		}

		try {
			manager.retrieveMemberAddress(CommunicationManager.constructMemberName("nodeA", SsmsNodeType.MGT));
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}
		
		assertEquals(addr, manager.retrieveMemberAddress(CommunicationManager.constructMemberName("nodeB", SsmsNodeType.SVC)));
	}
	
	private <T> void compare(Collection<T> colA, Collection<T> colB) {

		assertEquals(colA.size(), colB.size());
		for (T element : colA) {
			assertTrue(colB.contains(element));
		}
	}
	
}
