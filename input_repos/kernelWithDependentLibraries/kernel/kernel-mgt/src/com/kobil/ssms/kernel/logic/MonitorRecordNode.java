package com.kobil.ssms.kernel.logic;

import java.util.Collection;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import com.kobil.ssms.kernel.logic.modules.ModuleInformation;

@XmlRootElement (name ="monitorNode")
public class MonitorRecordNode {
	
		
	String nodeId;
	String type;
	String state;
	private Collection<ModuleInformation> modulesInformation;
	
	public MonitorRecordNode() {
		
	}
		
	public MonitorRecordNode(String nodeId, String type, String state, Collection<ModuleInformation> modulesInformation) {
		super();
		this.nodeId = nodeId;
		this.state = state;
		this.type = type;
		this.modulesInformation = modulesInformation;
	}
	
	@XmlAttribute(name="nodeId")
	public String getNodeId() {
		return nodeId;
	}
	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}
	
	@XmlElement(name="module")
	public Collection<ModuleInformation> getModulesInformation() {
		return modulesInformation;
	}
	public void setModulesInformation(Collection<ModuleInformation> modulesInformation) {
		this.modulesInformation = modulesInformation;
	}

	@XmlAttribute(name="state")
	public String getState() {
		return state;
	}


	public void setState(String state) {
		this.state = state;
	}

	@XmlAttribute(name="type")
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

}
