/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.rest;

import org.apache.http.conn.socket.ConnectionSocketFactory;

import java.util.Objects;

/**
 * @author Emil Seytveliev
 *
 */
public class RestClientConfiguration {
	
	private Integer connectionTimeoutSeconds;
	private Integer readTimeoutSeconds;
	private boolean followRedirects = false;
	private ConnectionSocketFactory sslConnectionSocketFactory;
	private ConnectionSocketFactory plainConnectionSocketFactory;
	private Integer maxPerRouteConnections;
	private Integer maxTotalConnections;
	
	/**
	 * DTO for rest client initial configuration. 
	 * <br>Place null values in this constructor if you want default to be applied .
	 * <br>See:{@link BasicRestClient#configure(RestClientConfiguration)} 
	 * 
	 * @param connectionTimeoutSeconds
	 * @param readTimeoutSeconds
	 * @param followRedirects
	 * @param sslConnectionSocketFactory
	 * @param plainConnectionSocketFactory
	 * @param maxPerRouteConnections
	 * @param maxTotalConnections
	 */
	public RestClientConfiguration(Integer connectionTimeoutSeconds, Integer readTimeoutSeconds,
			boolean followRedirects, ConnectionSocketFactory sslConnectionSocketFactory,
			ConnectionSocketFactory plainConnectionSocketFactory, Integer maxPerRouteConnections,
			Integer maxTotalConnections) {
		this.connectionTimeoutSeconds = connectionTimeoutSeconds;
		this.readTimeoutSeconds = readTimeoutSeconds;
		this.followRedirects = followRedirects;
		this.sslConnectionSocketFactory = sslConnectionSocketFactory;
		this.plainConnectionSocketFactory = plainConnectionSocketFactory;
		this.maxPerRouteConnections = maxPerRouteConnections;
		this.maxTotalConnections = maxTotalConnections;
	}

	public boolean isFollowRedirects() {
		return followRedirects;
	}
	public void setFollowRedirects(boolean followRedirects) {
		this.followRedirects = followRedirects;
	}
	public ConnectionSocketFactory getSslConnectionSocketFactory() {
		return sslConnectionSocketFactory;
	}
	public void setSslConnectionSocketFactory(ConnectionSocketFactory sslConnectionSocketFactory) {
		this.sslConnectionSocketFactory = sslConnectionSocketFactory;
	}
	public ConnectionSocketFactory getPlainConnectionSocketFactory() {
		return plainConnectionSocketFactory;
	}
	public void setPlainConnectionSocketFactory(ConnectionSocketFactory plainConnectionSocketFactory) {
		this.plainConnectionSocketFactory = plainConnectionSocketFactory;
	}
	public Integer getMaxTotalConnections() {
		return maxTotalConnections;
	}
	public void setMaxTotalConnections(Integer maxTotalConnections) {
		this.maxTotalConnections = maxTotalConnections;
	}
	public Integer getConnectionTimeoutSeconds() {
		return connectionTimeoutSeconds;
	}
	public void setConnectionTimeoutSeconds(Integer connectionTimeoutSeconds) {
		this.connectionTimeoutSeconds = connectionTimeoutSeconds;
	}
	public Integer getReadTimeoutSeconds() {
		return readTimeoutSeconds;
	}
	public void setReadTimeoutSeconds(Integer readTimeoutSeconds) {
		this.readTimeoutSeconds = readTimeoutSeconds;
	}
	public Integer getMaxPerRouteConnections() {
		return maxPerRouteConnections;
	}
	public void setMaxPerRouteConnections(Integer maxPerRouteConnections) {
		this.maxPerRouteConnections = maxPerRouteConnections;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		RestClientConfiguration that = (RestClientConfiguration) o;
		return followRedirects == that.followRedirects && Objects
				.equals(connectionTimeoutSeconds, that.connectionTimeoutSeconds) && Objects
				.equals(readTimeoutSeconds, that.readTimeoutSeconds) && Objects
				.equals(sslConnectionSocketFactory, that.sslConnectionSocketFactory) && Objects
				.equals(plainConnectionSocketFactory, that.plainConnectionSocketFactory) && Objects
				.equals(maxPerRouteConnections, that.maxPerRouteConnections) && Objects
				.equals(maxTotalConnections, that.maxTotalConnections);
	}
}
