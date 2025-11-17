package com.kobil.ssms.kernel.logic.jgroups.server.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

import javax.persistence.EntityManager;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 * This test class contains test cases for {@link KernelNodeLogic}.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class KernelNodeLogicTest {

	private static final String NODE_ID = "NODE_ID_1";

	private static final String EXTERNAL_HOSTNAME = "externalHostname";

	private static final String INTERNAL_HOSTNAME = "internalHostname";

	private static final byte PRIORITY = (byte) 1;

	private KernelNodeLogic kernelNodeLogic;

	private EntityManager em;

	@Before
	public void setUp() {
		kernelNodeLogic = new KernelNodeLogic();
		em = mock(EntityManager.class);
	}

	@Test
	public void addKernelNode_nodeIdIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode(null, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_nodeIdIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode("", SsmsNodeType.MGT, EXTERNAL_HOSTNAME, INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_nodeIdIsOutOfRange() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode("012345678901234567890", SsmsNodeType.MGT, EXTERNAL_HOSTNAME,
					INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_nodeTypeIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode(NODE_ID, null, EXTERNAL_HOSTNAME, INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_externalHostnameIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode(NODE_ID, SsmsNodeType.MGT, null, INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_EXTERNAL_HOSTNAME_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_externalHostnameIsOutOfRange() throws LogicLayerException {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < 101; i++) {
			builder.append("x");
		}

		try {
			kernelNodeLogic.addKernelNode(NODE_ID, SsmsNodeType.MGT, builder.toString(), INTERNAL_HOSTNAME, true,
					PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_EXTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_externalHostnameIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode(NODE_ID, SsmsNodeType.MGT, "", INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_EXTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_internalHostnameIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode(NODE_ID, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, null, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_INTERNAL_HOSTNAME_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_internalHostnameIsOutOfRange() throws LogicLayerException {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < 101; i++) {
			builder.append("x");
		}

		try {
			kernelNodeLogic.addKernelNode(NODE_ID, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, builder.toString(), true,
					PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_INTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void addKernelNode_internalHostnameIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.addKernelNode(NODE_ID, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, "", true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_INTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void removeKernelNode_nodeIdIsNull() {
		try {
			kernelNodeLogic.removeKernelNode(null, SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void removeKernelNode_nodeIdIsEmpty() {
		try {
			kernelNodeLogic.removeKernelNode("", SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void removeKernelNode_nodeIdIsOutOfRange() {
		try {
			kernelNodeLogic.removeKernelNode("012345678901234567890", SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void removeKernelNode_nodeTypeIsNull() {
		try {
			kernelNodeLogic.removeKernelNode(NODE_ID, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void retrieveKernelNode_WithEm_emIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.retrieveKernelNode(null, NODE_ID, SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ENTITY_MANAGER_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void retrieveKernelNode_WithEm_nodeIdIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.retrieveKernelNode(em, null, SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void retrieveKernelNode_WithEm_nodeTypeIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.retrieveKernelNode(em, NODE_ID, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void retrieveKernelNodes_nodeIdIsNull() throws LogicLayerException {
		kernelNodeLogic.em = mock(EntityManager.class);
		try {
			kernelNodeLogic.retrieveKernelNode(null, SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void retrieveKernelNodes_nodeTypeIsNull() throws LogicLayerException {
		kernelNodeLogic.em = mock(EntityManager.class);
		try {
			kernelNodeLogic.retrieveKernelNode(NODE_ID, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void getKernelNode_nodeIdIsNull() throws Exception {
		kernelNodeLogic.em = mock(EntityManager.class);
		try {
			kernelNodeLogic.getKernelNode(null, SsmsNodeType.MGT);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void getKernelNode_nodeTypeIsNull() {
		kernelNodeLogic.em = mock(EntityManager.class);
		try {
			kernelNodeLogic.getKernelNode(NODE_ID, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_nodeIdIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData(null, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, INTERNAL_HOSTNAME, true,
					PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_nodeIdIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData("", SsmsNodeType.MGT, EXTERNAL_HOSTNAME, INTERNAL_HOSTNAME, true,
					PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_nodeIdIsOutOfRange() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData("012345678901234567890", SsmsNodeType.MGT, EXTERNAL_HOSTNAME,
					INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_nodeTypeIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, null, EXTERNAL_HOSTNAME, INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_externalHostnameIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, SsmsNodeType.MGT, null, INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_EXTERNAL_HOSTNAME_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_externalHostnameIsOutOfRange() throws LogicLayerException {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < 101; i++) {
			builder.append("x");
		}

		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, SsmsNodeType.MGT, builder.toString(), INTERNAL_HOSTNAME, true,
					PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_EXTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_externalHostnameIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, SsmsNodeType.MGT, "", INTERNAL_HOSTNAME, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_EXTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_internalHostnameIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, null, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_INTERNAL_HOSTNAME_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_internalHostnameIsOutOfRange() throws LogicLayerException {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < 101; i++) {
			builder.append("x");
		}

		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, builder.toString(), true,
					PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_INTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeData_internalHostnameIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeData(NODE_ID, SsmsNodeType.MGT, EXTERNAL_HOSTNAME, "", true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_INTERNAL_HOSTNAME_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeRegistrationInfo_nodeIdIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeRegistrationInfo(null, SsmsNodeType.MGT, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeRegistrationInfo_nodeIdIsEmpty() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeRegistrationInfo("", SsmsNodeType.MGT, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeRegistrationInfo_nodeIdIsOutOfRange() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeRegistrationInfo("012345678901234567890", SsmsNodeType.MGT, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_IS_INVALID, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeRegistrationInfo_nodeTypeIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeRegistrationInfo(NODE_ID, null, true, PRIORITY);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeState_emIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeState(null, NODE_ID, SsmsNodeType.MGT, SsmsNodeState.ENABLED);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ENTITY_MANAGER_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeState_nodeIdIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeState(em, null, SsmsNodeType.MGT, SsmsNodeState.ENABLED);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeState_nodeTypeIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeState(em, NODE_ID, null, SsmsNodeState.SHUTDOWN);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void updateKernelNodeState_nodeStateIsNull() throws LogicLayerException {
		try {
			kernelNodeLogic.updateKernelNodeState(em, NODE_ID, SsmsNodeType.MGT, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals(KernelNodeLogic.ERROR_NODE_STATE_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

}
