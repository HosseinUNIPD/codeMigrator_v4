package com.kobil.ssms.kernel.logic.jgroups.communicator;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.entity.KernelNodePK;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.data.MembershipData;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import org.junit.Before;
import org.junit.Test;

import javax.persistence.EntityManager;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CommunicationManagerTest {

	@Before
	public void setup() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void testConstructMemberName() {

		String nodeID = "nodeA";

		// Check null for nodeID
		try {
			CommunicationManager.constructMemberName(null, SsmsNodeType.MGT);
			fail("Exception expected");

		} catch (IllegalArgumentException e) {

			assertEquals(CommunicationManager.NODE_ID_MUST_NOT_BE_NULL_OR_EMPTY, e.getMessage());
		}

		// Check empty string for nodeID
		try {
			CommunicationManager.constructMemberName("", SsmsNodeType.SVC);
			fail("Exception expected");

		} catch (IllegalArgumentException e) {

			assertEquals(CommunicationManager.NODE_ID_MUST_NOT_BE_NULL_OR_EMPTY, e.getMessage());
		}

		// Check null for nodeType
		try {
			CommunicationManager.constructMemberName(nodeID, null);
			fail("Exception expected");

		} catch (IllegalArgumentException e) {

			assertEquals(CommunicationManager.NODE_TYPE_MUST_NOT_BE_NULL, e.getMessage());
		}

		// Check valid member names
		assertEquals(CommunicationManager.PREFIX_MGT_NODE + nodeID,
				CommunicationManager.constructMemberName(nodeID, SsmsNodeType.MGT));
		assertEquals(CommunicationManager.PREFIX_SVC_NODE + nodeID,
				CommunicationManager.constructMemberName(nodeID, SsmsNodeType.SVC));

		// Check uniqueness
		assertFalse(CommunicationManager.constructMemberName(nodeID, SsmsNodeType.MGT).equals(
				CommunicationManager.constructMemberName(nodeID, SsmsNodeType.SVC)));

	}

	@Test
	public void testInit_MissingConfigFile() throws Exception {

		CommunicationManager manager = new CommunicationManager();
		manager.pathProvider = mock(PathProvider.class);

		// Path points to a non existing file
		File nonExistingFile = new File("testdata/jgroups/", "config.xml");
		assertFalse(nonExistingFile.exists());

		when(manager.pathProvider.getJGroupsConfigurationFile()).thenReturn(nonExistingFile);

		try {
			manager.init();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.CONFIGURATION_NOT_FOUND, e.getErrorCode());
		}

		// Path points to a directory
		File directory = new File("testdata/jgroups/");
		assertTrue(directory.exists());
		assertTrue(directory.isDirectory());

		when(manager.pathProvider.getJGroupsConfigurationFile()).thenReturn(directory);

		try {
			manager.init();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.CONFIGURATION_NOT_FOUND, e.getErrorCode());
		}
	}

	@Test
	public void testInit_MissingNodeEntry() throws Exception {

		String nodeID = "someNodeID";

		SsmsNodeType nodeType = SsmsNodeType.MGT;
		SettingsProducer.setMgtRunning(true);

		CommunicationManager manager = new CommunicationManager();
		manager.emp = mock(EntityManagerProducer.class);

		EntityManager em = mock(EntityManager.class);
		when(manager.emp.getUnmanagedEntitymanager()).thenReturn(em);

		manager.pathProvider = mock(PathProvider.class);

		manager.localConfigProvider = mock(LocalConfigProvider.class);
		when(manager.localConfigProvider.getLocalNodeID()).thenReturn(nodeID);

		manager.kernelNodeLogic = mock(KernelNodeLogic.class);
		when(manager.kernelNodeLogic.retrieveKernelNode(em, nodeID, nodeType)).thenThrow(
				new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "failed"));

		manager.configLogic = mock(KernelConfigLogic.class);

		File someFile = new File("testdata/jgroups/", "communication.xml");
		assertTrue(someFile.exists());
		assertTrue(someFile.isFile());
		when(manager.pathProvider.getJGroupsConfigurationFile()).thenReturn(someFile);

		try {
			manager.init();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.NODE_DOES_NOT_EXIST, e.getErrorCode());
		}
	}

	@Test
	public void testInit_MissingConnectionConfiguration() throws Exception {

		String nodeID = "someNodeID";

		SsmsNodeType nodeType = SsmsNodeType.MGT;
		SettingsProducer.setMgtRunning(true);

		CommunicationManager manager = new CommunicationManager();
		manager.emp = mock(EntityManagerProducer.class);

		EntityManager em = mock(EntityManager.class);
		when(manager.emp.getUnmanagedEntitymanager()).thenReturn(em);

		manager.pathProvider = mock(PathProvider.class);

		manager.localConfigProvider = mock(LocalConfigProvider.class);
		when(manager.localConfigProvider.getLocalNodeID()).thenReturn(nodeID);

		manager.kernelNodeLogic = mock(KernelNodeLogic.class);

		KernelNode node = new KernelNode();
		node.setId(new KernelNodePK(nodeID, nodeType));
		when(manager.kernelNodeLogic.retrieveKernelNode(em, nodeID, nodeType)).thenReturn(node);

		manager.configLogic = mock(KernelConfigLogic.class);
		when(manager.configLogic.retrieveConnectionConfig(em, nodeID)).thenThrow(
				new LogicLayerException(KernelErrorCodes.CONNECTION_CONFIG_NOT_FOUND, "failed"));

		File someFile = new File("testdata/jgroups/", "communication.xml");
		assertTrue(someFile.exists());
		assertTrue(someFile.isFile());
		when(manager.pathProvider.getJGroupsConfigurationFile()).thenReturn(someFile);

		try {
			manager.init();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.CONNECTION_CONFIG_NOT_FOUND, e.getErrorCode());
		}
	}

	@Test
	public void testGetCommunicator_NotInitialized() throws Exception {

		CommunicationManager manager = new CommunicationManager();

		try {
			manager.retrieveCommunicator();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE, e.getErrorCode());
		}

		Communicator communicator = mock(Communicator.class);
		when(communicator.isActive()).thenReturn(false);
		ReflectionUtils.setPrivateField(manager, "communicator", communicator);

		try {
			manager.retrieveCommunicator();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE, e.getErrorCode());
		}
	}

	@Test
	public void is_Master_determines_one_master_node() throws IllegalArgumentException, IllegalAccessException,
			NoSuchFieldException, SecurityException, LogicLayerException {
		File config = new File("testdata/jgroups/communication_invalid");
		LinkedHashMap<String, SsmsNode> mapOfActiveNodes = createFullHashMap();

		CommunicationManager realManager = new CommunicationManager();
		Communicator communicator = mock(Communicator.class);
		ReflectionUtils.setPrivateField(realManager, "communicator", communicator);

		Communicator realCommunicator = new Communicator("memberName", config, new ServerLogic());
		ClusterMembershipManager clusterMembershipManager = mock(ClusterMembershipManager.class);
		ReflectionUtils.setPrivateField(realCommunicator, "clusterMembershipManager", clusterMembershipManager);

		ClusterMembershipManager realClusterShipManager = new ClusterMembershipManager();
		MembershipData membershipData = mock(MembershipData.class);
		ReflectionUtils.setPrivateField(realClusterShipManager, "membershipData", membershipData);

		when(communicator.getClusterMembershipManager()).thenReturn(clusterMembershipManager);
		when(communicator.getClusterMembershipManager().getRegisteredNodes()).thenReturn(mapOfActiveNodes);
		communicator = spy(realCommunicator);

		CommunicationManager newManager = spy(realManager);
		when(newManager.isCommunicatorAvailable()).thenReturn(true);
		when(membershipData.getRegisteredNodes()).thenReturn(mapOfActiveNodes);

		assertTrue(newManager.isMaster("nodeId_IShouldBeMaster", SsmsNodeType.MGT));
	}

	/**
	 * @return
	 */
	private LinkedHashMap<String, SsmsNode> createFullHashMap() {
		LinkedHashMap<String, SsmsNode> mapOfActiveNodes = new LinkedHashMap<String, SsmsNode>();

		try {
			URL externalUrl = new URL("http://externalUrl");
			URL internalUrl = new URL("http://internalUrl");
			String slaveNodeId = "nodeId_IShouldBeSlave";
			String masterNodeId = "nodeId_IShouldBeMaster";

			SsmsNode masterNode = new SsmsNode();
			masterNode.setExternalUrl(externalUrl);
			masterNode.setInternalUrl(internalUrl);
			masterNode.setNodeID(masterNodeId);
			masterNode.setNodeState(SsmsNodeState.ENABLED);
			masterNode.setNodeType(SsmsNodeType.MGT);
			masterNode.setOnline(true);
			mapOfActiveNodes.put(masterNodeId, masterNode);

			SsmsNode slaveNodeOne = new SsmsNode();
			slaveNodeOne.setExternalUrl(externalUrl);
			slaveNodeOne.setInternalUrl(internalUrl);
			slaveNodeOne.setNodeID(slaveNodeId);
			slaveNodeOne.setNodeState(SsmsNodeState.ENABLED);
			slaveNodeOne.setNodeType(SsmsNodeType.MGT);
			slaveNodeOne.setOnline(true);
			mapOfActiveNodes.put(slaveNodeId + "1", slaveNodeOne);

			SsmsNode slaveNodeTwo = new SsmsNode();
			slaveNodeTwo.setExternalUrl(externalUrl);
			slaveNodeTwo.setInternalUrl(internalUrl);
			slaveNodeTwo.setNodeID(slaveNodeId);
			slaveNodeTwo.setNodeState(SsmsNodeState.ENABLED);
			slaveNodeTwo.setNodeType(SsmsNodeType.MGT);
			slaveNodeTwo.setOnline(true);
			mapOfActiveNodes.put(slaveNodeId + "2", slaveNodeTwo);

		} catch (MalformedURLException e) {
			// Ignore
		}

		return mapOfActiveNodes;
	}
}
