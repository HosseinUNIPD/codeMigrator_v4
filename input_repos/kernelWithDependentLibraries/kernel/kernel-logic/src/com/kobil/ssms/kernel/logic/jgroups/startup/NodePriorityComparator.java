package com.kobil.ssms.kernel.logic.jgroups.startup;

import java.io.Serializable;
import java.util.Comparator;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 * Sorts a list of KernelNode after the following criteria: <br>
 * <br>
 * 1. If a node has a gossip router it has higher value than nodes without a gossip router. <br>
 * 2. If both nodes have a gossip router the node with the higher priority has the higher value. <br>
 * 3. The priority has the following order: [1, 2, 3 ... 10, 0] (from highest to lowest) <br>
 * 4. If both have gossip router with the same priority or both have none, then a management node has priority. <br>
 * 5. If both have the same node type, the alphabetic order of the nodeID will decide the order.  <br>
 *
 * @author Simon Kulessa
 */
public class NodePriorityComparator implements Comparator<KernelNode>, Serializable {

	private static final long serialVersionUID = 1L;

	private int compareNodeType(KernelNode node1, KernelNode node2) {

		SsmsNodeType typeNode1 = node1.getId().getNodeType();
		SsmsNodeType typeNode2 = node2.getId().getNodeType();

		if (typeNode1 == typeNode2) {
			return 0;
		}
		if (typeNode1 == SsmsNodeType.MGT) {
			return -1;
		}

		assert (typeNode2 == SsmsNodeType.MGT);
		return 1;
	}

	private int compareTypeAndName(KernelNode node1, KernelNode node2) {

		int value = compareNodeType(node1, node2);
		if (value == 0) {
			return node1.getId().getNodeID().compareTo(node2.getId().getNodeID());
		}

		return value;
	}

	@Override
	public int compare(KernelNode node1, KernelNode node2) {

		assert (node1 != null);
		assert (node2 != null);

		if (node1.equals(node2)) {
			return 0;
		}

		if (node1.isHasGossipRouter()) {
			if (node2.isHasGossipRouter()) {
				if (node1.getPriority() == node2.getPriority()) {
					return compareTypeAndName(node1, node2);
				}

				if (node1.getPriority() == 0) {
					return 1;
				} else if (node2.getPriority() == 0) {
					return -1;
				}

				return node1.getPriority() - node2.getPriority();
			}

			return -1;
		} else if (node2.isHasGossipRouter()) {
			return 1;
		}

		return compareTypeAndName(node1, node2);
	}
}
