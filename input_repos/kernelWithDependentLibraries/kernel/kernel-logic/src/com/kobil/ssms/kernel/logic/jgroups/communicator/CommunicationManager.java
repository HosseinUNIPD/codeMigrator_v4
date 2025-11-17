package com.kobil.ssms.kernel.logic.jgroups.communicator;

import java.io.File;
import java.util.Map;

import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.entity.KernelNodePK;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.startup.NodePriorityComparator;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.ConnectionConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.utils.ValidationUtils;

/**
 * 
 * @author Simon Kulessa
 
 */
@ApplicationScoped
public class CommunicationManager {

	static final String CONFIGURATION_FILE_MUST_NOT_BE_NULL = "configuration file must not be null";

	static final String NODE_TYPE_MUST_NOT_BE_NULL = "nodeType must not be null";

	static final String NODE_ID_MUST_NOT_BE_NULL_OR_EMPTY = "nodeID must not be null or empty";

	private static final Logger logger = Logger.getLogger(CommunicationManager.class);

	public static final String PREFIX_MGT_NODE = "MGT_";
	public static final String PREFIX_SVC_NODE = "SVC_";
	public static final String PREFIX_MIT_NODE = "MIT_";

	@Inject
	EntityManagerProducer emp;

	@Inject
	KernelNodeLogic kernelNodeLogic;

	@Inject
	ServerLogic serverLogic;

	@Inject
	KernelConfigLogic configLogic;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	PathProvider pathProvider;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	private Communicator communicator;

	public static String constructMemberName(KernelNodePK kernelNodePK) {
		return constructMemberName(kernelNodePK.getNodeID(), kernelNodePK.getNodeType());
	}

	public static String constructMemberName(String nodeID, SsmsNodeType nodeType) {

		ValidationUtils.validateNonEmptyString(nodeID, NODE_ID_MUST_NOT_BE_NULL_OR_EMPTY);
		ValidationUtils.validateNotNull(nodeType, NODE_TYPE_MUST_NOT_BE_NULL);

		switch (nodeType) {
		case MGT:
			return PREFIX_MGT_NODE + nodeID;
		case SVC:
			return PREFIX_SVC_NODE + nodeID;
		case MIT:
			return PREFIX_MIT_NODE + nodeID;
		default:
			throw new RuntimeException("Invalid nodeType: " + nodeType);
		}
	}

	/**
	 * The appropriate ContextListener has to call this method 
	 * to start the jgroups communication.
	 * 
	 * @throws LogicLayerException
	 */
	public void init() throws LogicLayerException {

		File config = pathProvider.getJGroupsConfigurationFile();
		if (!config.exists() || !config.isFile()) {
			throw new LogicLayerException(CommunicationErrorCodes.CONFIGURATION_NOT_FOUND,
					"The jgroups configuration file could not be located (" + config.getAbsolutePath() + ").");
		}

		// Load the node attributes (nodeID, nodeType)
		String nodeID = localConfigProvider.getLocalNodeID();
		SsmsNodeType nodeType = SettingsProducer.getNodeType();

		checkDatabasePreconditions(nodeID, nodeType);

		// Create the communicator
		logger.info("Initializing the JGroups Communicator for [" + nodeID + ", " + nodeType + "] based on file " + config.getAbsolutePath());

		ValidationUtils.validateNotNull(serverLogic, "ServerLogic was null. Cluster communication will not work!");
		this.communicator = new Communicator(constructMemberName(nodeID, nodeType), config, serverLogic);

		try {
			this.communicator.init(kernelSettings, localConfigProvider.getLocalConfig().getNode());
			logger.info("JGroups Communicator for [" + nodeID + ", " + nodeType + "] initialized");
		} catch (RuntimeException e) {

			this.communicator = null;
			throw e;

		} catch (Exception e) {

			this.communicator = null;
			throw new LogicLayerException(CommunicationErrorCodes.COMMUNICATOR_COULD_NOT_BE_INITIALIZED,
					"Failed to reinitalize the jgroups communication interface", e);
		}
	}
	
