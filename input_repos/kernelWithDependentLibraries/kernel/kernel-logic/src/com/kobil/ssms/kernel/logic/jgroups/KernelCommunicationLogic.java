package com.kobil.ssms.kernel.logic.jgroups;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipOutputStream;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgroups.Address;
import org.jgroups.Message.Flag;
import org.jgroups.blocks.RequestOptions;
import org.jgroups.blocks.ResponseMode;
import org.jgroups.util.NameCache;
import org.jgroups.util.Rsp;
import org.jgroups.util.RspList;

import com.kobil.ssms.UsedOutsideOfCDIContext;
import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtils;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEvent;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEvent.DiagnosticsEventType;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEventListener;
import com.kobil.ssms.kernel.logic.diagnostics.NodeDiagnostics;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.ClusterMembershipManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeClusterState;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcScope;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.utils.ValidationUtils;

/**
 * 
 * @author Simon Kulessa
 * 
 */
@ApplicationScoped
public class KernelCommunicationLogic extends KernelCommunicationLogicAbstract implements KernelCommunicationInterface {

	private static final Logger logger = LogManager.getLogger(KernelCommunicationLogic.class);

	/**
	 * This is a part of the encryption key, used by {@link}DatabaseEncryption.java.
	 * This key is distributed and hidden in some non related classes for security reasons. 
	 */
	private static final String CODE_KEY_PART3 = "61737465724B6579";

	public static String getPart3() {
		return CODE_KEY_PART3;
	}

	static final String NODE_TYPE_MUST_NOT_BE_NULL = "nodeType must not be null";

	static final String NODE_ID_MUST_NOT_BE_NULL_OR_EMPTY = "nodeID must not be null or empty";

	@Inject
	CommunicationManager communicationManager;

	@Inject
	MembershipLogic membershipLogic;

	@Inject
	KernelRemoteLogic kernelRemoteLogic;

	@Inject
	KernelNodeLogic kernelNodeLogic;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	EntityManagerProducer entityManagerProducer;

	@Inject
	TenantContext tenantContext;

	private String nodeID;

	private SsmsNodeType nodeType;
	

	@PostConstruct
	@UsedOutsideOfCDIContext
	@UsedOutsideOfRequestScope
	public void init() {
		nodeID = localConfigProvider.getLocalNodeID();
		nodeType = SettingsProducer.getNodeType();
	}

	@Override
	public boolean isStandaloneWebapp() {
		
		KernelNode node;
		if (nodeType == SsmsNodeType.SVC) {
			node = kernelNodeLogic.getKernelNode(nodeID, SsmsNodeType.MGT);
		} else {
			node = kernelNodeLogic.getKernelNode(nodeID, SsmsNodeType.SVC);
		}
		
		return (node == null);
	}
	
	@Override
	public boolean isCommunicatorAvailable() {
		return communicationManager.isCommunicatorAvailable();
	}

	@Override
	public boolean isMaster() {
		return communicationManager.isMaster(nodeID, nodeType);
	}

	@Override
	public String getNodeID() {
		return nodeID;
	}

	@Override
	public SsmsNodeType getNodeType() {
		return nodeType;
	}

	@Override
	public Set<SsmsNode> getNodes() throws LogicLayerException {
		Communicator communicator = this.communicationManager.retrieveCommunicator();
		assert (communicator != null);
		ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
		assert (clusterMembershipManager != null);
		return clusterMembershipManager.getSsmsNodes();
	}

	@Override
	public List<NodeResponse<SsmsNodeSystemInfo>> getNodeSystemInformations() throws LogicLayerException {
		SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC,
				KernelRemoteLogic.GET_NODE_SYSTEM_INFORMATION);

		List<NodeResponse<SsmsNodeSystemInfo>> result = new ArrayList<>();

		Map<String, SsmsNode> registeredNodes = null;

		RspList<SsmsNodeSystemInfo> list;
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();
			assert (communicator != null);

			ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
			assert (clusterMembershipManager != null);

			registeredNodes = clusterMembershipManager.getRegisteredNodes();

			list = communicator.multicast(methodCall);

