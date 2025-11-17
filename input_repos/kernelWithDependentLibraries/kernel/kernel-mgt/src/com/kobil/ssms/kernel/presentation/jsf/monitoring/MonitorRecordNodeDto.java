package com.kobil.ssms.kernel.presentation.jsf.monitoring;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
@XmlRootElement(name = "monitorRecordNode")
public class MonitorRecordNodeDto {

	private String nodeId;

	private String type;

	private String state;

	public MonitorRecordNodeDto() {
		super();
	}

	public MonitorRecordNodeDto(String nodeId, String type, String state) {
		super();
		this.nodeId = nodeId;
		this.type = type;
		this.state = state;
	}

	@XmlAttribute(name = "nodeId")
	public String getNodeId() {
		return nodeId;
	}

	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}

	@XmlAttribute(name = "type")
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@XmlAttribute(name = "state")
	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

}
