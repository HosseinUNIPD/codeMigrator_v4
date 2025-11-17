package com.kobil.ssms.kernel.logic.logic.jgroups.server.core;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelNode;
import com.kobil.ssms.kernel.logic.entity.KernelNodePK;
import com.kobil.ssms.kernel.logic.entity.KernelNodePK_;
import com.kobil.ssms.kernel.logic.entity.KernelNode_;
import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;
import com.kobil.utils.ValidationUtils;

/**
 * 
 * @author Simon Kulessa
 *
 */
@ApplicationScoped
public class KernelNodeLogic {

	static final String ERROR_INTERNAL_HOSTNAME_MUST_NOT_BE_NULL = "Error, internalHostname must not be null.";

	static final String ERROR_INTERNAL_HOSTNAME_IS_INVALID = "Error, internalHostname is invalid.";

	static final String ERROR_EXTERNAL_HOSTNAME_IS_INVALID = "Error, externalHostname is invalid.";

	static final String ERROR_EXTERNAL_HOSTNAME_MUST_NOT_BE_NULL = "Error, externalHostname must not be null.";

	static final String ERROR_NODE_TYPE_MUST_NOT_BE_NULL = "Error, nodeType must not be null.";

	static final String ERROR_NODE_ID_IS_INVALID = "Error, nodeID is invalid.";

	static final String ERROR_NODE_ID_MUST_NOT_BE_NULL = "Error, nodeID must not be null.";
	
	static final String ENTITY_MANAGER_MUST_NOT_BE_NULL = "EntityManager must not be null";
	
	static final String ERROR_NODE_STATE_MUST_NOT_BE_NULL = "Error, nodeState must not be null.";

	private static final Logger logger = LogManager.getLogger(KernelNodeLogic.class);
	
	
	
	@Inject
	EntityManager em;
	
	public static URL getExternalURL(KernelNode node, ConnectionConfig config) throws MalformedURLException {
		URL externalUrl = null;
		switch (node.getId().getNodeType()) {
		case MGT:
			externalUrl = new URL("https", node.getExternalHostName(),
					config.getExternalServicesSecurePort(), "/" + config.getMgtWebAppName());
			break;

		case SVC:
			externalUrl = new URL("https", node.getExternalHostName(),
					config.getExternalServicesSecurePort(), "/" + config.getSvcWebAppName());
			break;

		default:
			throw new RuntimeException("Undefined nodeType: " + node.getId().getNodeType());
		}

		return externalUrl;
	}

	public static URL getInternalURL(KernelNode node, ConnectionConfig config) throws MalformedURLException {
		URL internalUrl = null;
		switch (node.getId().getNodeType()) {
		case MGT:
			internalUrl = new URL("https", node.getInternalHostName(), config.getMgtWebAppPort(), "/"
					+ config.getMgtWebAppName());
			break;

		case SVC:
			internalUrl = new URL("https", node.getInternalHostName(), config.getSvcWebAppPort(), "/"
					+ config.getSvcWebAppName());
			break;

		default:
			throw new RuntimeException("Undefined nodeType: " + node.getId().getNodeType());
		}
		return internalUrl;
	}

	/**
	 * Retrieve KernelNode, matching to the nodeID and the ssmsNodeType, from database.
	 * 
	 * @param nodeID
	 * 			the node id
	 * @param ssmsNodeType      
	 *          type of the node
	 * @return
	 * 			KernelNode, matching to the nodeID and the ssmsNodeType.
	 * 			NULL, if no matching KernelNode could be found.
	 */
	public KernelNode getKernelNode(final EntityManager em, final String nodeID, final SsmsNodeType ssmsNodeType) {

		ValidationUtils.validateNotNull(em, ENTITY_MANAGER_MUST_NOT_BE_NULL);
		ValidationUtils.validateNotNull(nodeID, ERROR_NODE_ID_MUST_NOT_BE_NULL);
//		ValidationUtils.validateRange(nodeID.length(), 1, 20, ERROR_NODE_ID_IS_INVALID);
		ValidationUtils.validateNotNull(ssmsNodeType, ERROR_NODE_TYPE_MUST_NOT_BE_NULL);

		return em.find(KernelNode.class, new KernelNodePK(nodeID, ssmsNodeType));

	}

	public KernelNode retrieveKernelNode(final EntityManager em, final String nodeID, final SsmsNodeType ssmsNodeType) throws LogicLayerException {

		KernelNode kernelNode = getKernelNode(em, nodeID, ssmsNodeType);
		if (kernelNode == null) {
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "node does not exist: " + nodeID + " with type=" + ssmsNodeType.name());
		}

