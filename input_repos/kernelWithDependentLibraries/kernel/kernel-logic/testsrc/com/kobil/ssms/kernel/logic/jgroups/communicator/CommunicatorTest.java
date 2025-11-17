package com.kobil.ssms.kernel.logic.jgroups.communicator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.File;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

import com.kobil.ssms.kernel.logic.jgroups.async.JgroupsCallsThreadPoolExecutor;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.NodeConfig;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.UnitTestUtils;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = { "com.kobil.ssms.kernel.logic.util.CDIUtils" })
@PowerMockIgnore("javax.management.*")
public class CommunicatorTest {

	// Communicator communicator;

	private static final String MEMBER_NAME = "someNode";

	@BeforeClass
	public static void setupClass() {
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.setSSMSInstallIfnotSet();
		SettingsProducer.setSvcRunning(true);
	}

	@Before
	public void setUp() {
		MockitoAnnotations.initMocks(this);
		PowerMockito.mockStatic(CDIUtils.class);
		JgroupsCallsThreadPoolExecutor jgroupsCallsThreadPoolExecutor = Mockito.mock(JgroupsCallsThreadPoolExecutor.class);
		PowerMockito.when(CDIUtils.getReference(JgroupsCallsThreadPoolExecutor.class)).thenReturn(jgroupsCallsThreadPoolExecutor);
	}

