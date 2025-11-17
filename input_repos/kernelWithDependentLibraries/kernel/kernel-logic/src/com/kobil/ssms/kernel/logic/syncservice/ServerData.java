package com.kobil.ssms.kernel.logic.syncservice;

import java.util.Date;

/**
 * 
 * @author Tarana Desai
 *
 */
public class ServerData {

	private int id;
	private Date lastErrorTime;
	private String baseUrl;
	private int connectTimeout;
	private int readTimeout;
	private boolean ignoreCertificate;

	public ServerData(int id, String baseUrl, int connectTimeout, int readTimeout, boolean ignoreCertificate) {
		this.id = id;
		this.baseUrl = baseUrl;
		this.connectTimeout = connectTimeout;
		this.readTimeout = readTimeout;
		this.ignoreCertificate = ignoreCertificate;
	}

	public void setNotAvailable() {
		lastErrorTime = new Date();
	}

	public void setAvailable() {
		lastErrorTime = null;
	}

	public Date getLastErrorTime() {
		return lastErrorTime;
	}

	public int getConnectTimeout() {
		return connectTimeout;
	}

	public int getReadTimeout() {
		return readTimeout;
	}

	public boolean isIgnoreCertificate() {
		return ignoreCertificate;
	}

	public String getBaseUrl() {
		return baseUrl;
	}

	public int getId() {
		return id;
	}

	public String toString() {
		StringBuilder sb = new StringBuilder(50);
		sb.append("id=").append(id).append("; baseUrl=").append(baseUrl).append("; LastErrorTime=").append(getLastErrorTime());
		return sb.toString();
	}
}