		return kernelNode;
	}

	public KernelNode getKernelNode(final String nodeID, final SsmsNodeType ssmsNodeType) {
		return getKernelNode(this.em, nodeID, ssmsNodeType);
	}

	public KernelNode retrieveKernelNode(final String nodeID, final SsmsNodeType ssmsNodeType) throws LogicLayerException {

		KernelNode kernelNode = getKernelNode(nodeID, ssmsNodeType);
		if (kernelNode == null) {
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "node does not exist: " + nodeID + " with type=" + ssmsNodeType.name());
		}

		return kernelNode;
	}

	public List<KernelNode> getKernelNodes(final EntityManager em) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelNode> criteriaQuery = cb.createQuery(KernelNode.class);

		Root<KernelNode> root = criteriaQuery.from(KernelNode.class); 

		// Do not change the sorting order, since some methods are depended on the sorting order of the result.
		criteriaQuery.orderBy(
				cb.asc(root.get(KernelNode_.id).get(KernelNodePK_.nodeID)),
				cb.asc(root.get(KernelNode_.id).get(KernelNodePK_.nodeType)));
		
		return em.createQuery(criteriaQuery).getResultList();
	}

	public List<KernelNode> getKernelNodes() {
		return getKernelNodes(this.em);
	}

	@Transactional
	public boolean removeKernelNode(final String nodeID, final SsmsNodeType ssmsNodeType) {
		ValidationUtils.validateNotNull(nodeID, ERROR_NODE_ID_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(nodeID.length(), 1, 20, ERROR_NODE_ID_IS_INVALID);
		ValidationUtils.validateNotNull(ssmsNodeType, ERROR_NODE_TYPE_MUST_NOT_BE_NULL);

		KernelNode kernelNode = em.find(KernelNode.class, new KernelNodePK(nodeID, ssmsNodeType));
		if (kernelNode != null) {
			logger.info("remove node: nodeID=" + nodeID + "; nodeType=" + ssmsNodeType);
			try {
				em.refresh(kernelNode);
				em.remove(kernelNode);
				return true;
			} catch (EntityNotFoundException e) {
				String message = "No KernelNode exist for " + nodeID
						+ ". KernelNode must not be removed from database.";
				logger.info(message, e);
				return false;
			}
		} else {
			return false;
		}
	}

	private boolean doesHostWithSameInternalNameExist(final String nodeID, final String internalHostname) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> criteriaQuery = cb.createQuery(String.class);
		Root<KernelNode> node = criteriaQuery.from(KernelNode.class);
		criteriaQuery.select(node.get(KernelNode_.id).get(KernelNodePK_.nodeID));

		Predicate condition = cb.equal(node.get(KernelNode_.internalHostName), internalHostname);
		if (nodeID != null && !nodeID.isEmpty()) {
			condition = cb.and(condition, cb.not(cb.equal(node.get(KernelNode_.id).get(KernelNodePK_.nodeID), nodeID)));
		}

		criteriaQuery.where(condition);

		try {
			return em.createQuery(criteriaQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		}

	}
	
	public boolean doesNodeIdExist(final String nodeID) {

		ValidationUtils.validateNotNull(nodeID, ERROR_NODE_ID_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(nodeID.length(), 1, 20, ERROR_NODE_ID_IS_INVALID);

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> criteriaQuery = cb.createQuery(String.class);
		Root<KernelNode> node = criteriaQuery.from(KernelNode.class);
		criteriaQuery.select(node.get(KernelNode_.id).get(KernelNodePK_.nodeID));

		Predicate condition = cb.equal(node.get(KernelNode_.id).get(KernelNodePK_.nodeID), nodeID);
		criteriaQuery.where(condition);

		try {
			return em.createQuery(criteriaQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		}

	}

	@Transactional
	public void addKernelNode(String nodeID, 
			                   SsmsNodeType nodeType, 
			                   String externalHostname,
			                   String internalHostname, boolean hasGossipRouter, byte priority) 
			    throws LogicLayerException {
		ValidationUtils.validateNotNull(nodeID, ERROR_NODE_ID_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(nodeID.length(), 1, 20, ERROR_NODE_ID_IS_INVALID);
		
		ValidationUtils.validateNotNull(nodeType, ERROR_NODE_TYPE_MUST_NOT_BE_NULL);
		
		ValidationUtils.validateNotNull(externalHostname, ERROR_EXTERNAL_HOSTNAME_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(externalHostname.length(), 1, 100, ERROR_EXTERNAL_HOSTNAME_IS_INVALID);
		
		ValidationUtils.validateNotNull(internalHostname, ERROR_INTERNAL_HOSTNAME_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(internalHostname.length(), 1, 100, ERROR_INTERNAL_HOSTNAME_IS_INVALID);

		logger.info("add node: nodeID=" + nodeID + "; nodeType=" + nodeType + "; externalHostname=" + externalHostname + "; internalHostname=" + internalHostname);

		if (getKernelNode(nodeID, nodeType) != null) {
			String message = "A node with the nodeID (" + nodeID + ") does already exist.)";
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_ALREADY_EXIST, message);
		}

		if (doesHostWithSameInternalNameExist(nodeID, internalHostname)) {
			String message = "A node with the internal hostname (" + internalHostname + ") does already exist.)";
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_HOSTNAME_ALREADY_EXIST, message);
		}

		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, nodeType);
		KernelNode newNode = new KernelNode();
		newNode.setId(kernelNodePK);

		// TODO: Initial state of a node is active?
		newNode.setNodeState(SsmsNodeState.ENABLED);

		newNode.setExternalHostName(externalHostname);
		newNode.setInternalHostName(internalHostname);
		newNode.setHasGossipRouter(hasGossipRouter);
		newNode.setPriority(priority);

		em.persist(newNode);
	}

	@Transactional
	public void updateKernelNodeData(String nodeID, 
			                   SsmsNodeType nodeType, 
			                   String externalHostname,
			                   String internalHostname, boolean hasGossipRouter, byte priority) 
			    throws LogicLayerException {
		ValidationUtils.validateNotNull(nodeID, ERROR_NODE_ID_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(nodeID.length(), 1, 20, ERROR_NODE_ID_IS_INVALID);
		
		ValidationUtils.validateNotNull(nodeType, ERROR_NODE_TYPE_MUST_NOT_BE_NULL);
		
		ValidationUtils.validateNotNull(externalHostname, ERROR_EXTERNAL_HOSTNAME_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(externalHostname.length(), 1, 100, ERROR_EXTERNAL_HOSTNAME_IS_INVALID);
		
		ValidationUtils.validateNotNull(internalHostname, ERROR_INTERNAL_HOSTNAME_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(internalHostname.length(), 1, 100, ERROR_INTERNAL_HOSTNAME_IS_INVALID);

		logger.info("update node: nodeID=" + nodeID + "; nodeType=" + nodeType + "; externalHostname=" + externalHostname + "; internalHostname=" + internalHostname);

		KernelNode kernelNode = getKernelNode(nodeID, nodeType);
		if (kernelNode == null) {
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "A node with the nodeID does not exist");
		}

		if (doesHostWithSameInternalNameExist(nodeID, internalHostname)) {
			String message = "A node with the internal hostname (" + internalHostname + ") does already exist.)";
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_HOSTNAME_ALREADY_EXIST, message);
		}

		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, nodeType);
		
		kernelNode.setId(kernelNodePK);
		kernelNode.setExternalHostName(externalHostname);
		kernelNode.setInternalHostName(internalHostname);
		kernelNode.setHasGossipRouter(hasGossipRouter);
		kernelNode.setPriority(priority);
		
		em.merge(kernelNode);
	}

	@Transactional
	public void updateKernelNodeRegistrationInfo(String nodeID, 
			                   SsmsNodeType nodeType, boolean hasGossipRouter, byte priority) 
			    throws LogicLayerException {

		ValidationUtils.validateNotNull(nodeID, ERROR_NODE_ID_MUST_NOT_BE_NULL);
		ValidationUtils.validateRange(nodeID.length(), 1, 20, ERROR_NODE_ID_IS_INVALID);
		
		ValidationUtils.validateNotNull(nodeType, ERROR_NODE_TYPE_MUST_NOT_BE_NULL);
		
		KernelNode kernelNode = getKernelNode(nodeID, nodeType);
		if (kernelNode == null) {
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "A node with the nodeID does not exist");
		}

		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, nodeType);
		
		kernelNode.setId(kernelNodePK);
		kernelNode.setHasGossipRouter(hasGossipRouter);
		kernelNode.setPriority(priority);
		
		em.merge(kernelNode);
	}
	
	/**
	 * Retrieve any service node, null if no service node exist.
	 * @return Any service node, null if no service node exist.
	 */
	public KernelNode getAnySvcNode() {

		List<KernelNode> kernelNodes = getKernelNodes();

		for (KernelNode currentNode : kernelNodes) {
			if (currentNode.getId().getNodeType() == SsmsNodeType.SVC) {
				return currentNode;
			}
		}

		return null;
	}

	/**
	 * Changes the state of a kernel node.
	 * 
	 * Note:
	 * This state of the node should only be called from the KernelRemoteLogic.
	 *
	 * @param nodeID			id of the node
	 * @param ssmsNodeType      type of the node
	 * @param nodeState			state of the node
	 * @throws LogicLayerException
	 * 							KernelErrorCodes.NODE_DOES_NOT_EXIST
	 */
	void updateKernelNodeState(final EntityManager em, final String nodeID, final SsmsNodeType ssmsNodeType, final SsmsNodeState nodeState)
			throws LogicLayerException {

		ValidationUtils.validateNotNull(nodeState, ERROR_NODE_STATE_MUST_NOT_BE_NULL);

		KernelNode kernelNode = getKernelNode(em, nodeID, ssmsNodeType);
		if (kernelNode == null) {
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "A node with the nodeID does not exist");
		}

		kernelNode.setNodeState(nodeState);
	}
}
