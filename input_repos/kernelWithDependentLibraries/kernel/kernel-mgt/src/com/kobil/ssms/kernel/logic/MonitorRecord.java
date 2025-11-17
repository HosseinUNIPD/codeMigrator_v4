package com.kobil.ssms.kernel.logic;

import java.util.List;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement (name ="monitorRecord")
public class MonitorRecord {
	
	
	List<MonitorRecordNode> nodes;	
		
	public MonitorRecord() {
		
	}
	
	public MonitorRecord(List<MonitorRecordNode> nodes) {
		super();
		this.nodes = nodes;
	}



	public List<MonitorRecordNode> getNodes() {
		return nodes;
	}



	public void setNodes(List<MonitorRecordNode> nodes) {
		this.nodes = nodes;
	}
	
	
	

}
