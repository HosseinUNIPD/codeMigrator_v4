package com.kobil.ssms.kernel.logic.syncservice.client;

import java.io.Closeable;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.http.HeaderElement;
import org.apache.http.HeaderElementIterator;
import org.apache.http.HttpResponse;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.ConnectionKeepAliveStrategy;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.LayeredConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicHeaderElementIterator;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;
import org.apache.log4j.Logger;
import org.glassfish.jersey.apache.connector.ApacheClientProperties;
import org.glassfish.jersey.apache.connector.ApacheConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.jackson.JacksonFeature;

import com.google.gson.Gson;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;

public class AddressBookConnectionPoolTestJava implements Closeable {
	
	private static final Logger logger = Logger.getLogger(AddressBookConnectionPoolTestJava.class);
	
	private static String addressBookUrl1 = "https://es004k.eco.kobil.com/addressbook";
	//private static String addressBookUrl1 = "https://es015k.eco.kobil.com/addressbook";
	//private static String addressBookUrl2 = "https://es016k.eco.kobil.com/addressbook";
	private static String tenantLoginId = "kobil";
	private static String userName = "kobil";
	private static String password = "eco2015!";
	
	private static int readTimeout = 10000; // 10 seconds
	private static int connectionTimeout = 10000; // 10 seconds
	
	List<String> userIds = Arrays.asList("aaa", "bbb", "ccc", "ddd", "eee", "fff", "ggg", "hhh", "iii", "jjj", "kkk", "lll", "mmm");
	
	private Client client;
	
	private PoolingHttpClientConnectionManager connectionManager;
	
	Gson gson = new Gson();
	
	Object user = new UserData();
	
	Map<String, String> attributeData = new HashMap<String, String>();
	
	{
		((UserData)user).setUserType("person");
		
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("phone", "0123456789");
	}
	
	public AddressBookConnectionPoolTestJava() throws GeneralSecurityException {
		ClientConfig clientConfig = new ClientConfig();

		Registry<ConnectionSocketFactory> r = RegistryBuilder.<ConnectionSocketFactory>create()
	            .register("http", PlainConnectionSocketFactory.getSocketFactory())
	            .register("https", createSSLSocketFactory()) // force
	            .build();
		// values are in milliseconds
		PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(r);
		connectionManager.setMaxTotal(4);
		connectionManager.setDefaultMaxPerRoute(1);
				
//		// connectionManager.setMaxPerRoute(new HttpRoute(new
		// HttpHost("localhost")), 40);

		ApacheConnectorProvider connectorProvider = new ApacheConnectorProvider();

		HttpAuthenticationFeature httpBasicAuthFeature = HttpAuthenticationFeature.basic(userName, password);

		clientConfig.property(ApacheClientProperties.CONNECTION_MANAGER, connectionManager);
		clientConfig.property(ClientProperties.READ_TIMEOUT, readTimeout);
		clientConfig.property(ClientProperties.CONNECT_TIMEOUT, connectionTimeout);
		clientConfig.connectorProvider(connectorProvider);
		clientConfig.property(ClientProperties.FOLLOW_REDIRECTS, false);
		
		/* This property specified how the entity should be serialized to the output stream by the
	     * {@link org.glassfish.jersey.client.spi.Connector connector}; if the buffering
	     * should be used or the entity is streamed in chunked encoding.
	     */
		//clientConfig.property(ClientProperties.REQUEST_ENTITY_PROCESSING, RequestEntityProcessing.CHUNKED);
		//This property defines the size of the chunk in bytes.
		//clientConfig.property(ClientProperties.CHUNKED_ENCODING_SIZE, 4096);
	    
		clientConfig.register(httpBasicAuthFeature);
		clientConfig.register(JacksonFeature.class);

		ClientBuilder cBuilder = ClientBuilder.newBuilder().withConfig(clientConfig);

		this.client = cBuilder.build();
		this.connectionManager = connectionManager;
	}
	
	private ConnectionKeepAliveStrategy getConnectionKeepAliveStrategy() {

		ConnectionKeepAliveStrategy myStrategy = new ConnectionKeepAliveStrategy() {

			@Override
			public long getKeepAliveDuration(HttpResponse response, HttpContext context) {
				HeaderElementIterator it = new BasicHeaderElementIterator(
						response.headerIterator(HTTP.CONN_KEEP_ALIVE));
				while (it.hasNext()) {
					HeaderElement he = it.nextElement();
					String param = he.getName();
					String value = he.getValue();
					if (value != null && param.equalsIgnoreCase("timeout")) {
						return Long.parseLong(value) * 1000;
					}
				}
				return 5 * 1000;
			}
		};

		return myStrategy;
	}
	
	private LayeredConnectionSocketFactory createSSLSocketFactory() throws GeneralSecurityException {
		SSLContext ctx = SSLContext.getInstance("TLS");
		TrustManager[] asmTrustManager = new TrustManager[] { new TrustAllTrustManager() };
		ctx.init(null, asmTrustManager, null);
		MyHostnameVerifier verifier = new MyHostnameVerifier();
		
		return new SSLConnectionSocketFactory(ctx, verifier);
	}
	
	private static class TrustAllTrustManager implements X509TrustManager {
		@Override
		public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {	}

		@Override
		public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {	}

		@Override
		public X509Certificate[] getAcceptedIssuers() {
			return null;
		}
	}
	