	@Test
	public void instantiationFails_NonExistingConfigFile() throws Exception {
		File config = new File("testdata/jgroups/nonExistingFile.xml");
		assertFalse(config.exists());

		try {
			createCommunicator(config);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.CONFIGURATION_NOT_FOUND, e.getErrorCode());
		}
	}

	private Communicator createCommunicator(File config) throws LogicLayerException {
		Communicator communicator = spy(new Communicator(MEMBER_NAME, config, new ServerLogic()));
		communicator.membershipLogic = mock(MembershipLogic.class);
		communicator.clusterMembershipManager = mock(ClusterMembershipManager.class);

		JgroupsTraceHandler mockTraceHandler = mock(JgroupsTraceHandler.class);
		doReturn(mockTraceHandler).when(communicator).getTraceHandler();
		
		TraceManager mockTraceManager = mock(TraceManager.class);
		doReturn(mockTraceManager).when(communicator).getTraceManager();

		return communicator;
	}

	@Test
	public void init_FailsForMissingUdpConfig() throws Exception {
		KernelSettings kernelSettings = mock(KernelSettings.class);

		File config = new File("testdata/jgroups/communication_without_udp.xml");
		assertTrue(config.exists());

		Communicator communicator = createCommunicator(config);

		JgroupsTraceHandler mockTraceHandler = mock(JgroupsTraceHandler.class);
		doReturn(mockTraceHandler).when(communicator).getTraceHandler();

		String nodeID = "dummy";

		LinkedHashMap<String, SsmsNode> dummyMap = new LinkedHashMap<String, SsmsNode>();
		SsmsNode node = new SsmsNode();
		node.setInternalUrl(new URL("https", "some.where", "/int"));
		node.setExternalUrl(new URL("https", "any.where", "/ext"));
		node.setNodeID(nodeID);
		node.setNodeState(SsmsNodeState.ENABLED);
		node.setNodeType(SsmsNodeType.SVC);

		dummyMap.put(node.getNodeID(), node);

		when(communicator.membershipLogic.retrieveRegistrationNodes()).thenReturn(dummyMap);

		NodeConfig nodeConfig = new NodeConfig();
		nodeConfig.setNodeID(nodeID);

		try {
			communicator.init(kernelSettings, nodeConfig);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.CONFIGURATION_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void init_FailsForAlreadyInitializedCommunicator() throws Exception {
		File config = new File("testdata/jgroups/communication_without_gossiprouter.xml");
		assertTrue(config.exists());

		Communicator communicator = createCommunicator(config);

		KernelSettings kernelSettings = mock(KernelSettings.class);
		when(kernelSettings.getClusterCommunicationPort()).thenReturn(7602);
		when(kernelSettings.getClusterRegistrationPort()).thenReturn(12002);
		when(kernelSettings.getClusterName()).thenReturn("MyTestCluster");
		String nodeID = "dummy";

		LinkedHashMap<String, SsmsNode> dummyMap = new LinkedHashMap<String, SsmsNode>();
		SsmsNode node = new SsmsNode();
		node.setInternalUrl(new URL("https", "some.where", "/int"));
		node.setExternalUrl(new URL("https", "any.where", "/ext"));
		node.setNodeID(nodeID);
		node.setNodeState(SsmsNodeState.ENABLED);
		node.setNodeType(SsmsNodeType.SVC);
		dummyMap.put(node.getNodeID(), node);
		when(communicator.membershipLogic.retrieveRegistrationNodes()).thenReturn(dummyMap);
		NodeConfig nodeConfig = new NodeConfig();
		nodeConfig.setNodeID(nodeID);

		communicator.init(kernelSettings, nodeConfig);
		try {
			communicator.init(kernelSettings, nodeConfig);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.COMMUNICATOR_IS_ALREADY_INITIALIZED, e.getErrorCode());
		}
	}

	@Test
	public void init_FailsForInvalidConfig() throws Exception {

		File config = new File("testdata/jgroups/communication_invalid");
		assertTrue(config.exists());

		Communicator communicator = createCommunicator(config);

		KernelSettings kernelSettings = mock(KernelSettings.class);

		String nodeID = "dummy";
		NodeConfig nodeConfig = new NodeConfig();
		nodeConfig.setNodeID(nodeID);

		try {
			communicator.init(kernelSettings, nodeConfig);
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.CONFIGURATION_INVALID, e.getErrorCode());
		}
	}

	@Test
	public void testInit() throws Exception {
		File config = new File("testdata/jgroups/communication.xml");
		assertTrue(config.exists());

		Communicator communicator = createCommunicator(config);

		assertEquals(MEMBER_NAME, communicator.getMemberName());

		LinkedHashMap<String, SsmsNode> registeredNodes = new LinkedHashMap<String, SsmsNode>();
		addRegisteredNode(registeredNodes, createSsmsNode(MEMBER_NAME, SsmsNodeType.MGT));

		when(communicator.membershipLogic.retrieveRegistrationNodes()).thenReturn(registeredNodes);

		KernelSettings kernelSettings = mock(KernelSettings.class);
		when(kernelSettings.getClusterCommunicationPort()).thenReturn(7600);
		when(kernelSettings.getClusterRegistrationPort()).thenReturn(12001);
		when(kernelSettings.getClusterName()).thenReturn("TestCluster");

		String nodeID = "dummy";

		LinkedHashMap<String, SsmsNode> dummyMap = new LinkedHashMap<String, SsmsNode>();
		SsmsNode node = new SsmsNode();
		node.setInternalUrl(new URL("https", "localhost", "/int"));
		node.setExternalUrl(new URL("https", "localhost", "/ext"));
		node.setNodeID(nodeID);
		node.setNodeState(SsmsNodeState.ENABLED);
		node.setNodeType(SsmsNodeType.SVC);

		dummyMap.put(node.getNodeID(), node);

		NodeConfig nodeConfig = new NodeConfig();
		nodeConfig.setNodeID(nodeID);

		communicator.init(kernelSettings, nodeConfig);
	}

	private void addRegisteredNode(Map<String, SsmsNode> registeredNodes, SsmsNode ssmsNode) {
		registeredNodes.put(CommunicationManager.constructMemberName(ssmsNode.getNodeID(), ssmsNode.getNodeType()),
				ssmsNode);
	}

	private SsmsNode createSsmsNode(String nodeID, SsmsNodeType nodeType) throws Exception {

		SsmsNode node = new SsmsNode();
		node.setNodeID(nodeID);
		node.setNodeType(nodeType);
		node.setNodeState(SsmsNodeState.ENABLED);
		node.setInternalUrl(new URL("https://myNode.com/"));

		return node;
	}
}
