package com.kobil.ssms.kernel.logic.syncservice.client;

import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;

import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.LayeredConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.log4j.Logger;
import org.glassfish.jersey.apache.connector.ApacheClientProperties;
import org.glassfish.jersey.apache.connector.ApacheConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.jackson.JacksonFeature;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.ServerData;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.TracingUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Status;

/**
 * This class is the single entry point to access Address Book Server (ABSv3)
 * and all its features. When this is accessed first time, it initializes Jersey
 * Client({@link Client}) and Apache connection pool
 * manager({@link PoolingHttpClientConnectionManager}) as per the
 * Settings({@linkplain KernelSettings})
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class AddressBookClient {

	private static final Logger logger = Logger.getLogger(AddressBookClient.class);

	private static final String SEPARATOR = "~";

	private static final String TRACE_ATTR_METHOD = "method";
	private static final String TRACE_ATTR_SERVER = "server";
	private static final String TRACE_ATTR_TENANT_ID = "ksTid";
	private static final String TRACE_ATTR_PATH = "path";
	private static final String TRACE_ATTR_NAMESPACE = "nameSpace";
	private static final String TRACE_ATTR_QUERY = "query";
	private static final String TRACE_ATTR_MESSAGEBODY = "messageBody";
	private static final String TRACE_ATTR_HEADER = "header.";
	private static final String TRACE_ATTR_MESSAGE = "responseMessage";
	private static final String TRACE_ATTR_RESPONSE_CODE = "responseCode";
	private static final String TRACE_ANNOTATION_RESPONSE = "Address Book Client Response";

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	TraceManager traceManager;
	
	@Inject
	SsmsTasksManager ssmsTasksManager;

	private String addressBookSettingsStr;

	private Client client;

	private PoolingHttpClientConnectionManager connectionManager;

	private Gson gson = new Gson();

	private ObjectMapper mapper = new ObjectMapper();

	/**
	 * This method initializes Jersey Client({@link Client}) and Apache connection
	 * pool manager({@link PoolingHttpClientConnectionManager}), when this services
	 * is requested for the first time.
	 * 
	 */
	@PostConstruct
	public void init() {

		try {
			synchronized (AddressBookClient.class) {
				this.addressBookSettingsStr = getAddressBookSettingsStr();

				if (!kernelSettings.isABSUrlConfigure()) {
					if (logger.isDebugEnabled()) {
						logger.warn(
								"ABSv3 : Missing Addressbook Configuration in Administation -> Advanced Settings tab.");
					}
					return;
				}

				ClientConfig clientConfig = new ClientConfig();

				if (kernelSettings.getAddressBookUserName() != null
						&& kernelSettings.getAddressBookUserName().trim().isEmpty() == false
						&& kernelSettings.getAddressBookPassword() != null
						&& kernelSettings.getAddressBookPassword().trim().isEmpty() == false) {

					HttpAuthenticationFeature feature = HttpAuthenticationFeature.basic(
							kernelSettings.getAddressBookUserName().trim(),
							kernelSettings.getAddressBookPassword().trim());

					clientConfig.register(feature);
					clientConfig.register(JacksonFeature.class);
				}

				clientConfig.register(OcRequestFilter.class);

				clientConfig.property(ClientProperties.CONNECT_TIMEOUT,
						kernelSettings.getAddressBookTimeoutConnect() * 1000);
				clientConfig.property(ClientProperties.READ_TIMEOUT, kernelSettings.getAddressBookTimeoutRead() * 1000);
				clientConfig.property(ClientProperties.FOLLOW_REDIRECTS, false);

				Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
						.register("http", PlainConnectionSocketFactory.getSocketFactory())
						.register("https", createSSLSocketFactory()) // force
						.build();

				PoolingHttpClientConnectionManager connectionManagerLocal = new PoolingHttpClientConnectionManager(
						registry);

				/**
				 * Currently first available server from kernelSettings.urlsAddressBookServers
				 * is used to access ABSv3 and the other server is used only in case of
				 * fail-over. Load-balancing is not considered for now because of some
				 * limitation of ABSv3 Cluster. Thus Total number of task handler would be
				 * sufficient to set total number of connection per Route in a Http Connection
				 * Pool.
				 */
				connectionManagerLocal.setDefaultMaxPerRoute(kernelSettings.getAddressBookTaskHandlers());
				connectionManagerLocal.setMaxTotal(kernelSettings.getAddressBookTaskHandlers()
						* kernelSettings.getTotalNumberOfAddressBookServers());

				ApacheConnectorProvider connectorProvider = new ApacheConnectorProvider();

				clientConfig.property(ApacheClientProperties.CONNECTION_MANAGER, connectionManagerLocal);
				clientConfig.connectorProvider(connectorProvider);

				ClientBuilder cBuilder = ClientBuilder.newBuilder().withConfig(clientConfig);

				this.client = cBuilder.build();
				this.connectionManager = connectionManagerLocal;
				scheduleConnectionCleanUpTask();
			}
		} catch (GeneralSecurityException e) {
			logger.warn("ABSv3 : Could not create SSL Socket Factory", e);
		} catch (Exception e) {
			logger.warn("ABSv3 : error initializing address book server", e);
		}
	}
	
	/**
	 * This is dummy method introduced to invoke this bean initialization eagerly on Server startup
	 * because it was taking too long to execute the first synchronization request.  
	 */
	public void invokeInit() {}

	/**
	 * This method is called before destroying current
	 * {@linkplain AddressBookClient}} object to close
	 *
	 */
	@PreDestroy
	public void close() {
		if (client != null) {
			client.close();
			connectionManager.close();
		}
	}

	private String getAddressBookSettingsStr() {

		StringBuilder stBuilder = new StringBuilder();

		stBuilder.append(kernelSettings.getUrlsAddressBookServers()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookUserName()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookPassword()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookTimeoutConnect()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookTimeoutRead()).append(SEPARATOR)
				.append(kernelSettings.isAddressBookCertificateIgnore()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookTaskHandlers()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookTaskAcceptCount()).append(SEPARATOR)
				.append(kernelSettings.getAddressBookIdleConnectionTimeoutInPool()).append(SEPARATOR);

		return stBuilder.toString();
	}

	private void scheduleConnectionCleanUpTask() throws SsmsTaskException {
		try {
			int absIdleConnectionsTimeout = kernelSettings.getAddressBookIdleConnectionTimeoutInPool();
			ssmsTasksManager.executeWithInterval(
					new AddressBookConnectionCleanUpTask(this.connectionManager, absIdleConnectionsTimeout),
					absIdleConnectionsTimeout, absIdleConnectionsTimeout, TimeUnit.SECONDS);
		} catch (SsmsTaskException e) {
			logger.error("Failed to schedule AddressBookConnectionCleanUpTask.");
			throw e;
		}
	}

	/**
	 * Creates SSL Socket Factory depending on Certificate Ignore flag Settings
	 * 
	 * @return {@link LayeredConnectionSocketFactory}
	 * 
	 * @throws GeneralSecurityException
	 *             creating the SSL Context can throw a
	 *             {@link GeneralSecurityException}
	 */
	private LayeredConnectionSocketFactory createSSLSocketFactory() throws GeneralSecurityException {
		if (kernelSettings.isAddressBookCertificateIgnore()) {
			SSLContext ctx = SSLContext.getInstance("TLS");
			TrustManager[] asmTrustManager = new TrustManager[] { new TrustAllTrustManager() };
			ctx.init(null, asmTrustManager, null);
			MyHostnameVerifier verifier = new MyHostnameVerifier();

			return new SSLConnectionSocketFactory(ctx, verifier);
		} else {
			SSLContext ctx = SSLContext.getInstance("TLS");

			ctx.init(null, null, null);

			return new SSLConnectionSocketFactory(ctx, SSLConnectionSocketFactory.getDefaultHostnameVerifier());
		}
	}

	/**
	 * Listens for changes in KERNEL settings, when SSMS is running.
	 * 
	 * @param kernelSettings
	 */
	public void listenKernelSettings(@Observes KernelSettings kernelSettings) {

		if (!this.addressBookSettingsStr.equals(getAddressBookSettingsStr())) {
			init();
		}

	}

	private String getTargetURL(String baseUri, String resourceName, String path, String query) {
		StringBuilder urlStringBuilder = new StringBuilder();

		urlStringBuilder.append(baseUri);

		if (resourceName == null) {
			throw new RuntimeException("Namespace is null or empty");
		} else {
			urlStringBuilder.append("/").append(resourceName);
		}

		if (path != null) {
			urlStringBuilder.append("/").append(path);
		}

		if (query != null) {
			urlStringBuilder.append("?").append(query);
		}

		return urlStringBuilder.toString();
	}

	private static class TrustAllTrustManager implements X509TrustManager {
		@Override
		public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
		}

		@Override
		public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
		}

		@Override
		public X509Certificate[] getAcceptedIssuers() {
			return null;
		}
	}

	private static class MyHostnameVerifier implements HostnameVerifier {
		public boolean verify(String hostname, SSLSession sslSession) {
			if (logger.isDebugEnabled()) {
				logger.debug("Warning: unsafe SSL-connection; HostNameVerification is skipped: URL Host: " + hostname
						+ " vs. " + sslSession.getPeerHost());
			}
			return true;
		}
	}

	public AddressBookResponse post(ServerData server, String namespace, String tenantId, String path, String query,
			Object messageBody, String resourceName) throws SyncServiceException {

		Response response = null;

		String targetUrl = getTargetURL(server.getBaseUrl(), namespace, tenantId + Constants.FORWARD_SLASH + path, query);
		
		Scope scope = startAbsServerCallScopedSpan(HttpMethod.POST, resourceName);
		
		try {
			traceManager.putAttributes(() -> createAttributes(HttpMethod.POST, server, namespace, tenantId, path, query, messageBody));

			WebTarget target = this.client.target(targetUrl);

			if (logger.isDebugEnabled()) {
				logger.debug("start post to ABS=" + targetUrl);
			}
			if (messageBody != null) {
				String messageBodyAsJson = gson.toJson(messageBody); // This not only convert object to Json, but also
																		// omit null
				response = target.request(MediaType.APPLICATION_JSON).post(Entity.json(messageBodyAsJson),
						Response.class);
			} else {
				response = target.request(MediaType.APPLICATION_JSON).post(Entity.json(""), Response.class);
			}
			if (logger.isDebugEnabled()) {
				logger.debug("post-response for targetUrl=" + targetUrl + " received from ABS: " + response.getStatus());
			}

			AddressBookResponse addressBookResponse = new AddressBookResponse(response, server);
			traceManager.addAnnotation(() -> TRACE_ANNOTATION_RESPONSE, () -> createAttributes(addressBookResponse));
			return addressBookResponse;

		} catch (ProcessingException e) {
			traceManager.setStatus(Status.INTERNAL);
			traceManager.addAnnotation("Error: " + e.getMessage());
			throw new SyncServiceException(SyncServiceResultCodes.ABS_COMMUNICATION_ERROR,
					"Error processing request to ABSv3 (" + targetUrl + "): " + e.getMessage(), e);
		} finally {
			if (response != null) {
				response.close();
			}
			scope.close();
		}
	}

	public AddressBookResponse put(ServerData server, String namespace, String tenantId, String path, String query,
			Object messageBody, String resourceName) throws SyncServiceException {

		Response response = null;

		String targetUrl = getTargetURL(server.getBaseUrl(), namespace, tenantId + Constants.FORWARD_SLASH + path, query);
		
		Scope scope = startAbsServerCallScopedSpan(HttpMethod.PUT, resourceName);
		
		try {
			traceManager.putAttributes(() -> createAttributes(HttpMethod.PUT, server, namespace, tenantId, path, query, messageBody));

			WebTarget target = this.client.target(targetUrl);

			if (logger.isDebugEnabled()) {
				logger.debug("start put to ABS=" + targetUrl);
			}
			if (messageBody != null) {
				String messageBodyAsJson = gson.toJson(messageBody); // This not only convert object to Json, but also
																		// omit null
				response = target.request(MediaType.APPLICATION_JSON).put(Entity.json(messageBodyAsJson),
						Response.class);
			} else {
				response = target.request(MediaType.APPLICATION_JSON).put(Entity.json(""), Response.class);
			}
			if (logger.isDebugEnabled()) {
				logger.debug("put-response for targetUrl=" + targetUrl + " received from ABS: " + response.getStatus());
			}

			AddressBookResponse addressBookResponse = new AddressBookResponse(response, server);
			traceManager.addAnnotation(() -> TRACE_ANNOTATION_RESPONSE, () -> createAttributes(addressBookResponse));
			return addressBookResponse;

		} catch (Exception e) {
			traceManager.setStatus(Status.INTERNAL);
			traceManager.addAnnotation("Error: " + e.getMessage());
			throw new SyncServiceException(SyncServiceResultCodes.ABS_COMMUNICATION_ERROR,
					"Error processing request to ABSv3 (" + targetUrl + "): " + e.getMessage(), e);
		} finally {
			if (response != null) {
				response.close();
			}
			scope.close();
		}
	}

	public AddressBookResponse delete(ServerData server, String namespace, String tenantId, String path, String resourceName) throws SyncServiceException {

		Response response = null;
		String targetUrl = getTargetURL(server.getBaseUrl(), namespace, tenantId + Constants.FORWARD_SLASH + path, null);
		
		Scope scope = startAbsServerCallScopedSpan(HttpMethod.DELETE, resourceName);
		
		try {
			traceManager.putAttributes(() -> createAttributes(HttpMethod.DELETE, server, namespace, tenantId, path, null));

			WebTarget target = this.client.target(targetUrl);

			if (logger.isDebugEnabled()) {
				logger.debug("start delete to ABS=" + targetUrl);
			}
			response = target.request(MediaType.APPLICATION_JSON).delete();
			if (logger.isDebugEnabled()) {
				logger.debug("delete-response for targetUrl=" + targetUrl + " received from ABS: " + response.getStatus());
			}

			AddressBookResponse addressBookResponse = new AddressBookResponse(response, server);
			traceManager.addAnnotation(() -> TRACE_ANNOTATION_RESPONSE, () -> createAttributes(addressBookResponse));
			return addressBookResponse;

		} catch (ProcessingException e) {
			traceManager.setStatus(Status.INTERNAL);
			traceManager.addAnnotation("Error: " + e.getMessage());
			throw new SyncServiceException(SyncServiceResultCodes.ABS_COMMUNICATION_ERROR,
					"Error processing request to ABSv3 (" + targetUrl + "): " + e.getMessage(), e);
		} finally {
			if (response != null) {
				response.close();
			}
			scope.close();
		}
	}
	
	public AddressBookResponse get(ServerData server, String namespace, String tenantId, String path, String query, String resourceName) throws SyncServiceException {
		return get(server, namespace, tenantId, path, query, null, resourceName);
	}

	public AddressBookResponse get(ServerData server, String namespace, String tenantId, String path, String query, MultivaluedMap<String, Object> headers, String resourceName) throws SyncServiceException {

		Response response = null;
		String targetUrl = getTargetURL(server.getBaseUrl(), namespace, tenantId + Constants.FORWARD_SLASH + path, query);
		
		Scope scope = startAbsServerCallScopedSpan(HttpMethod.GET, resourceName);
		
		try {
			traceManager.putAttributes(() -> createAttributes(HttpMethod.GET, server, namespace, tenantId, path, query, headers));

			WebTarget target = this.client.target(targetUrl);

			Invocation.Builder request = target.request(MediaType.APPLICATION_JSON);
			
			if (headers != null && !headers.isEmpty()) {
				request.headers(headers);
			}

			if (logger.isDebugEnabled()) {
				logger.debug("start get to ABS=" + targetUrl);
			}
			response = request.get();
			if (logger.isDebugEnabled()) {
				logger.debug("get-response for targetUrl=" + targetUrl + " received from ABS: " + response.getStatus());
			}

			AddressBookResponse addressBookResponse = new AddressBookResponse(response, server);
			traceManager.addAnnotation(() -> TRACE_ANNOTATION_RESPONSE, () -> createAttributes(addressBookResponse));
			return addressBookResponse;

		} catch (ProcessingException e) {
			traceManager.setStatus(Status.INTERNAL);
			traceManager.addAnnotation("Error: " + e.getMessage());
			throw new SyncServiceException(SyncServiceResultCodes.ABS_COMMUNICATION_ERROR,
					"Error processing request to ABSv3 (" + targetUrl + "): " + e.getMessage(), e);
		} finally {
			if (response != null) {
				response.close();
			}
			scope.close();
		}
	}

	private Map<String, AttributeValue> createAttributes(String method, ServerData server, String namespace,
			String tenantId, String path, String query) {
			return createAttributes(method, server, namespace, tenantId, path, query, null, null);
	}

	private Map<String, AttributeValue> createAttributes(String method, ServerData server, String namespace,
			String tenantId, String path, String query, Object messageBody) {
			return createAttributes(method, server, namespace, tenantId, path, query, messageBody, null);
	}

	private Map<String, AttributeValue> createAttributes(String method, ServerData server, String namespace,
			String tenantId, String path, String query, MultivaluedMap<String, Object> headers) {
			return createAttributes(method, server, namespace, tenantId, path, query, null, headers);
	}

	private Map<String, AttributeValue> createAttributes(String method, ServerData server, String nameSpace,
			String tenantId, String path, String query, Object messageBody, MultivaluedMap<String, Object> headers) {
		Map<String, AttributeValue> attributes = new HashMap<>();
		attributes.put(TRACE_ATTR_METHOD, AttributeValue.stringAttributeValue(method));
		attributes.put(TRACE_ATTR_SERVER, AttributeValue.stringAttributeValue(server.getBaseUrl()));
		attributes.put(TRACE_ATTR_TENANT_ID, TracingUtils.getStringAttributeValue(tenantId));
		attributes.put(TRACE_ATTR_PATH, TracingUtils.getStringAttributeValue(path));
		attributes.put(TRACE_ATTR_NAMESPACE, TracingUtils.getStringAttributeValue(nameSpace));
		attributes.put(TRACE_ATTR_QUERY, TracingUtils.getStringAttributeValue(query));

		if (messageBody != null) {
			String messageBodyString;
			try {
				messageBodyString = mapper.writeValueAsString(messageBody);
				attributes.put(TRACE_ATTR_MESSAGEBODY,
						AttributeValue.stringAttributeValue(mapper.writeValueAsString(messageBody)));
			} catch (JsonProcessingException e) {
				messageBodyString = "ERROR:" + e.getMessage();
			}
			attributes.put(TRACE_ATTR_MESSAGEBODY, AttributeValue.stringAttributeValue(messageBodyString));
		} else {
			attributes.put(TRACE_ATTR_MESSAGEBODY, AttributeValue.stringAttributeValue(Constants.TRACING_N_A));
		}

		if (headers != null) {
			headers.entrySet().stream().filter(value -> value.getValue() != null).forEach(value -> attributes
					.put(TRACE_ATTR_HEADER + value.getKey(),
							TracingUtils.getStringAttributeValue(value.getValue().toString())));
		}

		return attributes;
	}

	private Map<String, AttributeValue> createAttributes(AddressBookResponse addressBookResponse) {
		Map<String, AttributeValue> attributes = new HashMap<>();
		if (addressBookResponse != null) {
			attributes.put(TRACE_ATTR_MESSAGE, TracingUtils.getStringAttributeValue(addressBookResponse.getMessage()));
			attributes.put(TRACE_ATTR_RESPONSE_CODE,
					AttributeValue.longAttributeValue((addressBookResponse.getResponseStatus())));
		}
		return attributes;
	}
	
	private Scope startAbsServerCallScopedSpan(String method, String resourceName) {
		return traceManager.startScopedSpan("ABSSync: " + method + Constants.SPACE + resourceName);
	}
}