	public void listenAsmSettings(@Observes KernelSettings kernelSettings) {
		if (communicator != null) {
			communicator.setTimeout(kernelSettings.getClusterResponseTimeout());
		}
	}

	private void checkDatabasePreconditions(String nodeID, SsmsNodeType nodeType) throws LogicLayerException {
		if(SsmsNodeType.MIT == nodeType) {
			return;
		}
		
		EntityManager em = null;
		try {
			em = emp.getUnmanagedEntitymanager();

			// Check whether the node is properly registered inside of the database
			logger.info("Checking jgroup start up-precondition: kernel node has to exist for nodeID=" + nodeID + " and nodeType=" + nodeType.name());
			KernelNode kernelNode = kernelNodeLogic.retrieveKernelNode(em, nodeID, nodeType);
			logger.info(kernelNode.toString());

			// Check whether the connection config for this nodeID exists
			logger.info("Checking jgroup start up-precondition: connection config for this node has to exist");
			ConnectionConfig connectionConfig = configLogic.retrieveConnectionConfig(em, nodeID);
			logger.info(connectionConfig.toString());
		} finally {
			EntityManagerHelper.close(em);
		}
	}

	public boolean isCommunicatorAvailable() {
		return (this.communicator != null && this.communicator.isActive());
	}

	public Communicator retrieveCommunicator() throws LogicLayerException {
		if (!isCommunicatorAvailable()) {
			throw new LogicLayerException(CommunicationErrorCodes.COMMUNICATOR_IS_NOT_ACTIVE,
					"Failed to retrieve communicator");
		}

		return this.communicator;
	}

	/**
	 * Determines a master node depending on a sorted linked hashMap, using comparator {@link NodePriorityComparator}.
	 * Only nodes of type nodeType will be considered.
	 * 
	 * @param nodeID		id of the node
	 * @param nodeType		type of the node (SVC or MGT)
	 * @return				TRUE | FALSE
	 */
	public boolean isMaster(String nodeID, SsmsNodeType nodeType) {

		ValidationUtils.validateNonEmptyString(nodeID, "nodeID must not be null or empty");
		ValidationUtils.validateNotNull(nodeType, "nodeType must not be null");

		if (!isCommunicatorAvailable()) {
			return false;
		}

		assert (this.communicator.getClusterMembershipManager() != null);

		// result map has to be a LinkedHashMap, because we rely on the insertion order 
		Map<String, SsmsNode> registrationNodes = this.communicator.getClusterMembershipManager().getRegisteredNodes();

		if (logger.isTraceEnabled()) {
			logger.trace("node [" + nodeID + "] of type [" + nodeType + "] is asking for master...");
		}

		for (SsmsNode node : registrationNodes.values()) {
			// If the node in the list does not have the matching type, we ignore it and take the next from the list
			if (node.isOnline() && nodeType.equals(node.getNodeType())) {
				return nodeID.equals(node.getNodeID());
			}
		}

		return false;
	}
	
	public SsmsNode determineMasterNode(SsmsNodeType nodeType) {

		ValidationUtils.validateNotNull(nodeType, "nodeType must not be null");

		if (!isCommunicatorAvailable()) {
			return null;
		}

		assert (this.communicator.getClusterMembershipManager() != null);

		// result map has to be a LinkedHashMap, because we rely on the insertion order 
		Map<String, SsmsNode> registrationNodes = this.communicator.getClusterMembershipManager().getRegisteredNodes();

		for (SsmsNode node : registrationNodes.values()) {
			// If the node in the list does not have the matching type, we ignore it and take the next from the list
			if (node.isOnline() && nodeType.equals(node.getNodeType())) {
				return node;
			}
		}

		return null;
	}

	@PreDestroy
	public void close() {
		if (this.communicator == null) {
			logger.warn("Communicator was closed without being initialized");
			return;
		}

		this.communicator.close();
	}

	public boolean isActiveMember(String memberName) {
		if (this.communicator == null) {
			logger.warn("Communicator has been used without being initialized");
			return false;
		}

		return this.communicator.getClusterMembershipManager().isActiveMember(memberName);
	}
}
