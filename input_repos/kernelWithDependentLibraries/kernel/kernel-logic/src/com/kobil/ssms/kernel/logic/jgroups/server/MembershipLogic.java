package com.kobil.ssms.kernel.logic.jgroups.server;

import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.data.MembershipData;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.startup.NodePriorityComparator;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.utils.ValidationUtils;
import org.apache.log4j.Logger;
import org.jgroups.Address;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;
import java.util.Map.Entry;

/**
 * 
 * @author Simon Kulessa
 *
 */
@ApplicationScoped
public class MembershipLogic {

	private static final Logger logger = Logger.getLogger(MembershipLogic.class);
	
	// TODO: Move to utility class
	public static void validateUrl(String url) throws URISyntaxException, MalformedURLException {
		new URL(url).toURI();
	}

	@Inject
	EntityManagerProducer emp;

	@Inject
	KernelNodeLogic kernelNodeLogic;
	
	@Inject
	KernelConfigLogic configLogic;

	@UsedOutsideOfRequestScope
	public MembershipData updateClusterInformations(String memberName, Map<String, Address> localMemberMap) throws LogicLayerException {

		ValidationUtils.validateNotNull(memberName, "memberName can not be null");
		ValidationUtils.validateNotNull(localMemberMap, "localMemberMap can not be null");

		EntityManager em = null;
		try {
			em = emp.getUnmanagedEntitymanagerWithoutFilter();

			MembershipData data = new MembershipData();
			data.setLocalMemberMap(localMemberMap);
			data.setRegisteredNodes(retrieveRegisteredNodes(em, localMemberMap));

			createAddressLists(memberName, data);
			validateMembers(data);

			return data;

		} finally {
			EntityManagerHelper.close(em);
		}
	}

	/**
	 * Create additional mappings and lists based on the localMemberMap and the registeredNodes.
	 *
	 * The following collections are created and stored in the MembershipData
	 * - localMemberMapWithoutMe
	 * - servicesAddresses
	 * - servicesAddressesWithoutMe
	 * - managementAddresses
	 * - managementAddressesWithoutMe
	 * 
	 * @param memberName		name of this node (cluster member)
	 * @param data				MembershipData
	 */
	private void createAddressLists(String memberName, MembershipData data) {

		Map<String, Address> localMemberMap = data.getLocalMemberMap();

		Map<String, Address> localMemberMapWithoutMe = new HashMap<String, Address>(localMemberMap);
		localMemberMapWithoutMe.remove(memberName);
		data.setLocalMemberMapWithoutMe(localMemberMapWithoutMe);

		List<Address> servicesAddresses = new ArrayList<Address>();
		List<Address> managementAddresses = new ArrayList<Address>();

		List<Address> servicesAddressesWithoutMe = new ArrayList<Address>();
		List<Address> managementAddressesWithoutMe = new ArrayList<Address>();

		for (Entry<String, SsmsNode> entry : data.getRegisteredNodes().entrySet()) {

			Address addr = localMemberMap.get(entry.getKey());
			if (addr != null) {

				if (entry.getValue().getNodeType() == SsmsNodeType.SVC) {
					if (entry.getKey().equals(memberName) == false) {
						servicesAddressesWithoutMe.add(addr);
					}

					servicesAddresses.add(addr);
					
				} else if (entry.getValue().getNodeType() == SsmsNodeType.MGT) {
					if (entry.getKey().equals(memberName) == false) {
						managementAddressesWithoutMe.add(addr);
					}

					managementAddresses.add(addr);
				}
			}
		}

		data.setServicesAddresses(servicesAddresses);
		data.setServicesAddressesWithoutMe(servicesAddressesWithoutMe);

		data.setManagementAddresses(managementAddresses);
		data.setManagementAddressesWithoutMe(managementAddressesWithoutMe);
	}

	@UsedOutsideOfRequestScope
	public Map<String, SsmsNode> getRegisteredNodes() throws LogicLayerException {

		EntityManager em = null;
		try {
			em = emp.getUnmanagedEntitymanager();

			Map<String, Address> localMemberMap = Collections.emptyMap();
			return retrieveRegisteredNodes(em, localMemberMap);

		} finally {
			EntityManagerHelper.close(em);
		}
	}

	// Check whether unknown members have joined the cluster
	private void validateMembers(MembershipData data) {

		Map<String, SsmsNode> registeredNodes = data.getRegisteredNodes();

		for (String memberName : data.getLocalMemberMap().keySet()) {
			if (!registeredNodes.containsKey(memberName)) {
				// TODO: what to do?
				logger.warn("Unknown member found in the cluster: " + memberName);
			}
		}
	}

