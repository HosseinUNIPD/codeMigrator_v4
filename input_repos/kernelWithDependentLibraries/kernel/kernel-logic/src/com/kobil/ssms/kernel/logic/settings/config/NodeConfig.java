package com.kobil.ssms.kernel.logic.settings.config;

import java.io.Serializable;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * This class holding the Node configuration parameters.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
@XmlType
@XmlRootElement(name = "Node")
public class NodeConfig implements Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	@NotNull(message = "{node.bean.node.id.invalid}")
	@Size(min = 1, max = 20, message = "{node.bean.node.id.invalid}")
	private String nodeID;

	@NotNull(message = "{node.bean.networkadapter.ip.invalid}")
	private String networkAdapterIP;

	private String additionalSystemProperties = null;

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	public String getNodeID() {
		return nodeID;
	}

	public void setNodeID(String nodeID) {
		this.nodeID = nodeID;
	}

	public String getNetworkAdapterIP() {
		return networkAdapterIP;
	}

	public void setNetworkAdapterIP(String networkAdapterIP) {
		this.networkAdapterIP = networkAdapterIP;
	}

	public String getAdditionalSystemProperties() {
		return additionalSystemProperties;
	}

	public void setAdditionalSystemProperties(String systemProperties) {
		this.additionalSystemProperties = systemProperties;
	}

}