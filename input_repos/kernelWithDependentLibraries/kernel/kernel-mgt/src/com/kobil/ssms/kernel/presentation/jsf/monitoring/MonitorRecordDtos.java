package com.kobil.ssms.kernel.presentation.jsf.monitoring;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
@XmlRootElement(name = "monitorRecords")
public class MonitorRecordDtos {

	private List<MonitorRecordDto> monitorRecords = new ArrayList<MonitorRecordDto>();

	public MonitorRecordDtos() {
		super();
	}

	@XmlElement(name = "monitorRecord")
	public List<MonitorRecordDto> getMonitorRecords() {
		return monitorRecords;
	}

	public void setMonitorRecords(List<MonitorRecordDto> monitorRecords) {
		this.monitorRecords = monitorRecords;
	}

}
