package com.kobil.ssms.kernel.logic.jgroups;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

public abstract class KernelCommunicationLogicAbstract implements KernelCommunicationInterface {

	public static boolean isActive(SsmsNode node) {

		if (node.isOnline()) {
			switch (node.getNodeState()) {
			case ENABLED:
			case SHUTDOWN:
				return true;
			default:
				return false;
			}
		}

		return false;
	}
	

	/**
	 * checks if current node type is accompanied by the other node type on same
	 * node. When asked as {@link SsmsNodeType#MGT} and {@link SsmsNodeType#SVC}
	 * is installed on the same node as well, <code>true</code> is returned and
	 * vice versa.
	 * 
	 * @return <code>true</code>, iff {@link SsmsNodeType#MGT} and
	 *         {@link SsmsNodeType#SVC} are installed on the same node.
	 */
	public abstract boolean isStandaloneWebapp();

	/**
	 * Checks whether a communicator is currently available
	 * @return <code>true</code>, if a communicator is available. 
	 */
	public abstract boolean isCommunicatorAvailable();


	/**
	 * @return the current node Id.
	 */
	public abstract String getNodeID();

	/**
	 * @return the current node type
	 */
	public abstract SsmsNodeType getNodeType();
	
	/**
	 * Checks if a member with the given nodeID and nodeType exists.
	 * In case the {@link Communicator} is not active, false will be returned.
	 * 
	 * @param nodeID			id of the node
	 * @param nodeType			type of the node
	 * @return					TRUE | FALSE
	 *
	 * @throws LogicLayerException		in case any other error code besides 
	 *                                  the COMMUNICATOR_IS_NOT_ACTIVE is received. 
	 */
	public abstract boolean isActiveMember(String nodeID, SsmsNodeType nodeType) throws LogicLayerException;
	
}