	private LinkedHashMap<String, SsmsNode> retrieveRegisteredNodes(EntityManager em, Map<String, Address> localMemberMap) throws LogicLayerException {

		try {
			List<KernelNode> kernelNodes = kernelNodeLogic.getKernelNodes(em);
			Collections.sort(kernelNodes, new NodePriorityComparator());
			logger.info(kernelNodes);

			LinkedHashMap<String, SsmsNode> registeredNodes = new LinkedHashMap<String, SsmsNode>();
			for (KernelNode node : kernelNodes) {

				String memberName = CommunicationManager.constructMemberName(node.getId());

				SsmsNode ssmsNode = convertNode(em, node);
				ssmsNode.setOnline(localMemberMap.containsKey(memberName));

				if (registeredNodes.containsKey(memberName)) {
					throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR,
							"A node with this name (" + memberName + ") is already registered"); 
				}

				registeredNodes.put(memberName, ssmsNode);
				logger.info("Node " + memberName + " added to registeredNodes as " + ssmsNode.toString());
			}

			return registeredNodes;

		} catch (PersistenceException e) {
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR,
					"Failed to retrieve the data for all registered nodes from the database", 
					e);
		}
	}

	/**
	 * This method retrieves a mapping of nodes and their nodeId on which a gossip router is supposed to be running.
	 *
	 * Note that this method must return a map which provides an iteration
	 * over the elements depending on the insertion order. 
	 *
	 *
	 * @return		A sorted mapping of SsmsNodes
	 *
	 * @throws LogicLayerException
	 * 				If an error occurs or if the result does not contain at least one entry
	 */
	@UsedOutsideOfRequestScope
	public LinkedHashMap<String, SsmsNode> retrieveRegistrationNodes() throws LogicLayerException {

		EntityManager em = null;
		try {
			em = emp.getUnmanagedEntitymanager();
			
			LinkedHashMap<String, SsmsNode> registrationNodes = new LinkedHashMap<>();
			
			List<KernelNode> kernelNodes = kernelNodeLogic.getKernelNodes(em);
	
			// Sort list after their priority
			kernelNodes.sort(new NodePriorityComparator());
	
			Set<String> nodeSet = new HashSet<>();
			for (KernelNode node : kernelNodes) {
	
				if (!node.isHasGossipRouter()) {
					// If we are here, we already processed all nodes that could have a gossip router
					break;
				}
	
				String nodeId = node.getId().getNodeID();
				String memberName = CommunicationManager.constructMemberName(node.getId());
	
				if (!nodeSet.contains(nodeId)) {
	
					SsmsNode ssmsNode = convertNode(em, node);
					registrationNodes.put(memberName, ssmsNode);
	
					boolean flag = nodeSet.add(nodeId);
					assert(flag);
	
				} else {
	
					// If we are here, the node has both mgt and svc and the gossip router will only be started on mgt
					assert (node.getId().getNodeType() == SsmsNodeType.SVC);
				}
			}

			if (registrationNodes.isEmpty()) {
				logger.info(
						"No registration nodes found! This is expected when running with an external gossip router but "
								+ "should be investigated if any of the nodes were defined with `hasGossipRouter: true`");
			}

			return registrationNodes;

		} finally {
			EntityManagerHelper.close(em);
		}
	}

	@UsedOutsideOfRequestScope
	public boolean isRegistrationNode(String nodeID, SsmsNodeType nodeType) throws LogicLayerException {

		// The use of this function might be overhead, but if we use it we have a single point of code
		// where the decision is made whether a node is a registration node or not.
		LinkedHashMap<String, SsmsNode> registrationNodes = retrieveRegistrationNodes();

		String memberName = CommunicationManager.constructMemberName(nodeID, nodeType);
		return registrationNodes.containsKey(memberName);
	}
	
	private SsmsNode convertNode(EntityManager em, KernelNode node) throws LogicLayerException {

		assert (em != null);
		assert (node != null);
		
		SsmsNode ssmsNode = new SsmsNode();

		ssmsNode.setNodeID(node.getId().getNodeID());
		ssmsNode.setNodeState(node.getNodeState());
		ssmsNode.setNodeType(node.getId().getNodeType());

		URL externalUrl = null;
		URL internalUrl = null;

		try {
			ConnectionConfig config = configLogic.retrieveConnectionConfig(em, ssmsNode.getNodeID());
			assert (config != null);

			externalUrl = KernelNodeLogic.getExternalURL(node, config);					
			internalUrl = KernelNodeLogic.getInternalURL(node, config);

			// Validate the url's
			assert (externalUrl != null);
			validateUrl(externalUrl.toString());

			assert (internalUrl != null);
			validateUrl(internalUrl.toString());

		} catch (MalformedURLException e) {
			throw new LogicLayerException(CommunicationErrorCodes.UNABLE_TO_CONSTRUCT_URL, "Can not construct url", e);
		} catch (URISyntaxException e) {
			throw new LogicLayerException(CommunicationErrorCodes.UNABLE_TO_CONSTRUCT_URL, "Can not construct url", e);
		}

		ssmsNode.setExternalUrl(externalUrl);		
		ssmsNode.setInternalUrl(internalUrl);

		return ssmsNode;
	}
}
