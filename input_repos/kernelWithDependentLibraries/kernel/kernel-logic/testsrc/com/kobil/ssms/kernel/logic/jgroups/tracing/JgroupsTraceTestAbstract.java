package com.kobil.ssms.kernel.logic.jgroups.tracing;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.ClusterMembershipManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.export.SpanData;
import org.jgroups.Address;
import org.jgroups.JChannel;
import org.jgroups.blocks.RequestOptions;
import org.jgroups.blocks.RpcDispatcher;
import org.jgroups.util.RspList;
import org.jgroups.util.UUID;
import org.junit.Before;
import org.junit.BeforeClass;
import org.mockito.Matchers;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public abstract class JgroupsTraceTestAbstract {

	protected static final String MODULE_INFO = "Module info";
	protected static final String METHOD_NAME = "Invoked method name";
	protected static final String RESPONSE_MODE = "Response mode";
	protected static final String CALL_TYPE = "Call type";
	protected static final String RECEIVING_METHOD = "Number of receivers / receiving method";
	protected static final String RECEIVER = "Receiver";
	protected static final String METHOD_ID = "Invoked method Id";
	private static final String SPAN_NAME = "Jgroups outgoing message";

	protected JgroupsTraceHandler traceHandler;

	protected KernelCommunicationLogic mockKernelCommunicationLogic;
	protected Communicator mockCommunicator;
	protected CommunicationManager mockCommunicationManager;
	protected ClusterMembershipManager mockMembershipManager;
	protected RpcDispatcher mockRpcDispatcher;
	protected JChannel mockChannel;
	protected RspList<Object> mockRspList;

	protected String mgtNode_id = "testNode_MGT";
	protected String svcNode_id = "testNode_SVC";
	protected LinkedHashMap<String, SsmsNode> nodesMap;
	protected TenantContext tenantContex;

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();

		// TODO: NEED TO HAVE THE SAME APPROACH FOR USING ALL DB INSTANCES AND SET CORRECT NAME FOR EACH OF THEM.
		// LIKE *HsqlTest, *MsSqlIT...
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	@Before
	public void setup() throws Exception {
		Address addr = new UUID(1, 1);

		nodesMap = new LinkedHashMap<>();
		nodesMap.put(mgtNode_id, createSsmsNode(mgtNode_id, SsmsNodeType.MGT));
		nodesMap.put(svcNode_id, createSsmsNode(svcNode_id, SsmsNodeType.SVC));

		mockCommunicator = mock(Communicator.class);
		mockChannel = mock(JChannel.class);
		setField(mockCommunicator, "channel", mockChannel);

		mockRpcDispatcher = mock(RpcDispatcher.class);
		mockMembershipManager = mock(ClusterMembershipManager.class);

		traceHandler = new JgroupsTraceHandler(mockRpcDispatcher, mockMembershipManager, "testNode");
		setField(mockCommunicator, "traceHandler", traceHandler);

		mockKernelCommunicationLogic = mock(KernelCommunicationLogic.class);
		mockCommunicationManager = mock(CommunicationManager.class);
		mockRspList = mock(RspList.class);
		
		doNothing().when(mockCommunicationManager).init();
		setField(mockKernelCommunicationLogic, "communicationManager", mockCommunicationManager);
		 
		tenantContex = mock(TenantContext.class);
		MasterTenant masterTenant = mock(MasterTenant.class);
		setField(tenantContex, "masterTenant", masterTenant);

		when(mockRpcDispatcher.callRemoteMethods(any(), any(), any())).thenReturn(mockRspList);
		when(mockCommunicator.getClusterMembershipManager()).thenReturn(mockMembershipManager);
		when(mockChannel.isOpen()).thenReturn(true);
		when(mockChannel.isConnected()).thenReturn(true);
		when(mockMembershipManager.retrieveMemberAddress(any())).thenReturn(addr);
		when(mockCommunicationManager.retrieveCommunicator()).thenReturn(mockCommunicator);
		when(mockMembershipManager.getRegisteredNodes()).thenReturn(nodesMap);

		when(tenantContex.isCurrentTenantMaster()).thenReturn(true);
		when(tenantContex.isSubTenant()).thenReturn(false);
		
		setField(mockKernelCommunicationLogic, "tenantContext", tenantContex);
		
		doCallRealMethod().when(mockCommunicator).multicastNoResponseWithoutMe(any(SsmsRpcMethodCall.class));
		doCallRealMethod().when(mockCommunicator).multicast(Matchers.<Collection<Address>>any(), any(SsmsRpcMethodCall.class), any(RequestOptions.class));
		doCallRealMethod().when(mockCommunicator).unicast(any(), any(), any());
	}

	protected static SsmsNode createSsmsNode(String nodeID, SsmsNodeType nodeType) {
		SsmsNode node = new SsmsNode();
		node.setNodeID(nodeID);
		node.setNodeType(nodeType);
		node.setNodeState(SsmsNodeState.ENABLED);
		node.setOnline(true);
		return node;
	}

	protected static final AttributeValue mIdV(short methodId) {
		return AttributeValue.longAttributeValue(methodId);
	}

	protected void checkTraces(List<SpanData> traces, int numberOfSpans, int numberOfAttributes,
			Map<String, Object> checkingValues) {
		assertNotNull(traces);
		assertFalse("Expected to find traces", traces.isEmpty());
		assertEquals("Wrong number of spans", numberOfSpans, traces.size());
		assertNotNull("Expected fo find a span in given list", traces.get(0));

		SpanData spanData = traces.get(0);
		assertEquals(SPAN_NAME, spanData.getName());

		Map<String, AttributeValue> attributes = traces.get(0).getAttributes().getAttributeMap();
		assertEquals("Wrong number of span attributes", numberOfAttributes, attributes.size());

		List<Entry<String, ? extends Object>> checkList  = checkingValues.entrySet().stream()
				.map(e -> e.getValue() instanceof AttributeValue ? e
						: new AbstractMap.SimpleEntry<>(e.getKey(),
								AttributeValue.stringAttributeValue((String) e.getValue()))).collect(Collectors.toList());
				
		checkList.forEach(e -> assertEquals(e.getValue().toString(), attributes.get(e.getKey()).toString()));
		
	}

	protected void setField(Object instance, String fieldName, Object fieldInstance)
			throws NoSuchFieldException, IllegalAccessException {
		boolean isParentClassField = instance.getClass().getSimpleName().contains("Mockito");
		ReflectionUtils.setPrivateField(instance, fieldName, fieldInstance, isParentClassField );
	}
}
