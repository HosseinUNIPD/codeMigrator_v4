package com.kobil.ssms.kernel.logic.jgroups.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

public class NodeResponseTest {

	@Test
	public void testConstructor1() {
		
		String nodeID = "nodeID";
		SsmsNodeType nodeType = SsmsNodeType.MGT;
		String result = "ok";
		NodeResponse<String> response = new NodeResponse<String>(nodeID, nodeType, result);
		
		assertEquals(nodeID, response.getNodeID());
		assertEquals(nodeType, response.getNodeType());
		assertEquals(result, response.getData());
		assertEquals(SsmsNodeClusterState.ONLINE, response.getState());

	}

	@Test
	public void testConstructor2() {

		String nodeID = "nodeID";
		SsmsNodeType nodeType = SsmsNodeType.SVC;
		SsmsNodeClusterState state = SsmsNodeClusterState.OFFLINE;

		NodeResponse<String> response = new NodeResponse<String>(nodeID, nodeType, state);

		assertEquals(nodeID, response.getNodeID());
		assertEquals(nodeType, response.getNodeType());
		assertEquals(state, response.getState());
		assertNull(response.getData());

	}
}
