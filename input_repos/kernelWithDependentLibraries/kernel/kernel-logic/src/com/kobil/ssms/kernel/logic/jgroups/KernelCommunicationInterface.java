package com.kobil.ssms.kernel.logic.jgroups;

import java.io.IOException;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jgroups.blocks.RequestOptions;

import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEventListener;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;

/**
 * 
 * @author Simon Kulessa
 * 
 */
public interface KernelCommunicationInterface {

	/**
	 * (multicast message)
	 * 
	 * Returns a list of all registered SsmsNode's.
	 * The returned list is sorted after the priority of a node.
	 *
	 * @return set of nodes
	 */
	Set<SsmsNode> getNodes() throws LogicLayerException;

	/**
	 * (multicast message)
	 * 
	 * Returns a list with all system information.
	 * Combines the getNodes() with additional Informations for each node. 
	 *
	 * For nodes that did not respond in time (State will be set to off) no informations will
	 * be returned besides the SSMSNode informations..
	 *
	 * @return result list of type {@link NodeResponse}&lt;{@link SsmsNodeSystemInfo}&gt;
	 */
	List<NodeResponse<SsmsNodeSystemInfo>> getNodeSystemInformations() throws LogicLayerException;

	/**
	 * (multicast message)
	 * 
	 * Notifies all nodes about an Event.
	 * 
	 * The return will be a mapping of nodeID's and a boolean flag which indicates
	 * whether the node was notified or not.
	 * 
	 * Note:
	 * Even in case 'false' will be returned, the event might still have
	 * happened, but no confirmation was send in time. 
	 * 
	 * @param moduleID
	 * @return result list of type {@link NodeResponse}&lt;{@link Boolean}&gt;
	 */
	List<NodeResponse<Boolean>> triggerClusterEvent(String moduleID, int clusterEvent, Object obj)
			throws LogicLayerException;
	
	/**
	 * (multicast message)
	 * 
	 * Notifies all nodes except me about an Event.
	 * 
	 * The return will be a mapping of nodeID's and a boolean flag which indicates
	 * whether the node was notified or not.
	 * 
	 * Note:
	 * Even in case 'false' will be returned, the event might still have
	 * happened, but no confirmation was send in time. 
	 * 
	 * @param moduleID
	 * @param clusterEvent event-ID
	 * @param obj event attribute
	 * @return result list of type {@link NodeResponse}&lt;Boolean&gt;
	 */
	List<NodeResponse<Boolean>> triggerClusterEventWithoutMe(String moduleID, int clusterEvent, Object obj)
			throws LogicLayerException;
	/**
	 * (multicast message)
	 * 
	 * Notifies all management nodes about an Event including myself.
	 * 
	 * The return will be a mapping of mgt nodeID's and a boolean flag which indicates
	 * whether the node was notified or not.
	 * 
	 * Note:
	 * Even in case 'false' will be returned, the event might still have
	 * happened, but no confirmation was send in time. 
	 * 
	 * @param moduleID 
	 * @param clusterEvent event-ID
	 * @param obj event attribute
	 * @param online if {@code true}, the event will only be sent to nodes that are online
	 * @param withoutMe  if {@code true}, the event will not be sent to the emitting node 
	 * @return List&lt;NodeResponse&lt;Boolean&gt;&gt;
	 */
	List<NodeResponse<Boolean>> triggerClusterEventToMgtNodes(String moduleID, int clusterEvent, Object obj, boolean online, boolean withoutMe)
			throws LogicLayerException;

	/**
	 * Gets the diagnostics from all nodes.
	 * 
	 * @return
	 */
	void getDiagnostics(DiagnosticsEventListener diagnosticEventListener, Date logDate) throws LogicLayerException, IOException;

	/**
	 * (unicast message)
	 * 
	 * this method will remove this class from the second layer cache. If id is null, the whole entity cache will be evicted.
	 * this will be done only for other nodes in the cluster, not the node which calls this method.
	 * Additionally, a list of queryRegion identifiers can be provided, to have them evicted as well.
	 * 
	 * @param entityClass
	 * @param id
	 * 
	 * @throws LogicLayerException
	 */
	void triggerEvict2ndCache(Class<?> entityClass, Serializable id, String... queryRegions) throws LogicLayerException;

	/**
	 * (unicast message)
	 * 
	 * this method will remove this class from the second layer cahce. If id = null, the whole entity cache will be evicted.
	 * 
	 * @param entityClass
	 * @param id
	 * @param meToo			If true, the action will be done for all nodes, including ourself, else only other nodes.
	 * @param queryRegions Zero or more queryRegion identifiers
	 *
	 * @throws LogicLayerException
	 */
	void triggerEvict2ndCache(Class<?> entityClass, Serializable id, boolean meToo, String... queryRegions)
			throws LogicLayerException;
	