			for (Address address : list.keySet()) {
				Rsp<SsmsNodeSystemInfo> rsp = list.get(address);
				String senderName = NameCache.get(address);

				if (senderName != null) {

					SsmsNode ssmsNode = registeredNodes.remove(senderName);
					if (ssmsNode != null) {

						NodeResponse<SsmsNodeSystemInfo> response;

						if (rsp.wasReceived()) {
							if (rsp.hasException()) {

								logger.warn("Call to " + senderName + " failed", rsp.getException());

								// Request was send but no answer was received in time
								SsmsNodeSystemInfo ssmsNodeInfo = new SsmsNodeSystemInfo();
								ssmsNodeInfo.setSsmsNode(ssmsNode);

								response = new NodeResponse<>(ssmsNode.getNodeID(), ssmsNode.getNodeType(),
										SsmsNodeClusterState.UNREACHABLE);
								response.setData(ssmsNodeInfo);

							} else {

								SsmsNodeSystemInfo ssmsNodeInfo = rsp.getValue();
								ssmsNodeInfo.setSsmsNode(ssmsNode);
								logger.debug("Answer received from " + senderName + ": " + ssmsNodeInfo.toString());

								response = new NodeResponse<>(ssmsNode.getNodeID(), ssmsNode.getNodeType(), ssmsNodeInfo);
							}

						} else {

							logger.warn("No answer received from: " + senderName);

							// Request was send but no answer was received in time
							SsmsNodeSystemInfo ssmsNodeInfo = new SsmsNodeSystemInfo();
							ssmsNodeInfo.setSsmsNode(ssmsNode);

							response = new NodeResponse<>(ssmsNode.getNodeID(), ssmsNode.getNodeType(),
									SsmsNodeClusterState.UNREACHABLE);
							response.setData(ssmsNodeInfo);
						}

						boolean flag = result.add(response);
						assert (flag);

					} else {

						// The request was send to a not registered node
						// this should not happen
						// ignore this result

						logger.warn("Request was sent to an unregistered node with the logical name: " + senderName);
					}
				} else {

					// The request was send to a node, but we are unable to find the related membername
					// ignore this result

					logger.warn("Received an answer, but the name of the member could not be resolved : "
							+ address.toString());
				}
			}

		} catch (RuntimeException e) {
			throw e;
		} catch (LogicLayerException e) {
			// ML: log here as warn
			logger.warn("Could not resolve node informations: " + e.getMessage());

			// In case the error is that the jgroups communication is not active, just return the list of all nodes as
			// offline
			if (e.getErrorCode() != CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE) {
				throw e;
			}

			assert (registeredNodes == null);

			// ... in this case we still need the list of registered nodes
			registeredNodes = membershipLogic.getRegisteredNodes();

			// and the system informations for this node
			SsmsNode ssmsNode = registeredNodes.remove(CommunicationManager.constructMemberName(nodeID, nodeType));
			assert (ssmsNode != null);

			SsmsNodeSystemInfo ssmsNodeInfo = kernelRemoteLogic.getNodeSystemInformations();
			ssmsNodeInfo.setSsmsNode(ssmsNode);

			NodeResponse<SsmsNodeSystemInfo> response = new NodeResponse<SsmsNodeSystemInfo>(ssmsNode.getNodeID(),
					ssmsNode.getNodeType(), SsmsNodeClusterState.OFFLINE);
			response.setData(ssmsNodeInfo);

			boolean flag = result.add(response);
			assert (flag);

		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR,
					"Internal error while trying to obtain the state of the nodes", e);
		}

		assert (registeredNodes != null);

		// Add the data for registered nodes which were not part of the cluster
		for (SsmsNode ssmsNode : registeredNodes.values()) {

			SsmsNodeSystemInfo ssmsNodeInfo = new SsmsNodeSystemInfo();
			ssmsNodeInfo.setSsmsNode(ssmsNode);

			NodeResponse<SsmsNodeSystemInfo> response = new NodeResponse<SsmsNodeSystemInfo>(ssmsNode.getNodeID(),
					ssmsNode.getNodeType(), SsmsNodeClusterState.OFFLINE);
			response.setData(ssmsNodeInfo);

			boolean flag = result.add(response);
			assert (flag);
		}

		return result;

	}
	
	@Override
	public List<NodeResponse<Boolean>> triggerClusterEvent(String moduleID, int clusterEvent, Object obj)
			throws LogicLayerException {

		SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC, 
				KernelRemoteLogic.CLUSTER_EVENT);
		methodCall.setArgs(moduleID, clusterEvent, obj);
		return triggerToAll(methodCall, false);
	}
	
	@Override
	public List<NodeResponse<Boolean>> triggerClusterEventWithoutMe(String moduleID, int clusterEvent, Object obj)
			throws LogicLayerException {
		
		SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC,
				KernelRemoteLogic.CLUSTER_EVENT);
		methodCall.setArgs(moduleID, clusterEvent, obj);
		return triggerToAll(methodCall, true);
	}
	
	@Override
	public List<NodeResponse<Boolean>> triggerClusterEventToMgtNodes(String moduleID, int clusterEvent, Object obj, boolean online, boolean withoutMe)
			throws LogicLayerException {

		SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC,
				KernelRemoteLogic.CLUSTER_EVENT);
		methodCall.setArgs(moduleID, clusterEvent, obj);

		if(online) {
			return multicastManagementOnline(methodCall, withoutMe);
		} else {
			return multicastManagementAll(methodCall, withoutMe);
		}
	}
	
	@Override
	public void getDiagnostics(DiagnosticsEventListener diagnosticEventListener, Date logDate)
			throws LogicLayerException, IOException {

		short methodId = tenantContext.isSubTenant() ? KernelRemoteLogic.SUBTENANT_DIAGNOSTIC
				: KernelRemoteLogic.DIAGNOSTICS;
		logger.info("Collect diagnostics with methodId=" + methodId);

		SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC, methodId);
		if(!tenantContext.isSubTenant()) {
			methodCall.setArgs(logDate);
		}

		Communicator communicator = this.communicationManager.retrieveCommunicator();
		ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
		
		Map<String, SsmsNode> registeredNodes = clusterMembershipManager.getRegisteredNodes();
		logger.info("registeredNodes: " + registeredNodes);
		
		diagnosticEventListener.diagnosticsUpdate(
				new DiagnosticsEvent(DiagnosticsEventType.DIAGNOSTICS_CREATION_STARTED, 0, registeredNodes.size()));
		
		// get the diagnostics data from all nodes. We do it with unicast calls and save each result after calling the
		// next node to save memory.
		int nodeCounter = 0;
		
		for (Entry<String, SsmsNode> entry : registeredNodes.entrySet()) {
			logger.info("Getting diagnostics for " + entry.getKey() + ".");
			
			diagnosticEventListener.diagnosticsUpdate(new DiagnosticsEvent(DiagnosticsEventType.NODE_CHANGED, entry.getKey()));
						
			byte[] diagnostics;
			
			SsmsNode node = entry.getValue();
			if (!node.isOnline()) {
				logger.warn("Could not get diagnostics for " + entry.getKey() + ". Member not online.");
				
				// create diagnostics from the data what we have here
				NodeDiagnostics nodeDiagnostics = new NodeDiagnostics();
				nodeDiagnostics.setNodeId(node.getNodeID());
				nodeDiagnostics.setNodeType(node.getNodeType().name());
				nodeDiagnostics.setOnline(false);
				nodeDiagnostics.setState(node.getNodeState().name());
				nodeDiagnostics.setInternalUrl(node.getInternalUrl().toString());
				nodeDiagnostics.setExternalUrl(node.getExternalUrl().toString());
				
				// zip information
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ZipOutputStream zipOutputStream = new ZipOutputStream(baos);
				
				try {
					DiagnosticUtils.getZippedNodeDiagnostics(
							zipOutputStream, node.getNodeID() + "_" + node.getNodeType().name() + "_diagnostics.xml", nodeDiagnostics);

					StreamUtils.close(zipOutputStream);
					
					// set offline node diagnostic result
					diagnostics = baos.toByteArray();				
				} finally {
					StreamUtils.close(baos);				
				}
			} else {
				// get the diagnostics from next node
				RequestOptions options = new RequestOptions(ResponseMode.GET_FIRST, 120000);
				options.setFlags(Flag.OOB);
				diagnostics = triggerUnicast(methodCall, entry.getKey(), "exceptionMessage", options);
				
				if (diagnostics == null) {
					logger.warn("No diagnostics received from " + entry.getKey() + ".");
					diagnosticEventListener.diagnosticsUpdate(new DiagnosticsEvent(DiagnosticsEventType.PROGRESS_CHANGED, ++nodeCounter));

					continue;
				}
				
				logger.info("Got diagnostics for " + entry.getKey() + ". length=" + diagnostics.length);
			}

			if(!entry.getValue().getNodeType().equals(SsmsNodeType.SVC) || tenantContext.isCurrentTenantMaster()) {
				DiagnosticUtils.saveDiagnostics(diagnostics, entry.getKey());
			}
			
			diagnosticEventListener.diagnosticsUpdate(new DiagnosticsEvent(DiagnosticsEventType.PROGRESS_CHANGED, ++nodeCounter));
		}
		
		diagnosticEventListener.diagnosticsUpdate(new DiagnosticsEvent(DiagnosticsEventType.ZIPPING_RESULT));
		
		// add separate diagnostic files to one zip file
		DiagnosticUtils.mergeDiagnosticFiles();
		
		// delete all previously created diagnostic files
		DiagnosticUtils.deleteOldDiagnostics();

		logger.info("Collecting diagnostics done.");
		diagnosticEventListener.diagnosticsUpdate(new DiagnosticsEvent(DiagnosticsEventType.DIAGNOSTICS_CREATION_FINISHED));
	}

	/**
	 * @param responseList
	 * @param locale
	 * @return
	 */
	public static String getUpdatedMessage(List<NodeResponse<Boolean>> responseList, Locale locale) {
		StringBuilder retMessage = new StringBuilder();
		for (NodeResponse<Boolean> response : responseList) {
			if (response.getState() != SsmsNodeClusterState.ONLINE || response.getData() == null
					|| response.getData().booleanValue() == false) {
				{
					if (retMessage.length() > 0) {
						retMessage.append(", ");
					}
					retMessage.append(response.getNodeID());
					retMessage.append("-");
					retMessage.append(response.getNodeType());
				}
			}
		}
		if (retMessage.length() == 0) {
			return retMessage.toString();
		}
		return SSMSMessages.getMessage("application.text.cluster.updated", locale) + " " + retMessage;
	}

	@Override
	public boolean isActiveMember(String nodeID, SsmsNodeType nodeType) throws LogicLayerException {

		ValidationUtils.validateNonEmptyString(nodeID, NODE_ID_MUST_NOT_BE_NULL_OR_EMPTY);
		ValidationUtils.validateNotNull(nodeType, NODE_TYPE_MUST_NOT_BE_NULL);

		try {
			Communicator comunicator = this.communicationManager.retrieveCommunicator();
			assert (comunicator != null);

			ClusterMembershipManager membershipManager = comunicator.getClusterMembershipManager();
			assert (membershipManager != null);

			String memberName = CommunicationManager.constructMemberName(nodeID, nodeType);
			return membershipManager.isActiveMember(memberName);

		} catch (LogicLayerException e) {

			if (e.getErrorCode() == CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE) {
				return false;
			}

			throw e;
		}
	}

	@Override
	public void triggerEvict2ndCache(Class<?> entityClass, Serializable id, String... queryRegions) throws LogicLayerException {
		triggerEvict2ndCache(entityClass, id, false, queryRegions);
	}

	@Override
	public void triggerEvict2ndCache(Class<?> entityClass, Serializable id, boolean meToo,  String... queryRegions) throws LogicLayerException {
		logger.trace(() -> String.format("Evicting entity %s with id %s as well as query regions %s. Including me: %b",
				entityClass, id, Arrays.toString(queryRegions), meToo));

		SsmsRpcMethodCall methodCall = new SsmsRpcMethodCall(KernelModuleControl.ID, SsmsRpcScope.LOGIC,
				KernelRemoteLogic.EVICT_2ND_CACHE);
		methodCall.setArgs(entityClass, id, queryRegions);

		Communicator communicator = null;

		try {
			communicator = this.communicationManager.retrieveCommunicator();
		} catch (LogicLayerException e) {
			logger.warn("Evict2ndCache: There is no active communicator at the system.");
		}

		if (communicator != null) {
			try {
				communicator.multicastNoResponseWithoutMe(methodCall);
				// if this node has to update its cache too, we just remove the updated data from cache
				if (meToo) {
					entityManagerProducer.evict2ndCache(entityClass, id, queryRegions);
				}
			} catch (Exception e) {
				throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR,
						"Internal error while trying to Evict 2ndCache " + methodCall.getModuleID(), e);
			}
		}
	}

	/**
	 * executes rpc call on all nodes, i.e. independent of there type.
	 * 
	 * @param methodCall call to be executed
	 * @param withoutMe if {@code true}, event is not sent to the node itself
	 * @return list of responses that indicates who has accepted the event.
	 */
	private List<NodeResponse<Boolean>> triggerToAll(SsmsRpcMethodCall methodCall, boolean withoutMe) throws LogicLayerException {

		List<NodeResponse<Boolean>> result = new ArrayList<>();
		RspList<Boolean> list;
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();
			ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
			Map<String, SsmsNode> registeredNodes = clusterMembershipManager.getRegisteredNodes();
			
			if (withoutMe) {
				registeredNodes.remove(CommunicationManager.constructMemberName(nodeID, nodeType));
				list = communicator.multicastWithoutMe(methodCall);
			} else {
				list = communicator.multicast(methodCall);
			}

//			for (Address address : list.keySet()) {
			for (Entry<Address, Rsp<Boolean>> entry : list.entrySet()) {
				Rsp<Boolean> rsp = entry.getValue();
				String senderName = NameCache.get(entry.getKey());
				if (senderName != null) {
					SsmsNode node = registeredNodes.remove(senderName);
					if (node != null) {
						NodeResponse<Boolean> nodeResponse;
						if (rsp.wasReceived()) {
							if (rsp.hasException()) {
								logger.warn("Call to " + senderName + " failed", rsp.getException());
								nodeResponse = new NodeResponse<>(node.getNodeID(), node.getNodeType(),
										SsmsNodeClusterState.UNREACHABLE);
							} else {
								nodeResponse = new NodeResponse<>(node.getNodeID(), node.getNodeType(),
										rsp.getValue());
							}
						} else {
							nodeResponse = new NodeResponse<>(node.getNodeID(), node.getNodeType(),
									SsmsNodeClusterState.UNREACHABLE);
						}
						result.add(nodeResponse);
					} else {
						// The request was send to a not registered node
						// this should not happen
						// ignore this result
						logger.warn("Request was sent to an unregisted node with the logical name: " + senderName);
					}
				} else {
					// The request was send to a node, but we are unable to find the related member name
					// ignore this result
					logger.warn("Received an answer, but the name of the member could not be resolved : "
							+ entry.getKey().toString());
				}
			}

			// Add the data for registered nodes which were not part of the cluster
			for (SsmsNode node : registeredNodes.values()) {
				result.add(new NodeResponse<Boolean>(node.getNodeID(), node.getNodeType(), SsmsNodeClusterState.OFFLINE));
			}

			return result;

		} catch (RuntimeException | LogicLayerException e) {
			throw e;
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR,
					"Internal error while trying to trigger a settings update for module " + methodCall.getModuleID(),
					e);
		}
	}

	@Override
	public <T> List<NodeResponse<T>> multicastServicesOnline(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {

		return multicastAllOnline(SsmsNodeType.SVC, methodCall, withoutMe);
	}

	@Override
	public <T> List<NodeResponse<T>> multicastManagementOnline(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {

		return multicastAllOnline(SsmsNodeType.MGT, methodCall, withoutMe);
	}

	@Override
	public void multicastServicesOnlineNoWait(SsmsRpcMethodCall methodCall, boolean withoutMe) throws LogicLayerException {
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();

			communicator.multicastServicesNoResponse(methodCall, withoutMe);
		
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR, "Internal jgroups error for method "
					+ methodCall.getMethodIdForLog(), e);
		}		
	}

	private <T> List<NodeResponse<T>> multicastAllOnline(SsmsNodeType nodeType, SsmsRpcMethodCall methodCall, boolean withoutMe) throws LogicLayerException {

		assert (nodeType != null);

		List<NodeResponse<T>> result = new ArrayList<>();
		RspList<T> list = null;
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();
			assert (communicator != null);

			ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
			assert (clusterMembershipManager != null);
			
			if (nodeType == SsmsNodeType.MGT) {
				list = communicator.multicastManagement(methodCall, withoutMe);
			} else if (nodeType == SsmsNodeType.SVC) {
				list = communicator.multicastServices(methodCall, withoutMe);
			} else {
				throw new RuntimeException("nodeType not specified");
			}

			SsmsNode node;
			for (Address address : list.keySet()) {
				Rsp<T> rsp = list.get(address);
				String senderName = NameCache.get(address);
				if (senderName != null) {
					node = clusterMembershipManager.getSsmsNodeFromSender(senderName);
					if (node != null) {
						assert (node.getNodeType() == nodeType);
						if (rsp.wasReceived()) {
							if (rsp.hasException()) {
								logger.warn("Call to " + senderName + " failed", rsp.getException());
							} else {
								result.add(new NodeResponse<T>(node.getNodeID(), node.getNodeType(), rsp.getValue()));
							}
						}
					} else {
						logger.info("Call to " + senderName + " failed: No answer received for "
								+ methodCall.getMethodIdForLog());
					}

				} else {
					// The request was send to a node, but we are unable to find the related membername
					// ignore this result
					logger.warn("Received an answer, but the name of the member could not be resolved: "
							+ address.toString());
				}
			}
			return result;
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR, "Internal jgroups error for method "
					+ methodCall.getMethodIdForLog(), e);
		}
	}

	@Override
	public <T> List<NodeResponse<T>> multicastServicesAll(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {

		return multicastAll(SsmsNodeType.SVC, methodCall, withoutMe);
	}

	@Override
	public <T> List<NodeResponse<T>> multicastManagementAll(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {

		return multicastAll(SsmsNodeType.MGT, methodCall, withoutMe);
	}

	private <T> List<NodeResponse<T>> multicastAll(SsmsNodeType nodeType, SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {

		assert (nodeType != null);
		
		List<NodeResponse<T>> result = new ArrayList<NodeResponse<T>>();
		Map<String, SsmsNode> registeredNodes = null;

		RspList<T> list = null;
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();
			assert (communicator != null);

			ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
			assert (clusterMembershipManager != null);
			registeredNodes = clusterMembershipManager.getRegisteredNodes();
			
			if (nodeType == SsmsNodeType.MGT) {
				list = communicator.multicastManagement(methodCall, withoutMe);
			} else if (nodeType == SsmsNodeType.SVC) {
				list = communicator.multicastServices(methodCall, withoutMe);
			} else {
				throw new RuntimeException("nodeType not specified");
			}

			SsmsNode node;
			for (Address address : list.keySet()) {
				Rsp<T> rsp = list.get(address);
				String senderName = NameCache.get(address);

				if (senderName != null) {
					node = registeredNodes.remove(senderName);
					if (node != null) {
						assert (node.getNodeType() == nodeType);
						if (rsp.wasReceived()) {
							if (rsp.hasException()) {
								logger.warn("Call to " + senderName + " failed for " + methodCall.getMethodIdForLog(),
										rsp.getException());
								// Received an exception
								result.add(new NodeResponse<T>(node.getNodeID(), node.getNodeType(),
										SsmsNodeClusterState.UNREACHABLE));

							} else {
								if (logger.isTraceEnabled()) {
									logger.trace("Call to " + senderName + " successful for "
											+ methodCall.getMethodIdForLog());
								}
								// Received answer
								result.add(new NodeResponse<T>(node.getNodeID(), node.getNodeType(), rsp.getValue()));
							}
						} else {
							logger.info("Call to " + senderName + " failed: No answer received for "
									+ methodCall.getMethodIdForLog());
							// Did not receive an answer
							result.add(new NodeResponse<T>(node.getNodeID(), node.getNodeType(),
									SsmsNodeClusterState.UNREACHABLE));
						}
					} else {
						// An answer was received from some node which was not supposed to answer
						// this should not happen
						// ignore this result
						logger.warn("Unexpected answer received from the node with logical name " + senderName
								+ " for " + methodCall.getMethodIdForLog());
					}
				} else {
					// The request was send to a node, but we are unable to find the related membername
					// ignore this result
					logger.warn("Received an answer, but the name of the member could not be resolved: "
							+  address.toString());
				}
			}
			// Add answers for services nodes which are offline
			for (SsmsNode node2 : registeredNodes.values()) {
				if (node2.getNodeType() == SsmsNodeType.SVC) {
					if (withoutMe && node2.getNodeID().equals(nodeID)) {
						continue;
					}
					if (logger.isDebugEnabled()) {
						logger.debug("Call to (" + node2.getNodeID() + "," + node2.getNodeType()
								+ ") failed: Not part of the cluster");
					}
					
					result.add(new NodeResponse<T>(node2.getNodeID(), node2.getNodeType(), SsmsNodeClusterState.OFFLINE));
				}
			}
			return result;
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR, "Internal error jgroup for method "
					+ methodCall.getMethodIdForLog(), e);
		}
	}

	@Override
	public <T> T triggerUnicastManagementAny(SsmsRpcMethodCall methodCall, String exceptionMessage) throws LogicLayerException {
		
		Communicator communicator = this.communicationManager.retrieveCommunicator();
		assert (communicator != null);

		ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
		assert (clusterMembershipManager != null);

		Collection<Address> addresses = clusterMembershipManager.getManagementAddresses();
		if (addresses.isEmpty()) {
			throw new LogicLayerException(CommunicationErrorCodes.NO_ACTIVE_MGT_NODE_FOUND, exceptionMessage);
		}

		Address addr = addresses.iterator().next();
		String memberName = communicator.resolveName(addr);

		return triggerUnicast(methodCall, memberName, exceptionMessage, null);
	}
	
	@Override
	public <T> T triggerUnicast(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage) throws LogicLayerException {
		return triggerUnicast(methodCall, memberName, exceptionMessage, null);
	}
	
	@Override
	public void triggerUnicastNoResponse(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage) throws LogicLayerException {
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();
			assert (communicator != null);

			ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
			assert (clusterMembershipManager != null);
		
				communicator.unicastNoResponse(clusterMembershipManager.retrieveMemberAddress(memberName), methodCall);
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR, exceptionMessage, e);
		}
	}
 

	@Override
	public <T> T triggerUnicast(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage, RequestOptions options) throws LogicLayerException {
		try {
			Communicator communicator = this.communicationManager.retrieveCommunicator();
			assert (communicator != null);

			ClusterMembershipManager clusterMembershipManager = communicator.getClusterMembershipManager();
			assert (clusterMembershipManager != null);

			T received = null;
			
			if (options == null) {
				received = communicator.unicast(clusterMembershipManager.retrieveMemberAddress(memberName),
						methodCall);
			} else {
				received = communicator.unicast(clusterMembershipManager.retrieveMemberAddress(memberName),
						methodCall, options);
			}

			return received;

		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR, exceptionMessage, e);
		}
	}
	
	public LocalConfigProvider getLocalConfigProvider() {
		return localConfigProvider;
	}

	public void setLocalConfigProvider(LocalConfigProvider localConfigProvider) {
		this.localConfigProvider = localConfigProvider;
	}

	/**
	 *  Empty method to force BeanManager to create the bean
	 */
	public void avoidLazyInitialization() {
		// Empty method to force BeanManager to create the bean
	}

	@Override
	public void notifyChangedTenant(UUID ksTenantId) {
		try {
			triggerClusterEvent(KernelModuleControl.ID, ClusterEvent.TENANT_UPDATE, ksTenantId);
		} catch (LogicLayerException e) {
			logger.warn("Failed to inform cluster nodes about updated tenant", e);
		}
	}

	@Override
	public void triggerDefaultTenantRefresh() {
		try {
			triggerClusterEventWithoutMe(KernelModuleControl.ID, ClusterEvent.DEFAULT_TENANT_UPDATE, null);
		} catch (LogicLayerException e) {
			logger.warn("Failed to inform cluster nodes about updated tenant", e);
		}

	}

}
