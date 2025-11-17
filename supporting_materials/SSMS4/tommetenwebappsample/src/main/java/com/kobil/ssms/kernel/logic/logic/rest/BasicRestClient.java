package com.kobil.ssms.kernel.logic.logic.rest;

import java.util.concurrent.TimeUnit;

import jakarta.ws.rs.client.Client;

import org.eclipse.microprofile.rest.client.RestClientBuilder;

import com.kobil.ssms.kernel.logic.logic.exception.ConfigurationException;

/**
 * @author Emil Seytveliev / Joachim Frank
 *
 */
public class BasicRestClient {
	
	protected Client client;
	
	public static final int DEF_CONNECT_TIMEOUT = 5;
	public static final int DEF_READ_TIMEOUT = 5;
	
	protected void configure(RestClientConfiguration config) throws ConfigurationException {
		try {
			int connectTimeout = config.getConnectionTimeoutSeconds() != null ? config.getConnectionTimeoutSeconds()
					: DEF_CONNECT_TIMEOUT;
			int readTimeout = config.getReadTimeoutSeconds() != null ? config.getReadTimeoutSeconds()
					: DEF_READ_TIMEOUT;

			RestClientBuilder builder = RestClientBuilder.newBuilder();
			builder.connectTimeout(connectTimeout, TimeUnit.SECONDS);
			builder.readTimeout(readTimeout, TimeUnit.SECONDS);
			builder.followRedirects(config.isFollowRedirects());
			this.client = builder.build(Client.class);
		} catch (Exception e) {
			throw new ConfigurationException("Unable to configure rest client", e);
		}
	}
}