	/**
	 * Sends a multicast to all services nodes and returns their response.
	 *
	 * In case there was no answer from a node no result will be returned.
	 *
	 * @param methodCall			Method to be called
	 * @param withoutMe  if {@code true}, the event will not be sent to the emitting node 
	 * @return						List of response
	 *
	 * @throws LogicLayerException	in case of an error
	 */
	public <T> List<NodeResponse<T>> multicastServicesOnline(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException;

	/**
	 * No waiting version of multicastServicesOnline method
	 * 
	 * @param methodCall
	 * @param withoutMe  if {@code true}, the event will not be sent to the emitting node 
	 * @throws LogicLayerException 
	 */
	public void multicastServicesOnlineNoWait(SsmsRpcMethodCall methodCall, boolean withoutMe) throws LogicLayerException;	

	/**
	 * Sends a multicast to all services nodes and returns their response.
	 *
	 * In case there was no answer from a node no result will be returned.
	 *
	 * @param methodCall			Method to be called
	 * @param withoutMe  if {@code true}, the event will not be sent to the emitting node 
	 * @return						List of responses
	 *
	 * @throws LogicLayerException	in case of an error
	 */
	public <T> List<NodeResponse<T>> multicastManagementOnline(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException;
	
	/**
	 * Sends a multicast to all services nodes and returns their response.
	 *
	 * In case there was no answer from a node a corresponding result 
	 * will be added to the return value. 
	 * 
	 * @param methodCall			Method to be called
	 * @param withoutMe  if {@code true}, the event will not be sent to the emitting node 
	 * @return						List of responses
	 *
	 * @throws LogicLayerException	in case of an error
	 */
	public <T> List<NodeResponse<T>> multicastServicesAll(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException;
	
	/**
	 * Sends a multicast to all management nodes and returns their response.
	 *
	 * In case there was no answer from a node a corresponding result 
	 * will be added to the return value. 
	 * 
	 * @param methodCall			Method to be called
	 * @param withoutMe  if {@code true}, the event will not be sent to the emitting node 
	 * @return						List of responses
	 *
	 * @throws LogicLayerException	in case of an error
	 */
	public <T> List<NodeResponse<T>> multicastManagementAll(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException;
	
	/**
	 * Sends a unicast message to any management node and returns the response.
	 *
	 * In case there was no answer from a node a corresponding result 
	 * will be added to the return value. 
	 * 
	 * @param methodCall			Method to be called
	 * @return						response
	 *
	 * @throws LogicLayerException	in case of an error
	 */
	public <T> T triggerUnicastManagementAny(SsmsRpcMethodCall methodCall, String exceptionMessage) throws LogicLayerException;
	
	/**
	 * Triggers a unicast method to the given member
	 * 
	 * @param methodCall method to be called
	 * @param memberName name of the addressee
	 * @param exceptionMessage that is put into LogicLayerException, if an exception occurs.
	 * @return response
	 *  
	 * @throws LogicLayerException
	 */
	public <T> T triggerUnicast(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage) throws LogicLayerException;

	/**
	 * Triggers a unicast method to the given member
	 * 
	 * @param methodCall method to be called
	 * @param memberName name of the addressee
	 * @param exceptionMessage that is put into LogicLayerException, if an exception occurs.
	 * @param options additional options for the communication
	 * @return Response 
	 * @throws LogicLayerException
	 */	
	public <T> T triggerUnicast(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage, RequestOptions options) throws LogicLayerException;

	/**
	 * Triggers a triggerUnicastNoResponse method to the given member
	 * 
	 * @param methodCall method to be called
	 * @param memberName name of the addressee
	 * @param exceptionMessage that is put into LogicLayerException, if an exception occurs.
	 * @throws LogicLayerException
	 */	
	public void triggerUnicastNoResponse(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage)
			throws LogicLayerException;

	/**
	 * notifies tenant changes to other cluster nodes
	 * @param tenantId
	 */
	void notifyChangedTenant(UUID tenantId);

	/**
	 * Triggers nodes to reload {@link DefaultTenant} bean
	 */
	void triggerDefaultTenantRefresh();

	/**
	 * Checks if this node takes the master role for the give node type.
	 * @return <code>true</code>, if node has master role. 
	 */
	boolean isMaster();

}