	private static class MyHostnameVerifier implements HostnameVerifier {
		public boolean verify(String hostname, SSLSession sslSession) {
			logger.debug("Warning: unsafe SSL-connection; HostNameVerification is skipped: URL Host: "
						+ hostname + " vs. " + sslSession.getPeerHost());
			return true;
		}
	}

	@Override
	public void close() throws IOException {
		if(client != null) {
			logger.info("*********** Closing POOL..... ********");
			client.close();
			connectionManager.close();
		}
	}

	private void addRandomUser(int index) throws GeneralSecurityException {
		//String userId = RandomUtils.generateRandomAlphaLowercaseNumericString(8);
		String userId = userIds.get(index);
		logger.info(String.format("Adding...%s on Index : %s", userId, index));
		//String targetUrl = addressBookUrl1 + "/users/" + ksTid + "/" + userId;
		String targetUrl = addressBookUrl1 + "/users/" + tenantLoginId + "/" + userId + "/attributes?attributeType=static";
		
		WebTarget target = client.target(targetUrl);
		String messageBodyAsJson = gson.toJson(attributeData);
		Response response = null;
		
		response = target.request(MediaType.APPLICATION_JSON)
				.put(Entity.entity(attributeData, MediaType.APPLICATION_JSON), Response.class);
		
		String textEntity = response.readEntity(String.class);
		
		if(textEntity != null) {
			logger.info(String.format("ADD response for user : %s, Status : %s, Response : %s", userId, response.getStatusInfo(), textEntity));
		} else {
			logger.info(String.format("ADD response for user : %s, Status : null, Response : null", userId, response.getStatusInfo()));
		}
	}
	
	private void getUser(int index) throws GeneralSecurityException {
		String userId = userIds.get(index);
		logger.info(String.format("Getting...%s on Index : %s", userId, index));
		String targetUrl = addressBookUrl1 + "/users/" + tenantLoginId + "/" + userId;
		WebTarget target = client.target(targetUrl);
		Response response = null;
		
		response = target.request(MediaType.APPLICATION_JSON).get();
		String textEntity = response.readEntity(String.class);
		if(textEntity != null) {
			logger.info(String.format("GET response for user : %s, Status : %s, Response : %s", userId, response.getStatusInfo(), textEntity));
		} else {
			logger.info(String.format("GET response for user : %s, Status : null, Response : null", userId, response.getStatusInfo()));
		}
		
	}
	
	public static void addSomeUsersInSequence(int numberOfUsers) throws IOException, GeneralSecurityException {
		
		try (AddressBookConnectionPoolTestJava pool = new AddressBookConnectionPoolTestJava()) {
			
			for(int i = 1; i <= numberOfUsers; i++) {
				pool.addRandomUser(i-1);
				logger.debug(String.format("User[%s] added successfully.", i));
			}	
		}
	}
	
	public static class MyRestRequest implements Runnable {

		private AddressBookConnectionPoolTestJava pool;
		private int index;
		
		public MyRestRequest(AddressBookConnectionPoolTestJava pool, int index) {
			this.pool = pool;
			this.index = index;
		}
		
		@Override
		public void run() {
			
			try {
				pool.addRandomUser(index);
				logger.debug(String.format("User added successfully with Thread[%s].", Thread.currentThread().getName()));
			} catch (GeneralSecurityException e) {
				throw new RuntimeException(e);
			}
		}
	}
	
	public static class MyGetRequest implements Runnable {

		private AddressBookConnectionPoolTestJava pool;
		private int index;
		
		public MyGetRequest(AddressBookConnectionPoolTestJava pool, int index) {
			this.pool = pool;
			this.index = index;
		}
		
		@Override
		public void run() {
			
			try {
				pool.getUser(index);
				logger.debug(String.format("Thread[%s] Done.", Thread.currentThread().getName()));
			} catch (GeneralSecurityException e) {
				throw new RuntimeException(e);
			}
		}
	}
	
	
	public static void addSomeUsersInMultipleThreads(int numberOfUsers) throws IOException, GeneralSecurityException, InterruptedException {
		
		try (AddressBookConnectionPoolTestJava pool = new AddressBookConnectionPoolTestJava()) {
			
			List<Thread> myThreads = new ArrayList<Thread>();
			for(int i = 1; i <= numberOfUsers; i++) {
				Thread thread = new Thread(new MyRestRequest(pool, i-1));
				thread.setName("MY_THREAD_" + i);
				myThreads.add(thread);
				thread.start();
			}
			
			for(Thread thread : myThreads) {
				thread.join();
			}
		}
		
	}
	
	public static void getSomeUsersInMultipleThreads(int numberOfUsers) throws IOException, GeneralSecurityException, InterruptedException {
		
		try (AddressBookConnectionPoolTestJava pool = new AddressBookConnectionPoolTestJava()) {
			
			List<Thread> myThreads = new ArrayList<Thread>();
			for(int i = 1; i <= numberOfUsers; i++) {
				Thread thread = new Thread(new MyGetRequest(pool, i-1));
				thread.setName("MY_THREAD_" + i);
				myThreads.add(thread);
				thread.start();
			}
			
			for(Thread thread : myThreads) {
				thread.join();
			}
		}
		
	}
	
	public static void main(String[] args) throws GeneralSecurityException, IOException, InterruptedException {
		logger.info("*********** START ********");
		// addSomeUsersInSequence(3);
		
		//addSomeUsersInMultipleThreads(1);
		
		getSomeUsersInMultipleThreads(13);
	}
}
