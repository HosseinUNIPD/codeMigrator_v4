package com.kobil.utils.soap;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
import javax.xml.bind.DatatypeConverter;
import javax.xml.ws.BindingProvider;

import com.kobil.utils.StreamUtils;
import com.sun.xml.ws.client.BindingProviderProperties;
import com.sun.xml.ws.developer.JAXWSProperties;

/**
 * Soap WS utilities.
 *  
 * @author Roman Trenda
 */
public class SoapWSUtils {

	/**
	 * @param keyStoreInput
	 * @param keystorePassword
	 * 
	 * @return
	 * 
	 * @throws KeyStoreException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 * @throws UnrecoverableKeyException
	 */
	public static KeyManagerFactory initKeystore(InputStream keyStoreInput, String keystorePassword)
			throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException,
			UnrecoverableKeyException {
		if (keystorePassword == null || keystorePassword.trim().isEmpty()) {
			return null;
		}
		KeyStore ks = KeyStore.getInstance("PKCS12");
		ks.load(keyStoreInput, keystorePassword.toCharArray());

		KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
		kmf.init(ks, keystorePassword.toCharArray());
		return kmf;
	}

	/**
	 * @param trustStoreInput
	 * @param truststorePassword
	 * 
	 * @return
	 * 
	 * @throws KeyStoreException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws CertificateException
	 */
	public static TrustManagerFactory initTruststore(InputStream trustStoreInput, String truststorePassword)
			throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException {

		KeyStore truststore = KeyStore.getInstance("JCEKS");
		truststore.load(trustStoreInput, truststorePassword.toCharArray());

		TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory
				.getDefaultAlgorithm());
		trustManagerFactory.init(truststore);
		return trustManagerFactory;
	}

	/**
	 * @param bp
	 * @param connectionTimeout_ms
	 * @param requestTimeout_ms
	 */
	public static void setTimeouts(BindingProvider bp, int connectionTimeout_ms, int requestTimeout_ms) {
		Map<String, Object> requestContext = bp.getRequestContext();
		requestContext.put(BindingProviderProperties.CONNECT_TIMEOUT, connectionTimeout_ms);
		requestContext.put(BindingProviderProperties.REQUEST_TIMEOUT, requestTimeout_ms);
	}

	/**
	 * @param bp
	 * @param connectTimeoutMillis
	 * @param readTimeoutMillis
	 * 
	 * @return
	 * 
	 * @throws MalformedURLException
	 * @throws IOException
	 */
	public static boolean testConnection(BindingProvider bp) throws MalformedURLException, IOException {
		Map<String, Object> requestContext = bp.getRequestContext();
		String url = (String) requestContext.get(BindingProvider.ENDPOINT_ADDRESS_PROPERTY);
		URLConnection conn = new URL(url).openConnection();
		((HttpsURLConnection) conn).setSSLSocketFactory((SSLSocketFactory) requestContext
				.get(JAXWSProperties.SSL_SOCKET_FACTORY));
		// Connection settings
		conn.setConnectTimeout((Integer) requestContext.get(BindingProviderProperties.CONNECT_TIMEOUT));
		conn.setReadTimeout((Integer) requestContext.get(BindingProviderProperties.REQUEST_TIMEOUT));

		String userId = (String) requestContext.get(BindingProvider.USERNAME_PROPERTY);
		String sharedSecret = (String) requestContext.get(BindingProvider.PASSWORD_PROPERTY);

		if (sharedSecret != null && sharedSecret.isEmpty() == false) {
			String decoded = (userId + ":" + sharedSecret);
			String base64String = DatatypeConverter.printBase64Binary(decoded.getBytes(StandardCharsets.UTF_8));
			conn.setRequestProperty("Authorization", "Basic " + base64String);
		}
		((HttpsURLConnection) conn).connect();

		InputStream inputStream = null;
		try {
			int responseCode = ((HttpsURLConnection) conn).getResponseCode();
			if (responseCode != 200) {
				inputStream = ((HttpsURLConnection) conn).getErrorStream();
				emptyTheStream(inputStream);
				throw new IOException("HTTP Error Response is: " + responseCode);
			}
			inputStream = conn.getInputStream();
			emptyTheStream(inputStream);
		} finally {
			StreamUtils.close(inputStream);
		}
		return true;
	}

	private static void emptyTheStream(InputStream inputStream) throws IOException {
		if (inputStream == null) {
			return;
		}
		while (inputStream.read() != -1) {
		}
	}
}
