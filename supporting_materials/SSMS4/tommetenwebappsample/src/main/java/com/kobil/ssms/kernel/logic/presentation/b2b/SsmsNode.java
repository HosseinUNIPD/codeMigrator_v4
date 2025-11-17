package com.kobil.ssms.kernel.logic.presentation.b2b;

import java.io.Serializable;
import java.net.URL;

/**Information about a SSMS node (e.g. node type, node id, whether the node is online, etc).
 * 
 * @author Simon Kulessa
 *
 */
public class SsmsNode implements Serializable, Cloneable {

	private static final long serialVersionUID = 5073279573644105405L;

	private String nodeID;

	private SsmsNodeState nodeState;
	
	private boolean online = false;

	private SsmsNodeType nodeType;
	
	private URL externalUrl;

	private URL internalUrl;

	public String getNodeID() {
		return nodeID;
	}

	public void setNodeID(String nodeID) {
		this.nodeID = nodeID;
	}

	public SsmsNodeState getNodeState() {
		return nodeState;
	}

	public void setNodeState(SsmsNodeState nodeState) {
		this.nodeState = nodeState;
	}

	public SsmsNodeType getNodeType() {
		return nodeType;
	}

	public void setNodeType(SsmsNodeType nodeType) {
		this.nodeType = nodeType;
	}

	public URL getExternalUrl() {
		return externalUrl;
	}

	public void setExternalUrl(URL externalUrl) {
		this.externalUrl = externalUrl;
	}

	public URL getInternalUrl() {
		return internalUrl;
	}

	public void setInternalUrl(URL internalUrl) {
		this.internalUrl = internalUrl;
	}

	public boolean isOnline() {
		return online;
	}

	public void setOnline(boolean online) {
		this.online = online;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("[nodeID=").append(nodeID).append(", nodeState=").append(nodeState).append(", online=")
				.append(online).append(", nodeType=").append(nodeType).append(", externalUrl=").append(externalUrl)
				.append(", internalUrl=").append(internalUrl).append("]");
		return builder.toString();
	}
}