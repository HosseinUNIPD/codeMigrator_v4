package com.kobil.ssms.kernel.logic.rest;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

import javax.net.ssl.SSLContext;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;

import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.glassfish.jersey.apache.connector.ApacheClientProperties;
import org.glassfish.jersey.apache.connector.ApacheConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;

import com.kobil.ssms.kernel.logic.exception.ConfigurationException;

/**
 * @author Emil Seytveliev
 *
 */
public class BasicRestClient {
	
	protected Client client;
	
	public static final int DEF_CONNECT_TIMEOUT = 5;
	public static final int DEF_READ_TIMEOUT = 5;
	public static final int DEF_MAX_PER_ROUTE_CONNECTIONS = 20;
	public static final int DEF_MAX_TOTAL_CONNECTIONS = 100;
	
	protected void configure(RestClientConfiguration config) throws ConfigurationException {
		try {
			int connectTimeout = config.getConnectionTimeoutSeconds() != null ? config.getConnectionTimeoutSeconds()
					: DEF_CONNECT_TIMEOUT;
			int readTimeout = config.getReadTimeoutSeconds() != null ? config.getReadTimeoutSeconds()
					: DEF_READ_TIMEOUT;
			int maxTotal = config.getMaxTotalConnections() != null ? config.getMaxTotalConnections()
					: DEF_MAX_TOTAL_CONNECTIONS;
			int maxPerRoute = config.getMaxPerRouteConnections() != null ? config.getMaxPerRouteConnections()
					: DEF_MAX_PER_ROUTE_CONNECTIONS;
			
			ConnectionSocketFactory sslConnectionFactory = prepareSslConnectionFactory(config.getSslConnectionSocketFactory());
			ConnectionSocketFactory plainConnectionSocketFactory = preparePlainConnectionFactory(config.getPlainConnectionSocketFactory());
			
			ClientConfig clientConfig = new ClientConfig();
			clientConfig.property(ClientProperties.CONNECT_TIMEOUT, connectTimeout * 1000);
			clientConfig.property(ClientProperties.READ_TIMEOUT, readTimeout * 1000);
			clientConfig.property(ClientProperties.FOLLOW_REDIRECTS, config.isFollowRedirects()); //default false
			
			Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
					.register("http", plainConnectionSocketFactory)
					.register("https", sslConnectionFactory) 
					.build();

			PoolingHttpClientConnectionManager connectionManagerLocal = new PoolingHttpClientConnectionManager(
					registry);
			
			connectionManagerLocal.setDefaultMaxPerRoute(maxPerRoute);
			connectionManagerLocal.setMaxTotal(maxTotal);

			ApacheConnectorProvider connectorProvider = new ApacheConnectorProvider();

			clientConfig.property(ApacheClientProperties.CONNECTION_MANAGER, connectionManagerLocal);
			clientConfig.connectorProvider(connectorProvider);

			ClientBuilder cBuilder = ClientBuilder.newBuilder().withConfig(clientConfig);

			this.client = cBuilder.build();
		} catch (Exception e) {
			throw new ConfigurationException("Unable to configure rest client", e);
		}
	}

	private ConnectionSocketFactory preparePlainConnectionFactory(
			ConnectionSocketFactory configPlainConnectionSocketFactory) {
		return configPlainConnectionSocketFactory == null ? PlainConnectionSocketFactory.getSocketFactory()
				: configPlainConnectionSocketFactory;
	}

	private ConnectionSocketFactory prepareSslConnectionFactory(ConnectionSocketFactory configSslConnectionFactory)
			throws NoSuchAlgorithmException, KeyManagementException {
		if (configSslConnectionFactory != null) {
			return configSslConnectionFactory;
		}
		SSLContext ctx = SSLContext.getInstance("TLS");
		ctx.init(null, null, null);

		return new SSLConnectionSocketFactory(ctx, SSLConnectionSocketFactory.getDefaultHostnameVerifier());
	}
}