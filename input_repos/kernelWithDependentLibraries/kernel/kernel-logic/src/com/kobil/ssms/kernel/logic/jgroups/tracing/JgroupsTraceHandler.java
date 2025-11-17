package com.kobil.ssms.kernel.logic.jgroups.tracing;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgroups.Address;
import org.jgroups.blocks.MethodCall;
import org.jgroups.blocks.RequestOptions;
import org.jgroups.blocks.RpcDispatcher;
import org.jgroups.util.Rsp;
import org.jgroups.util.RspList;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.ClusterMembershipManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Status;

/**
 * @author D. Yakovenko
 */
public class JgroupsTraceHandler {

	static final String METHOD_NAME = "Invoked method name";
	static final String METHOD_ID = "Invoked method Id";
	static final String METHOD_PARAMETERS = "Invoked method parameters";
	static final String MODULE_INFO = "Module info";
	static final String JGROUPS_CALL_RESULT = "Jgroups call result";
	static final String OPERATION_SUCCESS = "Success";
	static final String OPERATION_ERROR = "Error";
	static final String COLON = " : ";

	private static final String SPAN_NAME = "Jgroups outgoing message";
	private static final String METHOD_PARAMETERS_DELIMITER = ",";
	private static final String RESPONSE_MODE = "Response mode";
	private static final String CALL_TYPE = "Call type";
	private static final String RECEIVERS_NUMBER = "Number of receivers / receiving method";
	private static final String RECEIVER = "Receiver";
	private static final String RECEIVED = "Received";
	private static final String NOT_RECEIVED = "Not received";
	private static final String NODE_TYPE = "Node type(s) of receiver(s)";
	private static final String ANY = "any";
	private static final String ALL = "all";
	private static final String MULTICAST_REQUEST = "Multicast";
	private static final String UNICAST_REQUEST = "Unicast";
	private static final String WITH_ME_TYPE = "WithMe";
	private static final String WITHOUT_ME_TYPE = "WithoutMe";

	private RpcDispatcher rpcDispatcher;
	private ClusterMembershipManager membershipManager;
	private String memberName;
	private TraceManager traceManager;
	
	static private Logger logger = LogManager.getLogger(JgroupsTraceHandler.class);

	public JgroupsTraceHandler(RpcDispatcher rpcDispatcher, ClusterMembershipManager membershipManager,
			String memberName) {
		this.rpcDispatcher = rpcDispatcher;
		this.membershipManager = membershipManager;
		this.memberName = memberName;
		this.traceManager = CDIUtils.getReference(TraceManager.class);
	}

	static String getMethodParameters(Object [] args) {
		if (args == null) {
			return null;
		}
		
		return Arrays.stream(args).filter(Objects::nonNull)
				.map(attr -> (attr instanceof Class ? (Class<?>) attr : attr.getClass()).getSimpleName())
				.collect(Collectors.joining(METHOD_PARAMETERS_DELIMITER));
	}

	public <T> T callTracedRemoteMethod(Address dest, SsmsRpcMethodCall methodCall, RequestOptions options)
			throws Exception {
		Map<String, AttributeValue> spanAttributes = createSpanAttributes(dest, methodCall, options);
		Scope sendMsgScope = createAndPropagateSpan(methodCall);

		try {
			// Structure this in a better way. It's ugly to call back statically.
			MethodCall call = Communicator.prepareCall(methodCall);

			Communicator.logRpcPayload("RPC unicast to dest=" + dest, methodCall, call);

			T result = rpcDispatcher.callRemoteMethod(dest, call, options);

			spanAttributes.put(JGROUPS_CALL_RESULT, AttributeValue.stringAttributeValue(OPERATION_SUCCESS));
			spanAttributes.put(dest.toString(), AttributeValue.stringAttributeValue(RECEIVED));

			return result;
		} catch (Exception ex) {
			spanAttributes.put(JGROUPS_CALL_RESULT,
					AttributeValue.stringAttributeValue(OPERATION_ERROR + COLON + ex.getMessage()));
			traceManager.setStatus(Status.INTERNAL);
			logger.error("Caught error from remote method call.", ex);
			throw ex;
		} finally {
			traceManager.putAttributes(() -> spanAttributes);
			sendMsgScope.close();
		}
	}
	
	public <T> T callRemoteMethod(Address dest, SsmsRpcMethodCall methodCall, RequestOptions options) throws Exception {
		MethodCall call = Communicator.prepareCall(methodCall);
		Communicator.logRpcPayload("RPC unicast to dest=" + dest, methodCall, call);
	
		return rpcDispatcher.callRemoteMethod(dest, call, options);
	}
	
