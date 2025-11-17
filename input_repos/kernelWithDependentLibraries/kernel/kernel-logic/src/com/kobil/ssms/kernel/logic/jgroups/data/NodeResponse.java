package com.kobil.ssms.kernel.logic.jgroups.data;

import java.io.Serializable;

import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;


/**
 *
 * @author Simon Kulessa
 */
public class NodeResponse<D> implements Serializable {

	private static final long serialVersionUID = -3442767439732978802L;

	private String nodeID;

	private SsmsNodeType nodeType;

	private SsmsNodeClusterState state;

	private D data;

	public NodeResponse(String nodeID, SsmsNodeType nodeType, SsmsNodeClusterState state) {
		this.nodeID = nodeID;
		this.nodeType = nodeType;
		this.state = state;
	}

	public NodeResponse(String nodeID, SsmsNodeType nodeType, D data) {
		this.nodeID = nodeID;
		this.nodeType = nodeType;
		this.data = data;
		setState(SsmsNodeClusterState.ONLINE);
	}

	public SsmsNodeType getNodeType() {
		return nodeType;
	}

	public void setNodeType(SsmsNodeType nodeType) {
		this.nodeType = nodeType;
	}

	public String getNodeID() {
		return nodeID;
	}

	public void setNodeID(String nodeID) {
		this.nodeID = nodeID;
	}

	public SsmsNodeClusterState getState() {
		return state;
	}

	public void setState(SsmsNodeClusterState state) {
		this.state = state;
	}

	public D getData() {
		return data;
	}

	public void setData(D data) {
		this.data = data;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("NodeResponse [nodeID=").append(nodeID).append(", nodeType=").append(nodeType).append(", state=")
				.append(state).append(", data=").append(data).append("]");
		return builder.toString();
	}
}
