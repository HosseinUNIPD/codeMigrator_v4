package com.kobil.ssms.test;

import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.security.KeyStore;
import java.security.cert.CertificateException;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import com.sun.net.httpserver.HttpServer;

@SuppressWarnings("restriction")
public class SimulatedHttpServer {

	private static final String KEY_PASSWORD = "pass_key";

	public static HttpServer startHttpServer() throws Exception {
		HttpServer httpServer = HttpServer.create(new InetSocketAddress(0), 0);
		httpServer.setExecutor(null); // creates a default executor

		httpServer.start();

		return httpServer;
	}

	public static HttpsServer startHttpsServer(File keyStoreFile, String keyStorePassword) throws Exception {
		HttpsServer httpsServer = HttpsServer.create(new InetSocketAddress(0), 0);

		SSLContext sslContext = getSslContext(keyStoreFile, keyStorePassword);
		httpsServer.setHttpsConfigurator(new HttpsConfigurator(sslContext));

		httpsServer.start();

		return httpsServer;
	}

	private static SSLContext getSslContext(File keyStoreFile, String keyStorePassword) throws Exception {
		KeyStore ks = KeyStore.getInstance("JKS");
		ks.load(new FileInputStream(keyStoreFile), keyStorePassword.toCharArray());

		KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
		kmf.init(ks, KEY_PASSWORD.toCharArray());

		TrustManager[] trustManagers = new TrustManager[] { new TrustAllTrustManager() };

		SSLContext sslContext = SSLContext.getInstance("TLS");
		sslContext.init(kmf.getKeyManagers(), trustManagers, null);

		return sslContext;
	}
    
	private static class TrustAllTrustManager implements X509TrustManager {

		@Override
		public void checkClientTrusted(java.security.cert.X509Certificate[] arg0, String arg1)
				throws CertificateException {
		}

		@Override
		public void checkServerTrusted(java.security.cert.X509Certificate[] arg0, String arg1)
				throws CertificateException {
		}

		@Override
		public java.security.cert.X509Certificate[] getAcceptedIssuers() {
			return null;
		}
	};
}
