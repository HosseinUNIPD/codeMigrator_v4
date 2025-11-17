package com.kobil.ssms.kernel.logic.syncservice.client;

import java.io.Closeable;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.HeaderElement;
import org.apache.http.HeaderElementIterator;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.AuthCache;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.ConnectionKeepAliveStrategy;
import org.apache.http.conn.HttpClientConnectionManager;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.LayeredConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.client.BasicAuthCache;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicHeaderElementIterator;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;

public class MyApacheHttpClientPoolTestJava implements Closeable {
	
	private static final Logger logger = Logger.getLogger(MyApacheHttpClientPoolTestJava.class);
	
	private CloseableHttpClient httpClient = null;
	private PoolingHttpClientConnectionManager connectionManager;
	
	private static String userName = "kobil";
	private static String password = "eco2015!";
	
	public MyApacheHttpClientPoolTestJava() throws GeneralSecurityException {
		
		Registry registry = RegistryBuilder.<ConnectionSocketFactory>create()
	            .register("http", PlainConnectionSocketFactory.getSocketFactory())
	            .register("https", createSSLSocketFactory()) // force
	            .build();
		
		PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(registry);
		connectionManager.setMaxTotal(4);
		connectionManager.setDefaultMaxPerRoute(2);
		
		this.connectionManager = connectionManager;
		
		this.httpClient = HttpClients.custom()
		        .setConnectionManager(connectionManager)
//		        .setKeepAliveStrategy(getConnectionKeepAliveStrategy())
		        .build();
	}
	
	
	public CloseableHttpClient getHttpClient() {
		return httpClient;
	}
	
	public PoolingHttpClientConnectionManager getConnectionManager() {
		return connectionManager;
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
						logger.info(String.format("Keep-Alive From Server Param : %s, Value : %s", param, value));
						return Long.parseLong(value) * 1000;
					}
				}
				logger.info(String.format("Keep-Alive Client : %s", 10 * 1000));
				return 10 * 1000;
			}
		};

		return myStrategy;
	}
	
	// URIs to perform GETs on
	public String[] urisToGet = {
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/aaa",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/bbb",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/ccc",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/ddd",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/eee",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/fff",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/ggg",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/hhh",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/iii",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/jjj",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/kkk",
	    "https://es004k.eco.kobil.com/addressbook/users/kobil/lll",
	};
	
	static class GetThread extends Thread {

		private final CloseableHttpClient httpClient;
		private final HttpContext context;
		private final HttpGet httpget;

		public GetThread(CloseableHttpClient httpClient, HttpGet httpget) {
			this.httpClient = httpClient;
			logger.info(String.format("Host : %s, Port : %s, Scheme : %s", httpget.getURI().getHost(), 443, httpget.getURI().getScheme()));
			HttpHost targetHost = new HttpHost(httpget.getURI().getHost(), 443, httpget.getURI().getScheme());
			CredentialsProvider credsProvider = new BasicCredentialsProvider();
			credsProvider.setCredentials(AuthScope.ANY, 
			  new UsernamePasswordCredentials(userName, password));
			 
			AuthCache authCache = new BasicAuthCache();
			authCache.put(targetHost, new BasicScheme());
			 
			// Add AuthCache to the execution context
			final HttpClientContext context = HttpClientContext.create();
			context.setCredentialsProvider(credsProvider);
			context.setAuthCache(authCache);
			
			this.context = context;
			this.httpget = httpget;
		}

		@Override
		public void run() {
			try {
				CloseableHttpResponse response = httpClient.execute(httpget, context);
				
				String textEntity = EntityUtils.toString(response.getEntity());
				
				logger.info(String.format("GET RESPONSE FROM : %s, Status : %s, Response : %s", httpget.getURI().getPath(),
						response.getStatusLine().getReasonPhrase(), textEntity));
			} catch (ClientProtocolException ex) {
				// Handle protocol errors
			} catch (IOException ex) {
				// Handle I/O errors
			}
		}

	}
	
	static class IdleConnectionMonitorThread extends Thread {
	    private final HttpClientConnectionManager connMgr;
	    private volatile boolean shutdown;
	 
	    public IdleConnectionMonitorThread(
	      PoolingHttpClientConnectionManager connMgr) {
	        super();
	        this.connMgr = connMgr;
	    }
	    @Override
	    public void run() {
	        try {
	            while (!shutdown) {
	                synchronized (this) {
	                    wait(10000);
	                    connMgr.closeExpiredConnections();
	                    connMgr.closeIdleConnections(5, TimeUnit.SECONDS);
	                }
	            }
	        } catch (InterruptedException ex) {
	            shutdown();
	        }
	    }
	    public void shutdown() {
	        shutdown = true;
	        synchronized (this) {
	            notifyAll(); // with this current waiting thread will be notify and close the connection for last time and exit the loop.
	        }
	    }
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
		logger.info("*********** Closing POOL..... ********");
		httpClient.close();
		connectionManager.close();
	}
	
	public static void main(String[] args) throws InterruptedException, IOException, GeneralSecurityException {
		
		try (MyApacheHttpClientPoolTestJava pool = new MyApacheHttpClientPoolTestJava()) {
			
			IdleConnectionMonitorThread staleMonitor = new IdleConnectionMonitorThread(pool.getConnectionManager());
			staleMonitor.start();
			
			// create a thread for each URI
			GetThread[] threads = new GetThread[pool.urisToGet.length];
			
			for (int i = 0; i < threads.length; i++) {
			    HttpGet httpget = new HttpGet(pool.urisToGet[i]);
			    threads[i] = new GetThread(pool.getHttpClient(), httpget);
			}
	
			// start the threads
			for (int j = 0; j < threads.length; j++) {
			    threads[j].start();
			}
	
			// join the threads
			for (int j = 0; j < threads.length; j++) {
			    threads[j].join();
			}
			
			Thread.sleep(60000);
			
			staleMonitor.shutdown();
			
			staleMonitor.join(10000); // here, main Thread will wait for maximum 10 second for staleMonitor to finish up.
			
			System.out.println("******* Main DONE ******");
		}
	}

}
