package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;

/**
 * Class representing the data container (data transfer object) holding the monitoring data that are transferred to external services.
 * 
 * <br>See a description of all parameters in the respective getter methods of the parameters, e.g.
 * {@link #getData()} and {@link #getTimestamp()}.
 * 
 */
public class MonitoringDto implements Serializable {
	private static final long serialVersionUID = 1L;

	private Date timestamp;
	private String data;

	public MonitoringDto() {
	}

	public MonitoringDto(Date timestamp, String data) {
		super();
		this.timestamp = timestamp;
		this.data = data;
	}

	/**
	 * @return The time stamp of when the monitoring data was collected.
	 */
	public Date getTimestamp() {
		return this.timestamp;
	}

	/**
	 * @return A string containing the text of the collected monitoring data.<br>
	 * For details of the included information, see the SSMS management GUI (view "Administration / Monitoring").<br>
	 * The data returned is in XML format.
	 */
	public String getData() {
		return data;
	}

	public void setTimestamp(Date timestamp) {
		this.timestamp = timestamp;
	}

	public void setData(String data) {
		this.data = data;
	}

}