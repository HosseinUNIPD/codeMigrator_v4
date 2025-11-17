package com.kobil.ssms.kernel.presentation.jsf.monitoring;

import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import com.kobil.ssms.kernel.logic.modules.ModuleInformation;

/**
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
@XmlRootElement(name = "monitorRecord")
public class MonitorRecordDto {

	private Date monitoringDate;

	private List<MonitorRecordNodeDto> nodes;

	private Collection<ModuleInformation> moduleInformation;

	public MonitorRecordDto() {
		super();
	}

	public MonitorRecordDto(Date monitoringDate, List<MonitorRecordNodeDto> nodes,
			Collection<ModuleInformation> moduleInformation) {
		super();
		this.monitoringDate = monitoringDate;
		this.nodes = nodes;
		this.moduleInformation = moduleInformation;
	}

	@XmlAttribute(name = "date")
	public Date getMonitoringDate() {
		return monitoringDate;
	}

	public void setMonitoringDate(Date monitoringDate) {
		this.monitoringDate = monitoringDate;
	}

	@XmlElement(name = "node")
	public List<MonitorRecordNodeDto> getNodes() {
		return nodes;
	}

	public void setNodes(List<MonitorRecordNodeDto> nodes) {
		this.nodes = nodes;
	}

	@XmlElement(name = "module")
	public Collection<ModuleInformation> getModuleInformation() {
		return moduleInformation;
	}

	public void setModuleInformation(Collection<ModuleInformation> moduleInformation) {
		this.moduleInformation = moduleInformation;
	}

}