	private Map<String, AttributeValue> createSpanAttributes(Address dest, SsmsRpcMethodCall methodCall,
			RequestOptions options) {
		Map<String, AttributeValue> tracingAttributes = createBaseAttributes(methodCall, options);
		
		tracingAttributes.put(CALL_TYPE, AttributeValue.stringAttributeValue(UNICAST_REQUEST));
		tracingAttributes.put(RECEIVER,
				AttributeValue.stringAttributeValue(options.getAnycasting() || dest == null ? ANY : dest.toString()));
		tracingAttributes.put(NODE_TYPE,
				AttributeValue.stringAttributeValue(dest == null ? ALL : extractNodeType(dest)));
		
		return tracingAttributes;
	}
	
	private String extractNodeType(Address dest) {
		return dest.toString().substring(0, 3);
	}
	
	private Map<String, AttributeValue> createBaseAttributes(SsmsRpcMethodCall methodCall, RequestOptions options) {
		return new TraceAttributesBuilder().add(METHOD_ID, methodCall.getMethodId())
				.add(METHOD_PARAMETERS, getMethodParameters(methodCall.getArgs()))
				.add(RESPONSE_MODE, options.getMode().name()).add(MODULE_INFO, methodCall.getModuleID()).build();
	}

	private Scope createAndPropagateSpan(SsmsRpcMethodCall methodCall) {
		Scope result = traceManager.startScopedSpan(SPAN_NAME);
		SsmsSpanContext ssmsSpanContext = new SsmsSpanContext(traceManager.getCurrentSpan().getContext());
		methodCall.setSsmsSpanContext(ssmsSpanContext);
		return result;
	}

	public <T> RspList<T> callTracedRemoteMethod(Collection<Address> dests, SsmsRpcMethodCall methodCall,
			RequestOptions options) throws Exception {
		Map<String, AttributeValue> spanAttributes = createSpanAttributes(dests, methodCall, options);
		Scope sendMsgScope = createAndPropagateSpan(methodCall);

		try {
			MethodCall call = Communicator.prepareCall(methodCall);
			Communicator.logRpcPayload("RPC multicast to dests=" + dests, methodCall, call);

			RspList<T> result = rpcDispatcher.callRemoteMethods(dests, call, options);

			spanAttributes.put(JGROUPS_CALL_RESULT, AttributeValue.stringAttributeValue(OPERATION_SUCCESS));
			
			if(result != null && CollectionUtils.isNotEmpty(result.entrySet())) {
				for (Map.Entry<Address, Rsp<T>> addressRspEntry : result.entrySet()) {
					spanAttributes.put(addressRspEntry.getKey().toString(),
							AttributeValue.stringAttributeValue(addressRspEntry.getValue().wasReceived() ? RECEIVED : NOT_RECEIVED));
				}
			}

			return result;
		} catch (Exception ex) {
			spanAttributes.put(JGROUPS_CALL_RESULT,
					AttributeValue.stringAttributeValue(OPERATION_ERROR + COLON + ex.getMessage()));
			traceManager.setStatus(Status.INTERNAL);
			logger.error("Caught error from remote method call.", ex);
			throw ex;
		} finally {
			traceManager.putAttributes(() -> spanAttributes);
			sendMsgScope.close();
		}
	}

	public <T> RspList<T> callRemoteMethod(Collection<Address> dests, SsmsRpcMethodCall methodCall,
			RequestOptions options) throws Exception {
		try {
			MethodCall call = Communicator.prepareCall(methodCall);
			Communicator.logRpcPayload("RPC multicast to dests=" + dests, methodCall, call);

			return rpcDispatcher.callRemoteMethods(dests, call, options);
		} catch (NoSuchMethodException ex) {
			logger.error("Caught error from remote method call.", ex);
			throw ex;
		}
	}

	private Map<String, AttributeValue> createSpanAttributes(Collection<Address> dest, SsmsRpcMethodCall methodCall,
			RequestOptions options) throws LogicLayerException {
		Map<String, AttributeValue> tracingAttributes = createBaseAttributes(methodCall, options);
		String withMeValue = WITH_ME_TYPE;
		
		if (options.hasExclusionList()) {
			for (Address address : options.exclusionList()) {
				if (Objects.equals(address, membershipManager.retrieveMemberAddress(memberName))) {
					withMeValue = WITHOUT_ME_TYPE;
				}
			}
		}
		
		Collection<String> receiverTypes = new HashSet<>();
		if (dest != null) {
			dest.forEach(address -> receiverTypes.add(extractNodeType(address)));
		}
		
		tracingAttributes.put(CALL_TYPE, AttributeValue.stringAttributeValue(MULTICAST_REQUEST + " / " + withMeValue));
		tracingAttributes.put(RECEIVERS_NUMBER,
				AttributeValue
				.stringAttributeValue((dest != null && !dest.isEmpty() ? String.valueOf(dest.size()) : ALL)
						+ " / " + (options.getAnycasting() ? ANY : ALL)));
		tracingAttributes.put(NODE_TYPE,
				AttributeValue.stringAttributeValue(receiverTypes.isEmpty() ? ALL : receiverTypes.toString()));
		
		return tracingAttributes;
	}
}
